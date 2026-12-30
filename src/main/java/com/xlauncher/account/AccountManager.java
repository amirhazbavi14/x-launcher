package com.xlauncher.account;
import com.xlauncher.core.Database;import com.xlauncher.minecraft.GameLauncher.Account;
import java.nio.charset.StandardCharsets;import java.sql.*;import java.util.*;
public final class AccountManager{
 private final Database db;public AccountManager(Database db){this.db=db;}
 public static String offlineUuid(String name){
  return UUID.nameUUIDFromBytes(("OfflinePlayer:"+name).getBytes(StandardCharsets.UTF_8)).toString();}
 // Token obfuscation at rest (XOR+Base64). Not a substitute for OS keychain; documented in README.
 static String enc(String s){if(s==null)return "";byte[]b=s.getBytes(StandardCharsets.UTF_8);
  byte[]k="X-LAUNCHER-1.0".getBytes(StandardCharsets.UTF_8);
  for(int i=0;i<b.length;i++)b[i]^=k[i%k.length];return Base64.getEncoder().encodeToString(b);}
 static String dec(String s){if(s==null||s.isBlank())return "";
  try{byte[]b=Base64.getDecoder().decode(s);byte[]k="X-LAUNCHER-1.0".getBytes(StandardCharsets.UTF_8);
  for(int i=0;i<b.length;i++)b[i]^=k[i%k.length];return new String(b,StandardCharsets.UTF_8);}catch(Exception e){return "";}}
 public void addOffline(String name)throws Exception{
  if(!name.matches("[A-Za-z0-9_]{3,16}"))throw new IllegalArgumentException("Username 3-16 chars A-Z 0-9 _");
  save(new Account(name,offlineUuid(name),"","offline"));}
 public void save(Account a)throws Exception{
  try(PreparedStatement p=db.conn().prepareStatement(
   "INSERT INTO accounts(username,uuid,type,token,active) VALUES(?,?,?,?,0)")){
   p.setString(1,a.username());p.setString(2,a.uuid());p.setString(3,a.type());p.setString(4,enc(a.token()));p.execute();}
  setActive(a.username());}
 public List<Account> list(){List<Account>out=new ArrayList<>();
  try(ResultSet r=db.conn().createStatement().executeQuery("SELECT username,uuid,type,token FROM accounts")){
   while(r.next())out.add(new Account(r.getString(1),r.getString(2),dec(r.getString(4)),r.getString(3)));
  }catch(Exception ignored){}return out;}
 public Account active(){try(ResultSet r=db.conn().createStatement().executeQuery(
   "SELECT username,uuid,type,token FROM accounts WHERE active=1 LIMIT 1")){
   if(r.next())return new Account(r.getString(1),r.getString(2),dec(r.getString(4)),r.getString(3));
  }catch(Exception ignored){}return null;}
 public void setActive(String user){try{db.conn().createStatement().execute("UPDATE accounts SET active=0");
   try(PreparedStatement p=db.conn().prepareStatement("UPDATE accounts SET active=1 WHERE username=?")){
    p.setString(1,user);p.execute();}}catch(Exception ignored){}}
 public void logout(String user){try(PreparedStatement p=db.conn().prepareStatement("DELETE FROM accounts WHERE username=?")){
   p.setString(1,user);p.execute();}catch(Exception ignored){}}
}
