package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class DemoTimedGateRuntimePortTest {
    private static DemoScriptNormalizer.NormalizedScript opcode4Script() {
        byte[] wire = new byte[2 + 1 + 14];
        wire[0] = 1;
        wire[1] = 0;
        wire[2] = 4;
        return DemoScriptNormalizer.normalize(DemoScriptRecordDecoder.decode(wire));
    }

    private static DemoScriptNormalizer.NormalizedScript unsupportedScript() {
        return DemoScriptNormalizer.normalize(DemoScriptRecordDecoder.decode(
                new byte[]{1, 0, 7}));
    }

    @Test public void executorUsesCanonicalTickAndPublishesCanonicalCompletion() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        controller.advanceTick(); // opcode-4 limit is zero; strict tick > limit

        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        controller, (short) 0, (short) 0, (short) 0, (short) 0);

        assertEquals(0, result.bufferIndex());
        assertEquals(1, result.frameTick());
        assertEquals(2, result.tickAfter());
        assertEquals(2, controller.runtimeState().tick());
        assertTrue(controller.isRecordComplete(0, 0));
        assertTrue(controller.isBufferComplete(0));
        assertEquals(1, controller.runtimeRecordSlot(0, 0).readBackingU8(1));
    }

    @Test public void failedCanonicalFrameKeepsTickAndDoesNotPublishCompletion() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(unsupportedScript(), 0L);
        try {
            new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                    controller, (short) 0, (short) 0, (short) 0, (short) 0);
            fail("unsupported opcode must fail closed");
        } catch (DemoTimedGateBufferExecutor.ExecutionException failure) {
            assertEquals(0, failure.bufferIndex());
            assertEquals(0, failure.frameTick());
            assertEquals(0, failure.failedSlotIndex());
            assertEquals(0, failure.committedRecordCount());
            assertEquals(0, controller.runtimeState().tick());
            assertFalse(controller.isRecordComplete(0, 0));
        }
    }

    @Test public void staleFrameSnapshotCannotPublishOrAdvanceCanonicalTick() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        controller.updateFrameCoordinates((short) 1, (short) 2,
                (short) 3, (short) 4);
        DemoTimedGateRuntimePort port = new DemoTimedGateRuntimePort(controller);
        DemoTimedGateRuntimePort.FrameSnapshot snapshot = port.beginFrame();
        controller.advanceTick();

        try {
            port.completeFrame(snapshot);
            fail("stale frame must not advance canonical clock");
        } catch (IllegalStateException expected) {
            assertEquals(1, controller.runtimeState().tick());
            assertFalse(controller.isRecordComplete(0, 0));
        }
    }

    @Test public void executorLeavesNormalizedSourceBytesUnchanged() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        byte[] before = controller.runtimeState().buffers().get(0).copyNormalizedBytes();
        controller.advanceTick(); // opcode 4 completes only when tick > its zero limit

        new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                controller, (short) 0, (short) 0, (short) 0, (short) 0);

        assertArrayEquals(before,
                controller.runtimeState().buffers().get(0).copyNormalizedBytes());
        assertTrue(controller.isRecordComplete(0, 0));
    }
    @Test public void canonicalExecutorRequiresPublishedCoordinateSnapshot() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        try {
            new DemoTimedGateBufferExecutor().executeCurrentBufferTick(controller);
            fail("coordinates must be published by the session owner");
        } catch (IllegalStateException expected) {
            assertEquals(0, controller.runtimeState().tick());
            assertFalse(controller.isRecordComplete(0, 0));
        }
    }

    @Test public void framePortCapturesOneImmutableCoordinateSnapshot() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        DemoFrameCoordinateSnapshot coordinates =
                new DemoFrameCoordinateSnapshot((short) 11, (short) -12,
                        (short) 23, (short) -24);
        controller.updateFrameCoordinates(coordinates.cameraOffsetX(), coordinates.cameraOffsetY(),
                coordinates.scriptInterpolationX(), coordinates.scriptInterpolationY());
        DemoTimedGateRuntimePort port = new DemoTimedGateRuntimePort(controller);
        DemoTimedGateRuntimePort.FrameSnapshot frame = port.beginFrame();

        assertEquals(11, port.coordinates(frame).cameraOffsetX());
        assertEquals(-12, port.coordinates(frame).cameraOffsetY());
        assertEquals(23, port.coordinates(frame).scriptInterpolationX());
        assertEquals(-24, port.coordinates(frame).scriptInterpolationY());

        controller.updateFrameCoordinates((short) 99, (short) 99,
                (short) 99, (short) 99);
        try {
            port.coordinates(frame);
            fail("replacing coordinates must invalidate the captured frame");
        } catch (IllegalStateException expected) {
            assertEquals(0, controller.runtimeState().tick());
        }
    }

    @Test public void canonicalExecutorConsumesPublishedSnapshotAndAdvancesOnce() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        controller.updateFrameCoordinates((short) 1, (short) 2,
                (short) 3, (short) 4);
        controller.advanceTick();

        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(controller);

        assertEquals(1, result.frameTick());
        assertEquals(2, result.tickAfter());
        assertTrue(controller.isRecordComplete(0, 0));
    }

    @Test public void resetInvalidatesPreviouslyPublishedCoordinates() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(opcode4Script(), 0L);
        controller.updateFrameCoordinates((short) 1, (short) 2,
                (short) 3, (short) 4);
        controller.reset(10L);
        try {
            new DemoTimedGateBufferExecutor().executeCurrentBufferTick(controller);
            fail("reset must clear the old coordinate sample");
        } catch (IllegalStateException expected) {
            assertEquals(0, controller.runtimeState().tick());
        }
    }

}
