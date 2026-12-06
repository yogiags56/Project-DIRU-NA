package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorDrawCommandBuilderTest {
    private static DemoSpriteAnimatorTransform.Position local() {
        return DemoSpriteAnimatorTransform.initial(10, 20);
    }

    private static void u8(ByteArrayOutputStream o, int v) { o.write(v & 255); }
    private static void u16(ByteArrayOutputStream o, int v) { u8(o, v); u8(o, v >>> 8); }

    private static DemoSpriteMetadataReader metadata() {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < 6; i++) u8(o, 0);
        u16(o, 0); u16(o, 0); u16(o, 2);
        for (int i = 0; i < 2; i++) { u8(o, 0); u8(o, 0); u16(o, 0); }
        for (int i = 0; i < 2; i++) { u8(o, 0); u8(o, 0); u8(o, 1); u8(o, 1); }
        u16(o, 2);
        for (int i = 0; i < 2; i++) { u8(o, i); u8(o, 1); u8(o, 0); u8(o, 0); u8(o, 0); }
        u16(o, 1); u8(o, 2); u8(o, 0); u16(o, 0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void absentSpriteProducesNoCommandWithoutPosition() {
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                false, DemoSpriteAnimatorTimeline.initial(), null, null, null, 7);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE, c.kind());
    }

    @Test public void activeTimelineRoutesToAnimationFrame() {
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, DemoSpriteAnimatorTimeline.initial(), local(),
                new int[]{100}, new int[]{200}, 5);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME, c.kind());
        assertEquals(0, c.animationIndex());
        assertEquals(0, c.animationFrameIndex());
        assertEquals(110, c.x());
        assertEquals(220, c.y());
        assertEquals(5, c.flags());
    }

    @Test public void negativeTimeRoutesToStaticModuleWhenAnimationIndexIsNonnegative() {
        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial().withCrtTime(-1);
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, timeline, local(), new int[0], new int[0], 0);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.MODULE, c.kind());
        assertEquals(0, c.resourceIndex());
    }

    @Test public void negativeTimeAndNegativeAnimationSelectCompositeFrame() {
        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial()
                .setAnimation(-1).withCrtTime(-1);
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, timeline, local(), new int[0], new int[0], 3);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME, c.kind());
        assertEquals(0, c.resourceIndex());
        assertEquals(3, c.flags());
    }

    @Test public void progressedTimelineSelectsTheCurrentAnimationFrame() {
        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial()
                .tick(true, metadata());
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, timeline, local(), new int[0], new int[0], 0);
        assertEquals(1, c.animationFrameIndex());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME, c.kind());
    }

    @Test public void rejectsMissingTimelineAndRequiredPosition() {
        try {
            DemoSpriteAnimatorDrawCommandBuilder.build(
                    true, null, local(), new int[0], new int[0], 0);
            fail("timeline required");
        } catch (IllegalArgumentException expected) { }
        try {
            DemoSpriteAnimatorDrawCommandBuilder.build(
                    true, DemoSpriteAnimatorTimeline.initial(), null, new int[0], new int[0], 0);
            fail("position required");
        } catch (IllegalArgumentException expected) { }
    }
}
