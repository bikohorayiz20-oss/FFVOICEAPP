package com.ffvoice;
import android.app.*;import android.content.*;import android.net.*;import android.os.*;import android.provider.*;import android.widget.*;
import java.io.*;import java.net.*;import java.security.*;import java.util.*;
public class Main extends Activity{
 LinearLayout l;Handler h=new Handler();boolean in;
 Runnable tick=new Runnable(){public void run(){if(in&&!S.ok(Main.this)){stopService(new Intent(Main.this,Overlay.class));S.stop();show();}h.postDelayed(this,3000);}};
 public void onCreate(Bundle b){super.onCreate(b);}
 protected void onResume(){super.onResume();show();h.post(tick);}
 protected void onPause(){super.onPause();h.removeCallbacks(tick);}
 EditText input(String hint){EditText e=new EditText(this);e.setHint(hint);e.setSingleLine();l.addView(e);return e;}
 void text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(-1);l.addView(t);}
 void btn(String t,Runnable r){S.btn(this,l,t,0xff14c98b,0xff22d3ee,r);}
 void toast(String s){Toast.makeText(this,s,1).show();}
 void web(){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(S.site(this))));}catch(Exception e){toast("লিংক খোলা গেল না");}}
 void show(){
  l=new LinearLayout(this);l.setOrientation(1);l.setPadding(40,60,40,60);
  ScrollView s=new ScrollView(this);s.setBackgroundColor(0xff0a0f2e);s.addView(l);setContentView(s);
  in=S.ok(this);text("👑 FF VOICE",26);
  if(!in){EditText k=input("Login key");btn("Login করুন",()->verify(k.getText().toString().trim(),"key"));btn("🔑 Get free key",this::web);}
  else{long m=(S.p(this).getLong("exp",0)-System.currentTimeMillis())/60000;text("⏳ বাকি "+m/60+" ঘণ্টা "+m%60+" মিনিট",16);
   EditText c=input("রিডিম কোড (মেয়াদ বাড়ান)");btn("রিডিম",()->verify(c.getText().toString().trim(),"redeem"));btn("🎁 ফ্রি রিডিম কোড",this::web);
   btn("🎮 ওভারলে চালু করো",()->{if(!Settings.canDrawOverlays(this))startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));else startForegroundService(new Intent(this,Overlay.class));});
   btn("➕ ভয়েস যোগ",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);startActivityForResult(i,1);});
   btn("⏹ সব থামাও",S::stop);S.voices(this,l);}
  btn("⚙ PIN",this::pin);
 }
 void verify(String code,String type){
  if(code.isEmpty())return;
  Set<String> used=new HashSet<>(S.p(this).getStringSet("used",new HashSet<>()));
  if(type.equals("redeem")&&used.contains(code)){toast("এই কোড আগে ব্যবহার হয়েছে");return;}
  String dev=Settings.Secure.getString(getContentResolver(),Settings.Secure.ANDROID_ID);
  new Thread(()->{boolean good=false;try{
    HttpURLConnection c=(HttpURLConnection)new URL(S.site(this)+"/api/verify?type="+type+"&code="+URLEncoder.encode(code,"UTF-8")+"&device="+dev).openConnection();
    c.setConnectTimeout(8000);c.setReadTimeout(8000);
    String r=new BufferedReader(new InputStreamReader(c.getInputStream())).readLine();
    good=c.getResponseCode()==200&&r!=null&&r.trim().equals("OK");}catch(Exception e){}
   boolean g=good;runOnUiThread(()->{if(!g){toast("কোড সঠিক নয় বা সার্ভার পাওয়া যায়নি");return;}
    long now=System.currentTimeMillis(),day=86400000L;
    long exp=type.equals("key")?now+day:Math.max(now,S.p(this).getLong("exp",0))+day;
    used.add(code);S.p(this).edit().putLong("exp",exp).putStringSet("used",used).apply();show();});}).start();
 }
 void pin(){
  EditText e=new EditText(this);e.setInputType(129);
  new AlertDialog.Builder(this).setTitle("PIN").setView(e).setPositiveButton("OK",(d,w)->{
   try{StringBuilder x=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(e.getText().toString().getBytes("UTF-8")))x.append(String.format("%02x",b));
    if(!x.toString().equals("2d116deb152005d99d86417db7691396f9fdc2ccdb972c9d85319c1999691faa")){toast("ভুল PIN");return;}}catch(Exception z){return;}
   EditText u=new EditText(this);u.setText(S.site(this));
   new AlertDialog.Builder(this).setTitle("Website link").setView(u).setPositiveButton("Save",(a,b)->{String v=u.getText().toString().trim().replaceAll("/+$","");
    if(v.startsWith("https://"))S.p(this).edit().putString("site",v).apply();else toast("https:// লিংক দিন");}).show();
  }).show();
 }
 protected void onActivityResult(int q,int r,Intent d){
  if(r!=RESULT_OK||d==null)return;
  Set<String> v=new HashSet<>(S.p(this).getStringSet("v",new HashSet<>()));
  int n=d.getClipData()==null?1:d.getClipData().getItemCount();
  for(int i=0;i<n;i++){Uri u=d.getClipData()==null?d.getData():d.getClipData().getItemAt(i).getUri();
   getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
   String name="Voice "+(v.size()+1);
   try(android.database.Cursor c=getContentResolver().query(u,new String[]{"_display_name"},null,null,null)){if(c.moveToFirst())name=c.getString(0);}
   v.add(u+"|"+name);}
  S.p(this).edit().putStringSet("v",v).apply();
 }
}
