package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoOpcodeSemanticCommandAdapterTest {
    private static void put16(byte[] b, int offset, int value) {
        b[offset] = (byte) value;
        b[offset + 1] = (byte) (value >>> 8);
    }

    private static DemoLegacyBufferLayout.RecordSlot opcode13() {
        byte[] b = new byte[12];
        b[0] = 13;
        put16(b, 2, 0); put16(b, 4, 100); put16(b, 6, 4);
        put16(b, 8, 80); put16(b, 10, 20);
        return DemoLegacyBufferLayout.topLevelLeaf(b).slot(0);
    }

    private static DemoLegacyBufferLayout.RecordSlot opcode4() {
        byte[] b = new byte[16];
        b[0] = 4;
        put16(b, 2, 10); put16(b, 4, 30); put16(b, 6, 90);
        put16(b, 10, 2); put16(b, 12, 7); put16(b, 14, 4);
        return DemoLegacyBufferLayout.topLevelLeaf(b).slot(0);
    }

    private final DemoOpcodeSemanticCommandAdapter adapter =
            new DemoOpcodeSemanticCommandAdapter();

    @Test public void opcode13ProducesCoordinateUpdateIntent() {
        DemoOpcodeSemanticCommand command = adapter.create(opcode13(), 2);
        assertEquals(DemoOpcodeSemanticCommand.Kind.SCRIPT_COORDINATE_UPDATE, command.kind());
        assertEquals(13, command.sourceOpcode());
        assertEquals(2, command.effectiveScriptTick());
        assertEquals(4, command.duration());
        assertEquals(40, command.x());
        assertEquals(60, command.y());
    }

    @Test public void opcode4ProducesSpriteFrameDrawIntent() {
        DemoOpcodeSemanticCommand command = adapter.create(opcode4(), 2);
        assertEquals(DemoOpcodeSemanticCommand.Kind.SPRITE_FRAME_DRAW, command.kind());
        assertEquals(4, command.sourceOpcode());
        assertEquals(2, command.effectiveScriptTick());
        assertEquals(2, command.spriteIndex());
        assertEquals(7, command.frameIndex());
        assertEquals(50, command.x());
        assertEquals(60, command.y());
    }

    @Test public void adapterDoesNotMutateRecordOperands() {
        DemoLegacyBufferLayout.RecordSlot slot = opcode13();
        int[] before = new int[] {
                slot.readBackingU16(2), slot.readBackingU16(4),
                slot.readBackingU16(6), slot.readBackingU16(8),
                slot.readBackingU16(10)
        };
        adapter.create(slot, 2);
        assertArrayEquals(before, new int[] {
                slot.readBackingU16(2), slot.readBackingU16(4),
                slot.readBackingU16(6), slot.readBackingU16(8),
                slot.readBackingU16(10)
        });
    }

    @Test public void rejectsUnsupportedOpcodeBeforeProducingCommand() {
        byte[] b = new byte[12];
        b[0] = 5;
        try {
            adapter.create(DemoLegacyBufferLayout.topLevelLeaf(b).slot(0), 0);
            fail("unsupported opcode must not produce a semantic command");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("no semantic command"));
        }
    }

    @Test public void rejectsNullRecord() {
        try {
            adapter.create(null, 0);
            fail("null record must be rejected");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
