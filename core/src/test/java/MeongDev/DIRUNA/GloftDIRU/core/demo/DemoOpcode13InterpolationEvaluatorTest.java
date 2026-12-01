package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoOpcode13InterpolationEvaluatorTest {
    private static byte[] record(int duration, int startX, int startY,
                                 int targetX, int targetY) {
        byte[] b = new byte[12];
        b[0] = 13;
        put16(b, 2, startX);
        put16(b, 4, startY);
        put16(b, 6, duration);
        put16(b, 8, targetX);
        put16(b, 10, targetY);
        return b;
    }

    private static void put16(byte[] b, int offset, int value) {
        b[offset] = (byte) value;
        b[offset + 1] = (byte) (value >>> 8);
    }

    private final DemoOpcode13InterpolationEvaluator evaluator =
            new DemoOpcode13InterpolationEvaluator();

    @Test public void preservesLegacyWeightedFormulaDirectionAtStartMidpointAndEnd() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(4, 0, 100, 80, 20)).slot(0);

        DemoOpcode13InterpolationEvaluator.Result atStart = evaluator.evaluate(slot, 0);
        DemoOpcode13InterpolationEvaluator.Result halfway = evaluator.evaluate(slot, 2);
        DemoOpcode13InterpolationEvaluator.Result atEnd = evaluator.evaluate(slot, 4);

        assertEquals(80, atStart.x());
        assertEquals(20, atStart.y());
        assertEquals(40, halfway.x());
        assertEquals(60, halfway.y());
        assertEquals(0, atEnd.x());
        assertEquals(100, atEnd.y());
    }

    @Test public void clampsFrameTickToSignedShortDuration() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(3, 10, 20, 70, 80)).slot(0);
        DemoOpcode13InterpolationEvaluator.Result result = evaluator.evaluate(slot, 99);
        assertEquals(3, result.effectiveTick());
        assertEquals(10, result.x());
        assertEquals(20, result.y());
    }

    @Test public void preservesSignedShortOperandsAndNegativeCoordinates() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(2, -20, 10, 20, -30)).slot(0);
        DemoOpcode13InterpolationEvaluator.Result result = evaluator.evaluate(slot, 1);
        assertEquals(0, result.x());
        assertEquals(-10, result.y());
    }

    @Test public void usesJavaIntegerDivisionTruncationTowardZero() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(3, -2, 0, 0, 0)).slot(0);
        DemoOpcode13InterpolationEvaluator.Result result = evaluator.evaluate(slot, 1);
        assertEquals(0, result.x());
    }

    @Test public void zeroDurationRetainsLegacyArithmeticFailure() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(0, 1, 2, 3, 4)).slot(0);
        try {
            evaluator.evaluate(slot, 0);
            fail("zero duration divides by zero in the legacy formula");
        } catch (ArithmeticException expected) {
            // Preserve the source failure rather than inventing a fallback.
        }
    }

    @Test public void rejectsNonOpcode13Records() {
        byte[] b = new byte[12];
        b[0] = 1;
        try {
            evaluator.evaluate(DemoLegacyBufferLayout.topLevelLeaf(b).slot(0), 0);
            fail("only opcode 13 is supported");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
