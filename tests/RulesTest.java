import dev.quietgram.Rules;
import dev.quietgram.BlockingGate;
import java.util.*;

public class RulesTest {
    static int assertions;
    static void eq(Object actual, Object expected) {
        assertions++;
        if (!actual.equals(expected)) throw new AssertionError(actual + " != " + expected);
    }
    static Set<String> ids(String... values) { return new HashSet<>(Arrays.asList(values)); }
    static String screen(String... values) { return Rules.section(ids(values), ids()); }
    public static void main(String[] args) {
        eq(screen("com.instagram.android:id/tab_reels"), "unknown");
        eq(screen("com.instagram.android:id/clips_video"), "unknown");
        eq(screen("com.instagram.android:id/direct_inbox_button"), "unknown");
        eq(screen("com.instagram.android:id/clips_viewer_view_pager"), "reels");
        eq(screen("com.instagram.android:id/reel_viewer_root"), "stories");
        eq(screen("com.instagram.android:id/direct_thread_recycler"), "messages");
        eq(screen("com.instagram.android:id/direct_inbox_recycler_view"), "messages");
        eq(screen("com.instagram.android:id/row_thread_composer_edittext"), "messages");
        // Regression: chat previews and stale selected navigation must not block a conversation.
        eq(screen("com.instagram.android:id/direct_thread_recycler", "com.instagram.android:id/clips_video", "com.instagram.android:id/reel_viewer_root"), "messages");
        eq(screen("com.instagram.android:id/direct_thread_recycler", "com.instagram.android:id/clips_viewer_view_pager"), "messages");
        eq(Rules.section(ids("direct_thread_recycler"), ids("feed", "reels")), "messages");
        eq(Rules.section(ids("main_feed"), ids("messages")), "messages");
        eq(screen("login_username", "main_feed"), "account");
        eq(Rules.navigationSection("com.instagram.android:id/clips_tab"), "reels");
        eq(Rules.navigationSection("com.instagram.android:id/direct_tab"), "messages");
        eq(Rules.navigationSection(null), "");
        eq(Rules.section(ids(), ids("feed")), "feed");
        eq(Rules.section(ids(), ids("explore")), "explore");
        // All preference combinations preserve chats, unknown layouts and authentication.
        for (int mask = 0; mask < 64; mask++) {
            boolean enabled = (mask & 1) != 0, mode = (mask & 2) != 0;
            boolean reels = (mask & 4) != 0, stories = (mask & 8) != 0;
            boolean explore = (mask & 16) != 0, feed = (mask & 32) != 0;
            for (String safe : new String[]{"messages", "unknown", "account"})
                eq(Rules.blocked(safe, enabled, mode, reels, stories, explore, feed), false);
            eq(Rules.blocked("reels", enabled, mode, reels, stories, explore, feed), enabled && (mode || reels));
            eq(Rules.blocked("stories", enabled, mode, reels, stories, explore, feed), enabled && (mode || stories));
            eq(Rules.blocked("explore", enabled, mode, reels, stories, explore, feed), enabled && (mode || explore));
            eq(Rules.blocked("feed", enabled, mode, reels, stories, explore, feed), enabled && (mode || feed));
        }
        eq(Rules.section(ids("reel_viewer_root", "clips_viewer_view_pager"), ids("reels")), "stories");
        eq(screen("clips_viewer_preview"), "unknown");
        eq(Rules.usableBounds(1440, 127, 1440, 3064, 0, 127, 1440, 3064, true), false);
        eq(Rules.usableBounds(1440, 127, 2880, 3064, 0, 127, 1440, 3064, true), false);
        eq(Rules.usableBounds(0, 127, 1440, 3064, 0, 127, 1440, 3064, true), true);
        eq(Rules.usableBounds(0, 127, 300, 400, 0, 127, 1440, 3064, true), false);
        eq(Rules.usableBounds(0, 127, 300, 400, 0, 127, 1440, 3064, false), true);
        eq(Rules.requiresLargeBounds("com.instagram.android:id/clips_viewer_view_pager"), true);
        eq(Rules.requiresLargeBounds("com.instagram.android:id/row_thread_composer"), false);
        BlockingGate gate = new BlockingGate();
        eq(gate.observe("reels", true, 0), false);
        eq(gate.observe("reels", true, 100), false);
        eq(gate.observe("messages", false, 200), false);
        eq(gate.observe("reels", true, 500), false);
        eq(gate.observe("unknown", false, 800), false);
        eq(gate.observe("reels", true, 900), false);
        eq(gate.observe("reels", true, 1300), true);
        gate.dismiss(1400);
        eq(gate.observe("reels", true, 2000), false);
        eq(gate.observe("reels", true, 3399), false);
        eq(gate.observe("reels", true, 3400), false);
        eq(gate.observe("reels", true, 3800), true);
        gate.resetCandidate();
        eq(gate.observe("reels", true, 5000), false);
        eq(gate.observe("stories", true, 5300), false);
        eq(gate.observe("stories", true, 5700), true);
        System.out.println(assertions + " native assertions passed (synthetic layouts; physical device validation still required).");
    }
}
