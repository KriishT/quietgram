package dev.quietgram;
import java.util.*;
/** Pure rules: UI identifiers, not message text. Instagram identifiers are experimental. */
public final class Rules {
    public static String section(Set<String> ids, Set<String> selectedLabels) {
        if (has(ids,"clips_viewer","clips_video","clips_swipe_refresh","clips_view_pager") || selectedLabels.contains("reels")) return "reels";
        if (has(ids,"reel_viewer","story_viewer","reel_viewer_progress","reel_viewer_root")) return "stories";
        if (has(ids,"direct_thread","direct_inbox","direct_compose","direct_recipient","message_composer","row_thread_composer")) return "messages";
        if (has(ids,"login_username","login_password","login_button","two_factor","challenge_container")) return "account";
        if (has(ids,"explore_grid","explore_popular","explore_recycler") || selectedLabels.contains("search and explore") || selectedLabels.contains("explore")) return "explore";
        if (has(ids,"main_feed","feed_list","feed_recycler") || selectedLabels.contains("home")) return "feed";
        return "unknown";
    }
    private static boolean has(Set<String> ids,String... patterns) {
        for(String id:ids) for(String p:patterns) if(id.contains(p))return true;
        return false;
    }
    public static boolean blocked(String section, boolean enabled, boolean messagesOnly, boolean reels, boolean stories, boolean explore, boolean feed) {
        if(!enabled || section.equals("account"))return false;
        if(messagesOnly)return !section.equals("messages");
        return switch(section){case "reels"->reels;case "stories"->stories;case "explore"->explore;case "feed"->feed;default->false;};
    }
}
