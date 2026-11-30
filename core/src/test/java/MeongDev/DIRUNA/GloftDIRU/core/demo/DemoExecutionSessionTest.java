package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class DemoExecutionSessionTest {
    private static DemoInterpreterRuntimeState runtime(int... wire) {
        byte[] bytes = new byte[wire.length];
        for (int i = 0; i < wire.length; i++) bytes[i] = (byte) wire[i];
        return new DemoInterpreterRuntimeState(
                DemoScriptNormalizer.normalize(DemoScriptRecordDecoder.decode(bytes)));
    }

    private static DemoExecutionSession session(DemoInterpreterRuntimeState runtime) {
        return new DemoExecutionSession(runtime,
                new DemoOpcodeDryRunEngine(DemoOpcodeHandlerRegistry.dryRunRegistry()));
    }

    private static DemoOpcodeSemanticCommandPipeline semanticPipeline(
            DemoOpcodeRuntimePorts.CoordinatePort coordinate,
            DemoOpcodeRuntimePorts.SpriteFramePort sprite) {
        return new DemoOpcodeSemanticCommandPipeline(
                new DemoOpcodeSemanticCommandAdapter(),
                new DemoOpcodeSemanticCommandApplier(coordinate, sprite));
    }

    private static DemoInterpreterRuntimeState semanticRuntime(int opcode) {
        byte[] wire;
        if (opcode == 13) {
            wire = new byte[]{1,0, 13, 0,0, 100,0, 4,0};
        } else if (opcode == 4) {
            wire = new byte[]{1,0, 4, 10,0, 30,0, 90,0, 0,0, 2,0, 7,0, 4,0};
        } else {
            throw new IllegalArgumentException("test opcode");
        }
        return new DemoInterpreterRuntimeState(
                DemoScriptNormalizer.normalize(DemoScriptRecordDecoder.decode(wire)));
    }

    @Test public void semanticStepAppliesCommandAndAdvancesExactlyOnce() {
        DemoInterpreterRuntimeState runtime = semanticRuntime(13);
        DemoExecutionSession session = session(runtime);
        final int[] calls = {0};
        DemoOpcodeRuntimePorts.CoordinatePort coordinate = new DemoOpcodeRuntimePorts.CoordinatePort() {
            public void publishScriptCoordinates(short x, short y, int opcode, int tick) {
                assertEquals(13, opcode);
                assertEquals(0, tick);
                calls[0]++;
            }
        };
        DemoOpcodeRuntimePorts.SpriteFramePort sprite = new DemoOpcodeRuntimePorts.SpriteFramePort() {
            public void drawSpriteFrame(short spriteIndex, short frameIndex,
                                        short x, short y, int opcode, int tick) {
                fail("opcode 13 must not call sprite port");
            }
        };
        DemoOpcodeSemanticCommand command =
                session.stepSemantic(semanticPipeline(coordinate, sprite));
        assertEquals(DemoOpcodeSemanticCommand.Kind.SCRIPT_COORDINATE_UPDATE, command.kind());
        assertEquals(1, calls[0]);
        assertEquals(1, session.tick());
        assertFalse(session.hasCurrentRecord());
    }

    @Test public void semanticPortFailureDoesNotAdvanceSession() {
        DemoInterpreterRuntimeState runtime = semanticRuntime(13);
        DemoExecutionSession session = session(runtime);
        DemoOpcodeRuntimePorts.CoordinatePort coordinate = new DemoOpcodeRuntimePorts.CoordinatePort() {
            public void publishScriptCoordinates(short x, short y, int opcode, int tick) {
                throw new IllegalStateException("port failed");
            }
        };
        DemoOpcodeRuntimePorts.SpriteFramePort sprite = new DemoOpcodeRuntimePorts.SpriteFramePort() {
            public void drawSpriteFrame(short spriteIndex, short frameIndex,
                                        short x, short y, int opcode, int tick) { }
        };
        try {
            session.stepSemantic(semanticPipeline(coordinate, sprite));
            fail("runtime port failure must propagate");
        } catch (IllegalStateException expected) {
            assertEquals("port failed", expected.getMessage());
            assertEquals(0, session.tick());
            assertTrue(session.hasCurrentRecord());
            assertEquals(13, session.currentOpcode());
        }
    }

    @Test public void semanticStepRejectsUnadaptedOpcodeWithoutAdvancing() {
        DemoExecutionSession session = session(runtime(1,0, 6,1,0,0,0));
        DemoOpcodeRuntimePorts.CoordinatePort coordinate = new DemoOpcodeRuntimePorts.CoordinatePort() {
            public void publishScriptCoordinates(short x, short y, int opcode, int tick) { }
        };
        DemoOpcodeRuntimePorts.SpriteFramePort sprite = new DemoOpcodeRuntimePorts.SpriteFramePort() {
            public void drawSpriteFrame(short spriteIndex, short frameIndex,
                                        short x, short y, int opcode, int tick) { }
        };
        try {
            session.stepSemantic(semanticPipeline(coordinate, sprite));
            fail("opcode 6 has no semantic adapter");
        } catch (IllegalArgumentException expected) {
            assertEquals(0, session.tick());
            assertEquals(6, session.currentOpcode());
        }
    }

    @Test public void traversesTopLevelRecordsInOrder() {
        DemoExecutionSession session = session(runtime(2,0, 1, 0,0,0,0,0,0, 6, 1,0,0,0));
        assertTrue(session.hasCurrentRecord());
        assertEquals(1, session.currentOpcode());
        assertEquals(Arrays.asList(1), session.step().visitedLabels());
        assertEquals(6, session.currentOpcode());
        assertEquals(Arrays.asList(6), session.step().visitedLabels());
        assertFalse(session.hasCurrentRecord());
        assertEquals(-1, session.currentBufferIndex());
    }

    @Test public void traversesChildrenOfPackedGroupThenNextTopLevelRecord() {
        DemoExecutionSession session = session(runtime(2,0,
                0,2, 1,0,0,0,0,0,0, 6,1,0,0,0,
                6,2,0,0,0));
        assertEquals(1, session.currentOpcode());
        session.step();
        assertEquals(6, session.currentOpcode());
        session.step();
        assertEquals(6, session.currentOpcode());
        assertEquals(1, session.currentBufferIndex());
        session.step();
        assertFalse(session.hasCurrentRecord());
        assertEquals(-1, session.currentBufferIndex());
    }

    @Test public void emptyGroupsAreSkippedWithoutProducingFakeRecords() {
        DemoExecutionSession session = session(runtime(2,0, 0,0, 6,1,0,0,0));
        assertEquals(6, session.currentOpcode());
        assertEquals(1, session.currentBufferIndex());
    }

    @Test public void unsupportedRecordDoesNotAdvanceCursorOrTick() {
        DemoExecutionSession session = session(runtime(1,0, 7));
        assertEquals(7, session.currentOpcode());
        try {
            session.step();
            fail("opcode 7 has no audited operand descriptor");
        } catch (IllegalArgumentException expected) {
            assertTrue(session.hasCurrentRecord());
            assertEquals(7, session.currentOpcode());
            assertEquals(0, session.tick());
        }
    }

    @Test public void resetRestartsCursorAndClearsRuntimeTick() {
        DemoExecutionSession session = session(runtime(1,0,
                0,2, 6,1,0,0,0, 6,2,0,0,0));
        session.step();
        assertEquals(1, session.tick());
        assertEquals(6, session.currentOpcode());
        session.reset();
        assertEquals(6, session.currentOpcode());
        assertEquals(0, session.currentBufferIndex());
        assertEquals(0, session.tick());
    }

    @Test public void skipFlagIsPassedThroughWithoutChangingRecordBytes() {
        DemoInterpreterRuntimeState runtime = runtime(1,0, 1,0,0,0,0,0,0);
        byte[] before = runtime.buffers().get(0).copyNormalizedBytes();
        DemoExecutionSession session = session(runtime);
        session.setSkipRequested(true);
        DemoOpcodeDryRunEngine.Result result = session.step();
        assertTrue(result.isSkipped());
        assertTrue(result.visitedLabels().isEmpty());
        assertArrayEquals(before, runtime.buffers().get(0).copyNormalizedBytes());
    }

    @Test public void tickAdvancesWithinGroupAndResetsAtNextBufferBoundary() {
        DemoExecutionSession session = session(runtime(2,0,
                0,2,
                6,1,0,0,0,
                6,2,0,0,0,
                6,3,0,0,0));
        assertEquals(0, session.tick());
        assertEquals(Arrays.asList(6), session.step().visitedLabels());
        assertEquals(1, session.tick());
        assertEquals(Arrays.asList(6), session.step().visitedLabels());
        assertEquals(1, session.currentBufferIndex());
        assertEquals(0, session.currentRecordIndex());
        assertEquals(0, session.tick());
        assertEquals(Arrays.asList(6), session.step().visitedLabels());
        assertEquals(1, session.tick());
        assertFalse(session.hasCurrentRecord());
    }

    @Test public void skipOfSupportedRecordAdvancesWithoutDispatchTrace() {
        DemoExecutionSession session = session(runtime(1,0, 1,0,0,0,0,0,0));
        session.setSkipRequested(true);
        DemoOpcodeDryRunEngine.Result result = session.step();
        assertTrue(result.isSkipped());
        assertTrue(result.visitedLabels().isEmpty());
        assertFalse(session.hasCurrentRecord());
        assertEquals(1, session.tick());
    }

    @Test public void failureInSecondBufferKeepsSecondBufferCursorAndTickStable() {
        DemoExecutionSession session = session(runtime(2,0,
                6,1,0,0,0,
                7));
        assertEquals(Arrays.asList(6), session.step().visitedLabels());
        assertEquals(1, session.currentBufferIndex());
        assertEquals(0, session.tick());
        try {
            session.step();
            fail("unknown opcode must not advance the session");
        } catch (IllegalArgumentException expected) {
            assertEquals(1, session.currentBufferIndex());
            assertEquals(0, session.currentRecordIndex());
            assertEquals(0, session.tick());
            assertEquals(7, session.currentOpcode());
        }
    }

    @Test public void emptyGroupsDoNotConsumeTicksDuringInitialNormalization() {
        DemoExecutionSession session = session(runtime(3,0,
                0,0,
                0,0,
                6,1,0,0,0));
        assertEquals(2, session.currentBufferIndex());
        assertEquals(0, session.currentRecordIndex());
        assertEquals(0, session.tick());
        assertEquals(6, session.currentOpcode());
    }

    @Test public void emptyScriptStartsExhaustedAndResetRemainsExhausted() {
        DemoExecutionSession session = session(runtime(0,0));
        assertFalse(session.hasCurrentRecord());
        assertEquals(-1, session.currentBufferIndex());
        session.reset();
        assertFalse(session.hasCurrentRecord());
        assertEquals(-1, session.currentBufferIndex());
    }
}
