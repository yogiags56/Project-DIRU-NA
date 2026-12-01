package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class DemoTimedGateBufferExecutorTest {
    private static byte[] leaf(int opcode, int length) {
        byte[] bytes = new byte[length];
        bytes[0] = (byte) opcode;
        return bytes;
    }

    private static void u16(byte[] bytes, int offset, int value) {
        bytes[offset] = (byte) value;
        bytes[offset + 1] = (byte) (value >>> 8);
    }

    private static void u32(byte[] bytes, int offset, long value) {
        for (int i = 0; i < 4; i++) bytes[offset + i] = (byte) (value >>> (8 * i));
    }

    private static DemoLegacyBufferLayout group(byte[]... children) {
        int total = 2 + children.length * 4;
        for (byte[] child : children) total += child.length;
        byte[] packed = new byte[total];
        packed[0] = 0;
        packed[1] = (byte) children.length;
        int cursor = 2 + children.length * 4;
        for (int i = 0; i < children.length; i++) {
            int length = children[i].length;
            packed[2 + i * 4] = (byte) length;
            packed[3 + i * 4] = (byte) (length >>> 8);
            packed[4 + i * 4] = (byte) (length >>> 16);
            packed[5 + i * 4] = (byte) (length >>> 24);
            System.arraycopy(children[i], 0, packed, cursor, length);
            cursor += length;
        }
        return DemoLegacyBufferLayout.packedGroup(packed);
    }

    @Test public void everyChildUsesSameFrameTickAndTickAdvancesOnce() {
        byte[] first = leaf(4, 16);
        u16(first, 14, 0); // strict gate passes at frame tick 1
        byte[] second = leaf(4, 16);
        u16(second, 14, 1); // equality at frame tick 1 does not pass
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(first, second)));
        selection.resetAndSelectFirst();
        selection.completeTick(); // frame tick is now 1

        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);

        assertEquals(1, result.frameTick());
        assertEquals(2, result.records().size());
        assertEquals(4, result.records().get(0).opcode());
        assertTrue(result.records().get(0).completionWritten());
        assertEquals(1, result.records().get(1).limit());
        assertFalse(result.records().get(1).completionWritten());
        assertEquals(2, result.tickAfter());
        assertEquals(2, selection.tickCounter());
    }

    @Test public void opcode6UsesUnsignedLimitAndSameFrameBoundary() {
        byte[] first = leaf(6, 8);
        u32(first, 2, 0xFFFFFFFFL);
        byte[] second = leaf(6, 8);
        u32(second, 2, 0);
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(first, second)));
        selection.resetAndSelectFirst();
        selection.completeTick(); // frame tick 1: second gate is strictly past zero

        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);

        assertEquals(1, result.frameTick());
        assertEquals(0xFFFFFFFFL, result.records().get(0).limit());
        assertFalse(result.records().get(0).completionWritten());
        assertTrue(result.records().get(1).completionWritten());
        assertEquals(2, selection.tickCounter());
    }

    @Test public void failedLaterRecordDoesNotAdvanceFrameTick() {
        byte[] timed = leaf(4, 16);
        u16(timed, 14, 0);
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(timed, leaf(3, 2))));
        selection.resetAndSelectFirst();
        selection.completeTick(); // first record completes before unsupported sibling

        try {
            new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                    selection, (short) 0, (short) 0, (short) 0, (short) 0);
            fail("unsupported later opcode must fail closed");
        } catch (IllegalArgumentException expected) {
            assertEquals(1, selection.tickCounter());
            // Earlier record's complete per-record commit is retained. There
            // is no claim of whole-buffer rollback.
            assertEquals(1, selection.currentBuffer().slot(0).readBackingU8(1));
        }
    }

    @Test public void selectingNextBufferResetsTickBeforeNextFrame() {
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(leaf(4, 16)), group(leaf(6, 8))));
        selection.resetAndSelectFirst();
        new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                selection, (short) 0, (short) 0, (short) 0, (short) 0);
        assertEquals(1, selection.tickCounter());

        selection.selectNext();
        assertEquals(0, selection.tickCounter());
        DemoTimedGateBufferExecutor.TickResult next =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);
        assertEquals(0, next.frameTick());
        assertEquals(1, next.tickAfter());
    }

    @Test public void emptyGroupConsumesOneFrameTick() {
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group()));
        selection.resetAndSelectFirst();
        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);
        assertTrue(result.records().isEmpty());
        assertEquals(1, result.tickAfter());
    }
    @Test public void threeSiblingRecordsShareOneTickAcrossMixedTimedOpcodes() {
        byte[] first = leaf(4, 16);
        u16(first, 14, 0);
        byte[] second = leaf(6, 8);
        u32(second, 2, 1);
        byte[] third = leaf(4, 16);
        u16(third, 14, 2);

        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(first, second, third)));
        selection.resetAndSelectFirst();
        selection.completeTick();
        selection.completeTick(); // all siblings must see frame tick 2

        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);

        assertEquals(2, result.frameTick());
        assertEquals(3, result.records().size());
        assertTrue(result.records().get(0).completionWritten());
        assertTrue(result.records().get(1).completionWritten());
        assertFalse(result.records().get(2).completionWritten());
        assertEquals(3, result.tickAfter());
        assertEquals(3, selection.tickCounter());
    }

    @Test public void topLevelLeafExecutesAsSingleRecordFrame() {
        byte[] timed = leaf(4, 16);
        u16(timed, 14, 0);
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(DemoLegacyBufferLayout.topLevelLeaf(timed)));
        selection.resetAndSelectFirst();

        DemoTimedGateBufferExecutor.TickResult result =
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);

        assertEquals(0, result.frameTick());
        assertEquals(1, result.records().size());
        assertFalse(result.records().get(0).completionWritten());
        assertEquals(1, selection.tickCounter());
    }

    @Test public void firstRecordFailureLeavesFrameTickAndFollowingSiblingUntouched() {
        byte[] unsupported = leaf(3, 8);
        byte[] following = leaf(4, 16);
        u16(following, 14, 0);
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(unsupported, following)));
        selection.resetAndSelectFirst();

        try {
            new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                    selection, (short) 0, (short) 0, (short) 0, (short) 0);
            fail("unsupported first record must fail closed");
        } catch (IllegalArgumentException expected) {
            assertEquals(0, selection.tickCounter());
            assertEquals(0, selection.currentBuffer().slot(1).readBackingU8(1));
        }
    }

    @Test public void laterFailureReportsExactCommitBoundaryAndOriginalCause() {
        byte[] completed = leaf(4, 16);
        u16(completed, 14, 0);
        byte[] unsupported = leaf(3, 8);
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(completed, unsupported)));
        selection.resetAndSelectFirst();
        selection.completeTick();

        try {
            new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                    selection, (short) 0, (short) 0, (short) 0, (short) 0);
            fail("unsupported later record must fail closed");
        } catch (DemoTimedGateBufferExecutor.ExecutionException failure) {
            assertEquals(0, failure.bufferIndex());
            assertEquals(1, failure.frameTick());
            assertEquals(1, failure.failedSlotIndex());
            assertEquals(1, failure.committedRecordCount());
            assertTrue(failure.getCause() instanceof IllegalArgumentException);
            assertEquals(1, selection.tickCounter());
            assertEquals(1, selection.currentBuffer().slot(0).readBackingU8(1));
        }
    }

    @Test public void retryAfterFailureIsExplicitlyRepeatableWithoutTickAdvance() {
        byte[] completed = leaf(4, 16);
        u16(completed, 14, 0);
        DemoBufferSelectionState selection = new DemoBufferSelectionState(
                Arrays.asList(group(completed, leaf(3, 8))));
        selection.resetAndSelectFirst();
        selection.completeTick();

        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                new DemoTimedGateBufferExecutor().executeCurrentBufferTick(
                        selection, (short) 0, (short) 0, (short) 0, (short) 0);
                fail("unsupported later record must continue to fail closed");
            } catch (DemoTimedGateBufferExecutor.ExecutionException failure) {
                assertEquals(1, failure.frameTick());
                assertEquals(1, failure.failedSlotIndex());
                assertEquals(1, failure.committedRecordCount());
                assertEquals(1, selection.tickCounter());
                assertEquals(1, selection.currentBuffer().slot(0).readBackingU8(1));
            }
        }
    }

}
