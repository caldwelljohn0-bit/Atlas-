package com.atlas.ramboost;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.provider.Settings;
import android.net.*;
import android.view.*;
import android.widget.*;
import java.net.*;
import java.util.Locale;

public final class MainActivity extends Activity {
  private TextView report, advice;
  private android.content.SharedPreferences prefs;
  private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
  private boolean busy=false;
  private static final String[] GAMES={"Arena Breakout","FC Mobile","Blood Strike","Call of Duty Mobile","PUBG Mobile"};
  private static final String[] PACKAGES={"com.proximabeta.mf.uamo","com.ea.gp.fifamobile","com.netease.newspike","com.activision.callofduty.shooter","com.tencent.ig"};
  int color(String c){return android.graphics.Color.parseColor(c);}
  int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
  TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color("#E7EDF8"));t.setPadding(0,dp(5),0,dp(5));return t;}
  void button(LinearLayout p,String name,Runnable r){Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setOnClickListener(v->r.run());p.addView(b,new LinearLayout.LayoutParams(-1,-2));}
  @Override public void onCreate(Bundle b){
    super.onCreate(b);prefs=getSharedPreferences("atlas",MODE_PRIVATE);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
    LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(20),dp(20),dp(20),dp(24));p.setBackgroundColor(color("#101724"));scroll.addView(p);setContentView(scroll);
    p.addView(label("ATLAS / RAM BOOST",26));p.addView(label("Gaming readiness • no root • local diagnostics",14));
    report=label("",15);p.addView(report);advice=label("",15);p.addView(advice);
    button(p,"BOOST NOW — assess & prepare",()->boost());
    button(p,"Samsung Device Care / RAM Plus",()->deviceCare());
    button(p,"Power & battery settings",()->open(Settings.ACTION_BATTERY_SAVER_SETTINGS));
    button(p,"Developer options",()->open(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
    button(p,"Network latency test (optional)",()->networkTest());
    for(int i=0;i<GAMES.length;i++){final int j=i;button(p,"Launch "+GAMES[i],()->launch(j));}
    button(p,"Refresh hardware diagnostics",()->refresh());
    button(p,"Copy performance report",()->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("ATLAS",report.getText()+"\n"+advice.getText()));Toast.makeText(this,"Report copied",0).show();});
    button(p,"Restore ATLAS defaults / clear baseline",()->{prefs.edit().clear().apply();refresh();Toast.makeText(this,"ATLAS data cleared; system settings were not changed",1).show();});
    p.addView(label("ATLAS cannot add physical RAM, close other apps, set RAM Plus, change CPU/GPU clocks or measure another app's FPS. It does not run in the background.",13));refresh();
  }
  @Override protected void onResume(){super.onResume();if(report!=null)refresh();}
  private ActivityManager.MemoryInfo mem(){ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(m);return m;}
  private int thermal(){return ((PowerManager)getSystemService(POWER_SERVICE)).getCurrentThermalStatus();}
  private String temp(){Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(i==null)return "unknown";int t=i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,Integer.MIN_VALUE);return t==Integer.MIN_VALUE?"unknown":String.format(Locale.US,"%.1f C",t/10.0);}
  private String connection(){ConnectivityManager c=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=c.getActiveNetwork();NetworkCapabilities a=n==null?null:c.getNetworkCapabilities(n);if(a==null)return "offline";return (a.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":a.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Cellular":"Other")+(a.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)?" / validated":" / not validated");}
  private void refresh(){
    ActivityManager.MemoryInfo m=mem();long available=m.availMem/1048576,total=m.totalMem/1048576;int t=thermal();
    PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);long storage=new StatFs(getFilesDir().getAbsolutePath()).getAvailableBytes()/1073741824L;
    long before=prefs.getLong("baseline",-1);String delta=before<0?"not recorded":String.format(Locale.US,"%+d MiB since baseline",available-before);
    report.setText("Device: "+Build.MODEL+" | Android API "+Build.VERSION.SDK_INT+"\nAvailable RAM: "+available+" / "+total+" MiB\nOS low-memory: "+m.lowMemory+" | threshold "+m.threshold/1048576+" MiB\nATLAS baseline: "+delta+"\nThermal status: "+t+" / 6 | Battery: "+temp()+"\nFree storage: "+storage+" GiB\nPower saving: "+(pm.isPowerSaveMode()?"ON":"OFF")+"\nNetwork: "+connection()+"\nATLAS Java heap used: "+(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())/1048576+" MiB\nRAM Plus: not readable via public API\nGame FPS: not measurable by ATLAS");
    advice.setText(Rules.advice(available,m.threshold/1048576,m.lowMemory,t,storage,pm.isPowerSaveMode())+"\nArena Breakout: Smooth graphics; highest stable frame-rate setting; avoid HD packs.\nRAM Plus: compare Off (if offered), 2 GB and 4 GB with the same game conditions.");
  }
  private void boost(){prefs.edit().putLong("baseline",mem().availMem/1048576).apply();refresh();new AlertDialog.Builder(this).setTitle("Gaming preparation").setMessage("Baseline recorded. Android controls memory automatically. Samsung Device Care can perform supported system cleanup. Return here after cleanup to compare available RAM; changes can also reflect unrelated OS activity.").setPositiveButton("Open Device Care",(d,w)->deviceCare()).setNegativeButton("Keep current settings",null).show();}
  private void deviceCare(){try{Intent i=getPackageManager().getLaunchIntentForPackage("com.samsung.android.lool");if(i!=null){startActivity(i);return;}}catch(Exception ignored){}open(Settings.ACTION_SETTINGS);Toast.makeText(this,"Settings > Device care > Memory > RAM Plus",1).show();}
  private void open(String action){try{startActivity(new Intent(action));}catch(Exception e){try{startActivity(new Intent(Settings.ACTION_SETTINGS));}catch(Exception ignored){}}}
  private void launch(int j){if(thermal()>=4){new AlertDialog.Builder(this).setTitle("Device is hot").setMessage("Allow the phone to cool before gaming.").setPositiveButton("OK",null).show();return;}try{Intent i=getPackageManager().getLaunchIntentForPackage(PACKAGES[j]);if(i==null)throw new Exception();startActivity(i);finish();}catch(Exception e){Toast.makeText(this,"Game not found. Install or open it manually; regional package names may differ.",1).show();}}
  private void networkTest(){if(busy)return;busy=true;Toast.makeText(this,"Testing TCP to Cloudflare; not game-server ping",1).show();worker.execute(()->{String result;try{long[] a=new long[5];int count=0;for(int i=0;i<5;i++){try(Socket s=new Socket()){long now=SystemClock.elapsedRealtime();s.connect(new InetSocketAddress("1.1.1.1",443),1800);a[count++]=SystemClock.elapsedRealtime()-now;}catch(Exception ignored){}}if(count==0)result="No TCP connections succeeded.";else{java.util.Arrays.sort(a,0,count);result="TCP connect to 1.1.1.1:443: median "+a[count/2]+" ms; "+count+"/5 successful. Not game ping or packet loss.";}}catch(Exception e){result="Network test unavailable.";}final String text=result;runOnUiThread(()->{busy=false;if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle("Network diagnostic").setMessage(text).setPositiveButton("OK",null).show();});});}
  @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
