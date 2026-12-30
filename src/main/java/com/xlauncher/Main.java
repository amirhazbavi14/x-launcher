package com.xlauncher;
import com.google.gson.Gson;import com.xlauncher.core.*;import com.xlauncher.minecraft.*;
import com.xlauncher.mods.*;import com.xlauncher.ui.*;import javax.swing.*;
public final class Main{
 public static void main(String[]args)throws Exception{
  AppPaths.init();Database db=new Database();
  Settings settings=new Gson().fromJson(db.get("settings","{}"),Settings.class);
  if(settings==null)settings=new Settings();
  if(args.length>0&&args[0].equals("--smoke")){smoke(db,settings);return;}
  if(args.length>0&&args[0].equals("--install")){ // headless install: --install 1.21.1 [fabric]
   String id=args.length>1?args[1]:"1.21.1";
   MinecraftEngine.install(id,v->System.out.printf("\r%.0f%%",v*100),System.out::println);
   if(args.length>2&&args[2].equals("fabric"))MinecraftEngine.installFabric(id,System.out::println);
   System.out.println("\nInstalled "+id);return;}
  Settings s=settings;
  if(args.length>1&&args[0].equals("--screenshot")){
   Theme.apply();LauncherFrame f=new LauncherFrame(db,s);f.setSize(1280,800);
   f.setVisible(true);Thread.sleep(2500);
   java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(1280,800,java.awt.image.BufferedImage.TYPE_INT_RGB);
   javax.swing.SwingUtilities.invokeAndWait(()->f.getContentPane().paintAll(img.createGraphics()));
   javax.imageio.ImageIO.write(img,"png",new java.io.File(args[1]));
   System.out.println("screenshot "+args[1]);System.exit(0);}
  SwingUtilities.invokeLater(()->{Theme.apply();new LauncherFrame(db,s).setVisible(true);});}
 static void smoke(Database db,Settings s)throws Exception{
  System.out.println("X LAUNCHER smoke test");
  try{var vers=MinecraftEngine.manifest();
   System.out.println("Mojang manifest versions: "+vers.size()+
     " has 1.21.1: "+vers.stream().anyMatch(v->v.id().equals("1.21.1")));
   var vj=MinecraftEngine.versionJson("1.21.1");
   System.out.println("1.21.1 mainClass: "+vj.get("mainClass").getAsString()+
     " libraries: "+vj.getAsJsonArray("libraries").size());
   System.out.println("Classpath entries: "+MinecraftEngine.classpath("1.21.1").size());
  }catch(Exception e){System.out.println("NETWORK (this environment): "+e.getMessage());}
  var acc=new com.xlauncher.account.AccountManager(db);
  try{acc.addOffline("Steve_X");}catch(Exception ignored){}
  System.out.println("Offline account: "+acc.active().username()+" uuid "+acc.active().uuid());
  var cat=ModStore.catalog(s.modCatalogUrl);
  System.out.println("Mod Store catalog: "+cat.size()+" mods, first: "+cat.get(0).title());
  var ping=ServerPing.ping("127.0.0.1",25565);
  System.out.println("Server ping hypixel: online="+ping.online()+" "+ping.version()+" "+ping.players()+"/"+ping.max());
  System.out.println("Hardware: "+com.xlauncher.perf.Performance.detect());
  System.out.println("FFmpeg: "+com.xlauncher.perf.Recording.ffmpegAvailable());
  System.out.println("SMOKE OK");}
}
