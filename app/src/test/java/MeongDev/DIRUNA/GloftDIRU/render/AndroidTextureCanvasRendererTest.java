package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.View;
import java.util.ArrayList;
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
public final class AndroidTextureCanvasRendererTest {
    private static DemoTextureImage texture(int w,int h,int... pixels){
        return DemoTextureImage.of("world:angkor","/0.f",3,8,0,0,DemoSpriteModuleImage.of(w,h,pixels));
    }
    @Test public void tilesAtDecodedNativeDimensionsAndCachesBitmap(){
        DemoTextureImage image=texture(2,2,Color.RED,Color.GREEN,Color.BLUE,Color.WHITE);
        AndroidTextureCanvasRenderer renderer=new AndroidTextureCanvasRenderer();
        Bitmap target=Bitmap.createBitmap(6,6,Bitmap.Config.ARGB_8888);
        renderer.drawTiled(new Canvas(target),DemoTextureDrawPlan.at(image,0,0),0,0,6,6);
        assertEquals(Color.RED,target.getPixel(0,0));assertEquals(Color.GREEN,target.getPixel(1,0));
        assertEquals(Color.RED,target.getPixel(2,0));assertEquals(Color.BLUE,target.getPixel(0,1));
        assertEquals(Color.WHITE,target.getPixel(1,1));assertEquals(Color.BLUE,target.getPixel(0,3));
        assertEquals(1,renderer.cachedBitmapCount());renderer.clear();assertEquals(0,renderer.cachedBitmapCount());target.recycle();
    }
    @Test public void cameraOffsetPreservesWorldTilePhase(){
        DemoTextureImage image=texture(2,1,Color.RED,Color.GREEN);
        AndroidTextureCanvasRenderer renderer=new AndroidTextureCanvasRenderer();
        Bitmap target=Bitmap.createBitmap(4,2,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(target);canvas.translate(-1,0);
        renderer.drawTiled(canvas,DemoTextureDrawPlan.at(image,0,0),1,0,4,2);
        assertEquals(Color.GREEN,target.getPixel(0,0));assertEquals(Color.RED,target.getPixel(1,0));
        assertEquals(Color.GREEN,target.getPixel(2,0));renderer.clear();target.recycle();
    }
    @Test public void scenePaintsTextureBeforeSpriteAndClearsBothCaches(){
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(RuntimeEnvironment.getApplication(),
                new AndroidLogicalViewport(new LogicalViewport(4,4)),
                new AndroidSpriteCanvasRenderer(),new AndroidTextureCanvasRenderer());
        view.measure(View.MeasureSpec.makeMeasureSpec(4,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(4,View.MeasureSpec.EXACTLY));
        view.layout(0,0,4,4);
        DemoTextureImage image=texture(2,2,Color.RED,Color.RED,Color.RED,Color.RED);
        DemoSpriteModuleImage sprite=DemoSpriteModuleImage.of(1,1,new int[]{Color.BLUE});
        AndroidGameplaySceneFrame frame=new AndroidGameplaySceneFrame(new DemoGameplayRenderFrame(1,
                Collections.singletonList(DemoSpriteAnimatorDrawPlan.module(sprite,1,1,0))),0,0,
                Collections.singletonList(DemoTextureDrawPlan.at(image,0,0)));
        view.submitFrame(frame);Bitmap target=Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);view.draw(new Canvas(target));
        assertEquals(Color.RED,target.getPixel(0,0));assertEquals(Color.BLUE,target.getPixel(1,1));
        assertEquals(1,view.cachedTextureBitmapCount());assertEquals(1,view.cachedSpriteBitmapCount());
        view.clearScene();assertEquals(0,view.cachedBitmapCount());target.recycle();
    }
    @Test public void sceneFrameDefensivelySnapshotsTexturePlanList(){
        DemoTextureImage image=texture(1,1,Color.RED);ArrayList<DemoTextureDrawPlan> plans=new ArrayList<>();
        plans.add(DemoTextureDrawPlan.at(image,0,0));
        AndroidGameplaySceneFrame frame=new AndroidGameplaySceneFrame(new DemoGameplayRenderFrame(0,Collections.emptyList()),0,0,plans);
        plans.clear();assertEquals(1,frame.textureDrawPlanCount());
    }

    @Test public void memoryPressureTrimsBothRendererCachesAndCompleteClearsThem(){
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(RuntimeEnvironment.getApplication(),
                new AndroidLogicalViewport(new LogicalViewport(4,4)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(64)),
                new AndroidTextureCanvasRenderer(new AndroidTextureBitmapCache(64)));
        view.measure(View.MeasureSpec.makeMeasureSpec(4,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(4,View.MeasureSpec.EXACTLY));
        view.layout(0,0,4,4);
        DemoTextureImage texture=texture(2,2,Color.RED,Color.GREEN,Color.BLUE,Color.WHITE);
        DemoSpriteModuleImage sprite=DemoSpriteModuleImage.of(2,2,
                new int[]{Color.RED,Color.GREEN,Color.BLUE,Color.WHITE});
        AndroidGameplaySceneFrame frame=new AndroidGameplaySceneFrame(
                new DemoGameplayRenderFrame(1,Collections.singletonList(
                        DemoSpriteAnimatorDrawPlan.module(sprite,0,0,0))),0,0,
                Collections.singletonList(DemoTextureDrawPlan.at(texture,0,0)));
        view.submitFrame(frame);
        Bitmap target=Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(target));
        assertEquals(2,view.cachedBitmapCount());
        assertEquals(2,view.trimRenderCaches(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
        assertEquals(0,view.cachedBitmapCount());
        // Drawing after eviction recreates cache entries from immutable source images.
        view.draw(new Canvas(target));
        assertEquals(2,view.cachedBitmapCount());
        view.trimRenderCaches(android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
        assertEquals(0,view.cachedBitmapCount());
        target.recycle();
    }

    @Test public void unknownOrLowPressureLevelDoesNotEvictCache(){
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(RuntimeEnvironment.getApplication());
        assertEquals(0,view.trimRenderCaches(0));
        assertEquals(0,view.cachedBitmapCount());
    }
}
