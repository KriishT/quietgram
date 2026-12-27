import dev.quietgram.Rules;
import java.util.*;
public class RulesTest {
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 static Set<String> ids(String...values){return new HashSet<>(Arrays.asList(values));}
 public static void main(String[] args){
   eq(Rules.section(ids("com.instagram.android:id/tab_reels"),ids()),"unknown");
   eq(Rules.section(ids("com.instagram.android:id/clips_viewer_view_pager"),ids()),"reels");
   eq(Rules.section(ids("com.instagram.android:id/reel_viewer_root"),ids()),"stories");
   eq(Rules.section(ids("com.instagram.android:id/direct_thread_recycler"),ids("home")),"messages");
   eq(Rules.blocked("messages",true,true,true,true,true,true),false);
   eq(Rules.blocked("unknown",true,true,true,true,true,true),true);
   eq(Rules.blocked("unknown",true,false,true,true,true,true),false);
   eq(Rules.blocked("reels",false,true,true,true,true,true),false);
   eq(Rules.blocked("stories",true,false,true,false,true,true),false);
   eq(Rules.blocked("account",true,true,true,true,true,true),false);
   System.out.println("10 native routing assertions passed (synthetic identifiers, not device validation).");
 }
}
