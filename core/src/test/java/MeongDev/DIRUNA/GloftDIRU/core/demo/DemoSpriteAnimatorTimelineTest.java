package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorTimelineTest {
    private static void u8(ByteArrayOutputStream o, int v) { o.write(v & 255); }
    private static void u16(ByteArrayOutputStream o, int v) { u8(o, v); u8(o, v >>> 8); }

    private static DemoSpriteMetadataReader metadata(int... durations) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < 6; i++) u8(o, 0);
        u16(o, 0); u16(o, 0); u16(o, durations.length);
        for (int i = 0; i < durations.length; i++) { u8(o, 0); u8(o, 0); u16(o, 0); }
        for (int i = 0; i < durations.length; i++) { u8(o, 0); u8(o, 0); u8(o, 1); u8(o, 1); }
        u16(o, durations.length);
        for (int i = 0; i < durations.length; i++) {
            u8(o, i); u8(o, durations[i]); u8(o, 0); u8(o, 0); u8(o, 0);
        }
        u16(o, 1); u8(o, durations.length); u8(o, 0); u16(o, 0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void initialStateMatchesZeroInitializedLegacyFields() {
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial();
        assertEquals(0, s.animationIndex()); assertEquals(0, s.animationFrameIndex());
        assertEquals(0, s.crtTime()); assertEquals(0, s.frameOffsetX()); assertEquals(0, s.frameOffsetY());
    }

    @Test public void setAnimationResetsOnlyWhenIndexChanges() {
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial().withFrameOffsets(7, -4);
        assertSame(s, s.setAnimation(0));
        DemoSpriteAnimatorTimeline changed = s.setAnimation(3);
        assertEquals(3, changed.animationIndex()); assertEquals(0, changed.animationFrameIndex());
        assertEquals(0, changed.crtTime()); assertEquals(0, changed.frameOffsetX());
        assertEquals(0, changed.frameOffsetY());
    }

    @Test public void advancesAtExactDurationBoundary() {
        DemoSpriteMetadataReader m = metadata(3, 2);
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial();
        s = s.tick(true, m); assertEquals(0, s.animationFrameIndex()); assertEquals(1, s.crtTime());
        s = s.tick(true, m); assertEquals(0, s.animationFrameIndex()); assertEquals(2, s.crtTime());
        s = s.tick(true, m); assertEquals(1, s.animationFrameIndex()); assertEquals(0, s.crtTime());
    }

    @Test public void zeroDurationDoesNotAdvanceOrChangeOffsets() {
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial().withFrameOffsets(12, -9);
        assertSame(s, s.tick(true, metadata(0, 2)));
        assertEquals(12, s.frameOffsetX()); assertEquals(-9, s.frameOffsetY());
    }

    @Test public void missingSpriteAndNegativeCrtTimeAreNoOps() {
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial().withFrameOffsets(4, 5);
        assertSame(s, s.tick(false, null));
        DemoSpriteAnimatorTimeline staticState = s.withCrtTime(-1);
        assertSame(staticState, staticState.tick(true, null));
        assertEquals(-1, staticState.crtTime());
    }

    @Test public void loopReturnsToFrameZeroAndClearsOffsets() {
        DemoSpriteMetadataReader m = metadata(1, 1);
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial().withFrameOffsets(8, -6);
        s = s.tick(true, m);
        assertEquals(1, s.animationFrameIndex()); assertEquals(8, s.frameOffsetX());
        s = s.withFrameOffsets(3, 2).tick(true, m);
        assertEquals(0, s.animationFrameIndex()); assertEquals(0, s.crtTime());
        assertEquals(0, s.frameOffsetX()); assertEquals(0, s.frameOffsetY());
    }

    @Test public void animationEndedIsTrueOnFinalFrameFinalTick() {
        DemoSpriteMetadataReader m = metadata(2, 3);
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial();
        s = s.tick(true, m).tick(true, m);
        assertEquals(1, s.animationFrameIndex()); assertEquals(0, s.crtTime());
        assertFalse(s.animationEnded(m));
        s = s.tick(true, m).tick(true, m);
        assertEquals(2, s.crtTime());
        assertTrue(s.animationEnded(m));
    }

    @Test public void zeroDurationFinalFrameIsReportedEnded() {
        DemoSpriteAnimatorTimeline s = DemoSpriteAnimatorTimeline.initial().tick(true, metadata(1, 0));
        assertEquals(1, s.animationFrameIndex()); assertTrue(s.animationEnded(metadata(1, 0)));
    }

    @Test public void rejectsMissingMetadataAndInvalidAnimationWhenTicking() {
        try { DemoSpriteAnimatorTimeline.initial().tick(true, null); fail("metadata required"); }
        catch (IllegalArgumentException expected) { }
        try {
            DemoSpriteAnimatorTimeline.initial().setAnimation(2).tick(true, metadata(1));
            fail("invalid animation index");
        } catch (IndexOutOfBoundsException expected) { }
    }
}
