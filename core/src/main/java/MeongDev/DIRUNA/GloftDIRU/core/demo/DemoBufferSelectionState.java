package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Models the legacy buffer-selection lifecycle separately from frame execution.
 *
 * resetAndSelectFirst() resets every buffer's runtime completion sidecar and
 * selects buffer zero. selectNext() advances exactly once, resets the tick
 * counter, and returns null after the final buffer. It never executes records.
 */
public final class DemoBufferSelectionState {
    private final List<DemoLegacyBufferLayout> buffers;
    private final List<DemoBufferCompletionState> completionStates;
    private int selectedIndex = -1;
    private int tickCounter;

    public DemoBufferSelectionState(List<DemoLegacyBufferLayout> buffers) {
        if (buffers == null) throw new IllegalArgumentException("buffer list is required");
        List<DemoLegacyBufferLayout> copy =
                new ArrayList<DemoLegacyBufferLayout>(buffers.size());
        List<DemoBufferCompletionState> states =
                new ArrayList<DemoBufferCompletionState>(buffers.size());
        for (DemoLegacyBufferLayout buffer : buffers) {
            if (buffer == null) throw new IllegalArgumentException("buffer list contains null");
            copy.add(buffer);
            states.add(new DemoBufferCompletionState(buffer));
        }
        this.buffers = Collections.unmodifiableList(copy);
        this.completionStates = states;
    }

    public int bufferCount() { return buffers.size(); }
    public int selectedIndex() { return selectedIndex; }
    public int tickCounter() { return tickCounter; }
    public boolean hasSelection() { return selectedIndex >= 0 && selectedIndex < buffers.size(); }

    /** Returns the selected immutable layout, or null before/after the sequence. */
    public DemoLegacyBufferLayout currentBuffer() {
        return hasSelection() ? buffers.get(selectedIndex) : null;
    }

    /** Returns the selected buffer's private runtime completion state, or null without selection. */
    public DemoBufferCompletionState currentCompletionState() {
        return hasSelection() ? completionStates.get(selectedIndex) : null;
    }

    /** Returns one buffer's private completion sidecar for lifecycle orchestration. */
    public DemoBufferCompletionState completionStateAt(int bufferIndex) {
        if (bufferIndex < 0 || bufferIndex >= completionStates.size())
            throw new IndexOutOfBoundsException("buffer index " + bufferIndex
                    + " outside 0.." + (completionStates.size() - 1));
        return completionStates.get(bufferIndex);
    }

    /** Resets every buffer sidecar and selects the first buffer, if one exists. */
    public DemoLegacyBufferLayout resetAndSelectFirst() {
        for (DemoBufferCompletionState state : completionStates) state.reset();
        selectedIndex = buffers.isEmpty() ? -1 : 0;
        tickCounter = 0;
        return currentBuffer();
    }

    /**
     * Advances to the next buffer and resets the per-buffer tick counter.
     * Returns null once the final buffer has already been selected.
     */
    public DemoLegacyBufferLayout selectNext() {
        if (!hasSelection()) {
            selectedIndex = buffers.size();
            tickCounter = 0;
            return null;
        }
        selectedIndex++;
        tickCounter = 0;
        return currentBuffer();
    }

    /** Called by a future tick executor exactly once after a full buffer traversal. */
    public void completeTick() {
        if (!hasSelection())
            throw new IllegalStateException("cannot complete a tick without a selected buffer");
        tickCounter++;
    }

    public boolean isCurrentBufferComplete() {
        DemoBufferCompletionState state = currentCompletionState();
        return state != null && state.isBufferComplete();
    }
}
