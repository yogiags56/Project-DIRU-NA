package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class DemoOpcodeTimedGateTransitionPlannerTest {
    private static byte[] record(int opcode, int length) {
        byte[] b = new byte[length]; b[0] = (byte) opcode; return b;
    }
    private static void u16(byte[] b, int at, int v) {
        b[at] = (byte) v; b[at + 1] = (byte) (v >>> 8);
    }
    private static DemoOpcodeTimedGateTransitionPlanner.Plan plan(
            byte[] bytes, int tick, short px, short py, short cx, short cy) {
        return new DemoOpcodeTimedGateTransitionPlanner().plan(
                DemoLegacyBufferLayout.topLevelLeaf(bytes).slot(0),
                tick, px, py, cx, cy);
    }

    @Test public void opcode1PlansSentinelWritesBeforeCompletionByte() {
        byte[] b = record(1, 12);
        u16(b, 6, 2); u16(b, 8, 10000); u16(b, 10, 10000);
        byte[] before = b.clone();
        DemoOpcodeTimedGateTransitionPlanner.Plan p =
                plan(b, 3, (short) 0x1234, (short) 0x2345, (short) 7, (short) 8);
        assertTrue(p.completionRequired());
        assertEquals(5, p.writes().size());
        assertWrite(p.writes().get(0), 8, 0x34);
        assertWrite(p.writes().get(1), 9, 0x12);
        assertWrite(p.writes().get(2), 10, 0x45);
        assertWrite(p.writes().get(3), 11, 0x23);
        assertWrite(p.writes().get(4), 1, 1);
        assertArrayEquals(before, b);
    }

    @Test public void opcode13UsesCurrentInterpolationCoordinatesAndDoesNotCompleteAtLimit() {
        byte[] b = record(13, 12);
        u16(b, 6, 4); u16(b, 8, 10000); u16(b, 10, 9);
        DemoOpcodeTimedGateTransitionPlanner.Plan p =
                plan(b, 4, (short) 1, (short) 2, (short) 0x3456, (short) 0x4567);
        assertFalse(p.completionRequired());
        assertEquals(2, p.writes().size());
        assertWrite(p.writes().get(0), 8, 0x56);
        assertWrite(p.writes().get(1), 9, 0x34);
    }

    @Test public void opcode4And6OnlyPlanCompletionByteAfterStrictGate() {
        DemoOpcodeTimedGateTransitionPlanner.Plan p4;
        byte[] b4 = record(4, 16); u16(b4, 14, 1);
        p4 = plan(b4, 2, (short) 0, (short) 0, (short) 0, (short) 0);
        assertEquals(1, p4.writes().size()); assertWrite(p4.writes().get(0), 1, 1);

        byte[] b6 = record(6, 6);
        b6[2] = 1;
        DemoOpcodeTimedGateTransitionPlanner.Plan p6 =
                plan(b6, 1, (short) 0, (short) 0, (short) 0, (short) 0);
        assertTrue(p6.writes().isEmpty());
    }

    @Test public void unresolvedCoordinatesAreNotWrittenAndPlanIsImmutable() {
        byte[] b = record(13, 12); u16(b, 6, 10); u16(b, 8, 3); u16(b, 10, 4);
        DemoOpcodeTimedGateTransitionPlanner.Plan p =
                plan(b, 1, (short) 8, (short) 9, (short) 10, (short) 11);
        assertTrue(p.writes().isEmpty());
        try { p.writes().add(null); fail("writes must be immutable"); }
        catch (UnsupportedOperationException expected) { }
    }

    private static void assertWrite(DemoOpcodeTimedGateTransitionPlanner.ByteWrite w,
                                    int offset, int value) {
        assertEquals(offset, w.offset()); assertEquals(value, w.value());
    }
}
