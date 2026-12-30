package com.xlauncher.profile;
import com.xlauncher.core.*;import com.xlauncher.util.Files2;
import java.awt.image.BufferedImage;import java.io.*;import java.nio.file.*;import java.sql.*;import java.util.*;
import javax.imageio.ImageIO;
public final class Managers{
 public static final class Skins{
  public static Path save(Database db,Path png)throws Exception{
   BufferedImage img=ImageIO.read(png.toFile());
   if(img==null||(img.getWidth()!=64)||(img.getHeight()!=64&&img.getHeight()!=32))
    throw new IllegalArgumentException("Skin must be 64x64 or 64x32 PNG");
   String name=System.currentTimeMillis()+"-"+png.getFileName();
   Path dest=AppPaths.skins().resolve(name);Files.copy(png,dest,StandardCopyOption.REPLACE_EXISTING);
   try(PreparedStatement p=db.conn().prepareStatement("INSERT INTO skins(name,path,created) VALUES(?,?,?)")){
    p.setString(1,png.getFileName().toString());p.setString(2,dest.toString());
    p.setLong(3,System.currentTimeMillis()/1000);p.execute();}
   return dest;}
  public static List<Path> history(){try(var s=Files.list(AppPaths.skins())){
    return s.filter(p->p.toString().endsWith(".png")).sorted().toList();}catch(Exception e){return List.of();}}
  /** 2D front render from skin texture (head+torso+arms+legs, classic layout). */
  public static BufferedImage frontRender(Path png,int scale)throws Exception{
   BufferedImage s=ImageIO.read(png.toFile());BufferedImage out=new BufferedImage(16*scale,32*scale,BufferedImage.TYPE_INT_ARGB);
   var g=out.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
     java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
   // head 8,8 8x8 -> 4,0 ; torso 20,20 8x12 -> 4,8 ; right arm 44,20 4x12 -> 0,8 ; left arm mirror; legs 4,20
   g.drawImage(s,4*scale,0,12*scale,8*scale,8,8,16,16,null);
   g.drawImage(s,4*scale,0,12*scale,8*scale,40,8,48,16,null); // hat layer
   g.drawImage(s,4*scale,8*scale,12*scale,20*scale,20,20,28,32,null);
   g.drawImage(s,0,8*scale,4*scale,20*scale,44,20,48,32,null);
   g.drawImage(s,16*scale,8*scale,12*scale,20*scale,44,20,48,32,null);
   g.drawImage(s,4*scale,20*scale,8*scale,32*scale,4,20,8,32,null);
   g.drawImage(s,12*scale,20*scale,8*scale,32*scale,4,20,8,32,null);
   g.dispose();return out;}}
 public static final class Worlds{
  public record World(String name,Path dir,long modified,long sizeMb){}
  public static List<World> list(){List<World>out=new ArrayList<>();
   try(var s=Files.list(AppPaths.saves())){for(Path p:s.sorted().toList())if(Files.isDirectory(p)){
    long size=0;try(var w=Files.walk(p)){size=w.filter(Files::isRegularFile).mapToLong(x->{try{return Files.size(x);}catch(Exception e){return 0;}}).sum();}
    out.add(new World(p.getFileName().toString(),p,Files.getLastModifiedTime(p).toMillis(),size/1048576));}}
   catch(Exception ignored){}return out;}
  public static Path backup(Database db,String world)throws Exception{
   Path src=AppPaths.saves().resolve(world);
   Path dest=AppPaths.backups().resolve(world+"-"+System.currentTimeMillis());
   if(Files.exists(dest))throw new IOException("Backup exists, not overwriting");
   Files2.copyTree(src,dest);
   try(PreparedStatement p=db.conn().prepareStatement("INSERT INTO backups(world,path,created) VALUES(?,?,?)")){
    p.setString(1,world);p.setString(2,dest.toString());p.setLong(3,System.currentTimeMillis()/1000);p.execute();}
   return dest;}
  public static void restore(Path backupDir,String world)throws Exception{
   Path dest=AppPaths.saves().resolve(world);
   if(Files.exists(dest))Files2.deleteTree(dest);Files2.copyTree(backupDir,dest);}
  public static void importWorld(Path dir)throws Exception{
   Files2.copyTree(dir,AppPaths.saves().resolve(dir.getFileName().toString()));}
  public static void delete(String world)throws Exception{Files2.deleteTree(AppPaths.saves().resolve(world));}}
}
