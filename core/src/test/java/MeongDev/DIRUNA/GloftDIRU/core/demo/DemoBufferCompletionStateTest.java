package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class DemoBufferCompletionStateTest {
    private static DemoLegacyBufferLayout leaf(int opcode) {
        return DemoLegacyBufferLayout.topLevelLeaf(new byte[]{(byte) opcode, 0});
    }

    private static DemoLegacyBufferLayout group(int... opcodes) {
        int count = opcodes.length;
        byte[] bytes = new byte[2 + count * 4 + count * 2];
        bytes[0] = 0;
        bytes[1] = (byte) count;
        int cursor = 2 + count * 4;
        for (int i = 0; i < count; i++) {
            bytes[2 + i * 4] = 2;
            bytes[cursor] = (byte) opcodes[i];
            bytes[cursor + 1] = 0;
            cursor += 2;
        }
        return DemoLegacyBufferLayout.packedGroup(bytes);
    }

    @Test public void ordinaryRecordStartsIncompleteAndRequiresExactOne() {
        DemoBufferCompletionState state = new DemoBufferCompletionState(leaf(4));
        assertFalse(state.isRecordComplete(0));
        state.markRecordComplete(0);
        assertTrue(state.isRecordComplete(0));
        assertTrue(state.isBufferComplete());
    }

    @Test public void groupCompletesOnlyAfterEveryChildCompletes() {
        DemoBufferCompletionState state = new DemoBufferCompletionState(group(4, 5, 9));
        assertFalse(state.isBufferComplete());
        state.markRecordComplete(0);
        state.markRecordComplete(2);
        assertFalse(state.isBufferComplete());
        state.markRecordComplete(1);
        assertTrue(state.isBufferComplete());
    }

    @Test public void emptyGroupIsVacuouslyComplete() {
        DemoBufferCompletionState state = new DemoBufferCompletionState(group());
        assertTrue(state.isBufferComplete());
        assertEquals(0, state.recordCount());
    }

    @Test public void resetClearsAllRuntimeCompletionWithoutChangingDecodedBytes() {
        byte[] source = new byte[]{0, 2, 2, 0, 0, 0, 2, 0, 0, 0, 4, 0, 5, 0};
        byte[] before = source.clone();
        DemoLegacyBufferLayout layout = DemoLegacyBufferLayout.packedGroup(source);
        DemoBufferCompletionState state = new DemoBufferCompletionState(layout);
        state.markRecordComplete(0);
        state.markRecordComplete(1);
        assertTrue(state.isBufferComplete());

        state.reset();

        assertFalse(state.isBufferComplete());
        assertFalse(state.isRecordComplete(0));
        assertFalse(state.isRecordComplete(1));
        assertArrayEquals(before, source);
    }

    @Test public void invalidRecordIndexFailsClosed() {
        DemoBufferCompletionState state = new DemoBufferCompletionState(leaf(4));
        try {
            state.markRecordComplete(1);
            fail("out of range record index must fail");
        } catch (IndexOutOfBoundsException expected) {
            assertFalse(state.isBufferComplete());
        }
    }
}
