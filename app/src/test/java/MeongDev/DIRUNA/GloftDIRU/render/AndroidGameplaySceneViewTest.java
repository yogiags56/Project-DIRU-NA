package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.Collections;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public final class AndroidGameplaySceneViewTest {
    private static AndroidGameplaySceneView view(int width, int height) {
        AndroidGameplaySceneView view = new AndroidGameplaySceneView(
                RuntimeEnvironment.getApplication(),
                new AndroidLogicalViewport(new LogicalViewport(240, 320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, width, height);
        return view;
    }

    private static AndroidGameplaySceneFrame frame(int tick, float cameraX,
            float cameraY, DemoSpriteModuleImage image, int x, int y) {
        DemoSpriteAnimatorDrawPlan plan = DemoSpriteAnimatorDrawPlan.module(image,x,y,0);
        return new AndroidGameplaySceneFrame(
                new DemoGameplayRenderFrame(tick, Collections.singletonList(plan)),
                cameraX,cameraY);
    }

    @Test public void drawsPublishedPlansThroughLogicalViewport() {
        AndroidGameplaySceneView view = view(240,320);
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(2,2,new int[]{
                Color.RED,Color.GREEN,Color.BLUE,Color.WHITE});
        view.submitFrame(frame(7,0,0,image,10,20));
        Bitmap target=Bitmap.createBitmap(240,320,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));

        assertEquals(Color.RED,target.getPixel(10,20));
        assertEquals(Color.GREEN,target.getPixel(11,20));
        assertEquals(Color.BLUE,target.getPixel(10,21));
        assertEquals(Color.WHITE,target.getPixel(11,21));
        assertEquals(7,view.submittedFrame().simulationTick());
        target.recycle();
        view.clearScene();
    }

    @Test public void appliesCameraTranslationWithoutMutatingPublishedPlans() {
        AndroidGameplaySceneView view=view(240,320);
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(1,1,new int[]{Color.RED});
        AndroidGameplaySceneFrame frame=frame(9,3,4,image,20,30);
        view.submitFrame(frame);
        Bitmap target=Bitmap.createBitmap(240,320,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));

        assertEquals(Color.RED,target.getPixel(17,26));
        assertEquals(Color.BLACK,target.getPixel(20,30));
        assertSame(frame,view.submittedFrame());
        target.recycle();
        view.clearScene();
    }

    @Test public void mapsTouchesIntoLogicalCoordinatesAndRejectsLetterboxBars() {
        AndroidGameplaySceneView view=view(800,480);
        final AndroidGameplaySceneView.Touch[] seen={null};
        view.setInputListener(touch->seen[0]=touch);
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(1,1,new int[]{Color.RED});
        view.submitFrame(frame(1,0,0,image,0,0));
        Bitmap target=Bitmap.createBitmap(800,480,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));

        MotionEvent outside=MotionEvent.obtain(0,1,MotionEvent.ACTION_DOWN,100,100,0);
        assertTrue(view.onTouchEvent(outside));
        assertNotNull(seen[0]);
        assertFalse(seen[0].insideViewport());
        outside.recycle();

        MotionEvent inside=MotionEvent.obtain(0,2,MotionEvent.ACTION_DOWN,235,100,0);
        assertTrue(view.onTouchEvent(inside));
        assertTrue(seen[0].insideViewport());
        assertEquals(10f,seen[0].logicalX(),0.001f);
        assertEquals(66.6667f,seen[0].logicalY(),0.01f);
        inside.recycle();
        target.recycle();
        view.clearScene();
    }

    @Test public void cameraOffsetDoesNotMakeVisibleViewportTouchAnOutsideTouch() {
        AndroidGameplaySceneView view=view(240,320);
        final AndroidGameplaySceneView.Touch[] seen={null};
        view.setInputListener(touch->seen[0]=touch);
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(1,1,new int[]{Color.RED});
        view.submitFrame(frame(2,50,40,image,0,0));
        Bitmap target=Bitmap.createBitmap(240,320,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));

        MotionEvent inside=MotionEvent.obtain(0,3,MotionEvent.ACTION_DOWN,10,20,0);
        assertTrue(view.onTouchEvent(inside));
        assertNotNull(seen[0]);
        assertTrue("visible viewport touch remains inside despite world camera offset",seen[0].insideViewport());
        assertEquals(60f,seen[0].logicalX(),0.001f);
        assertEquals(60f,seen[0].logicalY(),0.001f);
        inside.recycle();
        target.recycle();
        view.clearScene();
    }

    @Test public void clearSceneDropsFrameAndBitmapCache() {
        AndroidGameplaySceneView view=view(240,320);
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(1,1,new int[]{Color.RED});
        view.submitFrame(frame(3,0,0,image,1,1));
        Bitmap target=Bitmap.createBitmap(240,320,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));
        assertEquals(1,view.submittedFrame().renderFrame().drawPlanCount());

        view.clearScene();
        assertNull(view.submittedFrame());
        assertEquals(0,view.cachedBitmapCount());
        target.recycle();
    }

    @Test public void dispatchesMappedPhysicalKeysAndClearsThemOnWindowFocusLoss() {
        AndroidGameplaySceneView view=view(240,320);
        assertTrue(view.requestFocus());
        assertTrue(view.dispatchKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_DPAD_RIGHT)));
        assertTrue(view.dispatchKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_ENTER)));
        assertEquals(MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks.RIGHT
                |MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks.CONFIRM,
                view.heldLegacyInputMask());
        assertTrue(view.dispatchKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_UP,android.view.KeyEvent.KEYCODE_DPAD_RIGHT)));
        assertEquals(MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks.CONFIRM,
                view.heldLegacyInputMask());
        view.onWindowFocusChanged(false);
        assertEquals(0,view.heldLegacyInputMask());
    }

    @Test public void sceneFrameRejectsNullAndNonFiniteCamera() {
        try {
            new AndroidGameplaySceneFrame(null,0,0);
            fail("null render frame");
        } catch(IllegalArgumentException expected) { }
        try {
            new AndroidGameplaySceneFrame(
                    new DemoGameplayRenderFrame(0,Collections.emptyList()),
                    Float.NaN,0);
            fail("nonfinite camera");
        } catch(IllegalArgumentException expected) { }
    }

    private static MotionEvent multiPointerEvent(long downTime,long eventTime,
            int action,int[] ids,float[] xs,float[] ys) {
        MotionEvent.PointerProperties[] properties=new MotionEvent.PointerProperties[ids.length];
        MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[ids.length];
        for(int i=0;i<ids.length;i++) {
            properties[i]=new MotionEvent.PointerProperties();
            properties[i].id=ids[i];properties[i].toolType=MotionEvent.TOOL_TYPE_FINGER;
            coords[i]=new MotionEvent.PointerCoords();
            coords[i].x=xs[i];coords[i].y=ys[i];coords[i].pressure=1f;coords[i].size=1f;
        }
        return MotionEvent.obtain(downTime,eventTime,action,ids.length,properties,coords,
                0,0,1f,1f,0,0,android.view.InputDevice.SOURCE_TOUCHSCREEN,0);
    }

    @Test public void snapshotsEveryPointerAndTracksPointerUp() {
        AndroidGameplaySceneView view=view(240,320);
        final AndroidGameplaySceneView.Touch[] seen={null};
        view.setInputListener(touch->seen[0]=touch);
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{4},new float[]{10},new float[]{20});
        view.onTouchEvent(down);down.recycle();
        assertEquals(1,view.activeTouchPointerCount());

        MotionEvent pointerDown=multiPointerEvent(0,2,
                MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{4,9},new float[]{10,30},new float[]{20,40});
        view.onTouchEvent(pointerDown);
        assertEquals(2,seen[0].pointerCount());
        assertEquals(4,seen[0].pointerIdAt(0));assertEquals(9,seen[0].pointerIdAt(1));
        assertEquals(2,view.activeTouchPointerCount());pointerDown.recycle();

        MotionEvent move=multiPointerEvent(0,3,MotionEvent.ACTION_MOVE,
                new int[]{4,9},new float[]{15,35},new float[]{25,45});
        view.onTouchEvent(move);
        assertEquals(15f,seen[0].logicalXAt(0),0.001f);
        assertEquals(35f,seen[0].logicalXAt(1),0.001f);move.recycle();

        MotionEvent pointerUp=multiPointerEvent(0,4,
                MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{4,9},new float[]{15,35},new float[]{25,45});
        view.onTouchEvent(pointerUp);
        assertEquals(9,seen[0].pointerId());
        assertEquals(1,view.activeTouchPointerCount());pointerUp.recycle();
    }

    @Test public void cancelClearsAllActiveTouchPointers() {
        AndroidGameplaySceneView view=view(240,320);
        final AndroidGameplaySceneView.Touch[] seen={null};
        view.setInputListener(touch->seen[0]=touch);
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{2},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        MotionEvent pointerDown=multiPointerEvent(0,2,
                MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{2,7},new float[]{10,20},new float[]{10,20});
        view.onTouchEvent(pointerDown);pointerDown.recycle();
        assertEquals(2,view.activeTouchPointerCount());

        MotionEvent cancel=multiPointerEvent(0,3,MotionEvent.ACTION_CANCEL,
                new int[]{2,7},new float[]{10,20},new float[]{10,20});
        view.onTouchEvent(cancel);
        assertEquals(MotionEvent.ACTION_CANCEL,seen[0].action());
        assertEquals(2,seen[0].pointerCount());
        assertEquals(0,view.activeTouchPointerCount());cancel.recycle();
    }

    @Test public void finalUpClearsTheLastPointerAfterMultitouch() {
        AndroidGameplaySceneView view=view(240,320);
        view.setInputListener(touch -> { });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{3},new float[]{12},new float[]{14});
        view.onTouchEvent(down);down.recycle();
        MotionEvent up=multiPointerEvent(0,2,MotionEvent.ACTION_UP,
                new int[]{3},new float[]{12},new float[]{14});
        view.onTouchEvent(up);up.recycle();
        assertEquals(0,view.activeTouchPointerCount());
    }

    @Test public void focusLossClearsAllActiveTouchPointers() {
        AndroidGameplaySceneView view=view(240,320);
        view.setInputListener(touch -> { });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{1},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        MotionEvent pointerDown=multiPointerEvent(0,2,
                MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{1,6},new float[]{10,20},new float[]{10,20});
        view.onTouchEvent(pointerDown);pointerDown.recycle();
        assertEquals(2,view.activeTouchPointerCount());
        view.onWindowFocusChanged(false);
        assertEquals(0,view.activeTouchPointerCount());
    }

    @Test public void pointerSnapshotKeepsPerPointerLetterboxClassification() {
        AndroidGameplaySceneView view=view(800,480);
        final AndroidGameplaySceneView.Touch[] seen={null};
        view.setInputListener(touch -> seen[0]=touch);
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{5},new float[]{100},new float[]{100});
        view.onTouchEvent(down);down.recycle();
        MotionEvent pointerDown=multiPointerEvent(0,2,
                MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{5,8},new float[]{235,600},new float[]{100,240});
        view.onTouchEvent(pointerDown);
        assertTrue(seen[0].insideViewportAt(0));
        assertFalse(seen[0].insideViewportAt(1));
        assertEquals(10f,seen[0].logicalXAt(0),0.001f);
        assertEquals(253.33334f,seen[0].logicalXAt(1),0.01f);
        assertEquals(160f,seen[0].logicalYAt(1),0.001f);
        pointerDown.recycle();
    }

    @Test public void pointerStateIsClearedBeforeListenerReceivesCancel() {
        AndroidGameplaySceneView view=view(240,320);
        final int[] countSeen={-1};
        view.setInputListener(touch -> {
            if(touch.action()==MotionEvent.ACTION_CANCEL)
                countSeen[0]=view.activeTouchPointerCount();
        });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{2},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        MotionEvent cancel=multiPointerEvent(0,2,MotionEvent.ACTION_CANCEL,
                new int[]{2},new float[]{10},new float[]{10});
        view.onTouchEvent(cancel);cancel.recycle();
        assertEquals(0,countSeen[0]);
    }

    @Test public void removingInputListenerClearsObservedPointerStream() {
        AndroidGameplaySceneView view=view(240,320);
        view.setInputListener(touch -> { });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{3},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        MotionEvent pointerDown=multiPointerEvent(0,2,
                MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{3,8},new float[]{10,20},new float[]{10,20});
        view.onTouchEvent(pointerDown);pointerDown.recycle();
        assertEquals(2,view.activeTouchPointerCount());

        view.setInputListener(null);
        assertEquals(0,view.activeTouchPointerCount());
        MotionEvent cancel=multiPointerEvent(0,3,MotionEvent.ACTION_CANCEL,
                new int[]{3,8},new float[]{10,20},new float[]{10,20});
        assertFalse(view.onTouchEvent(cancel));
        assertEquals(0,view.activeTouchPointerCount());
        cancel.recycle();
    }

    @Test public void replacingInputListenerStartsWithNoInheritedPointers() {
        AndroidGameplaySceneView view=view(240,320);
        view.setInputListener(touch -> { });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{6},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        assertEquals(1,view.activeTouchPointerCount());

        final AndroidGameplaySceneView.Touch[] received={null};
        view.setInputListener(touch -> received[0]=touch);
        assertEquals(0,view.activeTouchPointerCount());
        MotionEvent move=multiPointerEvent(0,2,MotionEvent.ACTION_MOVE,
                new int[]{6},new float[]{12},new float[]{14});
        view.onTouchEvent(move);
        assertNotNull(received[0]);
        assertEquals(MotionEvent.ACTION_MOVE,received[0].action());
        assertEquals(1,view.activeTouchPointerCount());
        move.recycle();
    }

    @Test public void detachClearsPointerStateAndSceneResources() {
        AndroidGameplaySceneView view=view(240,320);
        view.setInputListener(touch -> { });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{2},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        assertEquals(1,view.activeTouchPointerCount());
        view.onDetachedFromWindow();
        assertEquals(0,view.activeTouchPointerCount());
        assertNull(view.submittedFrame());
    }

    @Test public void clearInputStateReleasesPhysicalKeysAndTouchPointers() {
        AndroidGameplaySceneView view=view(240,320);
        assertTrue(view.requestFocus());
        assertTrue(view.dispatchKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_DPAD_LEFT)));
        view.setInputListener(touch -> { });
        MotionEvent down=multiPointerEvent(0,1,MotionEvent.ACTION_DOWN,
                new int[]{2},new float[]{10},new float[]{10});
        view.onTouchEvent(down);down.recycle();
        MotionEvent pointerDown=multiPointerEvent(0,2,
                MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
                new int[]{2,7},new float[]{10,20},new float[]{10,20});
        view.onTouchEvent(pointerDown);pointerDown.recycle();
        assertTrue(view.heldLegacyInputMask()!=0);
        assertEquals(2,view.activeTouchPointerCount());

        view.clearInputState();
        assertEquals(0,view.heldLegacyInputMask());
        assertEquals(0,view.activeTouchPointerCount());
    }

    @Test public void repeatedClearInputStateIsIdempotent() {
        AndroidGameplaySceneView view=view(240,320);
        view.clearInputState();
        view.clearInputState();
        assertEquals(0,view.heldLegacyInputMask());
        assertEquals(0,view.activeTouchPointerCount());
    }

    @Test public void repeatedTrimRedrawAndSceneReplacementNeverResurrectsStaleFrames() {
        AndroidGameplaySceneView view=view(240,320);
        DemoSpriteModuleImage red=DemoSpriteModuleImage.of(1,1,new int[]{Color.RED});
        DemoSpriteModuleImage green=DemoSpriteModuleImage.of(1,1,new int[]{Color.GREEN});
        Bitmap target=Bitmap.createBitmap(240,320,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(target);

        for(int cycle=0;cycle<5;cycle++) {
            DemoSpriteModuleImage image=(cycle%2==0)?red:green;
            int expectedColor=(cycle%2==0)?Color.RED:Color.GREEN;
            int x=10+cycle;
            view.submitFrame(frame(100+cycle,0,0,image,x,20));
            target.eraseColor(Color.BLACK);
            view.draw(canvas);
            assertEquals(expectedColor,target.getPixel(x,20));
            assertTrue("draw should populate a renderer bitmap cache",
                    view.cachedBitmapCount()>0);

            view.trimRenderCaches(android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
            assertEquals(0,view.cachedBitmapCount());
            assertEquals(100+cycle,view.submittedFrame().simulationTick());

            // The immutable source image remains usable after cache eviction.
            target.eraseColor(Color.BLACK);
            view.draw(canvas);
            assertEquals(expectedColor,target.getPixel(x,20));
            assertTrue(view.cachedBitmapCount()>0);

            view.submitFrame(frame(200+cycle,0,0,red,30+cycle,40));
            assertEquals(200+cycle,view.submittedFrame().simulationTick());
            view.clearScene();
            assertNull(view.submittedFrame());
            assertEquals(0,view.cachedBitmapCount());
            target.eraseColor(Color.BLACK);
            view.draw(canvas);
            assertEquals("cleared scene must not redraw the previous frame",
                    Color.BLACK,target.getPixel(x,20));
        }

        view.submitFrame(frame(999,0,0,green,1,1));
        target.eraseColor(Color.BLACK);
        view.draw(canvas);
        assertTrue(view.cachedBitmapCount()>0);
        view.onDetachedFromWindow();
        assertNull(view.submittedFrame());
        assertEquals(0,view.cachedBitmapCount());
        assertEquals(0,view.activeTouchPointerCount());
        target.recycle();
    }

}
