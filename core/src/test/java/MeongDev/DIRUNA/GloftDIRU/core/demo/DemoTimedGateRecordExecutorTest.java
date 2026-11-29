package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class DemoTimedGateRecordExecutorTest {
    private static byte[] record(int opcode, int length) {
        byte[] b = new byte[length]; b[0] = (byte) opcode; return b;
    }
    private static void u16(byte[] b, int at, int value) {
        b[at] = (byte) value; b[at + 1] = (byte) (value >>> 8);
    }

    @Test public void executesOpcode1SentinelResolutionAndCompletionInOneCall() {
        byte[] bytes = record(1, 12);
        u16(bytes, 6, 2); u16(bytes, 8, 10000); u16(bytes, 10, 10000);
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0);

        DemoTimedGateRecordExecutor.ExecutionResult result =
                new DemoTimedGateRecordExecutor().execute(slot, 3,
                        (short) 0x1234, (short) 0x2345, (short) 7, (short) 8);

        assertEquals(1, result.opcode());
        assertEquals(3, result.tick());
        assertEquals(2L, result.limit());
        assertTrue(result.completionRequired());
        assertEquals(5, result.writesApplied());
        assertTrue(result.completionWritten());
        assertEquals(0x1234, slot.readBackingU16(8));
        assertEquals(0x2345, slot.readBackingU16(10));
        assertEquals(1, slot.readBackingU8(1));
    }

    @Test public void equalityDoesNotCompleteButSentinelsAreStillResolved() {
        byte[] bytes = record(13, 12);
        u16(bytes, 6, 5); u16(bytes, 8, 10000); u16(bytes, 10, 10000);
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0);

        DemoTimedGateRecordExecutor.ExecutionResult result =
                new DemoTimedGateRecordExecutor().execute(slot, 5,
                        (short) 1, (short) 2, (short) 0x3456, (short) 0x4567);

        assertFalse(result.completionRequired());
        assertFalse(result.completionWritten());
        assertEquals(4, result.writesApplied());
        assertEquals(0x3456, slot.readBackingU16(8));
        assertEquals(0x4567, slot.readBackingU16(10));
        assertEquals(0, slot.readBackingU8(1));
    }

    @Test public void packedSiblingRemainsUnchangedDuringOneRecordExecution() {
        byte[] group = new byte[]{
                0, 2, 6, 0, 0, 0, 6, 0, 0, 0,
                6, 0, 0, 0, 0, 0,
                8, 0, 0, 0, 0, 0
        };
        DemoLegacyBufferLayout layout = DemoLegacyBufferLayout.packedGroup(group);
        DemoLegacyBufferLayout.RecordSlot first = layout.slot(0);
        DemoLegacyBufferLayout.RecordSlot second = layout.slot(1);
        int siblingBefore = second.readBackingU8(1);

        DemoTimedGateRecordExecutor.ExecutionResult result =
                new DemoTimedGateRecordExecutor().execute(first, 2,
                        (short) 0, (short) 0, (short) 0, (short) 0);

        assertTrue(result.completionWritten());
        assertEquals(1, first.readBackingU8(1));
        assertEquals(siblingBefore, second.readBackingU8(1));
    }

    @Test public void unsupportedOpcodeFailsWithoutMutation() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(25, 8)).slot(0);
        try {
            new DemoTimedGateRecordExecutor().execute(slot, 1,
                    (short) 0, (short) 0, (short) 0, (short) 0);
            fail("unsupported opcode must fail closed");
        } catch (IllegalArgumentException expected) {
            assertEquals(0, slot.readBackingU8(1));
        }
    }
}
