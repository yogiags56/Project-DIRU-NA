package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.ViewportLayout;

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
public final class AndroidCanvasViewportTest {
    @Test
    public void clipsDrawingToCenteredLogicalViewport() {
        Bitmap target = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        Paint paint = new Paint();
        paint.setColor(Color.RED);

        int saveCount = canvas.save();
        ViewportLayout layout = AndroidCanvasViewport.begin(canvas,
                LogicalViewport.INITIAL_PORTRAIT, 1080, 2400, 0f, 0f);
        canvas.drawRect(-20, -20, 260, 340, paint);
        AndroidCanvasViewport.restore(canvas);
        canvas.restoreToCount(saveCount);

        assertEquals(0f, layout.left(), 0.001f);
        assertEquals(480f, layout.top(), 0.001f);
        assertEquals(Color.TRANSPARENT, target.getPixel(10, 100));
        assertEquals(Color.RED, target.getPixel(10, 500));
        assertEquals(Color.RED, target.getPixel(1070, 1900));
        assertEquals(Color.TRANSPARENT, target.getPixel(10, 2300));
        target.recycle();
    }

    @Test
    public void appliesCameraOffsetInLogicalCoordinates() {
        Bitmap target = Bitmap.createBitmap(720, 960, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        Paint paint = new Paint();
        paint.setColor(Color.GREEN);

        AndroidCanvasViewport.begin(canvas, LogicalViewport.INITIAL_PORTRAIT,
                720, 960, 10f, 20f);
        canvas.drawRect(10, 20, 11, 21, paint);
        AndroidCanvasViewport.restore(canvas);

        assertEquals(Color.GREEN, target.getPixel(0, 0));
        assertEquals(Color.TRANSPARENT, target.getPixel(6, 6));
        target.recycle();
    }

    @Test
    public void rejectsNonFiniteCameraCoordinates() {
        Bitmap target = Bitmap.createBitmap(240, 320, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);
        assertThrows(IllegalArgumentException.class, () ->
                AndroidCanvasViewport.begin(canvas, LogicalViewport.INITIAL_PORTRAIT,
                        240, 320, Float.NaN, 0f));
        target.recycle();
    }
}
