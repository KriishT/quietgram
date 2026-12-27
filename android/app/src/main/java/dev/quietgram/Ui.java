package dev.quietgram;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static final int BG = Color.rgb(246, 247, 241);
    static final int INK = Color.rgb(25, 49, 42);
    static final int MUTED = Color.rgb(91, 110, 101);
    static final int GREEN = Color.rgb(29, 84, 65);
    static final int MINT = Color.rgb(224, 239, 229);
    static final int LINE = Color.rgb(225, 231, 223);
    static int dp(Context c, float n) { return Math.round(n * c.getResources().getDisplayMetrics().density); }

    static GradientDrawable rounded(Context c, int color, int radius, boolean stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radius));
        if (stroke) d.setStroke(dp(c, 1), LINE);
        return d;
    }

    static TextView text(Context c, String value, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setLineSpacing(dp(c, 2), 1.05f);
        return t;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout card(Context c, int color) {
        LinearLayout l = column(c);
        l.setPadding(dp(c, 20), dp(c, 18), dp(c, 20), dp(c, 18));
        l.setBackground(rounded(c, color, 24, color == Color.WHITE));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(c, 14);
        l.setLayoutParams(p);
        return l;
    }

    static void gap(LinearLayout l, int n) {
        View space = new View(l.getContext());
        l.addView(space, new LinearLayout.LayoutParams(1, dp(l.getContext(), n)));
    }

    static Button button(Context c, String label, boolean primary, View.OnClickListener click) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setTextColor(primary ? Color.WHITE : GREEN);
        b.setBackgroundTintList(ColorStateList.valueOf(primary ? GREEN : MINT));
        b.setBackground(rounded(c, primary ? GREEN : MINT, 16, false));
        b.setMinHeight(dp(c, 50));
        b.setPadding(dp(c, 16), dp(c, 10), dp(c, 16), dp(c, 10));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, 8);
        b.setLayoutParams(p);
        b.setOnClickListener(click);
        return b;
    }
}
