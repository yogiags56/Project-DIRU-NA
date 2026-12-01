package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class DemoInterpreterRuntimeControllerTest {
    private static DemoScriptNormalizer.NormalizedScript script(int... wire) {
        byte[] bytes = new byte[wire.length];
        for (int i = 0; i < wire.length; i++) bytes[i] = (byte) wire[i];
        return DemoScriptNormalizer.normalize(DemoScriptRecordDecoder.decode(bytes));
    }

    @Test public void resetClearsRuntimeAndOverlayAndMovesRevealBaseline() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(2,0,7,7), 100L);
        DemoInterpreterRuntimeState state = controller.runtimeState();
        DemoInterpreterRuntimeController.OverlayState overlay = controller.overlayState();

        state.buffers().get(0).setCompleted(true);
        state.setSkipRequested(true);
        state.advanceTick();
        overlay.setEnabled(true);
        overlay.setPosition(12, 24);
        overlay.setSpriteFrame(3, 4);
        overlay.setControlIcon(2);
        overlay.setLineBoundaryCount(5);

        controller.reset(500L);

        assertEquals(0, state.tick());
        assertEquals(0, state.selectedBufferIndex());
        assertFalse(state.skipRequested());
        assertFalse(state.buffers().get(0).isCompleted());
        assertFalse(overlay.isEnabled());
        assertEquals(0, overlay.x());
        assertEquals(0, overlay.y());
        assertEquals(0, overlay.sprite());
        assertEquals(0, overlay.frame());
        assertEquals(0, overlay.controlIcon());
        assertEquals(0, overlay.lineBoundaryCount());
        assertEquals(500L, controller.textRevealBaselineMillis());
    }

    @Test public void textRevealClockUsesIndependentOneSecondGate() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0,7), 1000L);

        assertFalse(controller.isTextRevealIntervalElapsed(1999L));
        assertTrue(controller.isTextRevealIntervalElapsed(2000L));
        assertTrue(controller.consumeTextRevealInterval(2000L));
        assertEquals(2000L, controller.textRevealBaselineMillis());
        assertFalse(controller.consumeTextRevealInterval(2999L));
        assertTrue(controller.consumeTextRevealInterval(3000L));
        assertEquals(3000L, controller.textRevealBaselineMillis());
    }

    @Test public void backwardClockDoesNotConsumeRevealInterval() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0,7), 2000L);

        assertFalse(controller.isTextRevealIntervalElapsed(1500L));
        assertFalse(controller.consumeTextRevealInterval(1500L));
        assertEquals(2000L, controller.textRevealBaselineMillis());
    }

    @Test public void frameTicksAndBufferSelectionRemainIndependentFromRevealClock() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(2,0,7,7), 0L);

        controller.advanceTick();
        controller.advanceTick();

        assertEquals(2, controller.runtimeState().tick());
        assertFalse(controller.isTextRevealIntervalElapsed(999L));
        assertEquals(2, controller.runtimeState().tick());
        assertEquals(0, controller.runtimeState().selectedBufferIndex());
    }

    @Test public void rejectsNegativeInitialAndResetTimes() {
        try {
            new DemoInterpreterRuntimeController(script(0,0), -1L);
            fail("negative initial time must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("time"));
        }

        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(0,0), 0L);
        try {
            controller.reset(-1L);
            fail("negative reset time must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("time"));
        }
    }
    @Test public void packedGroupCompletionUsesCanonicalRuntimeChildren() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0, 0,2, 7,7), 0L);

        assertEquals(2, controller.runtimeLayoutSlotCount(0));
        assertTrue(controller.runtimeLayoutMatchesRecord(0, 0));
        assertTrue(controller.runtimeLayoutMatchesRecord(0, 1));
        assertFalse(controller.isRecordComplete(0, 0));
        assertFalse(controller.isBufferComplete(0));

        controller.markRecordComplete(0, 0);
        assertTrue(controller.isRecordComplete(0, 0));
        assertFalse(controller.isRecordComplete(0, 1));
        assertFalse(controller.isBufferComplete(0));

        controller.markRecordComplete(0, 1);
        assertTrue(controller.isRecordComplete(0, 1));
        assertTrue(controller.isBufferComplete(0));
        assertTrue(controller.runtimeState().buffers().get(0).isCompleted());
    }

    @Test public void topLevelLeafUsesSlotZeroAndRejectsOtherSlots() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0, 7), 0L);

        assertEquals(1, controller.runtimeLayoutSlotCount(0));
        assertTrue(controller.runtimeLayoutMatchesRecord(0, 0));
        assertFalse(controller.isRecordComplete(0, 0));
        controller.markRecordComplete(0, 0);
        assertTrue(controller.isRecordComplete(0, 0));
        assertTrue(controller.isBufferComplete(0));

        try {
            controller.markRecordComplete(0, 1);
            fail("leaf must expose only slot zero");
        } catch (IndexOutOfBoundsException expected) {
            assertTrue(controller.isRecordComplete(0, 0));
        }
    }

    @Test public void emptyPackedGroupIsCompleteAndHasNoRecordSlots() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0, 0,0), 0L);

        assertEquals(0, controller.runtimeLayoutSlotCount(0));
        assertTrue(controller.isBufferComplete(0));
        try {
            controller.isRecordComplete(0, 0);
            fail("empty group has no record slots");
        } catch (IndexOutOfBoundsException expected) {
            assertTrue(controller.isBufferComplete(0));
        }
    }

    @Test public void resetClearsCanonicalPackedGroupCompletion() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0, 0,2, 7,7), 0L);
        controller.markRecordComplete(0, 0);
        controller.markRecordComplete(0, 1);
        assertTrue(controller.isBufferComplete(0));

        controller.reset(10L);

        assertFalse(controller.isRecordComplete(0, 0));
        assertFalse(controller.isRecordComplete(0, 1));
        assertFalse(controller.isBufferComplete(0));
        assertEquals(2, controller.runtimeLayoutSlotCount(0));
    }

    @Test public void completionAccessRejectsInvalidBufferIndex() {
        DemoInterpreterRuntimeController controller =
                new DemoInterpreterRuntimeController(script(1,0, 7), 0L);
        try {
            controller.isBufferComplete(1);
            fail("invalid buffer index must be rejected");
        } catch (IndexOutOfBoundsException expected) {
            assertFalse(controller.isBufferComplete(0));
        }
    }

}
