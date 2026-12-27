package dev.quietgram;

/** Monotonic-clock debounce shared by event-driven inspections and confirmation timers. */
public final class BlockingGate {
    public static final long STABLE_MS = 400;
    public static final long RETURN_GRACE_MS = 2000;
    private String candidate = "";
    private long candidateSince;
    private long suppressedUntil;
    private int observations;

    public boolean observe(String section, boolean blocked, long now) {
        if (!blocked || now < suppressedUntil) {
            resetCandidate();
            return false;
        }
        if (!section.equals(candidate)) {
            candidate = section;
            candidateSince = now;
            observations = 1;
            return false;
        }
        observations++;
        return observations >= 2 && now - candidateSince >= STABLE_MS;
    }

    public void dismiss(long now) {
        suppressedUntil = now + RETURN_GRACE_MS;
        resetCandidate();
    }

    public void resetCandidate() {
        candidate = "";
        candidateSince = 0;
        observations = 0;
    }
}
