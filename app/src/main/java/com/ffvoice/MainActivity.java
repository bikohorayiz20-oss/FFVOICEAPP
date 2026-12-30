package com.ffvoice;
import android.app.*;import android.content.*;import android.database.Cursor;import android.net.Uri;import android.os.*;import android.provider.*;import android.speech.tts.*;import android.text.InputType;import android.widget.*;
import java.io.*;import java.nio.file.*;import java.util.*;
public class MainActivity extends Activity{
 LinearLayout l;TextToSpeech tts;Voice voice;boolean home;Handler h=new Handler();
 Runnable tick=new Runnable(){public void run(){if(home&&!Core.active(MainActivity.this)){Core.stop();stopService(new Intent(MainActivity.this,FloatService.class));draw();}h.postDelayed(this,5000);}};
 public void onCreate(Bundle b){super.onCreate(b);tts=new TextToSpeech(this,s->{});requestPermissions(new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"},1);}
 protected void onResume(){super.onResume();draw();h.removeCallbacks(tick);h.post(tick);}
 EditText field(String t){EditText e=new EditText(this);e.setHint(t);e.setTextColor(-1);e.setHintTextColor(0xff8899cc);l.addView(e);return e;}
 void toast(String s){Toast.makeText(this,s,1).show();}
 void get(){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(Core.p(this).getString("url","https://ffvoicekey.auraffx.bond/"))));}catch(Exception e){toast("লিংক খোলা যায়নি");}}
 void redeem(){EditText e=field("🎟 Redeem code এখানে বসাও");Core.btn(l,"রিডিম",0xff14c78a,0xff22e5ff,()->{if(Core.use(this,e.getText().toString(),"RC")){toast("১ দিন যোগ হলো");draw();}else toast("ভুল, পুরনো বা ব্যবহার করা কোড");});
  Core.btn(l,"🎁 ফ্রী রিডিম কোড",0xff14c78a,0xff22e5ff,this::get);}
 void draw(){
  l=new LinearLayout(this);l.setOrientation(1);l.setPadding(30,60,30,60);ScrollView s=new ScrollView(this);s.setBackgroundColor(0xff0a0f33);s.addView(l);setContentView(s);
  home=Core.active(this);TextView t=new TextView(this);t.setText("👑 FF VOICE");t.setTextSize(24);t.setTextColor(0xff22e5ff);l.addView(t);
  if(!home){EditText k=field("🔑 Login key");Core.btn(l,"Login করুন",0xff22e5ff,0xff9b5cff,()->{if(Core.use(this,k.getText().toString(),"KEY"))draw();else toast("ভুল, পুরনো বা ব্যবহার করা key");});
   Core.btn(l,"Get free key",0xfff59e0b,0xffec4899,this::get);redeem();}
  else{long m=(Core.p(this).getLong("exp",0)-System.currentTimeMillis())/60000;TextView i=new TextView(this);i.setText("⏳ বাকি "+m/60+" ঘণ্টা "+m%60+" মিনিট");i.setTextColor(0xff8899cc);l.addView(i);
   Core.btn(l,"⏳ মেয়াদ বাড়ান",0xff22e5ff,0xff9b5cff,this::get);redeem();
   Core.btn(l,"🎮 ওভারলে চালু করো",0xff14c78a,0xff22e5ff,()->{if(!Settings.canDrawOverlays(this))startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));else startForegroundService(new Intent(this,FloatService.class));});
   Core.changer(l);EditText x=field("এখানে লিখো...");
   Core.btn(l,"🗣 ভয়েস সিলেক্ট",0xff1b2a6b,0xff1b2a6b,()->{List<Voice> v=new ArrayList<>();if(tts.getVoices()!=null)for(Voice q:tts.getVoices())if(q.getLocale().getLanguage().equals("bn"))v.add(q);
    String[] n=new String[v.size()];for(int j=0;j<n.length;j++)n[j]=v.get(j).getName();new AlertDialog.Builder(this).setTitle("ভয়েস").setItems(n,(d,j)->voice=v.get(j)).show();});
   Core.btn(l,"► সেন্ড",0xff14c78a,0xff22e5ff,()->{say();tts.speak(x.getText(),0,null,"s");});
   Core.btn(l,"💾 কার্ডে সেভ",0xff9b5cff,0xff5b3bff,()->{say();tts.synthesizeToFile(x.getText(),null,new File(Core.dir(this),"tts_"+System.currentTimeMillis()+".wav"),"f");toast("সেভ হচ্ছে");h.postDelayed(this::draw,3000);});
   Core.btn(l,"➕ গ্যালারি থেকে ভয়েস যোগ",0xff22e5ff,0xff9b5cff,()->startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"audio/*","video/*"}).putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true),2));
   Core.voices(l);}
  Core.btn(l,"⚙ PIN",0xff1b2a6b,0xff1b2a6b,this::askPin);}
 void say(){if(voice!=null)tts.setVoice(voice);else tts.setLanguage(new Locale("bn","BD"));}
 void askPin(){EditText e=new EditText(this);e.setHint("PIN");e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  new AlertDialog.Builder(this).setTitle("PIN").setView(e).setPositiveButton("OK",(d,w)->{if(!Core.pin(e.getText().toString())){toast("ভুল PIN");return;}
   EditText u=new EditText(this);u.setText(Core.p(this).getString("url","https://ffvoicekey.auraffx.bond/"));
   new AlertDialog.Builder(this).setTitle("Website link").setView(u).setPositiveButton("Save",(a,c)->{String s=u.getText().toString().trim();if(s.startsWith("https://"))Core.p(this).edit().putString("url",s).apply();else toast("https:// লিংক দাও");}).show();}).show();}
 protected void onActivityResult(int q,int r,Intent d){if(r!=RESULT_OK||d==null)return;ClipData c=d.getClipData();int n=c==null?1:c.getItemCount();
  for(int i=0;i<n;i++){Uri u=c==null?d.getData():c.getItemAt(i).getUri();String name="voice_"+System.currentTimeMillis()+"_"+i;
   try(Cursor cu=getContentResolver().query(u,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){if(cu!=null&&cu.moveToFirst())name=cu.getString(0).replace('/','_');}
   try(InputStream in=getContentResolver().openInputStream(u)){Files.copy(in,new File(Core.dir(this),name).toPath(),StandardCopyOption.REPLACE_EXISTING);}catch(Exception e){toast("যোগ হয়নি");}}}
}
