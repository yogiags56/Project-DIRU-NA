package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import android.content.ComponentCallbacks2;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public final class AndroidGameplayMemoryPressureCallbackTest {
    private static AndroidGameplaySceneView populatedScene() {
        AndroidGameplaySceneView view = new AndroidGameplaySceneView(
                RuntimeEnvironment.getApplication(),
                new AndroidLogicalViewport(new LogicalViewport(4,4)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(16)),
                new AndroidTextureCanvasRenderer(new AndroidTextureBitmapCache(16)));
        view.measure(View.MeasureSpec.makeMeasureSpec(4,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(4,View.MeasureSpec.EXACTLY));
        view.layout(0,0,4,4);
        DemoTextureImage texture = DemoTextureImage.of("world:angkor","/0.f",3,8,0,0,
                DemoSpriteModuleImage.of(2,2,new int[]{Color.RED,Color.GREEN,Color.BLUE,Color.WHITE}));
        DemoSpriteModuleImage sprite = DemoSpriteModuleImage.of(2,2,
                new int[]{Color.RED,Color.GREEN,Color.BLUE,Color.WHITE});
        view.submitFrame(new AndroidGameplaySceneFrame(
                new DemoGameplayRenderFrame(1,Collections.singletonList(
                        DemoSpriteAnimatorDrawPlan.module(sprite,0,0,0))),0,0,
                Collections.singletonList(DemoTextureDrawPlan.at(texture,0,0))));
        Bitmap target = Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));
        target.recycle();
        assertEquals(2,view.cachedBitmapCount());
        return view;
    }

    @Test public void registeredCallbackForwardsTrimAndLowMemoryToSceneCaches() {
        AndroidGameplaySceneView view = populatedScene();
        AndroidGameplayMemoryPressureCallback callback =
                new AndroidGameplayMemoryPressureCallback(RuntimeEnvironment.getApplication(),view);
        assertTrue(callback.isRegistered());
        callback.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW);
        assertEquals(0,view.cachedBitmapCount());

        // Source images remain available, so a later frame can rebuild both bitmaps.
        Bitmap target = Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));
        target.recycle();
        assertEquals(2,view.cachedBitmapCount());
        callback.onLowMemory();
        assertEquals(0,view.cachedBitmapCount());
        callback.close();
        assertFalse(callback.isRegistered());
    }

    @Test public void closeIsIdempotentAndStopsForwarding() {
        AndroidGameplaySceneView view = populatedScene();
        AndroidGameplayMemoryPressureCallback callback =
                new AndroidGameplayMemoryPressureCallback(RuntimeEnvironment.getApplication(),view);
        callback.close();
        callback.close();
        assertFalse(callback.isRegistered());
        // Direct invocation after unregister must be harmless and must not trim.
        view.submitFrame(view.submittedFrame());
        Bitmap target = Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));
        target.recycle();
        assertEquals(2,view.cachedBitmapCount());
        callback.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
        assertEquals(2,view.cachedBitmapCount());
    }

    @Test public void callbackEnforcesRegistrationThread() throws Exception {
        AndroidGameplayMemoryPressureCallback callback =
                new AndroidGameplayMemoryPressureCallback(RuntimeEnvironment.getApplication(),
                        new AndroidGameplaySceneView(RuntimeEnvironment.getApplication()));
        final Throwable[] failure = {null};
        Thread other = new Thread(() -> {
            try { callback.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE); }
            catch (Throwable error) { failure[0] = error; }
        });
        other.start();
        other.join();
        assertTrue(failure[0] instanceof IllegalStateException);
        callback.close();
    }
}
