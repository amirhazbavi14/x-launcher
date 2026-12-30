package com.xlauncher.ui;
import javax.swing.*;import java.awt.*;
public final class Theme{
 public static final Color BG=new Color(0x10,0x10,0x10),BG2=new Color(0x17,0x17,0x17),
  CARD=new Color(0x20,0x20,0x20),GREEN=new Color(0x16,0xC7,0x5A),BRIGHT=new Color(0x00,0xFF,0x66),
  ORANGE=new Color(0xFF,0x8A,0x24),TEXT=Color.WHITE,MUTED=new Color(0xA0,0xA0,0xA0);
 public static void apply(){try{UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
  }catch(Exception ignored){}
  UIManager.put("Panel.background",BG);UIManager.put("Label.foreground",TEXT);
  UIManager.put("Button.background",CARD);UIManager.put("Button.foreground",TEXT);
  UIManager.put("TextField.background",BG2);UIManager.put("TextField.foreground",TEXT);
  UIManager.put("TextField.caretForeground",BRIGHT);UIManager.put("ComboBox.background",BG2);
  UIManager.put("ComboBox.foreground",TEXT);UIManager.put("List.background",BG2);
  UIManager.put("List.foreground",TEXT);UIManager.put("Table.background",BG2);
  UIManager.put("Table.foreground",TEXT);UIManager.put("CheckBox.background",BG);
  UIManager.put("CheckBox.foreground",TEXT);UIManager.put("TabbedPane.background",BG);}
 public static JButton button(String text,boolean primary){
  JButton b=new JButton(text);b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
  b.setFont(new Font("SansSerif",Font.BOLD,14));b.setBorder(BorderFactory.createEmptyBorder(10,18,10,18));
  if(primary){b.setBackground(GREEN);b.setForeground(Color.BLACK);}
  else{b.setBackground(CARD);b.setForeground(TEXT);}
  b.addMouseListener(new java.awt.event.MouseAdapter(){
   public void mouseEntered(java.awt.event.MouseEvent e){b.setBackground(primary?BRIGHT:new Color(0x2c,0x2c,0x2c));}
   public void mouseExited(java.awt.event.MouseEvent e){b.setBackground(primary?GREEN:CARD);}});
  return b;}
 public static JPanel card(){JPanel p=new JPanel();p.setBackground(CARD);
  p.setBorder(BorderFactory.createCompoundBorder(
   BorderFactory.createLineBorder(new Color(0x2e,0x2e,0x2e)),BorderFactory.createEmptyBorder(14,14,14,14)));
  return p;}
 public static JLabel title(String t){JLabel l=new JLabel(t);
  l.setFont(new Font("SansSerif",Font.BOLD,22));l.setForeground(TEXT);return l;}
 public static JLabel label(String t){JLabel l=new JLabel(t);l.setForeground(MUTED);return l;}
}
