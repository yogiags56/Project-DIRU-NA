package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Aggregate owner for interpreter lifecycle state that is independent of
 * rendering and gameplay side effects.
 *
 * The normalized script remains immutable inside DemoInterpreterRuntimeState.
 * This controller coordinates reset, selection, frame ticks, overlay fields,
 * skip state, and the separate one-second text-reveal clock.
 *
 * It deliberately does not execute opcodes, mutate a stage, render, or call
 * Android APIs. Time is supplied by the caller so tests remain deterministic.
 */
public final class DemoInterpreterRuntimeController {
    public static final long TEXT_REVEAL_INTERVAL_MILLIS = 1000L;

    /** Mutable interpreter-local overlay fields observed in the legacy audit. */
    public static final class OverlayState {
        private boolean enabled;
        private int x;
        private int y;
        private int sprite;
        private int frame;
        private int controlIcon;
        private int lineBoundaryCount;

        private OverlayState() { reset(); }

        private void reset() {
            enabled = false;
            x = 0;
            y = 0;
            sprite = 0;
            frame = 0;
            controlIcon = 0;
            lineBoundaryCount = 0;
        }

        public boolean isEnabled() { return enabled; }
        public int x() { return x; }
        public int y() { return y; }
        public int sprite() { return sprite; }
        public int frame() { return frame; }
        public int controlIcon() { return controlIcon; }
        public int lineBoundaryCount() { return lineBoundaryCount; }

        public void setEnabled(boolean value) { enabled = value; }
        public void setPosition(int x, int y) { this.x = x; this.y = y; }
        public void setSpriteFrame(int sprite, int frame) {
            this.sprite = sprite;
            this.frame = frame;
        }
        public void setControlIcon(int value) { controlIcon = value; }
        public void setLineBoundaryCount(int value) {
            if (value < 0) throw new IllegalArgumentException("line boundary count must be non-negative");
            lineBoundaryCount = value;
        }
    }

    private final DemoInterpreterRuntimeState runtimeState;
    private final OverlayState overlayState = new OverlayState();
    private long textRevealBaselineMillis;

    public DemoInterpreterRuntimeController(
            DemoScriptNormalizer.NormalizedScript script, long initialTimeMillis) {
        if (initialTimeMillis < 0)
            throw new IllegalArgumentException("initial time must be non-negative");
        runtimeState = new DemoInterpreterRuntimeState(script);
        textRevealBaselineMillis = initialTimeMillis;
    }

    public DemoInterpreterRuntimeState runtimeState() { return runtimeState; }
    public OverlayState overlayState() { return overlayState; }
    public long textRevealBaselineMillis() { return textRevealBaselineMillis; }

    /** Resets all owned lifecycle state and establishes a fresh time baseline. */
    public void reset(long nowMillis) {
        requireNonNegativeTime(nowMillis);
        runtimeState.reset();
        overlayState.reset();
        textRevealBaselineMillis = nowMillis;
    }

    /** True when the independent text reveal clock has reached its one-second interval. */
    public boolean isTextRevealIntervalElapsed(long nowMillis) {
        requireNonNegativeTime(nowMillis);
        return nowMillis >= textRevealBaselineMillis
                && nowMillis - textRevealBaselineMillis >= TEXT_REVEAL_INTERVAL_MILLIS;
    }

    /**
     * Advances the text-reveal baseline only when a full interval has elapsed.
     * Returns false when called too early or with a time earlier than baseline.
     */
    public boolean consumeTextRevealInterval(long nowMillis) {
        if (!isTextRevealIntervalElapsed(nowMillis)) return false;
        textRevealBaselineMillis = nowMillis;
        return true;
    }

    public boolean selectNextBuffer() { return runtimeState.selectNextBuffer(); }
    public void advanceTick() { runtimeState.advanceTick(); }
    public void setSkipRequested(boolean value) { runtimeState.setSkipRequested(value); }

    private static void requireNonNegativeTime(long value) {
        if (value < 0) throw new IllegalArgumentException("time must be non-negative");
    }
}
