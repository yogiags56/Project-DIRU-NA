package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Narrow package-private bridge from timed-gate execution to the canonical
 * interpreter controller. It never exposes a backing byte array or a second
 * selector/tick/completion store.
 */
final class DemoTimedGateRuntimePort {
    static final class FrameSnapshot {
        private final int bufferIndex;
        private final int frameTick;
        private final int slotCount;
        private final DemoFrameCoordinateSnapshot coordinates;

        private FrameSnapshot(int bufferIndex, int frameTick, int slotCount,
                              DemoFrameCoordinateSnapshot coordinates) {
            this.bufferIndex = bufferIndex;
            this.frameTick = frameTick;
            this.slotCount = slotCount;
            this.coordinates = coordinates;
        }
        int bufferIndex() { return bufferIndex; }
        int frameTick() { return frameTick; }
        int slotCount() { return slotCount; }
        DemoFrameCoordinateSnapshot coordinates() { return coordinates; }
    }

    private final DemoInterpreterRuntimeController controller;

    DemoTimedGateRuntimePort(DemoInterpreterRuntimeController controller) {
        if (controller == null) throw new IllegalArgumentException("runtime controller is required");
        this.controller = controller;
    }

    FrameSnapshot beginFrame() {
        int bufferIndex = controller.selectedBufferIndex();
        if (bufferIndex < 0)
            throw new IllegalStateException("cannot execute timed gates without a selected buffer");
        int tick = controller.frameTick();
        int slots = controller.runtimeLayoutSlotCount(bufferIndex);
        DemoFrameCoordinateSnapshot coordinates = controller.frameCoordinateSnapshot();
        if (coordinates == null)
            throw new IllegalStateException("frame coordinates must be published before timed-gate execution");
        return new FrameSnapshot(bufferIndex, tick, slots, coordinates);
    }

    DemoLegacyBufferLayout.RecordSlot record(FrameSnapshot frame, int slotIndex) {
        requireFrame(frame);
        if (slotIndex < 0 || slotIndex >= frame.slotCount())
            throw new IndexOutOfBoundsException("record slot " + slotIndex);
        return controller.runtimeRecordSlot(frame.bufferIndex(), slotIndex);
    }

    void publishCompletion(FrameSnapshot frame, int slotIndex) {
        requireFrame(frame);
        controller.markRecordComplete(frame.bufferIndex(), slotIndex);
    }

    void completeFrame(FrameSnapshot frame) {
        requireFrame(frame);
        controller.completeFrame(frame.bufferIndex(), frame.frameTick());
    }

    DemoFrameCoordinateSnapshot coordinates(FrameSnapshot frame) {
        requireFrame(frame);
        return frame.coordinates();
    }

    boolean isRecordComplete(FrameSnapshot frame, int slotIndex) {
        requireFrame(frame);
        return controller.isRecordComplete(frame.bufferIndex(), slotIndex);
    }

    private void requireFrame(FrameSnapshot frame) {
        if (frame == null) throw new IllegalArgumentException("frame snapshot is required");
        if (controller.selectedBufferIndex() != frame.bufferIndex()
                || controller.frameTick() != frame.frameTick()
                || !controller.isCurrentFrameCoordinateSnapshot(frame.coordinates())) {
            throw new IllegalStateException("timed-gate frame snapshot is stale");
        }
    }
}
