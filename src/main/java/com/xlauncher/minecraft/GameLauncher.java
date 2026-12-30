package com.xlauncher.minecraft;
import com.google.gson.*;import com.xlauncher.core.*;import java.io.*;import java.nio.file.*;import java.util.*;
public final class GameLauncher{
 public record Account(String username,String uuid,String token,String type){}
 public static String findJava(Settings s){
  if(s.javaPath!=null&&!s.javaPath.isBlank()&&Files.exists(Path.of(s.javaPath)))return s.javaPath;
  String home=System.getProperty("java.home");
  Path j=Path.of(home,"bin",System.getProperty("os.name").toLowerCase().contains("win")?"javaw.exe":"java");
  return Files.exists(j)?j.toString():"java";}
 /** Build real launch command (vanilla or Fabric profile). */
 public static List<String> command(Settings s,Account acc,String server)throws Exception{
  String id=s.version;JsonObject v=MinecraftEngine.versionJson(id);
  String mainClass=v.get("mainClass").getAsString();List<String>cp=new ArrayList<>(MinecraftEngine.classpath(id));
  if("fabric".equals(s.loader)){String pid=MinecraftEngine.fabricProfileId(id);
   Path pf=AppPaths.versions().resolve(pid).resolve(pid+".json");
   if(!Files.exists(pf))MinecraftEngine.installFabric(id,x->{});
   JsonObject p=JsonParser.parseString(Files.readString(pf)).getAsJsonObject();
   mainClass=p.get("mainClass").getAsString();
   for(JsonElement e:p.getAsJsonArray("libraries")){String name=e.getAsJsonObject().get("name").getAsString();
    String[]parts=name.split(":");cp.add(0,AppPaths.libraries().resolve(
     parts[0].replace('.','/')+"/"+parts[1]+"/"+parts[2]+"/"+parts[1]+"-"+parts[2]+".jar").toString());}}
  Path natives=MinecraftEngine.extractNatives(id);
  List<String>cmd=new ArrayList<>();cmd.add(findJava(s));
  cmd.add("-Xmx"+s.ramMb+"M");cmd.add("-Xms"+Math.min(1024,s.ramMb)+"M");
  cmd.add("-Djava.library.path="+natives);
  cmd.add("-Dminecraft.launcher.brand=X-Launcher");cmd.add("-Dminecraft.launcher.version=1.0.0");
  if(s.jvmArgs!=null&&!s.jvmArgs.isBlank())cmd.addAll(Arrays.asList(s.jvmArgs.trim().split("\\s+")));
  cmd.add("-cp");cmd.add(String.join(File.pathSeparator,cp));cmd.add(mainClass);
  String assetIndex=v.getAsJsonObject("assetIndex").get("id").getAsString();
  cmd.addAll(List.of("--username",acc.username(),"--version",id,
   "--gameDir",AppPaths.minecraft().toString(),"--assetsDir",AppPaths.assets().toString(),
   "--assetIndex",assetIndex,"--uuid",acc.uuid(),
   "--accessToken",acc.token()==null||acc.token().isBlank()?"0":acc.token(),
   "--userType","microsoft".equals(acc.type())?"msa":"legacy","--versionType","release"));
  if(server!=null&&!server.isBlank()){String[]hp=server.split(":");
   cmd.addAll(List.of("--server",hp[0],"--port",hp.length>1?hp[1]:"25565"));}
  return cmd;}
 public static Process launch(Settings s,Account acc,String server,Consumer<String> log)throws Exception{
  List<String>cmd=command(s,acc,server);log.accept(String.join(" ",cmd));
  ProcessBuilder pb=new ProcessBuilder(cmd);pb.directory(AppPaths.minecraft().toFile());
  pb.redirectErrorStream(true);Process p=pb.start();
  new Thread(()->{try(BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()))){
   String l;while((l=r.readLine())!=null)log.accept(l);}catch(Exception ignored){}}).start();
  return p;}
 public interface Consumer<T>{void accept(T t);}
}
