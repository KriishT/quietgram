package dev.quietgram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public final class MainActivity extends Activity {
    private SharedPreferences prefs;
    private TextView status, detail, modeNote;
    private LinearLayout allowance;
    private final java.util.Map<String,Switch> switches = new java.util.HashMap<>();
    private boolean syncing;
    private QuotaStore quota;
    private final List<Switch> filters = new ArrayList<>();
    private final List<View> filterCards = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresh = new Runnable() {
        @Override public void run() { refreshStatus(); handler.postDelayed(this, 1000); }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("quietgram", MODE_PRIVATE);
        quota = QuotaStore.get(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Ui.BG);
        LinearLayout page = Ui.column(this);
        page.setPadding(Ui.dp(this, 22), Ui.dp(this, 24), Ui.dp(this, 22), Ui.dp(this, 24));
        scroll.addView(page);
        setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            page.setPadding(Ui.dp(this, 22), Ui.dp(this, 24) + insets.getSystemWindowInsetTop(),
                    Ui.dp(this, 22), Ui.dp(this, 24) + insets.getSystemWindowInsetBottom());
            return insets;
        });
        scroll.requestApplyInsets();

        TextView eyebrow = Ui.text(this, "LESS SCROLL. MORE CONNECTION.", 11, Ui.MUTED, true);
        page.addView(eyebrow);
        Ui.gap(page, 8);
        page.addView(Ui.text(this, "Quietgram", 36, Ui.INK, true));
        Ui.gap(page, 6);
        page.addView(Ui.text(this, "Keep your friends. Leave the endless feed.", 15, Ui.MUTED, false));
        Ui.gap(page, 24);

        LinearLayout hero = Ui.card(this, Ui.GREEN);
        status = Ui.text(this, "Checking protection…", 23, Color.WHITE, true);
        hero.addView(status);
        Ui.gap(hero, 7);
        detail = Ui.text(this, "", 13, Color.rgb(214, 234, 219), false);
        hero.addView(detail);
        Ui.gap(hero, 12);
        addToggle(hero, "Protection", "Turning protection off is scheduled for tomorrow.", "enabled", true, true);
        page.addView(hero);

        allowance = AllowanceUi.card(this);
        page.addView(allowance);

        page.addView(Ui.text(this, "Choose your boundaries", 20, Ui.INK, true));
        Ui.gap(page, 12);
        LinearLayout mode = Ui.card(this, Color.WHITE);
        addToggle(mode, "Messages only", "Restrict recognized feeds while keeping chats open.", "messagesOnly", true, false);
        modeNote = Ui.text(this, "", 12, Ui.MUTED, false);
        Ui.gap(mode, 10);
        mode.addView(modeNote);
        page.addView(mode);

        filter(page, "Reels", "Block the fullscreen video feed.", "reels");
        filter(page, "Stories", "Block recognized Story viewers.", "stories");
        filter(page, "Explore", "Keep discovery out of the way.", "explore");
        filter(page, "Home feed", "Skip the feed when you open Instagram.", "feed");
        updateMode();

        LinearLayout actions = Ui.card(this, Color.WHITE);
        actions.addView(Ui.text(this, "You stay in control", 18, Ui.INK, true));
        actions.addView(Ui.button(this, "Open Instagram", true, v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.instagram.android");
            if (i != null) startActivity(i);
            else Toast.makeText(this, "Install Instagram first", Toast.LENGTH_LONG).show();
        }));
        actions.addView(Ui.button(this, "Accessibility setup", false, v -> permissionDisclosure()));
        page.addView(actions);

        LinearLayout privacy = Ui.card(this, Ui.MINT);
        privacy.addView(Ui.text(this, "On your phone. Under your control.", 17, Ui.INK, true));
        Ui.gap(privacy, 7);
        privacy.addView(Ui.text(this, "No network permission. No account or message history. Settings, usage totals and the current break request stay on this phone.", 13, Ui.MUTED, false));
        privacy.addView(Ui.button(this, "Privacy & permissions", false, v -> new AlertDialog.Builder(this)
                .setTitle("What Quietgram accesses")
                .setMessage("Quietgram processes Instagram UI identifiers and selected navigation state in memory. It does not read message text or content descriptions, record your screen, or keep browsing history.\n\nSettings, today's usage totals, pending changes and the current break challenge are saved privately. Typed challenge answers are not stored. The Android app has no Internet permission, no analytics SDK and no backend. Its accessibility service is protected by Android's system binding permission.\n\nAccessibility remains a powerful permission. These checks do not make any app unhackable. Your OS, installed build and updates must still be trusted. Instagram itself continues using its own network connection.")
                .setPositiveButton("Got it", null).show()));
        page.addView(privacy);
        page.addView(Ui.text(this, "v0.3.0 · personal test build\nUnrecognized screens are left accessible to protect your chats. Instagram updates may affect detection.", 12, Ui.MUTED, false));
        String requested=getIntent().getStringExtra("breakSection");
        if (requested!=null && QuotaPolicy.section(requested)) {
            getIntent().removeExtra("breakSection");
            handler.post(() -> AllowanceUi.request(this,requested));
        }

    }

    private void filter(LinearLayout page, String title, String subtitle, String key) {
        LinearLayout card = Ui.card(this, Color.WHITE);
        Switch s = addToggle(card, title, subtitle, key, true, false);
        filters.add(s);
        filterCards.add(card);
        page.addView(card);
    }

    private Switch addToggle(LinearLayout parent, String title, String subtitle, String key, boolean fallback, boolean dark) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout words = Ui.column(this);
        words.addView(Ui.text(this, title, 17, dark ? Color.WHITE : Ui.INK, true));
        Ui.gap(words, 4);
        words.addView(Ui.text(this, subtitle, 12, dark ? Color.rgb(214, 234, 219) : Ui.MUTED, false));
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        Switch s = new Switch(this);
        s.setContentDescription(title);
        s.setChecked(prefs.getBoolean(key, fallback));
        int[][] states = {{android.R.attr.state_checked}, {-android.R.attr.state_checked}};
        s.setThumbTintList(new ColorStateList(states, new int[]{dark ? Color.WHITE : Ui.GREEN, Color.rgb(155, 170, 160)}));
        s.setTrackTintList(new ColorStateList(states, new int[]{dark ? Color.rgb(136, 192, 155) : Color.rgb(174, 214, 185), Ui.LINE}));
        s.setPadding(Ui.dp(this, 16), 0, 0, 0);
        s.setMinHeight(Ui.dp(this, 48));
        switches.put(key,s);
        s.setOnCheckedChangeListener((button, checked) -> {
            if (syncing) return;
            boolean immediate = quota.filter(key,checked);
            if (!immediate) Toast.makeText(this,"Less restrictive settings take effect tomorrow.",Toast.LENGTH_LONG).show();
            syncing=true; s.setChecked(quota.state().filters.get(key)); syncing=false;
            if (key.equals("messagesOnly")) updateMode();
            refreshStatus();
        });
        row.addView(s);
        parent.addView(row);
        return s;
    }

    private void updateMode() {
        if (modeNote == null) return;
        boolean mode = prefs.getBoolean("messagesOnly", true);
        modeNote.setText(mode ? "All recognized feeds are restricted. Switch this off to choose individual filters. Unrecognized layouts stay accessible."
                : "Choose filters below. Messages and unrecognized screens stay accessible.");
        for (Switch s : filters) s.setEnabled(!mode);
        for (View c : filterCards) c.setAlpha(mode ? 0.55f : 1f);
    }

    private void refreshStatus() {
        if (status == null) return;
        if (!prefs.getBoolean("enabled", true)) status.setText("Protection is off");
        else if (!BlockerService.connected) status.setText("One step to get started");
        else status.setText("Your boundaries are on");
        detail.setText((!BlockerService.connected ? "Enable Quietgram in accessibility settings." : "Messages stay open. Allowance applies to recognized feeds.")
                + "\nLast screen: " + BlockerService.lastSection);
        syncing=true;
        QuotaPolicy policy=quota.state();
        for (String key:switches.keySet()) switches.get(key).setChecked(policy.filters.get(key));
        syncing=false;
        updateMode();
        AllowanceUi.refresh(allowance);
    }

    private void permissionDisclosure() {
        new AlertDialog.Builder(this).setTitle("Accessibility access")
                .setMessage("Quietgram uses Instagram screen structure to recognize the sections you select and display a blocking screen. Android grants broad accessibility access, but this build reads only Instagram UI identifiers and selected state—not message text. It has no Internet permission. Settings, daily usage totals and the current break request are stored locally, without message contents. You can disable it at any time in Android Settings.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Open settings", (d, which) -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .show();
    }

    @Override protected void onResume() { super.onResume(); handler.removeCallbacks(refresh); handler.post(refresh); }
    @Override protected void onPause() { handler.removeCallbacks(refresh); super.onPause(); }
}
