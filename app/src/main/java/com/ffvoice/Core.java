package com.ffvoice;
import android.content.*;import android.graphics.drawable.GradientDrawable;import android.media.*;import android.widget.*;import android.view.*;
import java.io.File;import java.security.MessageDigest;import java.util.*;
class Core{
 static final long DAY=86400000L;static final String ABC="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
 static MediaPlayer mp;static volatile boolean live;
 static SharedPreferences p(Context c){return c.getSharedPreferences("ff",0);}
 static boolean active(Context c){return p(c).getLong("exp",0)>System.currentTimeMillis();}
 static byte[] sha(String s){try{return MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));}catch(Exception e){throw new RuntimeException(e);}}
 static boolean pin(String s){StringBuilder b=new StringBuilder();for(byte x:sha(s))b.append(String.format("%02x",x));return b.toString().equals("2d116deb152005d99d86417db7691396f9fdc2ccdb972c9d85319c1999691faa");}
 static boolean use(Context c,String in,String pre){
  String k=in.trim().toUpperCase();if(!k.matches(pre+"(-[A-Z2-9]{4}){4}"))return false;
  String b=k.substring(pre.length()).replace("-","");String a=b.substring(0,8);byte[] d=sha("4acba666ad6a00a9ee9e0d4eac599f8b"+pre+"-"+a);
  for(int i=0;i<8;i++)if(b.charAt(8+i)!=ABC.charAt((d[i]&255)%32))return false;
  long m=0;for(int i=0;i<5;i++)m=m*32+ABC.indexOf(a.charAt(i));
  long age=System.currentTimeMillis()-(1767225600000L+m*60000);
  Set<String> used=new HashSet<>(p(c).getStringSet("used",new HashSet<>()));
  if(age<-600000||age>DAY||!used.add(k))return false;
  long from=Math.max(System.currentTimeMillis(),p(c).getLong("exp",0));
  p(c).edit().putStringSet("used",used).putLong("exp",from+DAY).apply();return true;}
 static void stop(){live=false;if(mp!=null){mp.release();mp=null;}}
 static void play(File f){stop();try{mp=new MediaPlayer();mp.setDataSource(f.getPath());mp.prepare();mp.start();}catch(Exception e){stop();}}
 static File dir(Context c){File d=new File(c.getFilesDir(),"v");d.mkdirs();return d;}
 static void live(float pitch){stop();live=true;new Thread(()->{
  int r=44100,n=Math.max(AudioRecord.getMinBufferSize(r,16,2),4096);AudioRecord in=null;AudioTrack out=null;
  try{in=new AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION,r,16,2,n*2);
   out=new AudioTrack(3,r,4,2,n*2,1);out.setPlaybackParams(new PlaybackParams().setPitch(pitch));
   in.startRecording();out.play();byte[] b=new byte[n];
   while(live){int k=in.read(b,0,n);if(k>0)out.write(b,0,k);}
  }catch(Exception e){live=false;}
  if(in!=null)in.release();if(out!=null)out.release();}).start();}
 static Button btn(LinearLayout l,String t,int a,int b,Runnable r){Button x=new Button(l.getContext());x.setText(t);x.setAllCaps(false);x.setTextColor(-1);
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{a,b});g.setCornerRadius(40);x.setBackground(g);x.setOnClickListener(v->r.run());
  LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,-2);q.setMargins(8,10,8,10);l.addView(x,q);return x;}
 static void voices(LinearLayout l){for(File f:dir(l.getContext()).listFiles())btn(l,"▶ "+f.getName(),0xff9b5cff,0xff22d3ee,()->play(f));}
 static void changer(LinearLayout l){
  btn(l,"🎙 Live: মোটা ভয়েস",0xff14c78a,0xff22e5ff,()->live(0.7f));
  btn(l,"🎙 Live: চিকন ভয়েস",0xff14c78a,0xff22e5ff,()->live(1.6f));
  btn(l,"⏹ ভয়েস অফ / সব থামাও",0xffff3b5c,0xffb3173a,Core::stop);}
}
