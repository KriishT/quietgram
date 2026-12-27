package dev.quietgram;

import java.util.Locale;
import java.util.Set;

/** Screen structure only. Never classify a screen from message text or a preview alone. */
public final class Rules {
    private Rules() {}

    public static String section(Set<String> ids, Set<String> selectedSections) {
        if (hasScreen(ids, "login_username", "login_password", "login_button", "two_factor", "challenge_container")) return "account";
        // An embedded Reel / Story and stale navigation can coexist with a conversation.
        // Preserve the conversation rather than treating its media previews as fullscreen viewers.
        if (selectedSections.contains("messages") || hasScreen(ids,
                "direct_thread", "direct_inbox", "direct_compose", "direct_recipient",
                "message_composer", "row_thread_composer", "direct_text_input",
                "direct_write_message", "inbox_recycler_view", "thread_list_recycler_view", "thread_message")) return "messages";
        // Story viewers can retain a stale selected Reels tab underneath.
        if (hasScreen(ids, "reel_viewer_root", "story_viewer_root")) return "stories";
        if (selectedSections.contains("reels") || hasScreen(ids,
                "clips_viewer_view_pager", "clips_view_pager", "clips_viewer_container")) return "reels";
        if (selectedSections.contains("explore") || hasScreen(ids,
                "explore_grid", "explore_popular", "explore_recycler")) return "explore";
        if (selectedSections.contains("feed") || hasScreen(ids,
                "main_feed", "feed_list", "feed_recycler")) return "feed";
        return "unknown";
    }

    /** Only a selected navigation control counts; an unselected Reels button is not a Reel. */
    public static String navigationSection(String resourceId) {
        String id = localId(resourceId);
        return switch (id) {
            case "direct_tab", "inbox_tab", "messages_tab" -> "messages";
            case "clips_tab", "reels_tab", "tab_reels" -> "reels";
            case "search_tab", "explore_tab", "tab_search" -> "explore";
            case "feed_tab", "home_tab", "tab_home" -> "feed";
            default -> "";
        };
    }


    public static boolean requiresLargeBounds(String resourceId) {
        String id = localId(resourceId);
        return id.startsWith("clips_viewer") || id.startsWith("clips_view_pager")
                || id.startsWith("reel_viewer_root") || id.startsWith("story_viewer_root")
                || id.startsWith("main_feed") || id.startsWith("feed_list") || id.startsWith("feed_recycler")
                || id.startsWith("explore_grid") || id.startsWith("explore_popular") || id.startsWith("explore_recycler");
    }

    /** Drop zero-width/preloaded/offscreen viewers even when accessibility says visible. */
    public static boolean usableBounds(int left, int top, int right, int bottom,
                                       int viewLeft, int viewTop, int viewRight, int viewBottom,
                                       boolean requireLarge) {
        long width = Math.max(0L, (long) Math.min(right, viewRight) - Math.max(left, viewLeft));
        long height = Math.max(0L, (long) Math.min(bottom, viewBottom) - Math.max(top, viewTop));
        long viewport = Math.max(0L, (long) viewRight - viewLeft) * Math.max(0L, (long) viewBottom - viewTop);
        if (width == 0 || height == 0 || viewport == 0) return false;
        return !requireLarge || width * height >= viewport * 0.4;
    }

    private static String localId(String id) {
        if (id == null) return "";
        int colon = id.lastIndexOf('/');
        return id.substring(colon + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean hasScreen(Set<String> ids, String... patterns) {
        for (String raw : ids) {
            String id = localId(raw);
            // A navigation icon, action button or unread badge is not a screen container.
            if (id.matches(".*(?:^|_)(?:button|icon|badge|tab)(?:_|$).*")) continue;
            for (String p : patterns) if (id.equals(p) || id.startsWith(p + "_")) return true;
        }
        return false;
    }

    public static boolean blocked(String section, boolean enabled, boolean messagesOnly,
                                  boolean reels, boolean stories, boolean explore, boolean feed) {
        if (!enabled) return false;
        // Unknown layouts, keyboard transitions, login and DMs must never cause a block.
        return switch (section) {
            case "reels" -> messagesOnly || reels;
            case "stories" -> messagesOnly || stories;
            case "explore" -> messagesOnly || explore;
            case "feed" -> messagesOnly || feed;
            default -> false;
        };
    }
}
