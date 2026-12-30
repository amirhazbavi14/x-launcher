package com.xlauncher.core;
import java.util.*;
public final class I18n{
 private static final Map<String,String[]> M=new HashMap<>();
 private static void p(String k,String fa,String en){M.put(k,new String[]{fa,en});}
 static{
  p("home","خانه","Home");p("versions","نسخه‌ها","Versions");p("accounts","حساب‌ها","Accounts");
  p("profile","پروفایل","Profile");p("skins","اسکین","Skins");p("mods","مادها","Mods");
  p("store","فروشگاه ماد","Mod Store");p("xray","ایکس‌ری","X-Ray");p("performance","بهینه‌سازی","Performance");
  p("servers","سرورها","Servers");p("monitor","مانیتور زنده","Live Monitor");p("recording","ضبط بازی","Recording");
  p("worlds","دنیاها","Worlds");p("settings","تنظیمات","Settings");p("play","بازی کن","PLAY");
  p("install","نصب","Install");p("installed","نصب‌شده","Installed");p("repair","تعمیر","Repair");
  p("add","افزودن","Add");p("remove","حذف","Remove");p("save","ذخیره","Save");p("search","جستجو","Search");
  p("username","نام کاربری","Username");p("version","نسخه","Version");p("loader","لودر","Loader");
  p("playtime","زمان بازی","Playtime");p("sessions","جلسه‌ها","Sessions");p("lastPlayed","آخرین بازی","Last played");
  p("news","اخبار و اطلاعیه‌ها","News & announcements");p("quickSettings","تنظیمات سریع","Quick settings");
  p("status","وضعیت","Status");p("ready","آماده","Ready");p("notInstalled","نصب نشده","Not installed");
  p("enable","فعال","Enable");p("disable","غیرفعال","Disable");p("backup","پشتیبان","Backup");
  p("restore","بازیابی","Restore");p("export","خروجی","Export");p("import","وارد کردن","Import");
  p("language","زبان","Language");p("ram","رم (مگابایت)","RAM (MB)");p("javaPath","مسیر جاوا","Java path");
  p("startRec","شروع ضبط","Start recording");p("stopRec","توقف ضبط","Stop recording");
  p("offline","آفلاین","Offline");p("microsoft","مایکروسافت","Microsoft");p("logout","خروج","Logout");
  p("favorite","علاقه‌مندی","Favorite");p("connect","اتصال سریع","Quick connect");
 }
 public static String lang="fa";
 public static boolean rtl(){return "fa".equals(lang);}
 public static String t(String k){String[]v=M.get(k);return v==null?k:v[rtl()?0:1];}
}
