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
    /** Private mutable compatibility layouts aligned with canonical RecordState buffers. */
    private final java.util.List<DemoLegacyBufferLayout> runtimeLayouts;
    private final OverlayState overlayState = new OverlayState();
    private long textRevealBaselineMillis;
    private DemoFrameCoordinateSnapshot frameCoordinateSnapshot;

    public DemoInterpreterRuntimeController(
            DemoScriptNormalizer.NormalizedScript script, long initialTimeMillis) {
        if (initialTimeMillis < 0)
            throw new IllegalArgumentException("initial time must be non-negative");
        runtimeState = new DemoInterpreterRuntimeState(script);
        runtimeLayouts = buildAndValidateLayouts(script, runtimeState);
        textRevealBaselineMillis = initialTimeMillis;
    }

    public DemoInterpreterRuntimeState runtimeState() { return runtimeState; }

    /** Publishes one immutable coordinate sample for the next timed-gate frame. */
    public void updateFrameCoordinates(short cameraOffsetX, short cameraOffsetY,
                                       short scriptInterpolationX, short scriptInterpolationY) {
        frameCoordinateSnapshot = new DemoFrameCoordinateSnapshot(
                cameraOffsetX, cameraOffsetY, scriptInterpolationX, scriptInterpolationY);
    }

    DemoFrameCoordinateSnapshot frameCoordinateSnapshot() {
        return frameCoordinateSnapshot;
    }

    boolean isCurrentFrameCoordinateSnapshot(DemoFrameCoordinateSnapshot snapshot) {
        return frameCoordinateSnapshot == snapshot;
    }


    int selectedBufferIndex() { return runtimeState.selectedBufferIndex(); }
    int frameTick() { return runtimeState.tick(); }

    DemoLegacyBufferLayout.RecordSlot runtimeRecordSlot(int bufferIndex, int slotIndex) {
        checkedBuffer(bufferIndex);
        return checkedLayout(bufferIndex).slot(slotIndex);
    }

    void completeFrame(int expectedBufferIndex, int expectedFrameTick) {
        if (runtimeState.selectedBufferIndex() != expectedBufferIndex
                || runtimeState.tick() != expectedFrameTick) {
            throw new IllegalStateException("stale timed-gate frame: expected buffer "
                    + expectedBufferIndex + " tick " + expectedFrameTick
                    + " but runtime is buffer " + runtimeState.selectedBufferIndex()
                    + " tick " + runtimeState.tick());
        }
        runtimeState.advanceTick();
    }

    /** Ordinary leaf uses slot 0; packed groups use their ordered child index. */
    public boolean isRecordComplete(int bufferIndex, int slotIndex) {
        return recordState(bufferIndex, slotIndex).isCompleted();
    }

    /** Group completion is derived exclusively from canonical child state. */
    public boolean isBufferComplete(int bufferIndex) {
        return checkedBuffer(bufferIndex).isCompleted();
    }

    /** Publishes completion only to the canonical RecordState owner. */
    public void markRecordComplete(int bufferIndex, int slotIndex) {
        recordState(bufferIndex, slotIndex).setCompleted(true);
    }

    public int runtimeLayoutSlotCount(int bufferIndex) {
        return checkedLayout(bufferIndex).slotCount();
    }

    public boolean runtimeLayoutMatchesRecord(int bufferIndex, int slotIndex) {
        return checkedLayout(bufferIndex).slot(slotIndex).opcode()
                == recordState(bufferIndex, slotIndex).opcode();
    }

    private DemoInterpreterRuntimeState.RecordState recordState(int bufferIndex, int slotIndex) {
        DemoInterpreterRuntimeState.RecordState buffer = checkedBuffer(bufferIndex);
        if (buffer.isGroup()) {
            if (slotIndex < 0 || slotIndex >= buffer.children().size())
                throw new IndexOutOfBoundsException("record slot " + slotIndex);
            return buffer.children().get(slotIndex);
        }
        if (slotIndex != 0) throw new IndexOutOfBoundsException("leaf record slot " + slotIndex);
        return buffer;
    }

    private DemoInterpreterRuntimeState.RecordState checkedBuffer(int index) {
        if (index < 0 || index >= runtimeState.bufferCount())
            throw new IndexOutOfBoundsException("buffer index " + index);
        return runtimeState.buffers().get(index);
    }

    private DemoLegacyBufferLayout checkedLayout(int index) {
        if (index < 0 || index >= runtimeLayouts.size())
            throw new IndexOutOfBoundsException("buffer index " + index);
        return runtimeLayouts.get(index);
    }

    private static java.util.List<DemoLegacyBufferLayout> buildAndValidateLayouts(
            DemoScriptNormalizer.NormalizedScript script,
            DemoInterpreterRuntimeState state) {
        java.util.List<DemoLegacyBufferLayout> layouts =
                new java.util.ArrayList<DemoLegacyBufferLayout>(script.recordCount());
        for (int i = 0; i < script.recordCount(); i++) {
            byte[] normalized = script.copyRecord(i);
            DemoLegacyBufferLayout layout = (normalized[0] & 0xFF) == 0
                    ? DemoLegacyBufferLayout.packedGroup(normalized)
                    : DemoLegacyBufferLayout.topLevelLeaf(normalized);
            DemoInterpreterRuntimeState.RecordState record = state.buffers().get(i);
            int expectedSlots = record.isGroup() ? record.children().size() : 1;
            if (layout.slotCount() != expectedSlots)
                throw new IllegalArgumentException("runtime layout slot count mismatch at buffer " + i);
            for (int slot = 0; slot < expectedSlots; slot++) {
                int expectedOpcode = record.isGroup()
                        ? record.children().get(slot).opcode() : record.opcode();
                if (layout.slot(slot).opcode() != expectedOpcode)
                    throw new IllegalArgumentException("runtime layout opcode mismatch at buffer "
                            + i + " slot " + slot);
            }
            layouts.add(layout);
        }
        return java.util.Collections.unmodifiableList(layouts);
    }
    public OverlayState overlayState() { return overlayState; }
    public long textRevealBaselineMillis() { return textRevealBaselineMillis; }

    /** Resets all owned lifecycle state and establishes a fresh time baseline. */
    public void reset(long nowMillis) {
        requireNonNegativeTime(nowMillis);
        runtimeState.reset();
        frameCoordinateSnapshot = null;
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
