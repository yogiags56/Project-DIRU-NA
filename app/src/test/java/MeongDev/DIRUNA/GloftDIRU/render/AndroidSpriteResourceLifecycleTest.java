package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteLoadedResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpritePaletteReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceBinding;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceRegistry;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class AndroidSpriteResourceLifecycleTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}

    private static DemoSpriteMetadataReader metadata() {
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,2);u8(o,2);
        u16(o,0);u16(o,0);u16(o,0);
        u16(o,0);u16(o,1);u8(o,0);u8(o,0);u8(o,2);u8(o,2);
        u16(o,0);u16(o,0);u16(o,0x6505);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    private static DemoSpriteLoadedResource resource(String context,int slot,
            DemoSpriteModuleImage image) {
        DemoSpriteMetadataReader m=metadata();
        byte[] p=new byte[m.imageDataOffset()+4];
        p[m.imageDataOffset()]=0x05;p[m.imageDataOffset()+1]=0x65;
        p[m.imageDataOffset()+2]=1;p[m.imageDataOffset()+3]=0;
        DemoSpritePaletteReader palette=DemoSpritePaletteReader.parse(p,m);
        DemoSpriteResourceBinding binding=DemoSpriteResourceBinding.of(
                context,"/fixture.f",0,slot,
                DemoSpriteResourceBinding.PalettePolicy.NONE,-1,-1);
        return DemoSpriteLoadedResource.of(binding,m,palette,
                new DemoSpriteModuleImage[]{image});
    }

    private static void draw(AndroidSpriteCanvasRenderer renderer,
            DemoSpriteModuleImage image) {
        Bitmap target=Bitmap.createBitmap(4,4,Bitmap.Config.ARGB_8888);
        renderer.draw(new Canvas(target),
                MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan.module(
                        image,0,0,0));
        target.recycle();
    }

    @Test public void releasingOneContextPrunesOnlyItsUnsharedBitmaps() {
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        AndroidSpriteBitmapCache cache=new AndroidSpriteBitmapCache(128);
        AndroidSpriteCanvasRenderer renderer=new AndroidSpriteCanvasRenderer(cache);
        AndroidSpriteResourceLifecycle lifecycle=
                new AndroidSpriteResourceLifecycle(registry,renderer);

        DemoSpriteModuleImage stageImage=DemoSpriteModuleImage.of(2,2,new int[]{1,2,3,4});
        DemoSpriteModuleImage sharedImage=DemoSpriteModuleImage.of(2,2,new int[]{5,6,7,8});
        registry.install(resource("stage:one",0,stageImage));
        registry.install(resource("stage:one",1,sharedImage));
        registry.install(resource("ui:global",0,sharedImage));
        lifecycle.onResourceInstalled();

        draw(renderer,stageImage);
        draw(renderer,sharedImage);
        assertEquals(2,renderer.cachedBitmapCount());

        assertEquals(2,lifecycle.releaseContext("stage:one"));
        assertEquals(1,registry.size());
        assertEquals(1,renderer.cachedBitmapCount());
        draw(renderer,sharedImage);
        assertEquals(1,renderer.cachedBitmapCount());

        assertEquals(1,lifecycle.releaseContext("ui:global"));
        assertEquals(0,renderer.cachedBitmapCount());
        lifecycle.clearAll();
    }

    @Test public void synchronizeIsGenerationAwareAndIdempotent() {
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        AndroidSpriteCanvasRenderer renderer=new AndroidSpriteCanvasRenderer(
                new AndroidSpriteBitmapCache(64));
        AndroidSpriteResourceLifecycle lifecycle=
                new AndroidSpriteResourceLifecycle(registry,renderer);

        assertEquals(0,lifecycle.synchronize());
        long first=lifecycle.lastReconciledGeneration();
        assertEquals(0,lifecycle.synchronize());
        assertEquals(first,lifecycle.lastReconciledGeneration());

        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(2,2,new int[]{1,2,3,4});
        registry.install(resource("stage:two",0,image));
        lifecycle.synchronize();
        assertEquals(registry.generation(),lifecycle.lastReconciledGeneration());
    }

    @Test public void memoryPressureTrimsCacheWithoutReleasingCpuResources() {
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        AndroidSpriteBitmapCache cache=new AndroidSpriteBitmapCache(32);
        AndroidSpriteCanvasRenderer renderer=new AndroidSpriteCanvasRenderer(cache);
        AndroidSpriteResourceLifecycle lifecycle=
                new AndroidSpriteResourceLifecycle(registry,renderer);
        DemoSpriteModuleImage a=DemoSpriteModuleImage.of(2,2,new int[]{1,2,3,4});
        DemoSpriteModuleImage b=DemoSpriteModuleImage.of(2,2,new int[]{5,6,7,8});
        registry.install(resource("stage:three",0,a));
        registry.install(resource("stage:three",1,b));
        lifecycle.synchronize();
        draw(renderer,a);draw(renderer,b);
        assertEquals(32,renderer.cachedBitmapBytes());

        assertEquals(1,lifecycle.onMemoryPressure(16));
        assertEquals(16,renderer.cachedBitmapBytes());
        assertEquals(2,registry.size());
        assertSame(a,registry.require("stage:three",0).moduleImage(0));
        assertSame(b,registry.require("stage:three",1).moduleImage(0));
        lifecycle.clearAll();
    }

    @Test public void clearAllReleasesRegistryAndAndroidCache() {
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        AndroidSpriteBitmapCache cache=new AndroidSpriteBitmapCache(64);
        AndroidSpriteCanvasRenderer renderer=new AndroidSpriteCanvasRenderer(cache);
        AndroidSpriteResourceLifecycle lifecycle=
                new AndroidSpriteResourceLifecycle(registry,renderer);
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(2,2,new int[]{1,2,3,4});
        registry.install(resource("stage:four",0,image));
        lifecycle.synchronize();
        draw(renderer,image);
        assertEquals(1,renderer.cachedBitmapCount());

        assertEquals(1,lifecycle.clearAll());
        assertEquals(0,registry.size());
        assertEquals(0,renderer.cachedBitmapCount());
        assertEquals(0,renderer.cachedBitmapBytes());
        assertEquals(0,lifecycle.clearAll());
    }
}
