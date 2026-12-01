package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class AndroidLogicalViewportTest {
    @Test public void scalesPortraitViewportWithoutDistortion() {
        Bitmap target = Bitmap.createBitmap(480, 640, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        AndroidLogicalViewport viewport =
                new AndroidLogicalViewport(new LogicalViewport(240, 320));

        try (AndroidLogicalViewport.Frame frame = viewport.beginFrame(canvas)) {
            assertEquals(2f, frame.scale(), 0.0001f);
            assertEquals(0f, frame.offsetX(), 0.0001f);
            assertEquals(0f, frame.offsetY(), 0.0001f);
            assertEquals(480f, frame.contentWidth(), 0.0001f);
            assertEquals(640f, frame.contentHeight(), 0.0001f);
            Paint paint = new Paint();
            paint.setColor(Color.RED);
            canvas.drawRect(0, 0, 10, 10, paint);
        }

        assertEquals(Color.RED, target.getPixel(10, 10));
        assertEquals(Color.TRANSPARENT, target.getPixel(30, 30));
        target.recycle();
    }

    @Test public void centersPortraitGameInLandscapeSurfaceWithSideBars() {
        Bitmap target = Bitmap.createBitmap(800, 480, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        AndroidLogicalViewport viewport =
                new AndroidLogicalViewport(new LogicalViewport(240, 320));

        try (AndroidLogicalViewport.Frame frame = viewport.beginFrame(canvas)) {
            assertEquals(1.5f, frame.scale(), 0.0001f);
            assertEquals(220f, frame.offsetX(), 0.0001f);
            assertEquals(0f, frame.offsetY(), 0.0001f);
            assertEquals(360f, frame.contentWidth(), 0.0001f);
            assertEquals(480f, frame.contentHeight(), 0.0001f);
            Paint paint = new Paint();
            paint.setColor(Color.GREEN);
            canvas.drawRect(0, 0, 240, 320, paint);

            // Verify the transform itself maps logical corners into the
            // expected centered device-space rectangle.
            float[] corners = {0f, 0f, 240f, 320f};
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            canvas.getMatrix(matrix);
            matrix.mapPoints(corners);
            assertArrayEquals(new float[]{220f, 0f, 580f, 480f}, corners, 0.0001f);
        }

        assertEquals(Color.TRANSPARENT, target.getPixel(100, 200));
        assertEquals(Color.GREEN, target.getPixel(220, 10));
        assertEquals(Color.GREEN, target.getPixel(579, 479));
        assertEquals(Color.TRANSPARENT, target.getPixel(700, 200));
        target.recycle();
    }

    @Test public void restoresCanvasAfterFrameCloseAndCloseIsIdempotent() {
        Bitmap target = Bitmap.createBitmap(800, 480, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        AndroidLogicalViewport viewport =
                new AndroidLogicalViewport(new LogicalViewport(240, 320));
        int initialSaveCount = canvas.getSaveCount();

        AndroidLogicalViewport.Frame frame = viewport.beginFrame(canvas);
        assertTrue(canvas.getSaveCount() > initialSaveCount);
        frame.close();
        frame.close();

        assertTrue(frame.isClosed());
        assertEquals(initialSaveCount, canvas.getSaveCount());
        target.recycle();
    }

    @Test public void rejectsNullViewportAndInvalidCanvasDimensions() {
        try {
            new AndroidLogicalViewport(null);
            fail("null viewport must fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("logical viewport is required", expected.getMessage());
        }

        try {
            new AndroidLogicalViewport(new LogicalViewport(240, 320)).beginFrame(null);
            fail("null canvas must fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("canvas is required", expected.getMessage());
        }
    }
}
