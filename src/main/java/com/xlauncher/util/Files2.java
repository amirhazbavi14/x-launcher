package com.xlauncher.util;
import java.io.*;import java.net.*;import java.nio.file.*;import java.security.MessageDigest;import java.util.function.*;
public final class Files2{
 static HttpURLConnection open(String url)throws Exception{
  String px=System.getenv("https_proxy");if(px==null)px=System.getenv("HTTPS_PROXY");
  java.net.URL u=URI.create(url).toURL();
  if(px!=null&&!px.isBlank()){URI pu=URI.create(px);
   if(pu.getUserInfo()!=null){String[]up=pu.getUserInfo().split(":",2);
    Authenticator.setDefault(new Authenticator(){protected PasswordAuthentication getPasswordAuthentication(){
     return new PasswordAuthentication(up[0],up.length>1?up[1].toCharArray():new char[0]);}});}
   HttpURLConnection c=(HttpURLConnection)u.openConnection(new Proxy(Proxy.Type.HTTP,
     new InetSocketAddress(pu.getHost(),pu.getPort())));
   if(pu.getUserInfo()!=null)c.setRequestProperty("Proxy-Authorization","Basic "+
     java.util.Base64.getEncoder().encodeToString(pu.getUserInfo().getBytes(java.nio.charset.StandardCharsets.UTF_8)));
   return c;}
  return (HttpURLConnection)u.openConnection();}
 public static String sha1(Path p)throws Exception{MessageDigest d=MessageDigest.getInstance("SHA-1");
  try(InputStream in=Files.newInputStream(p)){byte[]b=new byte[65536];int n;while((n=in.read(b))>0)d.update(b,0,n);}
  StringBuilder s=new StringBuilder();for(byte x:d.digest())s.append(String.format("%02x",x));return s.toString();}
 public static boolean verify(Path p,String sha1,long size){try{return Files.exists(p)&&
   (size<=0||Files.size(p)==size)&&(sha1==null||sha1.isBlank()||sha1(p).equalsIgnoreCase(sha1));}catch(Exception e){return false;}}
 /** Download with resume (.part + Range), SHA1 verify, progress callback 0..1. */
 public static void download(String url,Path dest,String sha1,long size,DoubleConsumer prog)throws Exception{
  if(verify(dest,sha1,size)){if(prog!=null)prog.accept(1);return;}
  Files.createDirectories(dest.getParent());Path part=dest.resolveSibling(dest.getFileName()+".part");
  long have=Files.exists(part)?Files.size(part):0;
  HttpURLConnection c=open(url);
  c.setRequestProperty("User-Agent","X-Launcher/1.0");c.setConnectTimeout(20000);c.setReadTimeout(60000);
  if(have>0)c.setRequestProperty("Range","bytes="+have+"-");
  int code=c.getResponseCode();boolean append=code==206&&have>0;if(!append)have=0;
  if(code>=400)throw new IOException("HTTP "+code+" "+url);
  long total=size>0?size:(c.getContentLengthLong()>0?have+c.getContentLengthLong():-1);
  try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(part.toFile(),append)){
   byte[]b=new byte[65536];int n;long done=have;
   while((n=in.read(b))>0){out.write(b,0,n);done+=n;if(prog!=null&&total>0)prog.accept(Math.min(1.0,(double)done/total));}}
  if(sha1!=null&&!sha1.isBlank()&&!sha1(part).equalsIgnoreCase(sha1)){Files.deleteIfExists(part);
   throw new IOException("SHA1 mismatch: "+dest.getFileName());}
  Files.move(part,dest,StandardCopyOption.REPLACE_EXISTING);}
 public static String get(String url)throws Exception{HttpURLConnection c=open(url);
  c.setRequestProperty("User-Agent","X-Launcher/1.0 (github.com/amirhazbavi14/x-launcher)");
  c.setConnectTimeout(20000);c.setReadTimeout(30000);
  try(InputStream in=c.getInputStream()){return new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);}}
 public static void copyTree(Path s,Path d)throws Exception{Files.walk(s).forEach(p->{try{
   Path t=d.resolve(s.relativize(p));if(Files.isDirectory(p))Files.createDirectories(t);
   else{Files.createDirectories(t.getParent());Files.copy(p,t,StandardCopyOption.REPLACE_EXISTING);}}
   catch(Exception e){throw new UncheckedIOException(new IOException(e));}});}
 public static void deleteTree(Path p)throws Exception{if(!Files.exists(p))return;
  Files.walk(p).sorted(java.util.Comparator.reverseOrder()).forEach(x->{try{Files.delete(x);}catch(Exception e){}});}
}
