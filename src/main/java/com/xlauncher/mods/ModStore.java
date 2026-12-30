package com.xlauncher.mods;
import com.google.gson.*;import com.xlauncher.util.Files2;import java.io.*;import java.nio.charset.StandardCharsets;
import java.util.*;
/** Mod Store catalog: fetched from GitHub raw (updated daily by GitHub Actions
 *  with 200 mods from Modrinth), bundled catalog as offline fallback. */
public final class ModStore{
 public record Entry(String id,String slug,String title,String description,String author,
   long downloads,List<String>loaders,List<String>gameVersions){}
 public static List<Entry> catalog(String url)throws Exception{
  String json;try{json=Files2.get(url);}catch(Exception e){
   try(InputStream in=ModStore.class.getResourceAsStream("/mods/catalog.json")){
    if(in==null)throw e;json=new String(in.readAllBytes(),StandardCharsets.UTF_8);}}
  JsonObject o=JsonParser.parseString(json).getAsJsonObject();List<Entry>out=new ArrayList<>();
  for(JsonElement e:o.getAsJsonArray("mods")){JsonObject m=e.getAsJsonObject();
   List<String>loaders=new ArrayList<>(),vers=new ArrayList<>();
   if(m.has("loaders"))m.getAsJsonArray("loaders").forEach(x->loaders.add(x.getAsString()));
   if(m.has("gameVersions"))m.getAsJsonArray("gameVersions").forEach(x->vers.add(x.getAsString()));
   out.add(new Entry(m.get("id").getAsString(),m.get("slug").getAsString(),m.get("title").getAsString(),
    m.has("description")?m.get("description").getAsString():"",m.has("author")?m.get("author").getAsString():"",
    m.has("downloads")?m.get("downloads").getAsLong():0,loaders,vers));}
  return out;}
}
