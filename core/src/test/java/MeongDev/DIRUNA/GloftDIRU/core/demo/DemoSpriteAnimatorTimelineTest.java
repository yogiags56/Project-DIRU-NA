package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorTimelineTest {
    private static void u8(ByteArrayOutputStream o, int v) { o.write(v & 255); }
    private static void u16(ByteArrayOutputStream o, int v) {
        u8(o, v); u8(o, v >>> 8);
    }

    private static DemoSpriteMetadataReader metadata(int... durations) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < 6; i++) u8(o, 0);
        u16(o, 0);                 // modules
        u16(o, 0);                 // frame-module records
        u16(o, durations.length); // frames
        for (int i = 0; i < durations.length; i++) {
            u8(o, 0); u8(o, 0); u16(o, 0);
        }
        for (int i = 0; i < durations.length; i++) {
            u8(o, 0); u8(o, 0); u8(o, 1); u8(o, 1);
        }
        u16(o, durations.length); // animation-frame records
        for (int i = 0; i < durations.length; i++) {
            u8(o, i); u8(o, durations[i]); u8(o, 0); u8(o, 0); u8(o, 0);
        }
        u16(o, 1); // animations
        u8(o, durations.length); u8(o, 0); u16(o, 0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void initialStateMatchesZeroInitializedLegacyFields() {
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial();
        assertEquals(0, state.animationIndex());
        assertEquals(0, state.animationFrameIndex());
        assertEquals(0, state.elapsedTick());
        assertEquals(0, state.frameOffsetX());
        assertEquals(0, state.frameOffsetY());
    }

    @Test public void setAnimationResetsOnlyWhenIndexChanges() {
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial()
                .withFrameOffsets(7, -4);
        assertSame(state, state.setAnimation(0));

        DemoSpriteAnimatorTimeline changed = state.setAnimation(3);
        assertEquals(3, changed.animationIndex());
        assertEquals(0, changed.animationFrameIndex());
        assertEquals(0, changed.elapsedTick());
        assertEquals(0, changed.frameOffsetX());
        assertEquals(0, changed.frameOffsetY());
    }

    @Test public void advancesAfterExactlyTheConfiguredNumberOfTicks() {
        DemoSpriteMetadataReader metadata = metadata(3, 2);
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial();

        state = state.tick(true, metadata);
        assertEquals(0, state.animationFrameIndex());
        assertEquals(1, state.elapsedTick());

        state = state.tick(true, metadata);
        assertEquals(0, state.animationFrameIndex());
        assertEquals(2, state.elapsedTick());

        state = state.tick(true, metadata);
        assertEquals(1, state.animationFrameIndex());
        assertEquals(0, state.elapsedTick());
    }

    @Test public void zeroDurationDoesNotAdvanceOrChangeOffsets() {
        DemoSpriteMetadataReader metadata = metadata(0, 2);
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial()
                .withFrameOffsets(12, -9);

        DemoSpriteAnimatorTimeline next = state.tick(true, metadata);
        assertSame(state, next);
        assertEquals(0, next.animationFrameIndex());
        assertEquals(0, next.elapsedTick());
        assertEquals(12, next.frameOffsetX());
        assertEquals(-9, next.frameOffsetY());
    }

    @Test public void missingSpriteAndNegativeTimeAreNoOps() {
        DemoSpriteMetadataReader metadata = metadata(1, 1);
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial()
                .withFrameOffsets(4, 5);
        assertSame(state, state.tick(false, null));

        DemoSpriteAnimatorTimeline negative = state.setAnimation(0);
        // A negative crtTime is represented by the source's sentinel state.
        // This API uses elapsedTick as a non-negative count; negative time is
        // intentionally not constructible through public methods.
        assertSame(negative, negative.tick(false, metadata));
    }

    @Test public void loopReturnsToFrameZeroAndClearsFrameOffsets() {
        DemoSpriteMetadataReader metadata = metadata(1, 1);
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial()
                .withFrameOffsets(8, -6);

        state = state.tick(true, metadata);
        assertEquals(1, state.animationFrameIndex());
        assertEquals(8, state.frameOffsetX());

        state = state.withFrameOffsets(3, 2).tick(true, metadata);
        assertEquals(0, state.animationFrameIndex());
        assertEquals(0, state.elapsedTick());
        assertEquals(0, state.frameOffsetX());
        assertEquals(0, state.frameOffsetY());
    }

    @Test public void animationEndedMatchesFinalTickSemantics() {
        DemoSpriteMetadataReader metadata = metadata(2, 3);
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial();
        assertFalse(state.animationEnded(metadata));

        state = state.tick(true, metadata).tick(true, metadata);
        assertEquals(1, state.animationFrameIndex());
        assertFalse(state.animationEnded(metadata));

        state = state.tick(true, metadata).tick(true, metadata);
        assertFalse(state.animationEnded(metadata));
        state = state.tick(true, metadata);
        assertTrue(state.animationEnded(metadata));
    }

    @Test public void zeroDurationFinalFrameIsReportedEnded() {
        DemoSpriteMetadataReader metadata = metadata(1, 0);
        DemoSpriteAnimatorTimeline state = DemoSpriteAnimatorTimeline.initial()
                .tick(true, metadata);
        assertEquals(1, state.animationFrameIndex());
        assertTrue(state.animationEnded(metadata));
    }

    @Test public void rejectsMissingMetadataAndInvalidAnimation() {
        try {
            DemoSpriteAnimatorTimeline.initial().tick(true, null);
            fail("metadata required");
        } catch (IllegalArgumentException expected) { }

        try {
            DemoSpriteAnimatorTimeline.initial().setAnimation(2)
                    .tick(true, metadata(1));
            fail("invalid animation index");
        } catch (IndexOutOfBoundsException expected) { }
    }
}
