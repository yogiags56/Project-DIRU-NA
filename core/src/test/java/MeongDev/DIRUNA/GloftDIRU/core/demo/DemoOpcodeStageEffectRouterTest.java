package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class DemoOpcodeStageEffectRouterTest {
    private static final class FakeStage implements DemoStageMutationAdapter.StageGrid {
        final List<String> writes = new ArrayList<String>();
        public int width() { return 4; }
        public int height() { return 4; }
        public void setPlayerLayer(int x, int y, byte value) { writes.add("P:" + x + ":" + y + ":" + value); }
        public void setBackground(int x, int y, int value) { writes.add("B:" + x + ":" + y + ":" + value); }
        public void setForeground(int x, int y, short value) { writes.add("F:" + x + ":" + y + ":" + value); }
    }

    private static DemoLegacyBufferLayout.RecordSlot callbackRecord(int opcode) {
        return DemoLegacyBufferLayout.topLevelLeaf(new byte[]{
                (byte) opcode, 0, 1, 0, 2, 0, 7, 0
        }).slot(0);
    }

    private static DemoLegacyBufferLayout.RecordSlot compositeRecord(int opcode) {
        byte[] bytes = new byte[]{(byte) opcode, 0, 1, 0, 2, 0, 7, 0};
        // Opcode 26 reads a u32 at +6 from shared packed storage. Preserve
        // the two following sibling bytes exactly as the audited executor tests.
        byte[] group = new byte[]{
                0, 2,
                8, 0, 0, 0,
                2, 0, 0, 0,
                bytes[0], bytes[1], bytes[2], bytes[3],
                bytes[4], bytes[5], bytes[6], bytes[7],
                52, 0
        };
        return DemoLegacyBufferLayout.packedGroup(group).slot(0);
    }

    @Test public void routesCallbackFamilyThroughSingleCallbackExecutor() {
        FakeStage stage = new FakeStage();
        DemoOpcodeStageEffectRouter router =
                new DemoOpcodeStageEffectRouter(new DemoStageMutationAdapter(stage));

        DemoOpcodeStageEffectRouter.Result result = router.execute(callbackRecord(9));

        assertEquals(9, result.entryOpcode());
        assertFalse(result.isComposite());
        assertEquals(Arrays.asList("P:1:2:0", "B:1:2:7"), stage.writes);
    }

    @Test public void routesCompositeFamilyThroughOrderedCompositeExecutor() {
        FakeStage stage = new FakeStage();
        DemoOpcodeStageEffectRouter router =
                new DemoOpcodeStageEffectRouter(new DemoStageMutationAdapter(stage));

        DemoOpcodeStageEffectRouter.Result result = router.execute(compositeRecord(26));

        assertEquals(26, result.entryOpcode());
        assertTrue(result.isComposite());
        assertNull(result.callbackResult());
        assertNotNull(result.compositeResult());
        assertEquals(Arrays.asList(
                "B:1:2:3407879",
                "P:1:2:7", "B:1:2:0",
                "P:1:2:0", "B:1:2:7"), stage.writes);
    }

    @Test public void unsupportedOpcodeFailsClosedWithoutWrites() {
        FakeStage stage = new FakeStage();
        DemoOpcodeStageEffectRouter router =
                new DemoOpcodeStageEffectRouter(new DemoStageMutationAdapter(stage));
        try {
            router.execute(callbackRecord(4));
            fail("opcode 4 has no audited stage-cell route");
        } catch (IllegalArgumentException expected) {
            assertTrue(stage.writes.isEmpty());
        }
    }
}
