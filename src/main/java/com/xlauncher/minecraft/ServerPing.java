package com.xlauncher.minecraft;
import java.io.*;import java.net.*;
/** Minecraft Server List Ping protocol (handshake + status request). */
public final class ServerPing{
 public record Result(boolean online,String version,int players,int max,long latencyMs,String motd){}
 public static Result ping(String host,int port){
  long t0=System.currentTimeMillis();
  try(Socket s=new Socket()){s.connect(new InetSocketAddress(host,port),4000);s.setSoTimeout(4000);
   OutputStream out=s.getOutputStream();InputStream in=s.getInputStream();
   ByteArrayOutputStream hs=new ByteArrayOutputStream();
   writeVarInt(hs,0);writeVarInt(hs,767);writeString(hs,host);
   hs.write((port>>8)&0xFF);hs.write(port&0xFF);writeVarInt(hs,1);
   writeVarInt(out,hs.size());out.write(hs.toByteArray());
   writeVarInt(out,1);writeVarInt(out,0);out.flush();
   readVarInt(in);readVarInt(in);int len=readVarInt(in);
   byte[]buf=in.readNBytes(len);String json=new String(buf,java.nio.charset.StandardCharsets.UTF_8);
   com.google.gson.JsonObject o=com.google.gson.JsonParser.parseString(json).getAsJsonObject();
   String ver=o.has("version")?o.getAsJsonObject("version").get("name").getAsString():"?";
   int pl=0,mx=0;if(o.has("players")){var p=o.getAsJsonObject("players");
    pl=p.get("online").getAsInt();mx=p.get("max").getAsInt();}
   String motd="";if(o.has("description")){var d=o.get("description");
    motd=d.isJsonObject()&&d.getAsJsonObject().has("text")?d.getAsJsonObject().get("text").getAsString():d.toString();}
   return new Result(true,ver,pl,mx,System.currentTimeMillis()-t0,motd);
  }catch(Exception e){return new Result(false,"",0,0,-1,e.getMessage());}}
 static void writeVarInt(OutputStream o,int v)throws IOException{
  while(true){if((v&~0x7F)==0){o.write(v);return;}o.write((v&0x7F)|0x80);v>>>=7;}}
 static int readVarInt(InputStream in)throws IOException{int v=0,pos=0;
  while(true){int b=in.read();if(b<0)throw new EOFException();v|=(b&0x7F)<<pos;
   if((b&0x80)==0)return v;pos+=7;if(pos>=35)throw new IOException("VarInt too long");}}
 static void writeString(OutputStream o,String s)throws IOException{
  byte[]b=s.getBytes(java.nio.charset.StandardCharsets.UTF_8);writeVarInt(o,b.length);o.write(b);}
}
