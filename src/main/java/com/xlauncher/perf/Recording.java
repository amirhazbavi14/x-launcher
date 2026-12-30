package com.xlauncher.perf;
import com.xlauncher.core.*;import java.io.*;import java.nio.file.*;import java.sql.*;
/** Screen recording via FFmpeg (gdigrab on Windows, x11grab on Linux). */
public final class Recording{
 private Process proc;private Path file;private long started;
 public static boolean ffmpegAvailable(){try{Process p=new ProcessBuilder("ffmpeg","-version")
   .redirectErrorStream(true).start();p.getInputStream().readAllBytes();return p.waitFor()==0;}
  catch(Exception e){return false;}}
 public boolean recording(){return proc!=null&&proc.isAlive();}
 public Path start(Settings s)throws Exception{
  if(!ffmpegAvailable())throw new IllegalStateException(
   "FFmpeg not found. Install: winget install Gyan.FFmpeg  (Windows) / apt install ffmpeg (Linux)");
  Path dir=s.recordingDir!=null&&!s.recordingDir.isBlank()?Path.of(s.recordingDir):AppPaths.recordings();
  Files.createDirectories(dir);
  file=dir.resolve("x-launcher-"+System.currentTimeMillis()+".mp4");
  boolean win=System.getProperty("os.name").toLowerCase().contains("win");
  ProcessBuilder pb=new ProcessBuilder("ffmpeg","-y",
   "-f",win?"gdigrab":"x11grab","-framerate",String.valueOf(s.recFps),
   "-video_size",s.recWidth+"x"+s.recHeight,"-i",win?"desktop":":0.0",
   "-c:v","libx264","-preset","veryfast","-pix_fmt","yuv420p",file.toString());
  pb.redirectErrorStream(true);proc=pb.start();started=System.currentTimeMillis();
  new Thread(()->{try{proc.getInputStream().readAllBytes();}catch(Exception ignored){}}).start();
  return file;}
 public Path stop(Database db)throws Exception{
  if(proc!=null){try(OutputStream o=proc.getOutputStream()){o.write('q');o.flush();}catch(Exception ignored){}
   if(!proc.waitFor(5,java.util.concurrent.TimeUnit.SECONDS))proc.destroy();}
  long secs=(System.currentTimeMillis()-started)/1000;
  if(db!=null&&file!=null)try(PreparedStatement p=db.conn().prepareStatement(
   "INSERT INTO recordings(path,created,seconds) VALUES(?,?,?)")){
   p.setString(1,file.toString());p.setLong(2,System.currentTimeMillis()/1000);p.setLong(3,secs);p.execute();}
  return file;}
}
