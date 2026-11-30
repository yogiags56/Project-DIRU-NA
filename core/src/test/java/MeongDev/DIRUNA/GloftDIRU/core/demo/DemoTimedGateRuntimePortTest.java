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
}
