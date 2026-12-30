package com.ffvoice;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;
public class Overlay extends Service{
 WindowManager wm;LinearLayout box;ScrollView menu;Handler h=new Handler();
 Runnable tick=new Runnable(){public void run(){if(!S.ok(Overlay.this))stopSelf();else h.postDelayed(this,3000);}};
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("o","Overlay",2));
  startForeground(1,new Notification.Builder(this,"o").setContentTitle("FF VOICE চালু আছে").setSmallIcon(android.R.drawable.ic_btn_speak_now).build());
  wm=getSystemService(WindowManager.class);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(650,-2,2038,8,-3);p.gravity=51;p.y=200;
  box=new LinearLayout(this);box.setOrientation(1);
  LinearLayout m=new LinearLayout(this);m.setOrientation(1);m.setPadding(20,10,20,10);
  menu=new ScrollView(this);menu.setBackgroundColor(0xee0a0f2e);
  Button bubble=S.btn(this,box,"👑 FF",0xff9b5cff,0xff22d3ee,()->{});
  final float[] t=new float[4];
  bubble.setOnTouchListener((v,e)->{
   if(e.getAction()==0){t[0]=e.getRawX();t[1]=e.getRawY();t[2]=p.x;t[3]=p.y;}
   else if(e.getAction()==2){p.x=(int)(t[2]+e.getRawX()-t[0]);p.y=(int)(t[3]+e.getRawY()-t[1]);wm.updateViewLayout(box,p);}
   else if(e.getAction()==1&&Math.abs(e.getRawX()-t[0])+Math.abs(e.getRawY()-t[1])<20){
    boolean open=menu.getVisibility()==8;if(open){m.removeAllViews();fill(m);}menu.setVisibility(open?0:8);}
   return true;});
  menu.addView(m);menu.setVisibility(8);box.addView(menu,-1,700);wm.addView(box,p);h.post(tick);
 }
 void fill(LinearLayout m){
  S.btn(this,m,"➖ মেনু বন্ধ",0xff1e2a78,0xff1e2a78,()->menu.setVisibility(8));
  S.btn(this,m,"✖ অ্যাপ বন্ধ",0xffff3b5c,0xffb5173a,()->{ActivityManager a=getSystemService(ActivityManager.class);for(ActivityManager.AppTask k:a.getAppTasks())k.finishAndRemoveTask();stopSelf();});
  S.btn(this,m,"⏹ ভয়েস অফ",0xfff59e0b,0xffec4899,S::stop);
  S.voices(this,m);
 }
 public void onDestroy(){S.stop();h.removeCallbacks(tick);if(box!=null)wm.removeView(box);}
}
