package dev.quietgram;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Daily aggregate accounting. Callers supply clocks; no Android APIs, network or browsing history. */
public final class QuotaPolicy {
    public static final long WAIT_MS = 300_000;
    public static final long BREAK_MS = 300_000;
    public String day = "";
    public boolean configured;
    public int minutes, cap = 2, extrasUsed, pendingMinutes = -1, pendingCap = -1;
    public long usedMs, bonusMs, readyAt;
    public String bonusSection = "", requestSection = "", phrase = "", pendingDay = "";
    public final Map<String, Boolean> filters = new HashMap<>();
    public final Map<String, Boolean> pendingFilters = new HashMap<>();
    public QuotaPolicy() { for (String k : new String[]{"enabled","messagesOnly","reels","stories","explore","feed"}) filters.put(k, true); }
    public static boolean section(String s) { return s.equals("reels") || s.equals("stories") || s.equals("explore") || s.equals("feed"); }
    public void roll(String today) {
        LocalDate.parse(today);
        if (day.isEmpty()) day = today;
        if (today.compareTo(day) <= 0) return;
        day = today; usedMs = 0; bonusMs = 0; extrasUsed = 0; bonusSection = ""; cancel();
        if (!pendingDay.isEmpty() && today.compareTo(pendingDay) >= 0) {
            if (pendingMinutes >= 0) minutes = pendingMinutes;
            if (pendingCap >= 0) cap = pendingCap;
            filters.putAll(pendingFilters);
            pendingMinutes = -1; pendingCap = -1; pendingFilters.clear(); pendingDay = "";
        }
    }
    private void pendingDate() {
        pendingDay = pendingMinutes >= 0 || pendingCap >= 0 || !pendingFilters.isEmpty()
                ? LocalDate.parse(day).plusDays(1).toString() : "";
    }
    public void configure(int nextMinutes, int nextCap) {
        if (nextMinutes < 0 || nextMinutes > 1440 || nextCap < 0 || nextCap > 12) throw new IllegalArgumentException("Choose 0–1440 minutes and 0–12 extra breaks.");
        if (!configured) { minutes = nextMinutes; cap = nextCap; configured = true; }
        else {
            if (nextMinutes <= minutes) { minutes = nextMinutes; pendingMinutes = -1; } else pendingMinutes = nextMinutes;
            if (nextCap <= cap) { cap = nextCap; pendingCap = -1; } else pendingCap = nextCap;
        }
        pendingDate();
    }
    public boolean setFilter(String key, boolean value) {
        if (!filters.containsKey(key)) throw new IllegalArgumentException("Unknown filter");
        if (value || !filters.get(key)) { filters.put(key, value); pendingFilters.remove(key); }
        else pendingFilters.put(key, false);
        pendingDate();
        return filters.get(key) == value;
    }
    public long remaining() { return Math.max(0, minutes * 60_000L - usedMs); }
    public boolean canUse(String s) { return section(s) && (remaining() > 0 || (bonusMs > 0 && bonusSection.equals(s))); }
    public void charge(String s, long amount) {
        if (!section(s) || amount <= 0) return;
        long daily = Math.min(remaining(), amount);
        usedMs += daily;
        long extra = amount - daily;
        if (bonusSection.equals(s)) bonusMs = Math.max(0, bonusMs - extra);
    }
    public String request(String s, long now, String sentence) {
        if (!section(s)) return "Choose a restricted section.";
        if (remaining() > 0) return "Your daily allowance is still available.";
        if (bonusMs > 0) return "Use your existing extra break first.";
        if (extrasUsed >= cap) return "No extra breaks remain today.";
        if (!requestSection.isEmpty()) return ""; // Resume the same request; never reset the wait.
        requestSection = s; phrase = sentence; readyAt = now + WAIT_MS;
        return "";
    }
    public String grant(String answer, long now) {
        if (requestSection.isEmpty()) return "Request a break first.";
        if (now < readyAt) return "The five-minute wait is not finished.";
        if (remaining() > 0 || bonusMs > 0 || extrasUsed >= cap) return "A break is no longer available under today's settings.";
        if (!answer.trim().replaceAll("\\s+", " ").equals(phrase)) return "Type the sentence exactly as shown.";
        bonusSection = requestSection; bonusMs = BREAK_MS; extrasUsed++; cancel(); return "";
    }
    public void cancelPending() { pendingMinutes=-1; pendingCap=-1; pendingFilters.clear(); pendingDay=""; }
    public void cancel() { requestSection = ""; phrase = ""; readyAt = 0; }
}
