package MeongDev.DIRUNA.GloftDIRU.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public final class ViewportLayoutTest {
    private static final float EPSILON = 0.001f;

    @Test
    public void fitsExactAspectRatioWithoutBars() {
        ViewportLayout layout = ViewportLayout.fit(
                LogicalViewport.INITIAL_PORTRAIT, 720, 960);

        assertEquals(3f, layout.scale(), EPSILON);
        assertEquals(0f, layout.left(), EPSILON);
        assertEquals(0f, layout.top(), EPSILON);
        assertEquals(720f, layout.right(), EPSILON);
        assertEquals(960f, layout.bottom(), EPSILON);
    }

    @Test
    public void centersViewportWithTopAndBottomLetterboxing() {
        ViewportLayout layout = ViewportLayout.fit(
                LogicalViewport.INITIAL_PORTRAIT, 1080, 2400);

        assertEquals(4.5f, layout.scale(), EPSILON);
        assertEquals(0f, layout.left(), EPSILON);
        assertEquals(480f, layout.top(), EPSILON);
        assertEquals(1080f, layout.right(), EPSILON);
        assertEquals(1920f, layout.bottom(), EPSILON);
    }

    @Test
    public void centersViewportWithLeftAndRightPillarboxing() {
        ViewportLayout layout = ViewportLayout.fit(
                LogicalViewport.INITIAL_PORTRAIT, 1200, 1200);

        assertEquals(3.75f, layout.scale(), EPSILON);
        assertEquals(150f, layout.left(), EPSILON);
        assertEquals(0f, layout.top(), EPSILON);
        assertEquals(1050f, layout.right(), EPSILON);
        assertEquals(1200f, layout.bottom(), EPSILON);
    }

    @Test
    public void mapsLogicalCoordinatesIntoPhysicalContentBounds() {
        ViewportLayout layout = ViewportLayout.fit(
                LogicalViewport.INITIAL_PORTRAIT, 1080, 2400);

        assertEquals(0f, layout.physicalX(0), EPSILON);
        assertEquals(1080f, layout.physicalX(240), EPSILON);
        assertEquals(480f, layout.physicalY(0), EPSILON);
        assertEquals(1920f, layout.physicalY(320), EPSILON);
    }

    @Test
    public void rejectsInvalidSurfaceDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> ViewportLayout.fit(LogicalViewport.INITIAL_PORTRAIT, 0, 320));
        assertThrows(IllegalArgumentException.class,
                () -> ViewportLayout.fit(LogicalViewport.INITIAL_PORTRAIT, 240, -1));
    }

    @Test
    public void rejectsNullLogicalViewport() {
        assertThrows(IllegalArgumentException.class,
                () -> ViewportLayout.fit(null, 240, 320));
    }
}
