package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Matrix;
import android.graphics.Rect;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class AndroidCanvasViewportTest {
    @Test
    public void clipsDrawingToCenteredLogicalViewport() {
        Bitmap target = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        Paint paint = new Paint();
        paint.setColor(Color.RED);
        AndroidLogicalViewport viewport =
                new AndroidLogicalViewport(LogicalViewport.INITIAL_PORTRAIT);

        try (AndroidLogicalViewport.Frame frame = viewport.beginFrame(canvas)) {
            assertEquals(4.5f, frame.scale(), 0.001f);
            assertEquals(480f, frame.offsetY(), 0.001f);
            canvas.drawRect(-20, -20, 260, 340, paint);
            Matrix matrix = new Matrix();
            canvas.getMatrix(matrix);
            float[] values = new float[9];
            matrix.getValues(values);
            Rect clip = new Rect();
            boolean hasClip = canvas.getClipBounds(clip);
            System.err.printf("portrait matrix: %s clip=%s %s%n",
                    java.util.Arrays.toString(values), hasClip, clip);
        }

        System.err.printf("viewport pixels: %08x %08x %08x %08x%n",
                target.getPixel(10, 100), target.getPixel(20, 500),
                target.getPixel(1060, 1900), target.getPixel(10, 2300));
        assertEquals(Color.TRANSPARENT, target.getPixel(10, 100));
        assertEquals(Color.RED, target.getPixel(20, 500));
        assertEquals(Color.RED, target.getPixel(1060, 1900));
        assertEquals(Color.TRANSPARENT, target.getPixel(10, 2300));
        target.recycle();
    }

    @Test
    public void appliesCameraOffsetInLogicalCoordinates() {
        Bitmap target = Bitmap.createBitmap(720, 960, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        Paint paint = new Paint();
        paint.setColor(Color.GREEN);
        AndroidLogicalViewport viewport =
                new AndroidLogicalViewport(LogicalViewport.INITIAL_PORTRAIT);

        try (AndroidLogicalViewport.Frame frame = viewport.beginFrame(canvas, 10f, 20f)) {
            canvas.drawRect(10, 20, 11, 21, paint);
            Matrix matrix = new Matrix();
            canvas.getMatrix(matrix);
            float[] values = new float[9];
            matrix.getValues(values);
            Rect clip = new Rect();
            boolean hasClip = canvas.getClipBounds(clip);
            System.err.printf("camera matrix: %s clip=%s %s%n",
                    java.util.Arrays.toString(values), hasClip, clip);
        }

        System.err.printf("camera pixels: %08x %08x%n",
                target.getPixel(1, 1), target.getPixel(6, 6));
        assertEquals(Color.GREEN, target.getPixel(1, 1));
        assertEquals(Color.TRANSPARENT, target.getPixel(6, 6));
        target.recycle();
    }

    @Test
    public void rejectsNonFiniteCameraCoordinates() {
        Bitmap target = Bitmap.createBitmap(240, 320, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        AndroidLogicalViewport viewport =
                new AndroidLogicalViewport(LogicalViewport.INITIAL_PORTRAIT);
        assertThrows(IllegalArgumentException.class, () ->
                viewport.beginFrame(canvas, Float.NaN, 0f));
        target.recycle();
    }
}
