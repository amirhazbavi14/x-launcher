package com.xlauncher.core;
import java.sql.*;import java.util.*;
public final class Database{
 private final Connection c;
 public Database()throws Exception{Class.forName("org.sqlite.JDBC");
  c=DriverManager.getConnection("jdbc:sqlite:"+AppPaths.db());
  try(Statement s=c.createStatement()){
   s.execute("CREATE TABLE IF NOT EXISTS settings(k TEXT PRIMARY KEY,v TEXT)");
   s.execute("CREATE TABLE IF NOT EXISTS accounts(id INTEGER PRIMARY KEY,username TEXT,uuid TEXT,type TEXT,token TEXT,active INT)");
   s.execute("CREATE TABLE IF NOT EXISTS sessions(id INTEGER PRIMARY KEY,username TEXT,version TEXT,loader TEXT,start INT,end INT)");
   s.execute("CREATE TABLE IF NOT EXISTS servers(id INTEGER PRIMARY KEY,name TEXT,host TEXT,port INT,favorite INT,description TEXT)");
   s.execute("CREATE TABLE IF NOT EXISTS skins(id INTEGER PRIMARY KEY,name TEXT,path TEXT,created INT)");
   s.execute("CREATE TABLE IF NOT EXISTS recordings(id INTEGER PRIMARY KEY,path TEXT,created INT,seconds INT)");
   s.execute("CREATE TABLE IF NOT EXISTS backups(id INTEGER PRIMARY KEY,world TEXT,path TEXT,created INT)");
   s.execute("CREATE TABLE IF NOT EXISTS installs(version TEXT,loader TEXT,installed INT,PRIMARY KEY(version,loader))");}}
 public void set(String k,String v){try(PreparedStatement p=c.prepareStatement("INSERT OR REPLACE INTO settings VALUES(?,?)")){
   p.setString(1,k);p.setString(2,v);p.execute();}catch(Exception e){throw new RuntimeException(e);}}
 public String get(String k,String def){try(PreparedStatement p=c.prepareStatement("SELECT v FROM settings WHERE k=?")){
   p.setString(1,k);ResultSet r=p.executeQuery();return r.next()?r.getString(1):def;}catch(Exception e){return def;}}
 public Connection conn(){return c;}
 public long totalPlaySeconds(String user){try(PreparedStatement p=c.prepareStatement(
   "SELECT COALESCE(SUM(end-start),0) FROM sessions WHERE username=? AND end>start")){
   p.setString(1,user);ResultSet r=p.executeQuery();return r.next()?r.getLong(1):0;}catch(Exception e){return 0;}}
 public int sessionCount(String user){try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM sessions WHERE username=?")){
   p.setString(1,user);ResultSet r=p.executeQuery();return r.next()?r.getInt(1):0;}catch(Exception e){return 0;}}
 public long lastPlayed(String user){try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(MAX(start),0) FROM sessions WHERE username=?")){
   p.setString(1,user);ResultSet r=p.executeQuery();return r.next()?r.getLong(1):0;}catch(Exception e){return 0;}}
 public long startSession(String user,String ver,String loader){try(PreparedStatement p=c.prepareStatement(
   "INSERT INTO sessions(username,version,loader,start,end) VALUES(?,?,?,?,0)",Statement.RETURN_GENERATED_KEYS)){
   p.setString(1,user);p.setString(2,ver);p.setString(3,loader);p.setLong(4,System.currentTimeMillis()/1000);p.execute();
   ResultSet r=p.getGeneratedKeys();return r.next()?r.getLong(1):-1;}catch(Exception e){return -1;}}
 public void endSession(long id){try(PreparedStatement p=c.prepareStatement("UPDATE sessions SET end=? WHERE id=?")){
   p.setLong(1,System.currentTimeMillis()/1000);p.setLong(2,id);p.execute();}catch(Exception ignored){}}
}
