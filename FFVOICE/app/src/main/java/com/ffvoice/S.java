package com.ffvoice;
import android.content.*;import android.graphics.drawable.*;import android.media.*;import android.net.Uri;import android.widget.*;import android.view.*;import java.util.*;
class S{
 static MediaPlayer mp;
 static SharedPreferences p(Context c){return c.getSharedPreferences("s",0);}
 static boolean ok(Context c){return p(c).getLong("exp",0)>System.currentTimeMillis();}
 static String site(Context c){return p(c).getString("site","https://ffvoicekey.auraffx.bond");}
 static void stop(){if(mp!=null){mp.release();mp=null;}}
 static void play(Context c,String u){stop();mp=MediaPlayer.create(c,Uri.parse(u));if(mp!=null)mp.start();else Toast.makeText(c,"ফাইল চালানো গেল না",0).show();}
 static Button btn(Context c,LinearLayout l,String t,int a,int b,Runnable r){
  Button v=new Button(c);v.setText(t);v.setTextColor(-1);v.setAllCaps(false);
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{a,b});g.setCornerRadius(36);v.setBackground(g);
  LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,-2);q.setMargins(0,10,0,10);l.addView(v,q);v.setOnClickListener(x->r.run());return v;}
 static void voices(Context c,LinearLayout l){
  for(String s:p(c).getStringSet("v",new HashSet<>())){String[] a=s.split("\\|",2);btn(c,l,"▶ "+a[1],0xff9b5cff,0xff22d3ee,()->play(c,a[0]));}}
}
