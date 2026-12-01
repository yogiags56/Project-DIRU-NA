package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public final class DemoOpcodeSemanticCommandApplierTest {
    private static final class FakePorts implements
            DemoOpcodeRuntimePorts.CoordinatePort,
            DemoOpcodeRuntimePorts.SpriteFramePort {
        final List<String> events = new ArrayList<String>();
        public void publishScriptCoordinates(short x, short y, int opcode, int tick) {
            events.add("C:" + x + ":" + y + ":" + opcode + ":" + tick);
        }
        public void drawSpriteFrame(short sprite, short frame, short x, short y,
                                    int opcode, int tick) {
            events.add("S:" + sprite + ":" + frame + ":" + x + ":" + y + ":" + opcode + ":" + tick);
        }
    }

    private static DemoOpcodeSemanticCommand coordinateCommand() {
        return DemoOpcodeSemanticCommand.coordinateUpdate(3, (short) 6, (short) 40, (short) 60);
    }

    private static DemoOpcodeSemanticCommand spriteCommand() {
        return DemoOpcodeSemanticCommand.spriteFrameDraw(2, (short) 4,
                (short) 50, (short) 60, (short) 2, (short) 7);
    }

    @Test public void coordinateCommandPublishesOnlyCoordinatePort() {
        FakePorts ports = new FakePorts();
        new DemoOpcodeSemanticCommandApplier(ports, ports).apply(coordinateCommand());
        assertEquals(1, ports.events.size());
        assertEquals("C:40:60:13:3", ports.events.get(0));
    }

    @Test public void spriteCommandInvokesOnlySpriteFramePort() {
        FakePorts ports = new FakePorts();
        new DemoOpcodeSemanticCommandApplier(ports, ports).apply(spriteCommand());
        assertEquals(1, ports.events.size());
        assertEquals("S:2:7:50:60:4:2", ports.events.get(0));
    }

    @Test public void appliesCommandsInCallerProvidedOrder() {
        FakePorts ports = new FakePorts();
        DemoOpcodeSemanticCommandApplier applier =
                new DemoOpcodeSemanticCommandApplier(ports, ports);
        applier.apply(coordinateCommand());
        applier.apply(spriteCommand());
        assertEquals(2, ports.events.size());
        assertTrue(ports.events.get(0).startsWith("C:"));
        assertTrue(ports.events.get(1).startsWith("S:"));
    }

    @Test public void rejectsMissingPortsAtConstruction() {
        try {
            new DemoOpcodeSemanticCommandApplier(null, null);
            fail("both side-effect ports are mandatory");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test public void rejectsNullCommandBeforeSideEffects() {
        FakePorts ports = new FakePorts();
        try {
            new DemoOpcodeSemanticCommandApplier(ports, ports).apply(null);
            fail("null command must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(ports.events.isEmpty());
        }
    }
}
