package com.ffvoice;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;
public class FloatService extends Service{
 LinearLayout box;WindowManager wm;Handler h=new Handler();
 Runnable tick=new Runnable(){public void run(){if(!Core.active(FloatService.this))stopSelf();else h.postDelayed(this,5000);}};
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("f","FF VOICE",2));
  startForeground(1,new Notification.Builder(this,"f").setContentTitle("FF VOICE চালু আছে").setSmallIcon(android.R.drawable.ic_btn_speak_now).build());
  wm=getSystemService(WindowManager.class);box=new LinearLayout(this);box.setOrientation(1);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(600,-2,2038,8,-3);
  Button bubble=Core.btn(box,"👑 FF",0xff22e5ff,0xff9b5cff,()->{});
  LinearLayout menu=new LinearLayout(this);menu.setOrientation(1);menu.setBackgroundColor(0xee0a0f33);menu.setVisibility(8);
  bubble.setOnClickListener(v->menu.setVisibility(menu.getVisibility()==0?8:0));
  bubble.setOnTouchListener(new View.OnTouchListener(){float x,y;int sx,sy;public boolean onTouch(View v,MotionEvent e){
   if(e.getAction()==0){x=e.getRawX();y=e.getRawY();sx=p.x;sy=p.y;return false;}
   if(e.getAction()==2&&Math.hypot(e.getRawX()-x,e.getRawY()-y)>20){p.x=sx+(int)(e.getRawX()-x);p.y=sy+(int)(e.getRawY()-y);wm.updateViewLayout(box,p);return true;}return false;}});
  Core.btn(menu,"✖ Close 1: অ্যাপ অফ",0xffff3b5c,0xffb3173a,()->{Core.stop();stopSelf();for(ActivityManager.AppTask t:getSystemService(ActivityManager.class).getAppTasks())t.finishAndRemoveTask();});
  Core.btn(menu,"➖ Close 2: মেনু অফ",0xff1b2a6b,0xff1b2a6b,()->menu.setVisibility(8));
  Core.changer(menu);Core.voices(menu);
  ScrollView s=new ScrollView(this);s.addView(menu);box.addView(s,new LinearLayout.LayoutParams(-1,-2));
  wm.addView(box,p);h.post(tick);}
 public void onDestroy(){h.removeCallbacks(tick);Core.stop();if(box!=null)wm.removeView(box);super.onDestroy();}
}
