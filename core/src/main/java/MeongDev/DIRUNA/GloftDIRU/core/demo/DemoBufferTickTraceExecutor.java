package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Traces one complete selected-buffer traversal and advances the buffer tick
 * exactly once. This is intentionally a dry-run scheduler: it does not mutate
 * record completion bytes, stage state, dialogue state, or select another
 * buffer. Runtime opcode effects remain owned by their audited executors.
 */
public final class DemoBufferTickTraceExecutor {
    public static final class RecordTrace {
        private final int slotIndex;
        private final int opcode;
        private final boolean skipped;
        private final List<Integer> visitedLabels;

        private RecordTrace(int slotIndex, DemoOpcodeDryRunEngine.Result result) {
            this.slotIndex = slotIndex;
            this.opcode = result.opcode();
            this.skipped = result.isSkipped();
            this.visitedLabels = Collections.unmodifiableList(
                    new ArrayList<Integer>(result.visitedLabels()));
        }
        public int slotIndex() { return slotIndex; }
        public int opcode() { return opcode; }
        public boolean isSkipped() { return skipped; }
        public List<Integer> visitedLabels() { return visitedLabels; }
    }

    public static final class TickResult {
        private final int bufferIndex;
        private final int tickBefore;
        private final int tickAfter;
        private final List<RecordTrace> records;

        private TickResult(int bufferIndex, int tickBefore, int tickAfter,
                           List<RecordTrace> records) {
            this.bufferIndex = bufferIndex;
            this.tickBefore = tickBefore;
            this.tickAfter = tickAfter;
            this.records = Collections.unmodifiableList(
                    new ArrayList<RecordTrace>(records));
        }
        public int bufferIndex() { return bufferIndex; }
        public int tickBefore() { return tickBefore; }
        public int tickAfter() { return tickAfter; }
        public List<RecordTrace> records() { return records; }
    }

    private final DemoBufferSelectionState selection;
    private final DemoOpcodeDryRunEngine dryRun;

    public DemoBufferTickTraceExecutor(DemoBufferSelectionState selection,
                                       DemoOpcodeHandlerRegistry registry) {
        if (selection == null) throw new IllegalArgumentException("buffer selection is required");
        if (registry == null) throw new IllegalArgumentException("handler registry is required");
        this.selection = selection;
        this.dryRun = new DemoOpcodeDryRunEngine(registry);
    }

    /**
     * Traverses every leaf in the selected buffer in packed slot order.
     * The tick advances once, and only once, after the entire traversal succeeds.
     */
    public TickResult traceCurrentBufferTick(boolean skipRequested) {
        if (!selection.hasSelection())
            throw new IllegalStateException("cannot trace a tick without a selected buffer");
        DemoLegacyBufferLayout buffer = selection.currentBuffer();
        int bufferIndex = selection.selectedIndex();
        int tickBefore = selection.tickCounter();
        List<RecordTrace> traces = new ArrayList<RecordTrace>(buffer.slotCount());

        for (int i = 0; i < buffer.slotCount(); i++) {
            DemoOpcodeDryRunEngine.Result result = dryRun.execute(buffer.slot(i), skipRequested);
            traces.add(new RecordTrace(i, result));

            // Legacy skip/abort behavior completes non-allow-listed records
            // immediately without entering their switch body. Keep that
            // mutable byte in the runtime sidecar, never in decoded wire data.
            if (result.isSkipped()) {
                selection.currentCompletionState().markRecordComplete(i);
            }
        }

        // Do not increment on partial traversal: this line is reached only
        // after every record has a valid audited dry-run dispatch trace.
        selection.completeTick();
        return new TickResult(bufferIndex, tickBefore, selection.tickCounter(), traces);
    }
}
