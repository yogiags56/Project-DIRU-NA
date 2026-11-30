package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public final class DemoOpcodeSemanticCommandPipelineTest {
    private static final class FakePorts implements
            DemoOpcodeRuntimePorts.CoordinatePort,
            DemoOpcodeRuntimePorts.SpriteFramePort {
        final List<String> events = new ArrayList<String>();
        boolean failCoordinate;
        boolean failSprite;

        public void publishScriptCoordinates(short x, short y, int opcode, int tick) {
            events.add("C:" + x + ":" + y + ":" + opcode + ":" + tick);
            if (failCoordinate) throw new IllegalStateException("coordinate port failure");
        }
        public void drawSpriteFrame(short sprite, short frame, short x, short y,
                                    int opcode, int tick) {
            events.add("S:" + sprite + ":" + frame + ":" + x + ":" + y + ":" + opcode + ":" + tick);
            if (failSprite) throw new IllegalStateException("sprite port failure");
        }
    }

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

    private static DemoOpcodeSemanticCommandPipeline pipeline(FakePorts ports) {
        return new DemoOpcodeSemanticCommandPipeline(
                new DemoOpcodeSemanticCommandAdapter(),
                new DemoOpcodeSemanticCommandApplier(ports, ports));
    }

    @Test public void opcode13FlowsFromEvaluatorToCoordinatePort() {
        FakePorts ports = new FakePorts();
        DemoOpcodeSemanticCommand command = pipeline(ports).execute(opcode13(), 2);
        assertEquals(DemoOpcodeSemanticCommand.Kind.SCRIPT_COORDINATE_UPDATE, command.kind());
        assertEquals(1, ports.events.size());
        assertEquals("C:40:60:13:2", ports.events.get(0));
    }

    @Test public void opcode4FlowsFromEvaluatorToSpritePort() {
        FakePorts ports = new FakePorts();
        DemoOpcodeSemanticCommand command = pipeline(ports).execute(opcode4(), 2);
        assertEquals(DemoOpcodeSemanticCommand.Kind.SPRITE_FRAME_DRAW, command.kind());
        assertEquals(1, ports.events.size());
        assertEquals("S:2:7:50:60:4:2", ports.events.get(0));
    }

    @Test public void rejectedOpcodeProducesNoSideEffect() {
        FakePorts ports = new FakePorts();
        byte[] b = new byte[12];
        b[0] = 5;
        try {
            pipeline(ports).execute(DemoLegacyBufferLayout.topLevelLeaf(b).slot(0), 0);
            fail("opcode 5 is not yet supported by this semantic pipeline");
        } catch (IllegalArgumentException expected) {
            assertTrue(ports.events.isEmpty());
        }
    }

    @Test public void runtimePortFailurePropagatesWithoutBeingSwallowed() {
        FakePorts ports = new FakePorts();
        ports.failCoordinate = true;
        try {
            pipeline(ports).execute(opcode13(), 2);
            fail("port failure must propagate");
        } catch (IllegalStateException expected) {
            assertEquals("coordinate port failure", expected.getMessage());
            assertEquals(1, ports.events.size());
        }
    }

    @Test public void callerControlsTickAndRecordOrder() {
        FakePorts ports = new FakePorts();
        DemoOpcodeSemanticCommandPipeline pipeline = pipeline(ports);
        pipeline.execute(opcode13(), 3);
        pipeline.execute(opcode4(), 1);
        assertEquals("C:60:70:13:3", ports.events.get(0));
        assertEquals("S:2:7:30:40:4:1", ports.events.get(1));
    }

    @Test public void requiresExplicitDependencies() {
        FakePorts ports = new FakePorts();
        try {
            new DemoOpcodeSemanticCommandPipeline(null,
                    new DemoOpcodeSemanticCommandApplier(ports, ports));
            fail("adapter is required");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
