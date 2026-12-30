package com.xlauncher.ui;
import com.xlauncher.account.*;import com.xlauncher.core.*;import com.xlauncher.minecraft.*;
import com.xlauncher.mods.*;import com.xlauncher.perf.*;import com.xlauncher.profile.Managers;
import com.xlauncher.xray.XRayPack;
import javax.swing.*;import javax.swing.table.DefaultTableModel;
import java.awt.*;import java.io.File;import java.nio.file.*;import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class LauncherFrame extends JFrame{
 private final Database db;private final Settings settings;private final AccountManager accounts;
 private final CardLayout cards=new CardLayout();private final JPanel pages=new JPanel(cards);
 private final JTextArea log=new JTextArea(8,60);
 private final JProgressBar progress=new JProgressBar(0,100);
 private final JLabel statusLabel=new JLabel();
 private final AtomicReference<Process> game=new AtomicReference<>();
 private final Recording recording=new Recording();
 private long sessionId=-1;

 public LauncherFrame(Database db,Settings settings){
  super("X LAUNCHER 1.0.0 — X GREEN VOID");this.db=db;this.settings=settings;
  this.accounts=new AccountManager(db);I18n.lang=settings.language;
  setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(settings.width,settings.height);
  setMinimumSize(new Dimension(980,640));setLocationRelativeTo(null);
  try{var icon=new ImageIcon(getClass().getResource("/assets/logo.png"));setIconImage(icon.getImage());}catch(Exception ignored){}
  applyOrientation();
  JPanel root=new JPanel(new BorderLayout());root.setBackground(Theme.BG);
  root.add(sidebar(),I18n.rtl()?BorderLayout.EAST:BorderLayout.WEST);
  pages.setBackground(Theme.BG);
  pages.add(homePage(),"home");pages.add(versionsPage(),"versions");pages.add(accountsPage(),"accounts");
  pages.add(profilePage(),"profile");pages.add(skinsPage(),"skins");pages.add(modsPage(),"mods");
  pages.add(storePage(),"store");pages.add(xrayPage(),"xray");pages.add(perfPage(),"performance");
  pages.add(serversPage(),"servers");pages.add(monitorPage(),"monitor");pages.add(recordingPage(),"recording");
  pages.add(worldsPage(),"worlds");pages.add(settingsPage(),"settings");
  JPanel center=new JPanel(new BorderLayout());center.setBackground(Theme.BG);
  center.add(pages,BorderLayout.CENTER);
  JPanel bottom=new JPanel(new BorderLayout());bottom.setBackground(Theme.BG2);
  log.setBackground(Theme.BG2);log.setForeground(Theme.BRIGHT);log.setEditable(false);
  log.setFont(new Font("Monospaced",Font.PLAIN,12));
  bottom.add(new JScrollPane(log),BorderLayout.CENTER);
  JPanel st=new JPanel(new BorderLayout());st.setBackground(Theme.BG2);
  statusLabel.setForeground(Theme.MUTED);progress.setStringPainted(true);
  progress.setForeground(Theme.GREEN);st.add(statusLabel,BorderLayout.CENTER);st.add(progress,BorderLayout.EAST);
  bottom.add(st,BorderLayout.SOUTH);center.add(bottom,BorderLayout.SOUTH);
  root.add(center,BorderLayout.CENTER);setContentPane(root);
  log("X LAUNCHER 1.0.0 ready. Minecraft "+settings.version+" / "+settings.loader);
 }
 private void applyOrientation(){
  ComponentOrientation o=I18n.rtl()?ComponentOrientation.RIGHT_TO_LEFT:ComponentOrientation.LEFT_TO_RIGHT;
  applyComponentOrientation(o);}
 private void log(String s){SwingUtilities.invokeLater(()->{log.append(s+"\n");
  log.setCaretPosition(log.getDocument().getLength());statusLabel.setText(s);});}
 private void bg(Runnable r){new Thread(()->{try{r.run();}
  catch(Exception e){log("ERROR: "+e.getMessage());
   SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(this,e.getMessage(),"X LAUNCHER",JOptionPane.ERROR_MESSAGE));}}).start();}
 private void saveSettings(){try{db.set("settings",new com.google.gson.Gson().toJson(settings));}catch(Exception ignored){}}

 private JPanel sidebar(){
  JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(Theme.BG2);
  p.setPreferredSize(new Dimension(210,0));p.setBorder(BorderFactory.createEmptyBorder(16,12,16,12));
  try{JLabel logo=new JLabel(new ImageIcon(new ImageIcon(getClass().getResource("/assets/logo.png"))
    .getImage().getScaledInstance(72,72,Image.SCALE_SMOOTH)));logo.setAlignmentX(0.5f);p.add(logo);}catch(Exception ignored){}
  JLabel name=new JLabel("X LAUNCHER");name.setFont(new Font("SansSerif",Font.BOLD,20));
  name.setForeground(Theme.BRIGHT);name.setAlignmentX(0.5f);p.add(name);
  JLabel sub=new JLabel("X GREEN VOID");sub.setForeground(Theme.MUTED);sub.setAlignmentX(0.5f);p.add(sub);
  p.add(Box.createVerticalStrut(16));
  String[][]items={{"home","🏠"},{"versions","🧱"},{"accounts","👤"},{"profile","🎮"},{"skins","👕"},
   {"mods","🧩"},{"store","🛒"},{"xray","💎"},{"performance","⚡"},{"servers","🌐"},{"monitor","📊"},
   {"recording","⏺"},{"worlds","🌍"},{"settings","⚙"}};
  for(String[]it:items){JButton b=Theme.button(it[1]+"  "+I18n.t(it[0]),false);
   b.setAlignmentX(0.5f);b.setMaximumSize(new Dimension(186,42));
   b.addActionListener(e->cards.show(pages,it[0]));p.add(b);p.add(Box.createVerticalStrut(6));}
  return p;}

 private JPanel page(String titleKey){JPanel p=new JPanel(new BorderLayout(12,12));
  p.setBackground(Theme.BG);p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
  p.add(Theme.title(I18n.t(titleKey)),BorderLayout.NORTH);return p;}

 private JPanel homePage(){
  JPanel p=page("home");
  JPanel top=new JPanel(new BorderLayout());top.setBackground(Theme.BG);
  try{ImageIcon art=new ImageIcon(getClass().getResource("/assets/dashboard.png"));
   JLabel banner=new JLabel(new ImageIcon(art.getImage().getScaledInstance(980,320,Image.SCALE_SMOOTH)));
   banner.setHorizontalAlignment(SwingConstants.CENTER);top.add(banner,BorderLayout.CENTER);}catch(Exception ignored){}
  p.add(top,BorderLayout.NORTH);
  JPanel mid=new JPanel(new GridLayout(1,3,12,12));mid.setBackground(Theme.BG);
  JPanel info=Theme.card();info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
  var acc=accounts.active();
  info.add(Theme.title(acc==null?"Steve":acc.username()));
  info.add(Theme.label(I18n.t("version")+": Minecraft "+settings.version));
  info.add(Theme.label(I18n.t("loader")+": "+settings.loader));
  info.add(Theme.label(I18n.t("status")+": "+(MinecraftEngine.isInstalled(settings.version)?I18n.t("installed"):I18n.t("notInstalled"))));
  info.add(Theme.label(I18n.t("playtime")+": "+(acc==null?0:db.totalPlaySeconds(acc.username())/3600)+" h"));
  info.add(Theme.label(I18n.t("sessions")+": "+(acc==null?0:db.sessionCount(acc.username()))));
  mid.add(info);
  JPanel news=Theme.card();news.setLayout(new BoxLayout(news,BoxLayout.Y_AXIS));
  news.add(Theme.title(I18n.t("news")));
  news.add(Theme.label("X LAUNCHER 1.0.0 — X GREEN VOID"));
  news.add(Theme.label(I18n.rtl()?"فروشگاه ماد هر روز با ۲۰۰ ماد به‌روز می‌شود":"Mod Store refreshes daily with 200 mods"));
  news.add(Theme.label("Minecraft 1.21.1 + Fabric ready"));
  mid.add(news);
  JPanel quick=Theme.card();quick.setLayout(new BoxLayout(quick,BoxLayout.Y_AXIS));
  quick.add(Theme.title(I18n.t("quickSettings")));
  JComboBox<String>preset=new JComboBox<>(new String[]{"Potato PC","Low","Balanced","High","Custom"});
  preset.setSelectedItem(settings.preset);
  preset.addActionListener(e->{Performance.applyPreset(settings,(String)preset.getSelectedItem());saveSettings();
   log("Preset: "+settings.preset+" RAM "+settings.ramMb+"MB");});
  quick.add(preset);quick.add(Theme.label("RAM: "+settings.ramMb+" MB"));
  mid.add(quick);p.add(mid,BorderLayout.CENTER);
  JButton play=Theme.button("▶  "+I18n.t("play"),true);
  play.setFont(new Font("SansSerif",Font.BOLD,26));play.setPreferredSize(new Dimension(0,72));
  play.addActionListener(e->play(null));p.add(play,BorderLayout.SOUTH);return p;}

 private void play(String server){
  var acc=accounts.active();
  if(acc==null){JOptionPane.showMessageDialog(this,I18n.rtl()?"اول یک حساب بساز":"Create an account first");return;}
  bg(()->{try{
   if(!MinecraftEngine.isInstalled(settings.version)){
    log("Installing Minecraft "+settings.version+" ...");
    MinecraftEngine.install(settings.version,v->SwingUtilities.invokeLater(()->progress.setValue((int)(v*100))),this::log);}
   if("fabric".equals(settings.loader))MinecraftEngine.installFabric(settings.version,this::log);
   if(settings.xray)XRayPack.generate(settings.xrayBlocks);
   Performance.writeOptions(settings);
   log("Launching Minecraft "+settings.version+" ("+settings.loader+") as "+acc.username());
   Process proc=GameLauncher.launch(settings,acc,server,this::log);game.set(proc);
   sessionId=db.startSession(acc.username(),settings.version,settings.loader);
   new Thread(()->{try{int code=proc.waitFor();db.endSession(sessionId);
     log("Minecraft exited with code "+code);}catch(Exception ignored){}}).start();
  }catch(Exception ex){log("Launch failed: "+ex.getMessage());}});}

 private JPanel versionsPage(){
  JPanel p=page("versions");
  DefaultListModel<String>model=new DefaultListModel<>();JList<String>list=new JList<>(model);
  p.add(new JScrollPane(list),BorderLayout.CENTER);
  JPanel bar=new JPanel();bar.setBackground(Theme.BG);
  JComboBox<String>loader=new JComboBox<>(new String[]{"vanilla","fabric","forge","neoforge"});
  loader.setSelectedItem(settings.loader);
  JButton refresh=Theme.button("↻",false),install=Theme.button(I18n.t("install"),true),
   repair=Theme.button(I18n.t("repair"),false);
  refresh.addActionListener(e->bg(()->{try{var vers=MinecraftEngine.manifest();
    SwingUtilities.invokeLater(()->{model.clear();
     vers.stream().filter(v->v.type().equals("release")).limit(80).forEach(v->model.addElement(v.id()+
      (MinecraftEngine.isInstalled(v.id())?"  ✓":"")));});}
   catch(Exception ex){log(ex.getMessage());}}));
  install.addActionListener(e->{String sel=list.getSelectedValue();
   if(sel==null)return;String id=sel.replace("  ✓","");
   settings.version=id;settings.loader=(String)loader.getSelectedItem();saveSettings();
   bg(()->{try{MinecraftEngine.install(id,v->SwingUtilities.invokeLater(()->progress.setValue((int)(v*100))),this::log);
     if("fabric".equals(settings.loader))MinecraftEngine.installFabric(id,this::log);
     if("forge".equals(settings.loader)||"neoforge".equals(settings.loader))
      log("Forge/NeoForge: installer-based loader. Download official installer from "+
        ("forge".equals(settings.loader)?"files.minecraftforge.net":"neoforged.net")+
        " and run it once; X LAUNCHER then launches the vanilla profile with mods folder shared.");
     log("Done: "+id);}catch(Exception ex){log("Install failed: "+ex.getMessage());}});});
  repair.addActionListener(e->install.doClick());
  bar.add(Theme.label(I18n.t("loader")));bar.add(loader);bar.add(refresh);bar.add(install);bar.add(repair);
  p.add(bar,BorderLayout.SOUTH);refresh.doClick();return p;}

 private JPanel accountsPage(){
  JPanel p=page("accounts");
  DefaultListModel<String>model=new DefaultListModel<>();JList<String>list=new JList<>(model);
  Runnable reload=()->{model.clear();accounts.list().forEach(a->model.addElement(
    a.username()+"  ("+a.type()+")"+(accounts.active()!=null&&accounts.active().username().equals(a.username())?"  ★":"")));};
  reload.run();p.add(new JScrollPane(list),BorderLayout.CENTER);
  JPanel bar=new JPanel(new FlowLayout());bar.setBackground(Theme.BG);
  JTextField name=new JTextField(16);JButton addOff=Theme.button("+ "+I18n.t("offline"),true);
  JButton ms=Theme.button(I18n.t("microsoft"),false),use=Theme.button("★",false),out=Theme.button(I18n.t("logout"),false);
  addOff.addActionListener(e->{try{accounts.addOffline(name.getText().trim());reload.run();
    log("Offline profile: "+name.getText().trim());}catch(Exception ex){log(ex.getMessage());}});
  use.addActionListener(e->{String s=list.getSelectedValue();if(s!=null){
    accounts.setActive(s.split("  ")[0]);reload.run();}});
  out.addActionListener(e->{String s=list.getSelectedValue();if(s!=null){
    accounts.logout(s.split("  ")[0]);reload.run();}});
  ms.addActionListener(e->bg(()->{try{
    var dc=MicrosoftAuth.requestCode(settings.azureClientId);
    SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(this,
      "Open "+dc.verificationUri()+"\nCode: "+dc.userCode(),"Microsoft",JOptionPane.INFORMATION_MESSAGE));
    String[]r=MicrosoftAuth.complete(settings.azureClientId,dc);
    accounts.save(new GameLauncher.Account(r[0],r[1],r[2],"microsoft"));
    SwingUtilities.invokeLater(reload);log("Microsoft account: "+r[0]);
   }catch(Exception ex){log("Microsoft auth: "+ex.getMessage());}}));
  bar.add(Theme.label(I18n.t("username")));bar.add(name);bar.add(addOff);bar.add(ms);bar.add(use);bar.add(out);
  p.add(bar,BorderLayout.SOUTH);return p;}

 private JPanel profilePage(){
  JPanel p=page("profile");JPanel card=Theme.card();
  card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
  var acc=accounts.active();String user=acc==null?"Steve":acc.username();
  card.add(Theme.title(user));
  card.add(Theme.label(I18n.t("playtime")+": "+db.totalPlaySeconds(user)/3600+" h ("+db.totalPlaySeconds(user)/60+" min)"));
  card.add(Theme.label(I18n.t("sessions")+": "+db.sessionCount(user)));
  long last=db.lastPlayed(user);
  card.add(Theme.label(I18n.t("lastPlayed")+": "+(last==0?"-":new java.util.Date(last*1000).toString())));
  card.add(Theme.label(I18n.t("version")+": "+settings.version+" / "+settings.loader));
  try{card.add(Theme.label(I18n.t("mods")+": "+ModManager.list().size()));}catch(Exception ignored){}
  p.add(card,BorderLayout.CENTER);return p;}

 private JPanel skinsPage(){
  JPanel p=page("skins");JLabel preview=new JLabel("",SwingConstants.CENTER);
  DefaultListModel<String>model=new DefaultListModel<>();JList<String>list=new JList<>(model);
  Runnable reload=()->{model.clear();Managers.Skins.history().forEach(x->model.addElement(x.getFileName().toString()));};
  reload.run();
  list.addListSelectionListener(e->{String s=list.getSelectedValue();if(s==null)return;
   try{var img=Managers.Skins.frontRender(AppPaths.skins().resolve(s),10);
    preview.setIcon(new ImageIcon(img));}catch(Exception ex){log(ex.getMessage());}});
  JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,new JScrollPane(list),preview);
  p.add(split,BorderLayout.CENTER);
  JButton upload=Theme.button(I18n.t("import")+" PNG",true);
  upload.addActionListener(e->{JFileChooser fc=new JFileChooser();
   if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)
    try{Managers.Skins.save(db,fc.getSelectedFile().toPath());reload.run();log("Skin saved");}
    catch(Exception ex){log(ex.getMessage());}});
  p.add(upload,BorderLayout.SOUTH);return p;}

 private JPanel modsPage(){
  JPanel p=page("mods");
  String[]cols={"Mod","Version","Enabled","File","Description"};
  DefaultTableModel tm=new DefaultTableModel(cols,0);JTable table=new JTable(tm);
  Runnable reload=()->{tm.setRowCount(0);try{for(var m:ModManager.list())
    tm.addRow(new Object[]{m.name(),m.version(),m.enabled(),m.file(),m.description()});}catch(Exception ignored){}};
  reload.run();p.add(new JScrollPane(table),BorderLayout.CENTER);
  JPanel bar=new JPanel(new FlowLayout());bar.setBackground(Theme.BG);
  JButton imp=Theme.button(I18n.t("import"),false),tog=Theme.button(I18n.t("enable")+"/"+I18n.t("disable"),false),
   del=Theme.button(I18n.t("remove"),false),perf=Theme.button("⚡ Sodium+Lithium+FerriteCore+ImmediatelyFast",true),
   deps=Theme.button("Dependencies",false);
  imp.addActionListener(e->{JFileChooser fc=new JFileChooser();
   if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)
    try{ModManager.importMod(fc.getSelectedFile().toPath());reload.run();}catch(Exception ex){log(ex.getMessage());}});
  tog.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   try{ModManager.setEnabled((String)tm.getValueAt(r,3),!(Boolean)tm.getValueAt(r,2));reload.run();}
   catch(Exception ex){log(ex.getMessage());}});
  del.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   if(JOptionPane.showConfirmDialog(this,"Delete mod?")==JOptionPane.YES_OPTION)
    try{ModManager.remove((String)tm.getValueAt(r,3));reload.run();}catch(Exception ex){log(ex.getMessage());}});
  perf.addActionListener(e->bg(()->{for(String[]m:ModManager.PERFORMANCE_MODS){
    try{log("Installing "+m[1]+" ...");
     log("Installed "+ModManager.installFromModrinth(m[0],settings.version,
       "vanilla".equals(settings.loader)?"fabric":settings.loader));}
    catch(Exception ex){log(m[1]+": "+ex.getMessage());}}
   SwingUtilities.invokeLater(reload);}));
  deps.addActionListener(e->{try{var miss=ModManager.missingDependencies();
    JOptionPane.showMessageDialog(this,miss.isEmpty()?"All dependencies OK":String.join("\n",miss));}
   catch(Exception ex){log(ex.getMessage());}});
  bar.add(imp);bar.add(tog);bar.add(del);bar.add(deps);bar.add(perf);
  p.add(bar,BorderLayout.SOUTH);return p;}

 private JPanel storePage(){
  JPanel p=page("store");
  String[]cols={"Mod","Author","Downloads","Loaders","Description"};
  DefaultTableModel tm=new DefaultTableModel(cols,0);JTable table=new JTable(tm);
  java.util.List<ModStore.Entry>entries=new java.util.ArrayList<>();
  p.add(new JScrollPane(table),BorderLayout.CENTER);
  JPanel bar=new JPanel(new FlowLayout());bar.setBackground(Theme.BG);
  JTextField search=new JTextField(18);
  JButton refresh=Theme.button("↻ 200",false),install=Theme.button(I18n.t("install"),true);
  Runnable load=()->bg(()->{try{var cat=ModStore.catalog(settings.modCatalogUrl);
    SwingUtilities.invokeLater(()->{entries.clear();entries.addAll(cat);tm.setRowCount(0);
     String q=search.getText().toLowerCase();
     for(var m:cat)if(q.isBlank()||m.title().toLowerCase().contains(q))
      tm.addRow(new Object[]{m.title(),m.author(),m.downloads(),String.join(",",m.loaders()),m.description()});
     log("Mod Store: "+cat.size()+" mods (GitHub catalog, refreshed daily)");});}
   catch(Exception ex){log("Mod Store: "+ex.getMessage());}});
  refresh.addActionListener(e->load.run());
  search.addActionListener(e->load.run());
  install.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   String title=(String)tm.getValueAt(r,0);
   var entry=entries.stream().filter(m->m.title().equals(title)).findFirst().orElse(null);
   if(entry==null)return;
   String loader="vanilla".equals(settings.loader)?"fabric":settings.loader;
   if(!entry.loaders().isEmpty()&&!entry.loaders().contains(loader))
    log("Warning: "+title+" loaders="+entry.loaders()+" selected="+loader);
   bg(()->{try{log("Installing "+title+" for "+settings.version+"/"+loader+" ...");
     log("Installed "+ModManager.installFromModrinth(entry.slug(),settings.version,loader));}
    catch(Exception ex){log(title+": "+ex.getMessage());}});});
  bar.add(Theme.label(I18n.t("search")));bar.add(search);bar.add(refresh);bar.add(install);
  p.add(bar,BorderLayout.SOUTH);return p;}

 private JPanel xrayPage(){
  JPanel p=page("xray");JPanel card=Theme.card();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
  JCheckBox en=new JCheckBox(I18n.t("enable")+" X-Ray",settings.xray);
  JTextField blocks=new JTextField(String.join(",",settings.xrayBlocks),50);
  card.add(en);card.add(Theme.label("Visible blocks (comma separated):"));card.add(blocks);
  card.add(Theme.label(I18n.rtl()?"پیش‌فرض خاموش است؛ در خیلی از سرورها ممنوع است، فقط جایی که اجازه هست استفاده کن."
    :"Disabled by default; forbidden on many servers, use only where allowed."));
  JButton save=Theme.button(I18n.t("save"),true);
  save.addActionListener(e->{settings.xrayBlocks=new java.util.ArrayList<>(
     List.of(blocks.getText().split("\\s*,\\s*")));
   bg(()->{try{XRayPack.setEnabled(settings,en.isSelected());saveSettings();
     log("X-Ray "+(en.isSelected()?"enabled, pack generated in resourcepacks/X-Launcher-XRay":"disabled"));}
    catch(Exception ex){log(ex.getMessage());}});});
  card.add(save);p.add(card,BorderLayout.CENTER);return p;}

 private JPanel perfPage(){
  JPanel p=page("performance");JPanel card=Theme.card();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
  var hw=Performance.detect();
  card.add(Theme.label("CPU cores: "+hw.cores()+"   RAM: "+hw.ramMb()+" MB   OS: "+hw.os()+" "+hw.arch()));
  card.add(Theme.label("GPU: "+hw.gpu()));
  card.add(Theme.label("Recommended RAM: "+Performance.recommendedRamMb()+" MB"));
  JComboBox<String>preset=new JComboBox<>(new String[]{"Potato PC","Low","Balanced","High","Custom"});
  preset.setSelectedItem(settings.preset);card.add(preset);
  JSpinner ram=new JSpinner(new SpinnerNumberModel(settings.ramMb,512,32768,256));card.add(ram);
  JTextField jvm=new JTextField(settings.jvmArgs,50);card.add(Theme.label("JVM args:"));card.add(jvm);
  JButton save=Theme.button(I18n.t("save"),true);
  save.addActionListener(e->{settings.ramMb=(Integer)ram.getValue();settings.jvmArgs=jvm.getText();
   Performance.applyPreset(settings,(String)preset.getSelectedItem());
   if(!"Custom".equals(settings.preset))ram.setValue(settings.ramMb);
   saveSettings();log("Performance: "+settings.preset+" RAM "+settings.ramMb+"MB, options.txt written");});
  card.add(save);p.add(card,BorderLayout.CENTER);return p;}

 private JPanel serversPage(){
  JPanel p=page("servers");
  String[]cols={"Name","Host","Port","Favorite","Status"};
  DefaultTableModel tm=new DefaultTableModel(cols,0);JTable table=new JTable(tm);
  Runnable reload=()->{tm.setRowCount(0);try(var r=db.conn().createStatement()
    .executeQuery("SELECT name,host,port,favorite FROM servers ORDER BY favorite DESC")){
    while(r.next())tm.addRow(new Object[]{r.getString(1),r.getString(2),r.getInt(3),r.getInt(4)==1,"?"});}
   catch(Exception ignored){}};
  reload.run();p.add(new JScrollPane(table),BorderLayout.CENTER);
  JPanel bar=new JPanel(new FlowLayout());bar.setBackground(Theme.BG);
  JTextField name=new JTextField(12),host=new JTextField(16),port=new JTextField("25565",6);
  JCheckBox fav=new JCheckBox(I18n.t("favorite"));
  JButton add=Theme.button(I18n.t("add"),true),del=Theme.button(I18n.t("remove"),false),
   ping=Theme.button("Ping",false),connect=Theme.button(I18n.t("connect"),true);
  add.addActionListener(e->{try(var ps=db.conn().prepareStatement(
     "INSERT INTO servers(name,host,port,favorite,description) VALUES(?,?,?,?,?)")){
     ps.setString(1,name.getText());ps.setString(2,host.getText());
     ps.setInt(3,Integer.parseInt(port.getText()));ps.setInt(4,fav.isSelected()?1:0);ps.setString(5,"");
     ps.execute();reload.run();}catch(Exception ex){log(ex.getMessage());}});
  del.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   try(var ps=db.conn().prepareStatement("DELETE FROM servers WHERE name=? AND host=?")){
    ps.setString(1,(String)tm.getValueAt(r,0));ps.setString(2,(String)tm.getValueAt(r,1));
    ps.execute();reload.run();}catch(Exception ex){log(ex.getMessage());}});
  ping.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   bg(()->{var res=ServerPing.ping((String)tm.getValueAt(r,1),(Integer)tm.getValueAt(r,2));
    SwingUtilities.invokeLater(()->tm.setValueAt(res.online()?
      res.version()+" "+res.players()+"/"+res.max()+" "+res.latencyMs()+"ms":"offline",r,4));});});
  connect.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   play(tm.getValueAt(r,1)+":"+tm.getValueAt(r,2));});
  bar.add(name);bar.add(host);bar.add(port);bar.add(fav);bar.add(add);bar.add(del);bar.add(ping);bar.add(connect);
  p.add(bar,BorderLayout.SOUTH);return p;}

 private JPanel monitorPage(){
  JPanel p=page("monitor");JPanel card=Theme.card();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
  JLabel cpu=new JLabel(),ram=new JLabel(),proc=new JLabel(),fps=new JLabel("FPS: N/A (not exposed by vanilla client)");
  for(JLabel l:new JLabel[]{cpu,ram,proc,fps}){l.setForeground(Theme.TEXT);
   l.setFont(new Font("SansSerif",Font.BOLD,18));card.add(l);}
  p.add(card,BorderLayout.CENTER);
  new Timer(1000,e->{var live=Performance.live(game.get());
   cpu.setText(String.format("CPU: %.1f%%",live.cpuPercent()));
   ram.setText("RAM: "+live.usedRamMb()+" / "+live.totalRamMb()+" MB (allocated "+settings.ramMb+" MB)");
   proc.setText("Minecraft: "+(live.gameRunning()?"running, RSS "+
     (live.gameRamMb()>0?live.gameRamMb()+" MB":"N/A on this OS"):"not running"));}).start();
  return p;}

 private JPanel recordingPage(){
  JPanel p=page("recording");JPanel card=Theme.card();card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
  card.add(Theme.label("FFmpeg: "+(Recording.ffmpegAvailable()?"found":"NOT found — winget install Gyan.FFmpeg")));
  JComboBox<String>res=new JComboBox<>(new String[]{"640x360","854x480","1280x720","1920x1080"});
  res.setSelectedItem(settings.recWidth+"x"+settings.recHeight);
  JComboBox<Integer>fps=new JComboBox<>(new Integer[]{24,30,60});fps.setSelectedItem(settings.recFps);
  card.add(res);card.add(fps);
  JButton start=Theme.button("⏺ "+I18n.t("startRec"),true),stop=Theme.button("⏹ "+I18n.t("stopRec"),false);
  start.addActionListener(e->{String[]wh=((String)res.getSelectedItem()).split("x");
   settings.recWidth=Integer.parseInt(wh[0]);settings.recHeight=Integer.parseInt(wh[1]);
   settings.recFps=(Integer)fps.getSelectedItem();saveSettings();
   bg(()->{try{log("Recording to "+recording.start(settings));}catch(Exception ex){log(ex.getMessage());}});});
  stop.addActionListener(e->bg(()->{try{log("Saved recording: "+recording.stop(db));}
   catch(Exception ex){log(ex.getMessage());}}));
  card.add(start);card.add(stop);p.add(card,BorderLayout.CENTER);return p;}

 private JPanel worldsPage(){
  JPanel p=page("worlds");
  String[]cols={"World","Size MB","Last modified"};
  DefaultTableModel tm=new DefaultTableModel(cols,0);JTable table=new JTable(tm);
  Runnable reload=()->{tm.setRowCount(0);for(var w:Managers.Worlds.list())
    tm.addRow(new Object[]{w.name(),w.sizeMb(),new java.util.Date(w.modified()).toString()});};
  reload.run();p.add(new JScrollPane(table),BorderLayout.CENTER);
  JPanel bar=new JPanel(new FlowLayout());bar.setBackground(Theme.BG);
  JButton backup=Theme.button(I18n.t("backup"),true),restore=Theme.button(I18n.t("restore"),false),
   imp=Theme.button(I18n.t("import"),false),del=Theme.button(I18n.t("remove"),false);
  backup.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   bg(()->{try{log("Backup: "+Managers.Worlds.backup(db,(String)tm.getValueAt(r,0)));}
    catch(Exception ex){log(ex.getMessage());}});});
  restore.addActionListener(e->{JFileChooser fc=new JFileChooser(AppPaths.backups().toFile());
   fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
   if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
    String world=JOptionPane.showInputDialog(this,"World name:");
    if(world!=null)bg(()->{try{Managers.Worlds.restore(fc.getSelectedFile().toPath(),world);
      SwingUtilities.invokeLater(reload);log("Restored "+world);}catch(Exception ex){log(ex.getMessage());}});}});
  imp.addActionListener(e->{JFileChooser fc=new JFileChooser();
   fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
   if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)
    bg(()->{try{Managers.Worlds.importWorld(fc.getSelectedFile().toPath());
      SwingUtilities.invokeLater(reload);}catch(Exception ex){log(ex.getMessage());}});});
  del.addActionListener(e->{int r=table.getSelectedRow();if(r<0)return;
   if(JOptionPane.showConfirmDialog(this,"Delete world "+tm.getValueAt(r,0)+"?",
      "Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
    bg(()->{try{Managers.Worlds.delete((String)tm.getValueAt(r,0));
      SwingUtilities.invokeLater(reload);}catch(Exception ex){log(ex.getMessage());}});});
  bar.add(backup);bar.add(restore);bar.add(imp);bar.add(del);
  p.add(bar,BorderLayout.SOUTH);return p;}

 private JPanel settingsPage(){
  JPanel p=page("settings");JPanel card=Theme.card();
  card.setLayout(new GridLayout(0,2,10,10));
  JComboBox<String>lang=new JComboBox<>(new String[]{"fa","en"});lang.setSelectedItem(settings.language);
  JTextField java=new JTextField(settings.javaPath),mcDir=new JTextField(settings.minecraftDir),
   recDir=new JTextField(settings.recordingDir),azure=new JTextField(settings.azureClientId),
   catalog=new JTextField(settings.modCatalogUrl);
  JSpinner ram=new JSpinner(new SpinnerNumberModel(settings.ramMb,512,32768,256));
  JCheckBox anim=new JCheckBox("Animations",settings.animations),
   notif=new JCheckBox("Notifications",settings.notifications),
   upd=new JCheckBox("Auto-update",settings.autoUpdate);
  card.add(Theme.label(I18n.t("language")));card.add(lang);
  card.add(Theme.label(I18n.t("ram")));card.add(ram);
  card.add(Theme.label(I18n.t("javaPath")));card.add(java);
  card.add(Theme.label("Minecraft directory"));card.add(mcDir);
  card.add(Theme.label("Recording directory"));card.add(recDir);
  card.add(Theme.label("Azure Client ID (Microsoft login)"));card.add(azure);
  card.add(Theme.label("Mod catalog URL (GitHub)"));card.add(catalog);
  card.add(anim);card.add(notif);card.add(upd);card.add(new JLabel());
  JButton save=Theme.button(I18n.t("save"),true);
  save.addActionListener(e->{settings.language=(String)lang.getSelectedItem();
   settings.ramMb=(Integer)ram.getValue();settings.javaPath=java.getText();
   settings.minecraftDir=mcDir.getText();settings.recordingDir=recDir.getText();
   settings.azureClientId=azure.getText();settings.modCatalogUrl=catalog.getText();
   settings.animations=anim.isSelected();settings.notifications=notif.isSelected();
   settings.autoUpdate=upd.isSelected();saveSettings();
   log("Settings saved. Restart for language change.");});
  card.add(save);
  p.add(new JScrollPane(card),BorderLayout.CENTER);return p;}
}
