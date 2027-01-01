package cc.local.screentimeout;
import android.app.Activity;
import android.os.Bundle;
import android.provider.Settings;
import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
public class Main extends Activity {
 static final int green=0xff12433e,ink=0xff173531,white=0xffffffff,mint=0xffbaf3cf,gray=0xff496761;
 static final String KEY=Settings.System.SCREEN_OFF_TIMEOUT;
 TextView current,note,grant,countdown; EditText hours,minutes;
 final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 final Runnable tick=this::updateCountdown;
 long nextRead;
 void restartTimer(){
  timer.removeCallbacks(tick);
  refresh();
  nextRead=android.os.SystemClock.uptimeMillis()+3000;
  updateCountdown();
 }
 void updateCountdown(){
  long left=nextRead-android.os.SystemClock.uptimeMillis();
  if(left<=0){restartTimer();return;}
  long seconds=(left+999)/1000;
  countdown.setText(seconds+" 秒后刷新");
  timer.postAtTime(tick,nextRead-(seconds-1)*1000);
 }
 int[] times={10,30,60,300,600,1200,1440,6000,35760};
 TextView[] buttons=new TextView[times.length]; int requested=-1;
 int dp(int i){return Math.round(i*getResources().getDisplayMetrics().density);}
 LinearLayout box(LinearLayout p,boolean horizontal){LinearLayout v=new LinearLayout(this);v.setOrientation(horizontal?0:1);if(p!=null)p.addView(v,-1,-2);return v;}
 void bg(View v,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));v.setBackground(d);}
 TextView text(LinearLayout p,String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(6),0,dp(6));if(size>=18)t.setTypeface(null,1);p.addView(t,-1,-2);return t;}
 void cell(LinearLayout p,View v){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(0,-2,1);l.setMargins(dp(3),dp(4),dp(3),dp(4));p.addView(v,l);v.setMinimumHeight(dp(52));v.setPadding(dp(3),dp(10),dp(3),dp(10));}
 TextView btn(LinearLayout p,String s,int c,View.OnClickListener action){TextView t=new TextView(this);cell(p,t);t.setText(s);t.setTextColor(c==green?white:ink);t.setTextSize(16);t.setGravity(Gravity.CENTER);bg(t,c,15);t.setOnClickListener(action);t.setFocusable(true);return t;}
 EditText field(LinearLayout p,String hint){EditText e=new EditText(this);cell(p,e);e.setHint(hint);e.setHintTextColor(gray);e.setTextColor(ink);e.setGravity(Gravity.CENTER);e.setInputType(InputType.TYPE_CLASS_NUMBER);bg(e,white,15);return e;}
 public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xffeff5f2);scroll.setFitsSystemWindows(true);setContentView(scroll);
 LinearLayout root=box(null,false);scroll.addView(root,-1,-2);root.setPadding(dp(17),dp(20),dp(17),dp(28));
 text(root,"熄屏时间",26,ink);text(root,"停止操作后，屏幕保持点亮的时间",14,gray);
 LinearLayout card=box(root,false);bg(card,green,23);card.setPadding(dp(18),dp(14),dp(18),dp(14));
  LinearLayout header=box(card,true);
  text(header,"当前熄屏时间",14,mint).setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
  countdown=text(header,"",14,mint);
  countdown.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
  current=text(card,"",30,white);note=text(card,"",14,white);
 grant=btn(box(root,true),"允许修改系统设置  ›",mint,v->permission());
 text(root,"快捷设置",19,ink);LinearLayout row=null;
 for(int i=0;i<times.length;i++){if(i%3==0)row=box(root,true);final int ms=times[i]*60000;buttons[i]=btn(row,Duration.label(ms),white,v->apply(ms));}
 text(root,"自定义时长",19,ink);row=box(root,true);hours=field(row,"小时");minutes=field(row,"分钟");btn(row,"应用",green,v->{try{apply(Duration.parse(hours.getText().toString(),minutes.getText().toString()));}catch(IllegalArgumentException ex){toast("请输入 1 分钟至 596 小时 31 分钟");}});
 text(root,"最多 596 小时 31 分钟。选择 10 分钟可恢复本机原设置。",14,gray);
 text(root,"设置对全机生效，退出应用后仍保留。长时间亮屏会耗电并增加烧屏风险，离开时请按电源键锁屏。",14,gray);
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void permission(){try{startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+getPackageName())));}catch(Exception e){try{startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS));}catch(Exception ex){toast("请在特殊应用权限中允许修改系统设置");}}}
 protected void onResume(){super.onResume();restartTimer();}
 protected void onPause(){timer.removeCallbacks(tick);super.onPause();}
 void refresh(){boolean ok=Settings.System.canWrite(this);grant.setVisibility(ok?View.GONE:View.VISIBLE);int val=Settings.System.getInt(getContentResolver(),KEY,-1);current.setText(Duration.label(val));
 note.setText(!ok?"首次使用请授权，返回后再选时长":requested<0?"点击下方时长即可应用":requested==val?"已保存，系统设置回读一致":"系统值已变化，请检查省电或设备管理限制");
 for(int i=0;i<times.length;i++){boolean selected=val==times[i]*60000;bg(buttons[i],selected?mint:white,15);buttons[i].setSelected(selected);buttons[i].setTypeface(null,selected?1:0);}}
 void apply(int ms){if(!Settings.System.canWrite(this)){permission();return;}
 try{if(!Settings.System.putInt(getContentResolver(),KEY,ms)){toast("系统拒绝写入");return;}}catch(RuntimeException e){toast("写入失败，请检查系统权限");return;}
  requested=ms;restartTimer();toast("已提交设置，当前值为 "+current.getText());}
}
