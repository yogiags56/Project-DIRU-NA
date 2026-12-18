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
}
