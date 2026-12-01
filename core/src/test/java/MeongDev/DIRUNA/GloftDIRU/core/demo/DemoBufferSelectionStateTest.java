package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class DemoBufferSelectionStateTest {
    private static DemoLegacyBufferLayout leaf(int opcode) {
        return DemoLegacyBufferLayout.topLevelLeaf(new byte[]{(byte) opcode, 0});
    }

    @Test public void resetSelectsFirstBufferAndResetsEveryCompletionSidecar() {
        DemoBufferSelectionState state = new DemoBufferSelectionState(
                Arrays.asList(leaf(4), leaf(5), leaf(9)));
        state.resetAndSelectFirst();
        state.currentCompletionState().markRecordComplete(0);
        state.selectNext();
        state.currentCompletionState().markRecordComplete(0);
        state.completeTick();

        DemoLegacyBufferLayout selected = state.resetAndSelectFirst();

        assertNotNull(selected);
        assertEquals(0, state.selectedIndex());
        assertEquals(0, state.tickCounter());
        assertFalse(state.currentCompletionState().isRecordComplete(0));
        assertFalse(state.completionStateAt(1).isRecordComplete(0));
        assertFalse(state.completionStateAt(2).isRecordComplete(0));
    }

    @Test public void selectNextAdvancesOnceAndResetsTickWithoutExecutingRecords() {
        DemoBufferSelectionState state = new DemoBufferSelectionState(
                Arrays.asList(leaf(4), leaf(5)));
        state.resetAndSelectFirst();
        state.completeTick();
        state.completeTick();
        state.currentCompletionState().markRecordComplete(0);

        DemoLegacyBufferLayout second = state.selectNext();

        assertNotNull(second);
        assertEquals(1, state.selectedIndex());
        assertEquals(0, state.tickCounter());
        assertFalse(state.currentCompletionState().isRecordComplete(0));
        assertTrue(state.completionStateAt(0).isRecordComplete(0));
    }

    @Test public void selectingPastLastBufferReturnsNullAndRemainsUnselected() {
        DemoBufferSelectionState state = new DemoBufferSelectionState(
                Collections.singletonList(leaf(4)));
        state.resetAndSelectFirst();
        state.completeTick();

        assertNull(state.selectNext());
        assertFalse(state.hasSelection());
        assertNull(state.currentBuffer());
        assertNull(state.currentCompletionState());
        assertEquals(0, state.tickCounter());
        assertNull(state.selectNext());
    }

    @Test public void emptyBufferSequenceResetsToNoSelection() {
        DemoBufferSelectionState state = new DemoBufferSelectionState(
                Collections.<DemoLegacyBufferLayout>emptyList());
        assertNull(state.resetAndSelectFirst());
        assertFalse(state.hasSelection());
        assertEquals(-1, state.selectedIndex());
        assertNull(state.selectNext());
    }

    @Test public void tickCannotAdvanceWithoutSelectedBuffer() {
        DemoBufferSelectionState state = new DemoBufferSelectionState(
                Collections.<DemoLegacyBufferLayout>emptyList());
        try {
            state.completeTick();
            fail("tick without selection must fail");
        } catch (IllegalStateException expected) {
            assertEquals(0, state.tickCounter());
        }
    }

    @Test public void nullBuffersAreRejected() {
        try {
            new DemoBufferSelectionState(Arrays.asList(leaf(4), null));
            fail("null buffer must fail");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("null"));
        }
    }
}
