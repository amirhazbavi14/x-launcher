package com.xlauncher.account;
import com.google.gson.*;import com.xlauncher.util.Files2;
import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;
/** Microsoft device-code flow. Requires the user's OWN Azure app client ID
 *  (Settings). Never bypasses Microsoft auth or ownership checks:
 *  Xbox Live -> XSTS -> Minecraft services -> ownership/profile check. */
public final class MicrosoftAuth{
 public record DeviceCode(String userCode,String verificationUri,String deviceCode,int interval){}
 static String post(String url,String body,String type)throws Exception{
  HttpURLConnection c=(HttpURLConnection)URI.create(url).toURL().openConnection();
  c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type",type);
  c.setRequestProperty("Accept","application/json");
  try(OutputStream o=c.getOutputStream()){o.write(body.getBytes(StandardCharsets.UTF_8));}
  InputStream in=c.getResponseCode()>=400?c.getErrorStream():c.getInputStream();
  return new String(in.readAllBytes(),StandardCharsets.UTF_8);}
 public static DeviceCode requestCode(String clientId)throws Exception{
  if(clientId==null||clientId.isBlank())throw new IllegalStateException(
   "Azure Client ID is empty. Create an Azure app (public client, XboxLive.signin scope) and paste its Client ID in Settings.");
  String r=post("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode",
   "client_id="+URLEncoder.encode(clientId,StandardCharsets.UTF_8)+"&scope="+URLEncoder.encode("XboxLive.signin offline_access",StandardCharsets.UTF_8),
   "application/x-www-form-urlencoded");
  JsonObject o=JsonParser.parseString(r).getAsJsonObject();
  if(o.has("error"))throw new IOException(o.toString());
  return new DeviceCode(o.get("user_code").getAsString(),o.get("verification_uri").getAsString(),
   o.get("device_code").getAsString(),o.get("interval").getAsInt());}
 /** Poll token, then full Xbox/XSTS/Minecraft chain. Returns [username,uuid,mcAccessToken]. */
 public static String[] complete(String clientId,DeviceCode dc)throws Exception{
  String msToken=null;
  for(int i=0;i<60;i++){Thread.sleep(Math.max(1,dc.interval())*1000L);
   String r=post("https://login.microsoftonline.com/consumers/oauth2/v2.0/token",
    "grant_type=urn:ietf:params:oauth:grant-type:device_code&client_id="+clientId+"&device_code="+dc.deviceCode(),
    "application/x-www-form-urlencoded");
   JsonObject o=JsonParser.parseString(r).getAsJsonObject();
   if(o.has("access_token")){msToken=o.get("access_token").getAsString();break;}
   if(!"authorization_pending".equals(o.has("error")?o.get("error").getAsString():""))
    throw new IOException("Microsoft auth: "+r);}
  if(msToken==null)throw new IOException("Device code expired");
  JsonObject xblReq=new JsonObject();JsonObject props=new JsonObject();
  props.addProperty("AuthMethod","RPS");props.addProperty("SiteName","user.auth.xboxlive.com");
  props.addProperty("RpsTicket","d="+msToken);xblReq.add("Properties",props);
  xblReq.addProperty("RelyingParty","http://auth.xboxlive.com");xblReq.addProperty("TokenType","JWT");
  JsonObject xbl=JsonParser.parseString(post("https://user.auth.xboxlive.com/user/authenticate",
   xblReq.toString(),"application/json")).getAsJsonObject();
  String xblToken=xbl.get("Token").getAsString();
  String uhs=xbl.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0)
    .getAsJsonObject().get("uhs").getAsString();
  JsonObject xstsReq=new JsonObject();JsonObject sp=new JsonObject();
  sp.addProperty("SandboxId","RETAIL");JsonArray toks=new JsonArray();toks.add(xblToken);
  sp.add("UserTokens",toks);xstsReq.add("Properties",sp);
  xstsReq.addProperty("RelyingParty","rp://api.minecraftservices.com/");xstsReq.addProperty("TokenType","JWT");
  JsonObject xsts=JsonParser.parseString(post("https://xsts.auth.xboxlive.com/xsts/authorize",
   xstsReq.toString(),"application/json")).getAsJsonObject();
  if(!xsts.has("Token"))throw new IOException("XSTS failed (no Xbox profile?): "+xsts);
  JsonObject mcReq=new JsonObject();
  mcReq.addProperty("identityToken","XBL3.0 x="+uhs+";"+xsts.get("Token").getAsString());
  JsonObject mc=JsonParser.parseString(post(
   "https://api.minecraftservices.com/authentication/login_with_xbox",mcReq.toString(),"application/json")).getAsJsonObject();
  String mcToken=mc.get("access_token").getAsString();
  HttpURLConnection c=(HttpURLConnection)URI.create("https://api.minecraftservices.com/minecraft/profile").toURL().openConnection();
  c.setRequestProperty("Authorization","Bearer "+mcToken);
  if(c.getResponseCode()!=200)throw new IOException("This Microsoft account does not own Minecraft Java Edition.");
  JsonObject prof=JsonParser.parseString(new String(c.getInputStream().readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();
  return new String[]{prof.get("name").getAsString(),prof.get("id").getAsString(),mcToken};}
}
