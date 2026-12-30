package com.xlauncher.core;
import java.nio.file.*;
public final class AppPaths{
 public static Path root(){String e=System.getenv("XLAUNCHER_HOME");
  if(e!=null&&!e.isBlank())return Path.of(e);
  String os=System.getProperty("os.name").toLowerCase();
  if(os.contains("win")){String a=System.getenv("APPDATA");return Path.of(a!=null?a:System.getProperty("user.home"),".x-launcher");}
  return Path.of(System.getProperty("user.home"),".x-launcher");}
 public static Path minecraft(){return root().resolve("minecraft");}
 public static Path versions(){return minecraft().resolve("versions");}
 public static Path libraries(){return minecraft().resolve("libraries");}
 public static Path assets(){return minecraft().resolve("assets");}
 public static Path mods(){return minecraft().resolve("mods");}
 public static Path saves(){return minecraft().resolve("saves");}
 public static Path skins(){return root().resolve("skins");}
 public static Path recordings(){return root().resolve("recordings");}
 public static Path backups(){return root().resolve("backups");}
 public static Path db(){return root().resolve("x-launcher.db");}
 public static void init()throws Exception{for(Path p:new Path[]{root(),minecraft(),versions(),libraries(),assets(),mods(),saves(),skins(),recordings(),backups()})Files.createDirectories(p);}
}
