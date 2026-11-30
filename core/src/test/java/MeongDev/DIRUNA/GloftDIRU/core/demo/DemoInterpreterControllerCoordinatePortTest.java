package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoInterpreterControllerCoordinatePortTest {
    private static DemoInterpreterRuntimeController controller() {
        byte[] wire = new byte[]{1, 0, 13, 0, 0, 100, 0, 4, 0};
        DemoScriptNormalizer.NormalizedScript script =
                DemoScriptNormalizer.normalize(DemoScriptRecordDecoder.decode(wire));
        return new DemoInterpreterRuntimeController(script, 0);
    }

    @Test public void publishesScriptCoordinatesWithZeroCameraWhenNoFrameExists() {
        DemoInterpreterRuntimeController controller = controller();
        DemoInterpreterControllerCoordinatePort port =
                new DemoInterpreterControllerCoordinatePort(controller);
        port.publishScriptCoordinates((short) 24, (short) 48, 13, 0);
        DemoFrameCoordinateSnapshot snapshot = controller.frameCoordinateSnapshot();
        assertNotNull(snapshot);
        assertEquals(0, snapshot.cameraOffsetX());
        assertEquals(0, snapshot.cameraOffsetY());
        assertEquals(24, snapshot.scriptInterpolationX());
        assertEquals(48, snapshot.scriptInterpolationY());
    }

    @Test public void preservesCameraOffsetsWhenPublishingScriptCoordinates() {
        DemoInterpreterRuntimeController controller = controller();
        controller.updateFrameCoordinates((short) 120, (short) -35,
                (short) 1, (short) 2);
        DemoInterpreterControllerCoordinatePort port =
                new DemoInterpreterControllerCoordinatePort(controller);
        port.publishScriptCoordinates((short) -20, (short) 75, 13, 3);
        DemoFrameCoordinateSnapshot snapshot = controller.frameCoordinateSnapshot();
        assertEquals(120, snapshot.cameraOffsetX());
        assertEquals(-35, snapshot.cameraOffsetY());
        assertEquals(-20, snapshot.scriptInterpolationX());
        assertEquals(75, snapshot.scriptInterpolationY());
    }

    @Test public void rejectsNonOpcode13WithoutChangingSnapshot() {
        DemoInterpreterRuntimeController controller = controller();
        controller.updateFrameCoordinates((short) 4, (short) 5,
                (short) 6, (short) 7);
        DemoFrameCoordinateSnapshot before = controller.frameCoordinateSnapshot();
        try {
            new DemoInterpreterControllerCoordinatePort(controller)
                    .publishScriptCoordinates((short) 9, (short) 10, 4, 0);
            fail("opcode 4 must not publish script coordinates");
        } catch (IllegalArgumentException expected) {
            assertSame(before, controller.frameCoordinateSnapshot());
        }
    }

    @Test public void rejectsNegativeTickWithoutChangingSnapshot() {
        DemoInterpreterRuntimeController controller = controller();
        DemoFrameCoordinateSnapshot before = controller.frameCoordinateSnapshot();
        try {
            new DemoInterpreterControllerCoordinatePort(controller)
                    .publishScriptCoordinates((short) 9, (short) 10, 13, -1);
            fail("negative script tick must be rejected");
        } catch (IllegalArgumentException expected) {
            assertSame(before, controller.frameCoordinateSnapshot());
        }
    }

    @Test public void requiresController() {
        try {
            new DemoInterpreterControllerCoordinatePort(null);
            fail("controller is required");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
