package dev.quietgram;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import org.json.JSONObject;
import java.time.LocalDate;
import java.security.SecureRandom;

/** One in-process store; persists only aggregates, settings and the active challenge. */
final class QuotaStore {
    private static QuotaStore instance;
    private final SharedPreferences prefs;
    private final QuotaPolicy policy = new QuotaPolicy();
    private long lastTick = -1;
    private String lastSection = "";
    private boolean metered;
    static synchronized QuotaStore get(Context c) {
        if (instance == null) instance = new QuotaStore(c.getApplicationContext());
        return instance;
    }
    private QuotaStore(Context c) {
        prefs = c.getSharedPreferences("quietgram", Context.MODE_PRIVATE);
        for (String k : policy.filters.keySet()) policy.filters.put(k, prefs.getBoolean(k, true));
        try {
            JSONObject o = new JSONObject(prefs.getString("quota.v1", "{}"));
            policy.day = o.optString("day", ""); policy.configured = o.optBoolean("configured");
            policy.minutes = clamp(o.optInt("minutes"),0,1440); policy.cap = clamp(o.optInt("cap",2),0,12);
            policy.usedMs = Math.max(0,o.optLong("usedMs")); policy.extrasUsed = clamp(o.optInt("extrasUsed"),0,12);
            policy.bonusMs = Math.max(0,Math.min(QuotaPolicy.BREAK_MS,o.optLong("bonusMs")));
            policy.bonusSection = o.optString("bonusSection", ""); policy.requestSection = o.optString("requestSection", "");
            policy.phrase = o.optString("phrase", ""); policy.readyAt = o.optLong("readyAt");
            policy.pendingMinutes = clamp(o.optInt("pendingMinutes",-1),-1,1440); policy.pendingCap = clamp(o.optInt("pendingCap",-1),-1,12);
            policy.pendingDay = o.optString("pendingDay", "");
            JSONObject active = o.optJSONObject("filters"), pending = o.optJSONObject("pendingFilters");
            for (String k : policy.filters.keySet()) {
                if (active != null && active.has(k)) policy.filters.put(k,active.getBoolean(k));
                if (pending != null && pending.has(k)) policy.pendingFilters.put(k,pending.getBoolean(k));
            }
        } catch (Exception ignored) { policy.day = ""; policy.cancel(); }
        refresh();
    }
    private int clamp(int x,int lo,int hi) { return Math.max(lo,Math.min(hi,x)); }
    private void refresh() {
        String before = policy.day;
        policy.roll(LocalDate.now().toString());
        if (!before.equals(policy.day)) { lastTick = -1; metered = false; }
        SharedPreferences.Editor e = prefs.edit();
        boolean changed = false;
        for (String k : policy.filters.keySet()) if (prefs.getBoolean(k,true) != policy.filters.get(k)) {
            e.putBoolean(k,policy.filters.get(k)); changed = true;
        }
        if (changed) e.apply();
        if (!before.equals(policy.day)) save();
    }
    synchronized QuotaPolicy state() { refresh(); return policy; }
    synchronized void save() {
        try {
            JSONObject o = new JSONObject();
            o.put("day",policy.day).put("configured",policy.configured).put("minutes",policy.minutes).put("cap",policy.cap)
                    .put("usedMs",policy.usedMs).put("extrasUsed",policy.extrasUsed).put("bonusMs",policy.bonusMs)
                    .put("bonusSection",policy.bonusSection).put("requestSection",policy.requestSection).put("phrase",policy.phrase)
                    .put("readyAt",policy.readyAt).put("pendingMinutes",policy.pendingMinutes).put("pendingCap",policy.pendingCap)
                    .put("pendingDay",policy.pendingDay).put("filters",new JSONObject(policy.filters)).put("pendingFilters",new JSONObject(policy.pendingFilters));
            prefs.edit().putString("quota.v1",o.toString()).apply();
        } catch (Exception ex) { throw new IllegalStateException("Could not store local allowance", ex); }
    }
    synchronized boolean track(String section,boolean restricted) {
        refresh();
        long now = SystemClock.elapsedRealtime();
        long oldUsed=policy.usedMs, oldBonus=policy.bonusMs;
        if (lastTick >= 0 && metered) policy.charge(lastSection, Math.max(0,Math.min(1000,now-lastTick)));
        lastTick = now; lastSection = section; metered = restricted && policy.canUse(section);
        if (oldUsed!=policy.usedMs || oldBonus!=policy.bonusMs) save();
        return policy.canUse(section);
    }
    synchronized void stop() { track("",false); }
    synchronized boolean filter(String key,boolean value) { refresh(); boolean immediate=policy.setFilter(key,value); refresh(); save(); return immediate; }
    synchronized void configure(int minutes,int cap) { refresh(); policy.configure(minutes,cap); save(); }
    synchronized String request(String section) {
        refresh();
        String[] words={"willow","maple","river","quiet","garden","silver","window","cloud","forest","stone","meadow","morning","copper","lantern","ocean","paper","gentle","planet","yellow","winter"};
        SecureRandom r=new SecureRandom(); StringBuilder text=new StringBuilder();
        for(int i=0;i<7;i++) text.append(words[r.nextInt(words.length)]).append(' ');
        text.append(100+r.nextInt(900));
        String error=policy.request(section,System.currentTimeMillis(),text.toString()); save(); return error;
    }
    synchronized void cancelRequest() { refresh(); policy.cancel(); save(); }
    synchronized void cancelPending() { refresh(); policy.cancelPending(); save(); }
    synchronized String grant(String answer) { refresh(); String e=policy.grant(answer,System.currentTimeMillis()); save(); return e; }
}
