package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Mutable runtime completion bytes for one selected legacy buffer.
 *
 * The decoded record/group bytes remain immutable. This sidecar mirrors the
 * legacy completion byte at record offset +1 and preserves group semantics:
 * every child must be complete; an empty group is vacuously complete.
 */
public final class DemoBufferCompletionState {
    private final byte[] completion;

    public DemoBufferCompletionState(DemoLegacyBufferLayout layout) {
        if (layout == null) throw new IllegalArgumentException("buffer layout is required");
        this.completion = new byte[layout.slotCount()];
    }

    public int recordCount() { return completion.length; }

    /** Legacy ordinary-record completion is exactly byte value 1. */
    public boolean isRecordComplete(int recordIndex) {
        return completion[checkedIndex(recordIndex)] == 1;
    }

    /** Mirrors writing 1 to the private runtime completion byte at offset +1. */
    public void markRecordComplete(int recordIndex) {
        completion[checkedIndex(recordIndex)] = 1;
    }

    /** Mirrors reset writing 0 to every record's private runtime completion byte. */
    public void reset() {
        for (int i = 0; i < completion.length; i++) completion[i] = 0;
    }

    /** A packed group is complete only when every child has completion byte 1. */
    public boolean isBufferComplete() {
        for (byte value : completion) {
            if (value != 1) return false;
        }
        return true;
    }

    private int checkedIndex(int index) {
        if (index < 0 || index >= completion.length)
            throw new IndexOutOfBoundsException("record index " + index
                    + " outside 0.." + (completion.length - 1));
        return index;
    }
}
