package com.xlauncher.mods;
import com.google.gson.*;import com.xlauncher.core.AppPaths;import com.xlauncher.util.Files2;
import java.io.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;
public final class ModManager{
 public record Mod(String file,String id,String name,String version,String description,
   List<String>depends,boolean enabled){}
 public static List<Mod> list()throws Exception{List<Mod>out=new ArrayList<>();
  try(var s=Files.list(AppPaths.mods())){for(Path p:s.sorted().toList()){
   String fn=p.getFileName().toString();
   if(!fn.endsWith(".jar")&&!fn.endsWith(".jar.disabled"))continue;
   out.add(read(p));}}return out;}
 static Mod read(Path p){String fn=p.getFileName().toString();boolean en=fn.endsWith(".jar");
  String id=fn,name=fn,ver="",desc="";List<String>dep=new ArrayList<>();
  try(ZipFile z=new ZipFile(p.toFile())){
   ZipEntry e=z.getEntry("fabric.mod.json");
   if(e!=null){JsonObject o=JsonParser.parseString(new String(z.getInputStream(e).readAllBytes())).getAsJsonObject();
    id=o.has("id")?o.get("id").getAsString():id;name=o.has("name")?o.get("name").getAsString():name;
    ver=o.has("version")?o.get("version").getAsString():"";
    desc=o.has("description")?o.get("description").getAsString():"";
    if(o.has("depends"))o.getAsJsonObject("depends").keySet().forEach(dep::add);}
   else{ZipEntry t=z.getEntry("META-INF/mods.toml");if(t!=null)desc="Forge/NeoForge mod (mods.toml)";}
  }catch(Exception ignored){}
  return new Mod(fn,id,name,ver,desc,dep,en);}
 public static void setEnabled(String file,boolean en)throws Exception{
  Path p=AppPaths.mods().resolve(file);
  String target=en?file.replace(".jar.disabled",".jar"):file+".disabled";
  Files.move(p,AppPaths.mods().resolve(target),StandardCopyOption.REPLACE_EXISTING);}
 public static void remove(String file)throws Exception{Files.deleteIfExists(AppPaths.mods().resolve(file));}
 public static void importMod(Path src)throws Exception{
  Files.copy(src,AppPaths.mods().resolve(src.getFileName().toString()),StandardCopyOption.REPLACE_EXISTING);}
 public static String exportList(){try{StringBuilder b=new StringBuilder();
   for(Mod m:list())b.append(m.id()).append(" ").append(m.version()).append(" ").append(m.file()).append("\n");
   return b.toString();}catch(Exception e){return "";}}
 public static List<String> missingDependencies()throws Exception{
  Set<String>ids=new HashSet<>();List<Mod>mods=list();
  mods.forEach(m->ids.add(m.id()));ids.addAll(Set.of("minecraft","java","fabricloader"));
  List<String>missing=new ArrayList<>();
  for(Mod m:mods)for(String d:m.depends())if(!ids.contains(d))missing.add(m.name()+" -> "+d);
  return missing;}
 /** Modrinth: find compatible version file and download it. */
 public static String installFromModrinth(String projectIdOrSlug,String mc,String loader)throws Exception{
  String url="https://api.modrinth.com/v2/project/"+projectIdOrSlug+"/version?game_versions=%5B%22"+mc+
    "%22%5D&loaders=%5B%22"+loader+"%22%5D";
  JsonArray arr=JsonParser.parseString(Files2.get(url)).getAsJsonArray();
  if(arr.isEmpty())throw new IOException("No compatible version for Minecraft "+mc+" / "+loader);
  JsonObject v=arr.get(0).getAsJsonObject();JsonObject f=null;
  for(JsonElement e:v.getAsJsonArray("files")){JsonObject x=e.getAsJsonObject();
   if(x.has("primary")&&x.get("primary").getAsBoolean()){f=x;break;}if(f==null)f=x;}
  String fn=f.get("filename").getAsString();
  String sha=f.getAsJsonObject("hashes").has("sha1")?f.getAsJsonObject("hashes").get("sha1").getAsString():null;
  Files2.download(f.get("url").getAsString(),AppPaths.mods().resolve(fn),sha,f.get("size").getAsLong(),null);
  return fn;}
 public static final String[][] PERFORMANCE_MODS={
  {"sodium","Sodium"},{"lithium","Lithium"},{"ferrite-core","FerriteCore"},{"immediatelyfast","ImmediatelyFast"}};
}
