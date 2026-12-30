package com.xlauncher.minecraft;
import com.google.gson.*;import com.xlauncher.core.*;import com.xlauncher.util.Files2;
import java.io.*;import java.nio.file.*;import java.util.*;import java.util.function.*;
/** Real Minecraft installation engine using official Mojang piston-meta metadata. */
public final class MinecraftEngine{
 public static final String MANIFEST="https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
 public record Ver(String id,String type,String url,String sha1){}
 public interface Log{void line(String s);}
 public static List<Ver> manifest()throws Exception{
  JsonObject o=JsonParser.parseString(Files2.get(MANIFEST)).getAsJsonObject();List<Ver>out=new ArrayList<>();
  for(JsonElement e:o.getAsJsonArray("versions")){JsonObject v=e.getAsJsonObject();
   out.add(new Ver(v.get("id").getAsString(),v.get("type").getAsString(),v.get("url").getAsString(),
     v.has("sha1")?v.get("sha1").getAsString():""));}
  return out;}
 public static JsonObject versionJson(String id)throws Exception{
  Path f=AppPaths.versions().resolve(id).resolve(id+".json");
  if(Files.exists(f))return JsonParser.parseString(Files.readString(f)).getAsJsonObject();
  for(Ver v:manifest())if(v.id().equals(id)){String s=Files2.get(v.url());
   Files.createDirectories(f.getParent());Files.writeString(f,s);
   return JsonParser.parseString(s).getAsJsonObject();}
  throw new IOException("Version not found: "+id);}
 static boolean rulesAllow(JsonObject lib){
  if(!lib.has("rules"))return true;boolean allow=false;String os=System.getProperty("os.name").toLowerCase();
  String cur=os.contains("win")?"windows":os.contains("mac")?"osx":"linux";
  for(JsonElement e:lib.getAsJsonArray("rules")){JsonObject r=e.getAsJsonObject();
   boolean match=true;
   if(r.has("os")){JsonObject o=r.getAsJsonObject("os");
    if(o.has("name")&&!o.get("name").getAsString().equals(cur))match=false;}
   if(match)allow="allow".equals(r.get("action").getAsString());}
  return allow;}
 /** Install/repair: client jar, libraries (+natives), asset index + objects. SHA1 verified, resumable. */
 public static void install(String id,DoubleConsumer prog,Log log)throws Exception{
  JsonObject v=versionJson(id);List<Object[]>jobs=new ArrayList<>(); // url,dest,sha1,size
  JsonObject client=v.getAsJsonObject("downloads").getAsJsonObject("client");
  jobs.add(new Object[]{client.get("url").getAsString(),
    AppPaths.versions().resolve(id).resolve(id+".jar"),
    client.get("sha1").getAsString(),client.get("size").getAsLong()});
  String os=System.getProperty("os.name").toLowerCase();
  String nat=os.contains("win")?"natives-windows":os.contains("mac")?"natives-macos":"natives-linux";
  for(JsonElement e:v.getAsJsonArray("libraries")){JsonObject lib=e.getAsJsonObject();
   if(!rulesAllow(lib)||!lib.has("downloads"))continue;JsonObject d=lib.getAsJsonObject("downloads");
   if(d.has("artifact")){JsonObject a=d.getAsJsonObject("artifact");
    jobs.add(new Object[]{a.get("url").getAsString(),AppPaths.libraries().resolve(a.get("path").getAsString()),
      a.get("sha1").getAsString(),a.get("size").getAsLong()});}
   if(d.has("classifiers")){JsonObject cl=d.getAsJsonObject("classifiers");
    for(String k:new String[]{nat,nat+"-64"})if(cl.has(k)){JsonObject a=cl.getAsJsonObject(k);
     jobs.add(new Object[]{a.get("url").getAsString(),AppPaths.libraries().resolve(a.get("path").getAsString()),
       a.get("sha1").getAsString(),a.get("size").getAsLong()});break;}}}
  JsonObject ai=v.getAsJsonObject("assetIndex");
  Path aiFile=AppPaths.assets().resolve("indexes").resolve(ai.get("id").getAsString()+".json");
  jobs.add(new Object[]{ai.get("url").getAsString(),aiFile,ai.get("sha1").getAsString(),ai.get("size").getAsLong()});
  int total=jobs.size();int done=0;
  for(Object[]j:jobs){Files2.download((String)j[0],(Path)j[1],(String)j[2],(Long)j[3],null);
   done++;if(prog!=null)prog.accept(0.5*done/total);}
  log.line("Client + libraries OK ("+total+" files). Downloading assets...");
  JsonObject idx=JsonParser.parseString(Files.readString(aiFile)).getAsJsonObject();
  JsonObject objects=idx.getAsJsonObject("objects");int at=objects.size(),ad=0;
  for(Map.Entry<String,JsonElement>en:objects.entrySet()){JsonObject o=en.getValue().getAsJsonObject();
   String hash=o.get("hash").getAsString();
   Path dest=AppPaths.assets().resolve("objects").resolve(hash.substring(0,2)).resolve(hash);
   Files2.download("https://resources.download.minecraft.net/"+hash.substring(0,2)+"/"+hash,
     dest,hash,o.get("size").getAsLong(),null);
   ad++;if(prog!=null&&ad%20==0)prog.accept(0.5+0.5*ad/at);}
  if(prog!=null)prog.accept(1);log.line("Assets OK ("+at+"). Minecraft "+id+" installed.");}
 public static boolean isInstalled(String id){
  return Files.exists(AppPaths.versions().resolve(id).resolve(id+".jar"))
      &&Files.exists(AppPaths.versions().resolve(id).resolve(id+".json"));}
 public static List<String> classpath(String id)throws Exception{
  JsonObject v=versionJson(id);List<String>cp=new ArrayList<>();
  for(JsonElement e:v.getAsJsonArray("libraries")){JsonObject lib=e.getAsJsonObject();
   if(!rulesAllow(lib)||!lib.has("downloads"))continue;JsonObject d=lib.getAsJsonObject("downloads");
   if(d.has("artifact"))cp.add(AppPaths.libraries().resolve(
     d.getAsJsonObject("artifact").get("path").getAsString()).toString());}
  cp.add(AppPaths.versions().resolve(id).resolve(id+".jar").toString());return cp;}
 public static Path extractNatives(String id)throws Exception{
  JsonObject v=versionJson(id);Path dir=AppPaths.versions().resolve(id).resolve("natives");
  Files.createDirectories(dir);String os=System.getProperty("os.name").toLowerCase();
  String nat=os.contains("win")?"natives-windows":os.contains("mac")?"natives-macos":"natives-linux";
  for(JsonElement e:v.getAsJsonArray("libraries")){JsonObject lib=e.getAsJsonObject();
   if(!rulesAllow(lib)||!lib.has("downloads"))continue;JsonObject d=lib.getAsJsonObject("downloads");
   if(!d.has("classifiers"))continue;JsonObject cl=d.getAsJsonObject("classifiers");
   for(String k:new String[]{nat,nat+"-64"})if(cl.has(k)){
    Path jar=AppPaths.libraries().resolve(cl.getAsJsonObject(k).get("path").getAsString());
    if(Files.exists(jar))try(java.util.zip.ZipFile z=new java.util.zip.ZipFile(jar.toFile())){
     var en=z.entries();while(en.hasMoreElements()){var ze=en.nextElement();
      if(ze.isDirectory()||ze.getName().startsWith("META-INF"))continue;
      Path t=dir.resolve(Path.of(ze.getName()).getFileName().toString());
      try(InputStream in=z.getInputStream(ze)){Files.copy(in,t,StandardCopyOption.REPLACE_EXISTING);}}}
    break;}}
  return dir;}
 /** Fabric: official Fabric meta API profile + libraries. Returns profile id. */
 public static String installFabric(String mc,Log log)throws Exception{
  String loaders=Files2.get("https://meta.fabricmc.net/v2/versions/loader/"+mc);
  JsonArray arr=JsonParser.parseString(loaders).getAsJsonArray();
  if(arr.isEmpty())throw new IOException("No Fabric loader for "+mc);
  String loader=arr.get(0).getAsJsonObject().getAsJsonObject("loader").get("version").getAsString();
  String profile=Files2.get("https://meta.fabricmc.net/v2/versions/loader/"+mc+"/"+loader+"/profile/json");
  JsonObject p=JsonParser.parseString(profile).getAsJsonObject();String pid=p.get("id").getAsString();
  Path dir=AppPaths.versions().resolve(pid);Files.createDirectories(dir);
  Files.writeString(dir.resolve(pid+".json"),profile);
  for(JsonElement e:p.getAsJsonArray("libraries")){JsonObject lib=e.getAsJsonObject();
   String name=lib.get("name").getAsString();String base=lib.has("url")?lib.get("url").getAsString():"https://maven.fabricmc.net/";
   String[]parts=name.split(":");String path=parts[0].replace('.','/')+"/"+parts[1]+"/"+parts[2]+"/"+parts[1]+"-"+parts[2]+".jar";
   Files2.download(base+path,AppPaths.libraries().resolve(path),null,-1,null);}
  log.line("Fabric "+loader+" installed as "+pid);return pid;}
 public static String fabricProfileId(String mc)throws Exception{
  String loaders=Files2.get("https://meta.fabricmc.net/v2/versions/loader/"+mc);
  JsonArray arr=JsonParser.parseString(loaders).getAsJsonArray();
  String loader=arr.get(0).getAsJsonObject().getAsJsonObject("loader").get("version").getAsString();
  return "fabric-loader-"+loader+"-"+mc;}
}
