package com.xlauncher.xray;
import com.xlauncher.core.*;import java.nio.file.*;import java.util.*;
/** Optional X-Ray resource pack generator (disabled by default).
 *  Makes non-selected block textures transparent via a resource pack.
 *  Note: many servers forbid X-Ray; use only where allowed (single-player). */
public final class XRayPack{
 public static Path generate(List<String>visibleBlocks)throws Exception{
  Path pack=AppPaths.minecraft().resolve("resourcepacks").resolve("X-Launcher-XRay");
  Path models=pack.resolve("assets/minecraft/models/block");
  Files.createDirectories(models);
  Files.writeString(pack.resolve("pack.mcmeta"),
   "{\"pack\":{\"pack_format\":34,\"description\":\"X Launcher X-Ray (optional)\"}}");
  // Full-cube transparent model applied to common stone/dirt/gravel blocks;
  // ore blocks in visibleBlocks keep vanilla models (not overridden).
  String transparent="{\"parent\":\"block/block\",\"textures\":{\"all\":\"minecraft:block/glass\"},"
   +"\"elements\":[{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"down\":{\"texture\":\"#all\",\"cullface\":\"down\"},"
   +"\"up\":{\"texture\":\"#all\",\"cullface\":\"up\"},\"north\":{\"texture\":\"#all\",\"cullface\":\"north\"},"
   +"\"south\":{\"texture\":\"#all\",\"cullface\":\"south\"},\"west\":{\"texture\":\"#all\",\"cullface\":\"west\"},"
   +"\"east\":{\"texture\":\"#all\",\"cullface\":\"east\"}}}]}";
  for(String b:new String[]{"stone","dirt","gravel","granite","diorite","andesite","deepslate",
      "sand","netherrack","end_stone","cobblestone","tuff","calcite","dripstone_block"})
   if(!visibleBlocks.contains(b))Files.writeString(models.resolve(b+".json"),transparent);
  Files.writeString(pack.resolve("xray-config.txt"),"visible="+String.join(",",visibleBlocks));
  return pack;}
 public static void setEnabled(Settings s,boolean en)throws Exception{
  s.xray=en;if(en)generate(s.xrayBlocks);}
}
