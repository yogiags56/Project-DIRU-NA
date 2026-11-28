package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public class DemoOpcodeTimedGateEvaluatorTest {
    private static byte[] record(int opcode, int length) {
        byte[] bytes = new byte[length];
        bytes[0] = (byte) opcode;
        return bytes;
    }

    private static void u16(byte[] bytes, int offset, int value) {
        bytes[offset] = (byte) value;
        bytes[offset + 1] = (byte) (value >>> 8);
    }

    private static void u32(byte[] bytes, int offset, long value) {
        bytes[offset] = (byte) value;
        bytes[offset + 1] = (byte) (value >>> 8);
        bytes[offset + 2] = (byte) (value >>> 16);
        bytes[offset + 3] = (byte) (value >>> 24);
    }

    private final DemoOpcodeTimedGateEvaluator evaluator =
            new DemoOpcodeTimedGateEvaluator();

    @Test public void opcode1UsesSignedShortLimitAndPlayerCoordinateSentinels() {
        byte[] bytes = record(1, 12);
        u16(bytes, 6, 5);
        u16(bytes, 8, 10000);
        u16(bytes, 10, 10000);
        byte[] before = bytes.clone();

        DemoOpcodeTimedGateEvaluator.Result result = evaluator.evaluate(
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                5, (short) 21, (short) 34, (short) 55, (short) 89);

        assertFalse(result.completionRequired());
        assertEquals(5L, result.limit());
        assertTrue(result.hasResolvedCoordinates());
        assertEquals(21, result.resolvedX());
        assertEquals(34, result.resolvedY());
        assertArrayEquals(before, bytes);
    }

    @Test public void opcode13UsesCurrentInterpolationCoordinatesAndStrictGreaterThanGate() {
        byte[] bytes = record(13, 12);
        u16(bytes, 6, 3);
        u16(bytes, 8, 10000);
        u16(bytes, 10, 7);

        DemoOpcodeTimedGateEvaluator.Result atLimit = evaluator.evaluate(
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                3, (short) 1, (short) 2, (short) 41, (short) 42);
        DemoOpcodeTimedGateEvaluator.Result afterLimit = evaluator.evaluate(
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                4, (short) 1, (short) 2, (short) 41, (short) 42);

        assertFalse(atLimit.completionRequired());
        assertTrue(afterLimit.completionRequired());
        assertEquals(41, afterLimit.resolvedX());
        assertEquals(7, afterLimit.resolvedY());
    }

    @Test public void opcode4ReadsSignedShortLimitAtOffsetFourteen() {
        byte[] bytes = record(4, 16);
        u16(bytes, 14, 9);
        DemoOpcodeTimedGateEvaluator.Result result = evaluator.evaluate(
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                10, (short) 0, (short) 0, (short) 0, (short) 0);
        assertEquals(9L, result.limit());
        assertTrue(result.completionRequired());
        assertFalse(result.hasResolvedCoordinates());
    }

    @Test public void opcode6ReadsUnsignedLittleEndianU32Limit() {
        byte[] bytes = record(6, 6);
        u32(bytes, 2, 0xF0000001L);
        DemoOpcodeTimedGateEvaluator.Result result = evaluator.evaluate(
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                Integer.MAX_VALUE, (short) 0, (short) 0, (short) 0, (short) 0);
        assertEquals(0xF0000001L, result.limit());
        assertFalse(result.completionRequired());
    }

    @Test public void rejectsUnsupportedOpcodeAndNegativeTick() {
        byte[] bytes = record(9, 8);
        try {
            evaluator.evaluate(DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                    0, (short) 0, (short) 0, (short) 0, (short) 0);
            fail("unsupported opcode must fail closed");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        byte[] timed = record(6, 6);
        try {
            evaluator.evaluate(DemoLegacyBufferLayout.topLevelLeaf(timed).slot(0),
                    -1, (short) 0, (short) 0, (short) 0, (short) 0);
            fail("negative tick must fail closed");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
