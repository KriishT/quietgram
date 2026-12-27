package dev.quietgram;
import android.accessibilityservice.*;import android.content.*;import android.graphics.Color;import android.os.*;import android.view.*;import android.view.accessibility.*;import android.widget.*;import java.util.*;
public final class BlockerService extends AccessibilityService {
    public static volatile boolean connected=false;public static volatile String lastSection="Not inspected yet";
    private final Handler handler=new Handler(Looper.getMainLooper());private WindowManager manager;private View shield;private android.content.SharedPreferences prefs;
    private final Runnable inspectTask=this::inspect;
    private final android.content.SharedPreferences.OnSharedPreferenceChangeListener changed=(p,k)->{hide();handler.removeCallbacks(inspectTask);handler.postDelayed(inspectTask,100);};
    protected void onServiceConnected(){connected=true;manager=(WindowManager)getSystemService(WINDOW_SERVICE);prefs=getSharedPreferences("quietgram",0);prefs.registerOnSharedPreferenceChangeListener(changed);}
    public void onAccessibilityEvent(AccessibilityEvent e){
        if(prefs==null)return;
        CharSequence pkg=e.getPackageName();
        if(pkg!=null && !"com.instagram.android".contentEquals(pkg) && !getPackageName().contentEquals(pkg)){
            if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)hide();return;
        }
        if(pkg!=null && getPackageName().contentEquals(pkg))return;
        handler.removeCallbacks(inspectTask);handler.postDelayed(inspectTask,150);
    }
    private AccessibilityNodeInfo instagramRoot(){
        for(AccessibilityWindowInfo window:getWindows()){if(window.getType()!=AccessibilityWindowInfo.TYPE_APPLICATION || (!window.isActive() && !window.isFocused()))continue;AccessibilityNodeInfo root=window.getRoot();if(root!=null && "com.instagram.android".contentEquals(root.getPackageName()))return root;}
        AccessibilityNodeInfo root=getRootInActiveWindow();return root!=null && "com.instagram.android".contentEquals(root.getPackageName())?root:null;
    }
    private void inspect(){
        if(!prefs.getBoolean("enabled",true)){hide();return;}
        AccessibilityNodeInfo root=instagramRoot();if(root==null){hide();return;}
        Set<String> ids=new HashSet<>(),selected=new HashSet<>();ArrayDeque<AccessibilityNodeInfo> q=new ArrayDeque<>();q.add(root);int visited=0;
        while(!q.isEmpty() && visited++<1200){AccessibilityNodeInfo n=q.remove();if(n.isVisibleToUser()){
            String id=n.getViewIdResourceName();if(id!=null)ids.add(id.toLowerCase(Locale.ROOT));
            if(n.isSelected() && n.getContentDescription()!=null){String label=n.getContentDescription().toString().toLowerCase(Locale.ROOT);if(Arrays.asList("reels","home","explore","search and explore").contains(label))selected.add(label);}
            for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo child=n.getChild(i);if(child!=null)q.add(child);}
        }}
        String section=Rules.section(ids,selected);lastSection=section;
        boolean block=Rules.blocked(section,true,prefs.getBoolean("messagesOnly",true),prefs.getBoolean("reels",true),prefs.getBoolean("stories",true),prefs.getBoolean("explore",true),prefs.getBoolean("feed",true));
        if(block)show(section);else hide();
    }
    private void show(String section){if(shield!=null)return;
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER);box.setPadding(48,64,48,48);box.setBackgroundColor(Color.rgb(17,45,37));
        TextView t=new TextView(this);t.setText("Quietgram\n\n"+(section.equals("unknown")?"Messages-only mode":"This section is blocked")+"\n\nTake the conversation back to your inbox.");t.setTextSize(24);t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);box.addView(t);
        addButton(box,"Go back",v->{hide();performGlobalAction(GLOBAL_ACTION_BACK);handler.postDelayed(inspectTask,700);});
        addButton(box,"Open messages",v->{hide();if(!clickInbox()){Intent i=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.instagram.com/direct/inbox/"));i.setPackage("com.instagram.android");i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);try{startActivity(i);}catch(ActivityNotFoundException ex){performGlobalAction(GLOBAL_ACTION_BACK);}}handler.postDelayed(inspectTask,900);});
        addButton(box,"Quietgram settings",v->{hide();Intent i=new Intent(this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);});
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.OPAQUE);
        try{manager.addView(box,p);shield=box;}catch(RuntimeException ex){lastSection="Overlay unavailable; disable/re-enable service";}
    }
    private boolean clickInbox(){AccessibilityNodeInfo root=instagramRoot();if(root==null)return false;ArrayDeque<AccessibilityNodeInfo> q=new ArrayDeque<>();q.add(root);int count=0;
        while(!q.isEmpty() && count++<1200){AccessibilityNodeInfo n=q.remove();String id=n.getViewIdResourceName();CharSequence desc=n.getContentDescription();String label=desc==null?"":desc.toString().toLowerCase(Locale.ROOT);
            if(n.isVisibleToUser() && ((id!=null && (id.endsWith("action_bar_inbox_button") || id.endsWith("direct_tab"))) || label.equals("direct") || label.equals("messages") || label.equals("messenger"))){AccessibilityNodeInfo target=n;for(int i=0;i<4 && target!=null;i++,target=target.getParent())if(target.isClickable() && target.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;}
            for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null)q.add(c);}
        }return false;
    }
    private void addButton(LinearLayout box,String label,View.OnClickListener click){Button b=new Button(this);b.setText(label);b.setOnClickListener(click);box.addView(b);}
    private void hide(){if(shield!=null){try{manager.removeView(shield);}catch(RuntimeException ignored){}shield=null;}}
    public void onInterrupt(){hide();}public void onDestroy(){connected=false;handler.removeCallbacksAndMessages(null);hide();if(prefs!=null)prefs.unregisterOnSharedPreferenceChangeListener(changed);super.onDestroy();}
}
