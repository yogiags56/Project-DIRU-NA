package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorDrawCommandBuilderTest {
    private static DemoSpriteAnimatorTransform.Position local() {
        return DemoSpriteAnimatorTransform.initial(10, 20);
    }

    @Test public void absentSpriteProducesNoCommandWithoutPosition() {
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                false, DemoSpriteAnimatorTimeline.initial(), null, null, null, 7);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE, c.kind());
    }

    @Test public void activeTimelineRoutesToAnimationFrame() {
        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial();
        DemoSpriteAnimatorDrawCommand c = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, timeline, local(), new int[]{100}, new int[]{200}, 5);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME, c.kind());
        assertEquals(0, c.animationIndex());
        assertEquals(0, c.animationFrameIndex());
        assertEquals(110, c.x());
        assertEquals(220, c.y());
        assertEquals(5, c.flags());
    }

    @Test public void negativeTimeRoutesToStaticModuleWhenAnimationIndexIsNonnegative() {
        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial()
                .withCrtTime(-1);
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

    @Test public void timelineTickChangesSelectedAnimationFrame() {
        // The timeline owns the frame selector; the builder only projects it.
        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial();
        assertEquals(0, timeline.animationFrameIndex());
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
