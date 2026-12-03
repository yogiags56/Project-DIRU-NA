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
import org.robolectric.annotation.GraphicsMode;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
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
    public void reportsCanvasMatrixAndClipBehavior() {
        Paint paint = new Paint();
        paint.setColor(Color.BLUE);
        Matrix transform = new Matrix();
        transform.setValues(new float[]{
                2f, 0f, 8f,
                0f, 2f, 8f,
                0f, 0f, 1f
        });

        Bitmap baselineBitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas baselineCanvas = new Canvas(baselineBitmap);
        baselineCanvas.drawRect(0, 0, 16, 16, paint);
        System.err.printf("canvas probe baseline: %08x,%08x%n",
                baselineBitmap.getPixel(1, 1), baselineBitmap.getPixel(20, 20));

        Bitmap clipBitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas clipCanvas = new Canvas(clipBitmap);
        clipCanvas.clipRect(8, 8, 24, 24);
        clipCanvas.drawRect(0, 0, 16, 16, paint);
        System.err.printf("canvas probe clipOnly: %08x,%08x%n",
                clipBitmap.getPixel(9, 9), clipBitmap.getPixel(30, 30));

        Bitmap concatBitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas concatCanvas = new Canvas(concatBitmap);
        concatCanvas.clipRect(8, 8, 24, 24);
        concatCanvas.concat(transform);
        concatCanvas.drawRect(0, 0, 16, 16, paint);
        Matrix concatReadback = new Matrix();
        concatCanvas.getMatrix(concatReadback);
        float[] concatValues = new float[9];
        concatReadback.getValues(concatValues);
        System.err.printf("canvas probe concat: matrix=%s pixels=%08x,%08x,%08x%n",
                java.util.Arrays.toString(concatValues),
                concatBitmap.getPixel(9, 9), concatBitmap.getPixel(20, 20),
                concatBitmap.getPixel(30, 30));

        Bitmap setBitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        Canvas setCanvas = new Canvas(setBitmap);
        setCanvas.clipRect(8, 8, 24, 24);
        setCanvas.setMatrix(transform);
        setCanvas.drawRect(0, 0, 16, 16, paint);
        Matrix setReadback = new Matrix();
        setCanvas.getMatrix(setReadback);
        float[] setValues = new float[9];
        setReadback.getValues(setValues);
        System.err.printf("canvas probe setMatrix: matrix=%s pixels=%08x,%08x,%08x%n",
                java.util.Arrays.toString(setValues),
                setBitmap.getPixel(9, 9), setBitmap.getPixel(20, 20),
                setBitmap.getPixel(30, 30));
        baselineBitmap.recycle();
        clipBitmap.recycle();
        concatBitmap.recycle();
        setBitmap.recycle();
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
