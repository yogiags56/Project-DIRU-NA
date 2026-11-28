package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class DemoTimedGateMutationAdapterTest {
    private static byte[] leaf(int opcode, int length) {
        byte[] b = new byte[length]; b[0] = (byte) opcode; return b;
    }
    private static void u16(byte[] b, int at, int value) {
        b[at] = (byte) value; b[at + 1] = (byte) (value >>> 8);
    }
    private static DemoOpcodeTimedGateTransitionPlanner.Plan plan(
            DemoLegacyBufferLayout.RecordSlot slot, int tick,
            short px, short py, short cx, short cy) {
        return new DemoOpcodeTimedGateTransitionPlanner().plan(
                slot, tick, px, py, cx, cy);
    }

    @Test public void appliesSentinelAndCompletionWritesToTargetRecord() {
        byte[] b = leaf(1, 12); u16(b, 6, 1); u16(b, 8, 10000); u16(b, 10, 10000);
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(b).slot(0);
        DemoOpcodeTimedGateTransitionPlanner.Plan p =
                plan(slot, 2, (short) 0x1234, (short) 0x2345, (short) 0, (short) 0);
        DemoTimedGateMutationAdapter.ApplyResult result =
                new DemoTimedGateMutationAdapter().apply(slot, p);
        assertEquals(5, result.writesApplied());
        assertTrue(result.completionWritten());
        assertEquals(0x1234, slot.readBackingU16(8));
        assertEquals(0x2345, slot.readBackingU16(10));
        assertEquals(1, slot.readBackingU8(1));
    }

    @Test public void packedGroupMutationDoesNotTouchSiblingRecord() {
        byte[] group = new byte[]{
                0, 2, 6, 0, 0, 0, 6, 0, 0, 0,
                6, 0, 0, 0, 0, 0, 0, 0,
                8, 0, 0, 0, 0, 0, 0, 0
        };
        DemoLegacyBufferLayout layout = DemoLegacyBufferLayout.packedGroup(group);
        DemoLegacyBufferLayout.RecordSlot first = layout.slot(0);
        DemoLegacyBufferLayout.RecordSlot second = layout.slot(1);
        int siblingBefore = second.readBackingU8(1);

        DemoOpcodeTimedGateTransitionPlanner.Plan p =
                plan(first, 1, (short) 0, (short) 0, (short) 0, (short) 0);
        new DemoTimedGateMutationAdapter().apply(first, p);

        assertEquals(siblingBefore, second.readBackingU8(1));
        assertEquals(1, first.readBackingU8(1));
    }

    @Test public void preflightRejectsCrossRecordWriteWithoutPartialMutation() {
        byte[] group = new byte[]{
                0, 2, 4, 0, 0, 0, 8, 0, 0, 0,
                1, 0, 0, 0,
                8, 0, 0, 0, 0x10, 0x27, 0x10, 0x27
        };
        DemoLegacyBufferLayout layout = DemoLegacyBufferLayout.packedGroup(group);
        DemoLegacyBufferLayout.RecordSlot first = layout.slot(0);
        DemoOpcodeTimedGateTransitionPlanner.Plan p =
                plan(first, 1, (short) 0x1234, (short) 0x2345, (short) 0, (short) 0);
        byte before = (byte) first.readBackingU8(1);

        try {
            new DemoTimedGateMutationAdapter().apply(first, p);
            fail("plan containing out-of-record coordinate writes must be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals(before, (byte) first.readBackingU8(1));
            assertEquals(0, layout.slot(1).readBackingU8(1));
        }
    }

    @Test public void rejectsPlanForDifferentOpcodeBeforeMutation() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(leaf(4, 16)).slot(0);
        DemoOpcodeTimedGateTransitionPlanner.Plan wrong =
                plan(DemoLegacyBufferLayout.topLevelLeaf(leaf(6, 16)).slot(0),
                        10, (short) 0, (short) 0, (short) 0, (short) 0);
        try {
            new DemoTimedGateMutationAdapter().apply(slot, wrong);
            fail("opcode mismatch must fail closed");
        } catch (IllegalArgumentException expected) {
            assertEquals(0, slot.readBackingU8(1));
        }
    }
}
