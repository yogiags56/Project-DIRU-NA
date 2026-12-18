package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleDataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpritePaletteReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureResourceRegistry;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureSceneBridge;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputDispatcher;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameSession;
import MeongDev.DIRUNA.GloftDIRU.core.movement.HeroAnimationSession;
import MeongDev.DIRUNA.GloftDIRU.core.stage.StageGrid;

import android.content.Context;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public final class AndroidGameplayFrameDriverTest {
    private static void u8(ByteArrayOutputStream out,int value){out.write(value&255);}
    private static void u16(ByteArrayOutputStream out,int value){u8(out,value);u8(out,value>>>8);}
    private static void u32(ByteArrayOutputStream out,long value){u16(out,(int)value);u16(out,(int)(value>>>16));}

    private static DemoSpriteResource heroResource(){
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(out,0);
        u16(out,1);u8(out,8);u8(out,1);
        u16(out,1);u8(out,0);u8(out,0);u8(out,0);u8(out,0);
        u16(out,1);u8(out,1);u8(out,0);u16(out,0);
        u8(out,0);u8(out,0);u8(out,8);u8(out,1);
        u16(out,1);u8(out,0);u8(out,2);u8(out,0);u8(out,0);u8(out,0);
        u16(out,1);u8(out,1);u8(out,0);u16(out,0);
        u16(out,DemoSpritePaletteReader.PIXEL_FORMAT_8888);u8(out,1);u8(out,255);
        for(int i=0;i<255;i++)u32(out,0xff000000L|i);
        u16(out,DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);u16(out,8);
        for(int i=0;i<8;i++)u8(out,i);
        return DemoSpriteResource.decode(out.toByteArray(),0);
    }

    private static LegacyInputDispatcher.Context input(){
        return new LegacyInputDispatcher.Context(false,0,0,false,1,false,false,false,0);
    }

    private static AndroidGameplayRuntimeCoordinator coordinator(Context context,
            AndroidGameplaySceneView view, DemoSpriteResource resource) {
        view.measure(View.MeasureSpec.makeMeasureSpec(240,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(320,View.MeasureSpec.EXACTLY));
        view.layout(0,0,240,320);
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(
                new DemoTextureResourceRegistry(),path->new byte[0]);
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        GameSession game=new GameSession(new StageGrid(4,4,new int[16],new int[16],new int[16]),
                1,1,(stage,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        HeroAnimationSession animation=new HeroAnimationSession(resource.metadata(),0);
        return new AndroidGameplayRuntimeCoordinator(game,animation,publisher);
    }

    private static AndroidGameplayFrameDriver.FrameInput frameInput(
            DemoSpriteResource resource, int heldMask, List<DemoSpriteAnimatorDrawPlan> sprites) {
        return new AndroidGameplayFrameDriver.FrameInput(
                "stage:driver",heldMask,input(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0,
                sprites,Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,true);
    }

    @Test public void oneFrameInputProducesOneCoordinatorUpdateAndPublishedFrame() {
        Context context=RuntimeEnvironment.getApplication();
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        DemoSpriteResource resource=heroResource();
        AndroidGameplayRuntimeCoordinator coordinator=coordinator(context,view,resource);
        final int[] provided={0};
        AndroidGameplayFrameDriver driver=new AndroidGameplayFrameDriver(coordinator,time->{
            provided[0]++;
            return frameInput(resource,0,Collections.<DemoSpriteAnimatorDrawPlan>emptyList());
        });
        driver.onFrame(16L);
        assertEquals(1,provided[0]);
        assertNotNull(driver.lastUpdate());
        assertEquals(1,driver.lastUpdate().gameplay().simulationTick());
        assertEquals(driver.lastUpdate().gameplay().simulationTick(),
                driver.lastUpdate().frame().simulationTick());
        assertSame(driver.lastUpdate().frame(),view.submittedFrame());
        driver.close();
    }

    @Test public void nullFrameInputSkipsUpdateWithoutAdvancingSimulation() {
        Context context=RuntimeEnvironment.getApplication();
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        DemoSpriteResource resource=heroResource();
        AndroidGameplayFrameDriver driver=new AndroidGameplayFrameDriver(
                coordinator(context,view,resource),time->null);
        driver.onFrame(16L);
        assertNull(driver.lastUpdate());
        assertNull(view.submittedFrame());
        driver.close();
    }

    @Test public void frameInputDefensivelyCopiesHierarchyAndLayerLists() {
        DemoSpriteResource resource=heroResource();
        int[] parentX={1},parentY={2};
        List<DemoSpriteAnimatorDrawPlan> world=new ArrayList<>();
        AndroidGameplayFrameDriver.FrameInput input=new AndroidGameplayFrameDriver.FrameInput(
                "stage:copy",0,input(),resource,0,0,16,16,-1,-1,
                parentX,parentY,0,world,Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,false);
        parentX[0]=99;
        world.add(null);
        assertEquals(1,input.parentX[0]);
        assertTrue(input.worldSpritesBeforeHero.isEmpty());
        try {
            input.worldSpritesBeforeHero.add(null);
            fail("frame layer snapshot must be immutable");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test public void lifecyclePauseSuppressesFramesAndResumeContinuesDriver() {
        Context context=RuntimeEnvironment.getApplication();
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        DemoSpriteResource resource=heroResource();
        final int[] supplied={0};
        AndroidGameplayFrameDriver driver=new AndroidGameplayFrameDriver(
                coordinator(context,view,resource),time->{
                    supplied[0]++;
                    return frameInput(resource,0,Collections.<DemoSpriteAnimatorDrawPlan>emptyList());
                });
        driver.onFrame(16L);
        assertEquals(1,driver.lastUpdate().gameplay().simulationTick());
        driver.pause();
        driver.onFrame(32L);
        assertEquals(1,supplied[0]);
        assertEquals(1,driver.lastUpdate().gameplay().simulationTick());
        driver.resume();
        driver.onFrame(48L);
        assertEquals(2,supplied[0]);
        assertEquals(2,driver.lastUpdate().gameplay().simulationTick());
        driver.close();
        assertTrue(driver.isClosed());
    }

    @Test public void closedDriverRejectsResumeAndIgnoresLateFrames() {
        Context context=RuntimeEnvironment.getApplication();
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        DemoSpriteResource resource=heroResource();
        final int[] supplied={0};
        AndroidGameplayFrameDriver driver=new AndroidGameplayFrameDriver(
                coordinator(context,view,resource),time->{
                    supplied[0]++;
                    return frameInput(resource,0,Collections.<DemoSpriteAnimatorDrawPlan>emptyList());
                });
        driver.close();
        driver.onFrame(16L);
        assertEquals(0,supplied[0]);
        try {
            driver.resume();
            fail("closed driver must reject resume");
        } catch (IllegalStateException expected) { }
    }
}
