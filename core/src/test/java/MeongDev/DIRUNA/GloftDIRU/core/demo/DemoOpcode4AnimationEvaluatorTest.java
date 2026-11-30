package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoOpcode4AnimationEvaluatorTest {
    private static byte[] record(int startX, int startY, int sharedTarget,
                                 int sprite, int frame, int duration) {
        byte[] b = new byte[16];
        b[0] = 4;
        put16(b, 2, startX);
        put16(b, 4, startY);
        put16(b, 6, sharedTarget);
        put16(b, 10, sprite);
        put16(b, 12, frame);
        put16(b, 14, duration);
        return b;
    }

    private static void put16(byte[] b, int offset, int value) {
        b[offset] = (byte) value;
        b[offset + 1] = (byte) (value >>> 8);
    }

    private final DemoOpcode4AnimationEvaluator evaluator =
            new DemoOpcode4AnimationEvaluator();

    @Test public void resolvesSpriteFrameAndLegacyInterpolatedDrawPosition() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(10, 30, 90, 2, 7, 4)).slot(0);

        DemoOpcode4AnimationEvaluator.Result atStart = evaluator.evaluate(slot, 0);
        DemoOpcode4AnimationEvaluator.Result halfway = evaluator.evaluate(slot, 2);
        DemoOpcode4AnimationEvaluator.Result atEnd = evaluator.evaluate(slot, 4);

        assertEquals(2, atStart.spriteIndex());
        assertEquals(7, atStart.frameIndex());
        assertEquals(10, atStart.x());
        assertEquals(30, atStart.y());
        assertEquals(50, halfway.x());
        assertEquals(60, halfway.y());
        assertEquals(90, atEnd.x());
        assertEquals(90, atEnd.y());
    }

    @Test public void clampsOnlyUpperFrameTickToSignedShortDuration() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(10, 20, 50, 1, 3, 2)).slot(0);
        DemoOpcode4AnimationEvaluator.Result result = evaluator.evaluate(slot, 99);
        assertEquals(2, result.effectiveTick());
        assertEquals(50, result.x());
        assertEquals(50, result.y());
    }

    @Test public void preservesSignedShortOperands() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(-20, 10, 20, 0, 1, 2)).slot(0);
        DemoOpcode4AnimationEvaluator.Result result = evaluator.evaluate(slot, 1);
        assertEquals(0, result.x());
        assertEquals(15, result.y());
    }

    @Test public void zeroDurationRetainsLegacyArithmeticFailure() {
        DemoLegacyBufferLayout.RecordSlot slot =
                DemoLegacyBufferLayout.topLevelLeaf(record(1, 2, 3, 0, 0, 0)).slot(0);
        try {
            evaluator.evaluate(slot, 0);
            fail("zero duration divides by zero in the legacy formula");
        } catch (ArithmeticException expected) {
            // Preserve source behavior.
        }
    }

    @Test public void rejectsNonOpcode4Records() {
        byte[] b = record(1, 2, 3, 0, 0, 1);
        b[0] = 13;
        try {
            evaluator.evaluate(DemoLegacyBufferLayout.topLevelLeaf(b).slot(0), 0);
            fail("only opcode 4 is supported");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
