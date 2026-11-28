package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class DemoBufferTickTraceExecutorTest {
    private static DemoLegacyBufferLayout leaf(int opcode, int length) {
        byte[] bytes = new byte[length];
        bytes[0] = (byte) opcode;
        return DemoLegacyBufferLayout.topLevelLeaf(bytes);
    }

    private static DemoLegacyBufferLayout group(byte[]... children) {
        int count = children.length;
        int total = 2 + count * 4;
        for (byte[] child : children) total += child.length;
        byte[] bytes = new byte[total];
        bytes[0] = 0;
        bytes[1] = (byte) count;
        int cursor = 2 + count * 4;
        for (int i = 0; i < count; i++) {
            int length = children[i].length;
            bytes[2 + i * 4] = (byte) length;
            bytes[2 + i * 4 + 1] = (byte) (length >>> 8);
            bytes[2 + i * 4 + 2] = (byte) (length >>> 16);
            bytes[2 + i * 4 + 3] = (byte) (length >>> 24);
            System.arraycopy(children[i], 0, bytes, cursor, length);
            cursor += length;
        }
        return DemoLegacyBufferLayout.packedGroup(bytes);
    }

    private static DemoBufferTickTraceExecutor executor(DemoBufferSelectionState selection) {
        return new DemoBufferTickTraceExecutor(selection,
                DemoOpcodeHandlerRegistry.dryRunRegistry());
    }

    @Test public void traversesEveryGroupChildInPackedOrderAndTicksExactlyOnce() {
        DemoLegacyBufferLayout group = group(
                new byte[]{4,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0},
                new byte[]{6,0,1,0,0,0,0,0},
                new byte[]{2,0,0,0,0,0,0,0,0,0,0,0});
        DemoBufferSelectionState selection = new DemoBufferSelectionState(Arrays.asList(group));
        selection.resetAndSelectFirst();

        DemoBufferTickTraceExecutor.TickResult result = executor(selection)
                .traceCurrentBufferTick(false);

        assertEquals(0, result.bufferIndex());
        assertEquals(0, result.tickBefore());
        assertEquals(1, result.tickAfter());
        assertEquals(1, selection.tickCounter());
        assertEquals(3, result.records().size());
        assertEquals(0, result.records().get(0).slotIndex());
        assertEquals(4, result.records().get(0).opcode());
        assertEquals(1, result.records().get(1).slotIndex());
        assertEquals(6, result.records().get(1).opcode());
        assertEquals(2, result.records().get(2).opcode());
    }

    @Test public void ordinaryBufferIsOneRecordAndOneTick() {
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(leaf(4, 16)));
        selection.resetAndSelectFirst();

        DemoBufferTickTraceExecutor.TickResult result = executor(selection)
                .traceCurrentBufferTick(false);

        assertEquals(1, result.records().size());
        assertEquals(1, result.tickAfter());
    }

    @Test public void skipModeUsesAuditedAllowListPerChild() {
        DemoLegacyBufferLayout group = group(
                new byte[]{4,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0},
                new byte[]{5,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
                new byte[]{9,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0});
        DemoBufferSelectionState selection = new DemoBufferSelectionState(Arrays.asList(group));
        selection.resetAndSelectFirst();

        DemoBufferTickTraceExecutor.TickResult result = executor(selection)
                .traceCurrentBufferTick(true);

        assertTrue(result.records().get(0).isSkipped());
        assertFalse(result.records().get(1).isSkipped());
        assertFalse(result.records().get(2).isSkipped());
        assertEquals(1, result.tickAfter());
    }

    @Test public void unsupportedChildFailsWithoutIncrementingPartialTick() {
        DemoLegacyBufferLayout group = group(
                new byte[]{4,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0},
                new byte[]{3,0});
        DemoBufferSelectionState selection = new DemoBufferSelectionState(Arrays.asList(group));
        selection.resetAndSelectFirst();
        try {
            executor(selection).traceCurrentBufferTick(false);
            fail("unsupported child must stop traversal");
        } catch (IllegalArgumentException expected) {
            assertEquals(0, selection.tickCounter());
        }
    }

    @Test public void failedTraversalDoesNotPublishEarlierSkippedCompletion() {
        DemoLegacyBufferLayout group = group(
                new byte[]{4,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0},
                new byte[]{3,0});
        DemoBufferSelectionState selection = new DemoBufferSelectionState(Arrays.asList(group));
        selection.resetAndSelectFirst();

        try {
            executor(selection).traceCurrentBufferTick(true);
            fail("unsupported child must stop traversal");
        } catch (IllegalArgumentException expected) {
            assertFalse(selection.currentCompletionState().isRecordComplete(0));
            assertFalse(selection.currentCompletionState().isRecordComplete(1));
            assertEquals(0, selection.tickCounter());
        }
    }

    @Test public void skipModeMarksNonAllowListedRecordsCompleteInRuntimeSidecar() {
        DemoLegacyBufferLayout group = group(
                new byte[]{4,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0},
                new byte[]{5,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
                new byte[]{9,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0});
        DemoBufferSelectionState selection = new DemoBufferSelectionState(Arrays.asList(group));
        selection.resetAndSelectFirst();

        executor(selection).traceCurrentBufferTick(true);

        assertTrue(selection.currentCompletionState().isRecordComplete(0));
        assertFalse(selection.currentCompletionState().isRecordComplete(1));
        assertFalse(selection.currentCompletionState().isRecordComplete(2));
        assertFalse(selection.isCurrentBufferComplete());
        assertEquals(1, selection.tickCounter());
     }

    @Test public void emptyGroupTraversesZeroRecordsButCompletesOneTick() {
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group()));
        selection.resetAndSelectFirst();

        DemoBufferTickTraceExecutor.TickResult result = executor(selection)
                .traceCurrentBufferTick(false);

        assertTrue(result.records().isEmpty());
        assertEquals(1, result.tickAfter());
    }

    @Test public void noSelectedBufferRejectsTick() {
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                java.util.Collections.<DemoLegacyBufferLayout>emptyList());
        selection.resetAndSelectFirst();
        try {
            executor(selection).traceCurrentBufferTick(false);
            fail("no selected buffer must reject tick");
        } catch (IllegalStateException expected) {
            assertEquals(0, selection.tickCounter());
        }
    }
}
