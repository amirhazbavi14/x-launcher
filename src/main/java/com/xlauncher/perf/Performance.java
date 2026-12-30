package com.xlauncher.perf;
import com.sun.management.OperatingSystemMXBean;import java.lang.management.*;import java.nio.file.*;
import com.xlauncher.core.*;
public final class Performance{
 public record Hardware(long ramMb,int cores,String os,String arch,String gpu){}
 public static Hardware detect(){
  OperatingSystemMXBean os=(OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean();
  String gpu="Unknown";
  try{Process p=new ProcessBuilder(System.getProperty("os.name").toLowerCase().contains("win")
     ?new String[]{"powershell","-NoProfile","-Command","(Get-CimInstance Win32_VideoController).Name"}
     :new String[]{"sh","-c","lspci 2>/dev/null | grep -i vga | head -1"}).start();
   String out=new String(p.getInputStream().readAllBytes()).trim();p.waitFor();
   if(!out.isBlank())gpu=out.lines().findFirst().orElse(gpu);}catch(Exception ignored){}
  return new Hardware(os.getTotalMemorySize()/1048576,os.getAvailableProcessors(),
   System.getProperty("os.name"),System.getProperty("os.arch"),gpu);}
 public static int recommendedRamMb(){long total=detect().ramMb();
  if(total<=4096)return 1536;if(total<=8192)return 3072;if(total<=16384)return 4096;return 6144;}
 public static void applyPreset(Settings s,String preset){s.preset=preset;
  switch(preset){case "Potato PC"->s.ramMb=1536;case "Low"->s.ramMb=2048;
   case "Balanced"->s.ramMb=4096;case "High"->s.ramMb=6144;default->{}}
  writeOptions(s);}
 /** Write Minecraft options.txt graphics settings for the preset. */
 public static void writeOptions(Settings s){try{
   Path f=AppPaths.minecraft().resolve("options.txt");java.util.Map<String,String>m=new java.util.LinkedHashMap<>();
   if(Files.exists(f))for(String l:Files.readAllLines(f)){int i=l.indexOf(':');
    if(i>0)m.put(l.substring(0,i),l.substring(i+1));}
   switch(s.preset){
    case "Potato PC"->{m.put("renderDistance","4");m.put("simulationDistance","4");
     m.put("graphicsMode","0");m.put("particles","2");m.put("mipmapLevels","0");m.put("maxFps","60");}
    case "Low"->{m.put("renderDistance","6");m.put("graphicsMode","0");m.put("particles","1");m.put("maxFps","90");}
    case "Balanced"->{m.put("renderDistance","10");m.put("graphicsMode","1");m.put("maxFps","120");}
    case "High"->{m.put("renderDistance","16");m.put("graphicsMode","2");m.put("maxFps","260");}
    default->{}}
   StringBuilder b=new StringBuilder();m.forEach((k,v)->b.append(k).append(':').append(v).append('\n'));
   Files.writeString(f,b.toString());}catch(Exception ignored){}}
 public record Live(double cpuPercent,long usedRamMb,long totalRamMb,boolean gameRunning,long gameRamMb){}
 public static Live live(Process game){
  OperatingSystemMXBean os=(OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean();
  long total=os.getTotalMemorySize()/1048576,free=os.getFreeMemorySize()/1048576;
  long gameRam=0;boolean running=game!=null&&game.isAlive();
  if(running){try{var info=game.toHandle().info();}catch(Exception ignored){}
   // RSS via /proc on Linux; on Windows ProcessHandle has no RSS API -> 0 = N/A
   try{String st=Files.readString(Path.of("/proc",String.valueOf(game.pid()),"status"));
    for(String l:st.lines().toList())if(l.startsWith("VmRSS:"))
     gameRam=Long.parseLong(l.replaceAll("[^0-9]",""))/1024;}catch(Exception ignored){}}
  return new Live(Math.max(0,os.getCpuLoad()*100),total-free,total,running,gameRam);}
}
