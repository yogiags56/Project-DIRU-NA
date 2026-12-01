package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Opt-in source-frame timed-gate traversal for one selected buffer.
 *
 * Every record is evaluated with the same frame tick. Record writes are
 * committed in packed order using the existing per-record bounded adapter.
 * The buffer tick advances exactly once after every record succeeds.
 */
public final class DemoTimedGateBufferExecutor {
    /**
     * Fail-closed frame error. Earlier records may already have committed
     * atomically; the failed record is not counted as committed.
     */
    public static final class ExecutionException extends IllegalArgumentException {
        private final int bufferIndex;
        private final int frameTick;
        private final int failedSlotIndex;
        private final int committedRecordCount;

        private ExecutionException(int bufferIndex, int frameTick,
                                   int failedSlotIndex, int committedRecordCount,
                                   RuntimeException cause) {
            super("timed-gate buffer " + bufferIndex + " frame " + frameTick
                    + " failed at slot " + failedSlotIndex
                    + " after " + committedRecordCount + " committed record(s): "
                    + cause.getMessage(), cause);
            this.bufferIndex = bufferIndex;
            this.frameTick = frameTick;
            this.failedSlotIndex = failedSlotIndex;
            this.committedRecordCount = committedRecordCount;
        }
        public int bufferIndex() { return bufferIndex; }
        public int frameTick() { return frameTick; }
        public int failedSlotIndex() { return failedSlotIndex; }
        public int committedRecordCount() { return committedRecordCount; }
    }

    public static final class RecordResult {
        private final int slotIndex;
        private final int opcode;
        private final long limit;
        private final boolean completionRequired;
        private final int writesApplied;
        private final boolean completionWritten;

        private RecordResult(int slotIndex,
                             DemoOpcodeTimedGateTransitionPlanner.Plan plan,
                             DemoTimedGateMutationAdapter.ApplyResult applied) {
            this.slotIndex = slotIndex;
            this.opcode = plan.opcode();
            this.limit = plan.limit();
            this.completionRequired = plan.completionRequired();
            this.writesApplied = applied.writesApplied();
            this.completionWritten = applied.completionWritten();
        }
        public int slotIndex() { return slotIndex; }
        public int opcode() { return opcode; }
        public long limit() { return limit; }
        public boolean completionRequired() { return completionRequired; }
        public int writesApplied() { return writesApplied; }
        public boolean completionWritten() { return completionWritten; }
    }

    public static final class TickResult {
        private final int bufferIndex;
        private final int frameTick;
        private final int tickAfter;
        private final List<RecordResult> records;

        private TickResult(int bufferIndex, int frameTick, int tickAfter,
                           List<RecordResult> records) {
            this.bufferIndex = bufferIndex;
            this.frameTick = frameTick;
            this.tickAfter = tickAfter;
            this.records = Collections.unmodifiableList(
                    new ArrayList<RecordResult>(records));
        }
        public int bufferIndex() { return bufferIndex; }
        public int frameTick() { return frameTick; }
        public int tickAfter() { return tickAfter; }
        public List<RecordResult> records() { return records; }
    }

    private final DemoOpcodeTimedGateTransitionPlanner planner =
            new DemoOpcodeTimedGateTransitionPlanner();
    private final DemoTimedGateMutationAdapter mutationAdapter =
            new DemoTimedGateMutationAdapter();


    /**
     * Executes the audited timed-gate subset against the canonical interpreter
     * controller. The controller remains the sole owner of selection, tick,
     * and completion state.
     */
    public TickResult executeCurrentBufferTick(DemoInterpreterRuntimeController controller,
                                               short cameraOffsetX, short cameraOffsetY,
                                               short scriptInterpolationX, short scriptInterpolationY) {
        if (controller == null)
            throw new IllegalArgumentException("runtime controller is required");
        controller.updateFrameCoordinates(cameraOffsetX, cameraOffsetY, scriptInterpolationX, scriptInterpolationY);
        return executeCurrentBufferTick(controller);
    }

    /** Executes using the one coordinate snapshot already published by the session owner. */
    public TickResult executeCurrentBufferTick(DemoInterpreterRuntimeController controller) {
        if (controller == null)
            throw new IllegalArgumentException("runtime controller is required");
        DemoTimedGateRuntimePort port = new DemoTimedGateRuntimePort(controller);
        DemoTimedGateRuntimePort.FrameSnapshot frame = port.beginFrame();
        DemoFrameCoordinateSnapshot coordinates = port.coordinates(frame);
        List<RecordResult> results = new ArrayList<RecordResult>(frame.slotCount());

        for (int i = 0; i < frame.slotCount(); i++) {
            try {
                DemoLegacyBufferLayout.RecordSlot slot = port.record(frame, i);
                DemoOpcodeTimedGateTransitionPlanner.Plan plan = planner.plan(
                        slot, frame.frameTick(), coordinates.cameraOffsetX(), coordinates.cameraOffsetY(),
                        coordinates.scriptInterpolationX(), coordinates.scriptInterpolationY());
                DemoTimedGateMutationAdapter.ApplyResult applied =
                        mutationAdapter.apply(slot, plan);
                if (applied.completionWritten()) port.publishCompletion(frame, i);
                results.add(new RecordResult(i, plan, applied));
            } catch (RuntimeException failure) {
                throw new ExecutionException(frame.bufferIndex(), frame.frameTick(),
                        i, results.size(), failure);
            }
        }

        try {
            port.completeFrame(frame);
        } catch (RuntimeException failure) {
            throw new ExecutionException(frame.bufferIndex(), frame.frameTick(),
                    frame.slotCount(), results.size(), failure);
        }
        return new TickResult(frame.bufferIndex(), frame.frameTick(),
                controller.frameTick(), results);
    }

    /**
     * Executes the audited timed-gate subset in selected-buffer order.
     *
     * The caller supplies one snapshot of camera and script-interpolation coordinates
     * for this frame. This method does not update interpolation state or run
     * non-timed opcode handlers.
     */
    public TickResult executeCurrentBufferTick(DemoBufferSelectionState selection,
                                               short cameraOffsetX, short cameraOffsetY,
                                               short scriptInterpolationX, short scriptInterpolationY) {
        if (selection == null)
            throw new IllegalArgumentException("buffer selection is required");
        if (!selection.hasSelection())
            throw new IllegalStateException("cannot execute timed gates without a selected buffer");

        DemoLegacyBufferLayout buffer = selection.currentBuffer();
        int bufferIndex = selection.selectedIndex();
        int frameTick = selection.tickCounter();
        List<RecordResult> results = new ArrayList<RecordResult>(buffer.slotCount());

        // Deliberately plan and apply one record at a time. The legacy packed
        // backing array permits later records to observe earlier byte writes.
        // Each record remains preflighted/atomic by the mutation adapter.
        for (int i = 0; i < buffer.slotCount(); i++) {
            DemoLegacyBufferLayout.RecordSlot slot = buffer.slot(i);
            try {
                DemoOpcodeTimedGateTransitionPlanner.Plan plan = planner.plan(
                        slot, frameTick, cameraOffsetX, cameraOffsetY, scriptInterpolationX, scriptInterpolationY);
                DemoTimedGateMutationAdapter.ApplyResult applied =
                        mutationAdapter.apply(slot, plan);
                results.add(new RecordResult(i, plan, applied));
            } catch (RuntimeException failure) {
                throw new ExecutionException(bufferIndex, frameTick, i,
                        results.size(), failure);
            }
        }

        // A failed later record leaves earlier per-record commits intact, but
        // never advances the frame clock or returns a successful TickResult.
        selection.completeTick();
        return new TickResult(bufferIndex, frameTick, selection.tickCounter(), results);
    }
}
