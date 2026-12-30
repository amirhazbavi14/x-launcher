package com.xlauncher.core;
import java.util.*;
public final class Settings{
 public String language="fa",theme="X GREEN VOID",javaPath="",minecraftDir="",downloadDir="",recordingDir="";
 public String version="1.21.1",loader="vanilla",preset="Balanced",jvmArgs="",azureClientId="";
 public String modCatalogUrl="https://raw.githubusercontent.com/amirhazbavi14/x-launcher/main/mods/catalog.json";
 public int ramMb=4096,width=1280,height=800,recWidth=1280,recHeight=720,recFps=30;
 public boolean animations=true,notifications=true,autoUpdate=true,startup=false,xray=false;
 public List<String> xrayBlocks=new ArrayList<>(List.of("diamond_ore","deepslate_diamond_ore","gold_ore","iron_ore","emerald_ore","ancient_debris"));
}
