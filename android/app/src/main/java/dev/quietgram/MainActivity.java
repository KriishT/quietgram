package dev.quietgram;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.Color;import android.provider.Settings;import android.view.*;import android.widget.*;
public final class MainActivity extends Activity {
    private android.content.SharedPreferences prefs; private TextView status;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable refresh=new Runnable(){public void run(){if(status!=null)status.setText((BlockerService.connected?"Accessibility connected":"Accessibility not connected")+"\nLast screen: "+BlockerService.lastSection+"\nExperimental detection — verify on your Instagram version.");handler.postDelayed(this,1000);}};
    public void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("quietgram",0);
        ScrollView scroll=new ScrollView(this);LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(48,64,48,40);layout.setBackgroundColor(Color.rgb(241,247,243));scroll.addView(layout);setContentView(scroll);
        TextView title=new TextView(this);title.setText("Quietgram");title.setTextSize(34);title.setTextColor(Color.rgb(24,65,51));layout.addView(title);
        text(layout,"Keep the conversation. Skip the scroll.\nAndroid native Instagram blocker · test version",17);
        status=text(layout,"",14);
        toggle(layout,"Enable blocking","enabled",true);toggle(layout,"Messages only","messagesOnly",true);toggle(layout,"Block Reels","reels",true);toggle(layout,"Block Stories","stories",true);toggle(layout,"Block Explore","explore",true);toggle(layout,"Block home feed","feed",true);
        text(layout,"Messages-only overrides individual switches and blocks unrecognized Instagram screens. Turn it off to test individual sections. Authentication screens are allowed when recognized.",14);
        button(layout,"Enable accessibility service",v->new AlertDialog.Builder(this).setTitle("Permission disclosure").setMessage("Quietgram needs access to Instagram screen structure to recognize restricted sections and show a blocking screen. Android grants broad accessibility access; this implementation inspects only Instagram, never stores message text, has no Internet permission, and sends nothing off your phone. You can disable it in Settings at any time.").setNegativeButton("Cancel",null).setPositiveButton("Open Settings",(d,w)->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))).show());
        button(layout,"Open Instagram",v->{Intent i=getPackageManager().getLaunchIntentForPackage("com.instagram.android");if(i!=null)startActivity(i);else Toast.makeText(this,"Install Instagram first",Toast.LENGTH_LONG).show();});
        text(layout,"If a screen is misidentified, pause blocking here or disable the service in Android Settings. Instagram Lite, cloned apps, and browser Instagram are outside this native blocker. No screen broadcast, account login, analytics, or server required.",14);
    }
    private void toggle(LinearLayout l,String label,String key,boolean value){Switch s=new Switch(this);s.setText(label);s.setTextSize(17);s.setPadding(0,20,0,20);s.setChecked(prefs.getBoolean(key,value));s.setOnCheckedChangeListener((b,checked)->prefs.edit().putBoolean(key,checked).apply());l.addView(s);}
    private TextView text(LinearLayout l,String value,int size){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setPadding(0,16,0,16);l.addView(t);return t;}
    private void button(LinearLayout l,String label,View.OnClickListener listener){Button b=new Button(this);b.setText(label);b.setOnClickListener(listener);l.addView(b);}
    protected void onResume(){super.onResume();handler.post(refresh);}protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
