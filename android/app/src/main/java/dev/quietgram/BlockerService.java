package dev.quietgram;

import android.accessibilityservice.AccessibilityService;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

public final class BlockerService extends AccessibilityService {
    private static final String INSTAGRAM = "com.instagram.android";
    public static volatile boolean connected;
    public static volatile String lastSection = "Not inspected yet";
    private static BlockerService instance;
    private static long pausedUntil;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BlockingGate gate = new BlockingGate();
    private WindowManager manager;
    private View shield;
    private boolean queued;
    private long scheduledAt;
    private SharedPreferences prefs;
    private final Runnable inspectTask = () -> { queued = false; inspect(); };
    private final SharedPreferences.OnSharedPreferenceChangeListener changed = (p, key) -> {
        hide();
        gate.dismiss(SystemClock.elapsedRealtime());
        schedule(200);
    };

    public static boolean temporarilyPaused() { return SystemClock.elapsedRealtime() < pausedUntil; }
    public static long pauseSecondsRemaining() { return Math.max(0, (pausedUntil - SystemClock.elapsedRealtime() + 999) / 1000); }
    public static void pauseForFiveMinutes() {
        pausedUntil = SystemClock.elapsedRealtime() + 300_000;
        if (instance != null) { instance.hide(); instance.gate.resetCandidate(); instance.schedule(300_000); }
    }
    public static void resumeProtection() {
        pausedUntil = 0;
        if (instance != null) {
            instance.hide();
            instance.gate.dismiss(SystemClock.elapsedRealtime());
            instance.handler.removeCallbacks(instance.inspectTask);
            instance.queued = false;
            instance.schedule(200);
        }
    }

    @Override protected void onServiceConnected() {
        instance = this;
        connected = true;
        manager = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("quietgram", MODE_PRIVATE);
        prefs.registerOnSharedPreferenceChangeListener(changed);
        schedule(200);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (prefs == null) return;
        String pkg = String.valueOf(event.getPackageName());
        if (getPackageName().equals(pkg)) return;
        if (!INSTAGRAM.equals(pkg) && !"null".equals(pkg)) { hide(); gate.resetCandidate(); return; }
        if (shield != null && event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            // A hardware Back / native navigation is a real transition. Give the destination time to settle.
            hide();
            gate.dismiss(SystemClock.elapsedRealtime());
        }
        // Do not perpetually defer inspection while Instagram emits frequent content events.
        schedule(140);
    }

    private void schedule(long delay) {
        long when = SystemClock.elapsedRealtime() + delay;
        if (!queued || when < scheduledAt) {
            handler.removeCallbacks(inspectTask);
            queued = true;
            scheduledAt = when;
            handler.postDelayed(inspectTask, delay);
        }
    }

    private AccessibilityNodeInfo instagramRoot() {
        // Only inspect the focused application, never a background Instagram window in split screen.
        for (AccessibilityWindowInfo window : getWindows()) {
            if (window.getType() != AccessibilityWindowInfo.TYPE_APPLICATION || !window.isFocused()) continue;
            AccessibilityNodeInfo root = window.getRoot();
            return root != null && INSTAGRAM.equals(String.valueOf(root.getPackageName())) ? root : null;
        }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        return root != null && INSTAGRAM.equals(String.valueOf(root.getPackageName())) ? root : null;
    }

    private void inspect() {
        if (prefs == null || !prefs.getBoolean("enabled", true)) { hide(); gate.resetCandidate(); return; }
        if (temporarilyPaused()) {
            hide(); gate.resetCandidate();
            schedule(Math.max(1, pausedUntil - SystemClock.elapsedRealtime()));
            return;
        }
        AccessibilityNodeInfo root;
        try { root = instagramRoot(); }
        catch (RuntimeException ex) { hide(); gate.resetCandidate(); lastSection = "Layout unavailable — left open"; return; }
        if (root == null) { hide(); gate.resetCandidate(); return; }
        if (shield != null) {
            // The shield changes accessibility visibility. Do not reclassify the occluded app,
            // remove the shield, and immediately create it again in a feedback loop.
            schedule(450);
            return;
        }

        Rect viewport = new Rect();
        root.getBoundsInScreen(viewport);
        Rect bounds = new Rect();
        Set<String> ids = new HashSet<>();
        Set<String> selected = new HashSet<>();
        ArrayDeque<AccessibilityNodeInfo> queue = new ArrayDeque<>();
        queue.add(root);
        int visited = 0;
        try {
            while (!queue.isEmpty() && visited++ < 1200) {
                AccessibilityNodeInfo node = queue.remove();
                // Traverse invisible wrappers too; collect markers only from visible nodes.
                if (node.isVisibleToUser()) {
                    String id = node.getViewIdResourceName();
                    node.getBoundsInScreen(bounds);
                    if (id != null && Rules.usableBounds(bounds.left, bounds.top, bounds.right, bounds.bottom,
                            viewport.left, viewport.top, viewport.right, viewport.bottom, Rules.requiresLargeBounds(id))) {
                        ids.add(id);
                        if (node.isSelected()) {
                            String section = Rules.navigationSection(id);
                            if (!section.isEmpty()) selected.add(section);
                        }
                    }
                }
                for (int i = 0; i < node.getChildCount(); i++) {
                    AccessibilityNodeInfo child = node.getChild(i);
                    if (child != null) queue.add(child);
                }
            }
        } catch (RuntimeException ex) {
            gate.resetCandidate();
            lastSection = "Changing layout — left open";
            return;
        }
        // Never decide from a truncated tree: a DM marker could be in the unvisited portion.
        if (!queue.isEmpty()) {
            gate.resetCandidate();
            lastSection = "Incomplete layout — left open";
            return;
        }
        String section = Rules.section(ids, selected);
        lastSection = section.equals("unknown") ? "Unrecognized — left open" : section;
        boolean blocked = Rules.blocked(section, true, prefs.getBoolean("messagesOnly", true),
                prefs.getBoolean("reels", true), prefs.getBoolean("stories", true),
                prefs.getBoolean("explore", true), prefs.getBoolean("feed", true));
        if (gate.observe(section, blocked, SystemClock.elapsedRealtime())) show(section);
        else if (blocked) schedule(BlockingGate.STABLE_MS + 30);
    }

    private void show(String section) {
        if (shield != null) return;
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.BG);
        LinearLayout page = Ui.column(this);
        page.setGravity(Gravity.CENTER);
        page.setPadding(Ui.dp(this, 26), Ui.dp(this, 56), Ui.dp(this, 26), Ui.dp(this, 44));
        TextView wordmark = Ui.text(this, "QUIETGRAM", 12, Ui.GREEN, true);
        wordmark.setGravity(Gravity.CENTER);
        page.addView(wordmark);
        Ui.gap(page, 22);
        TextView title = Ui.text(this, "A little space\nfrom the scroll.", 31, Ui.INK, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title);
        Ui.gap(page, 14);
        TextView explanation = Ui.text(this, sectionTitle(section) + " is paused by your settings.\nYour conversations are still yours to keep.", 15, Ui.MUTED, false);
        explanation.setGravity(Gravity.CENTER);
        page.addView(explanation);
        Ui.gap(page, 22);
        page.addView(Ui.button(this, "Back to what I was doing", true, v -> {
            dismissShield();
            performGlobalAction(GLOBAL_ACTION_BACK);
            schedule(BlockingGate.RETURN_GRACE_MS + 100);
        }));
        page.addView(Ui.button(this, "Open messages", false, v -> {
            dismissShield();
            if (!clickInbox()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.instagram.com/direct/inbox/"));
                intent.setPackage(INSTAGRAM);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try { startActivity(intent); }
                catch (ActivityNotFoundException ex) { performGlobalAction(GLOBAL_ACTION_BACK); }
            }
            schedule(BlockingGate.RETURN_GRACE_MS + 100);
        }));
        page.addView(Ui.button(this, "This is a chat · pause for 5 minutes", false, v -> pauseForFiveMinutes()));
        page.addView(Ui.button(this, "Change my boundaries", false, v -> {
            dismissShield();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }));
        Ui.gap(page, 18);
        TextView note = Ui.text(this, "Detected: " + section + " · Nothing recorded", 12, Ui.MUTED, false);
        note.setGravity(Gravity.CENTER);
        page.addView(note);
        scroll.addView(page);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(-1, -1,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, android.graphics.PixelFormat.OPAQUE);
        try { manager.addView(scroll, params); shield = scroll; schedule(450); }
        catch (RuntimeException ex) { lastSection = "Block screen unavailable — left open"; gate.dismiss(SystemClock.elapsedRealtime()); }
    }

    private String sectionTitle(String section) {
        return switch (section) { case "reels" -> "Reels"; case "stories" -> "Stories"; case "explore" -> "Explore"; default -> "The home feed"; };
    }

    private boolean clickInbox() {
        AccessibilityNodeInfo root = instagramRoot();
        if (root == null) return false;
        ArrayDeque<AccessibilityNodeInfo> queue = new ArrayDeque<>();
        queue.add(root);
        int visited = 0;
        while (!queue.isEmpty() && visited++ < 1200) {
            AccessibilityNodeInfo node = queue.remove();
            String id = node.getViewIdResourceName();
            if (node.isVisibleToUser() && id != null && (id.endsWith("/action_bar_inbox_button")
                    || id.endsWith("/direct_tab") || id.endsWith("/inbox_tab"))) {
                AccessibilityNodeInfo target = node;
                for (int i = 0; i < 4 && target != null; i++, target = target.getParent())
                    if (target.isClickable() && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
            }
            for (int i = 0; i < node.getChildCount(); i++) {
                AccessibilityNodeInfo child = node.getChild(i);
                if (child != null) queue.add(child);
            }
        }
        return false;
    }

    private void dismissShield() { hide(); gate.dismiss(SystemClock.elapsedRealtime()); }
    private void hide() {
        if (shield == null) return;
        try { manager.removeView(shield); }
        catch (RuntimeException ignored) { /* The OS may already have removed this window. */ }
        shield = null;
    }
    @Override public void onInterrupt() { hide(); gate.resetCandidate(); }
    @Override public void onDestroy() {
        connected = false;
        instance = null;
        pausedUntil = 0;
        handler.removeCallbacksAndMessages(null);
        queued = false;
        hide();
        if (prefs != null) prefs.unregisterOnSharedPreferenceChangeListener(changed);
        super.onDestroy();
    }
}
