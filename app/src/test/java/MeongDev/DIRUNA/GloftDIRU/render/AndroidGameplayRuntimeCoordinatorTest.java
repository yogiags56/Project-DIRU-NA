package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleDataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpritePaletteReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureResourceRegistry;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureSceneBridge;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputDispatcher;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks;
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
import java.util.Collections;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=35)
public final class AndroidGameplayRuntimeCoordinatorTest {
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

    @Test public void oneUpdateAdvancesSimulationAndHeroTimelineAndPublishesSameTick(){
        Context context=RuntimeEnvironment.getApplication();
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        view.measure(View.MeasureSpec.makeMeasureSpec(240,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(320,View.MeasureSpec.EXACTLY));
        view.layout(0,0,240,320);
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(
                new DemoTextureResourceRegistry(),path->new byte[0]);
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        DemoSpriteResource resource=heroResource();
        GameSession game=new GameSession(new StageGrid(4,4,new int[16],new int[16],new int[16]),
                1,1,(stage,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        HeroAnimationSession animation=new HeroAnimationSession(resource.metadata(),0);
        AndroidGameplayRuntimeCoordinator coordinator=
                new AndroidGameplayRuntimeCoordinator(game,animation,publisher);

        AndroidGameplayRuntimeCoordinator.Update first=coordinator.tickAndPublish(
                "stage:runtime",LegacyInputMasks.RIGHT,input(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0,
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,true);
        assertEquals(GameSession.TickKind.MOVEMENT_STARTED,first.simulation().kind());
        assertEquals(1,first.gameplay().simulationTick());
        assertEquals(1,first.frame().simulationTick());
        assertSame(first.frame(),view.submittedFrame());
        assertEquals(2,first.gameplay().player().tileX());
        assertEquals(18,first.gameplay().player().interpolationProgress());

        AndroidGameplayRuntimeCoordinator.Update second=coordinator.tickAndPublish(
                "stage:runtime",0,input(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0,
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,false);
        assertSame(first.heroAnimation().animation(),second.heroAnimation().animation());
        assertEquals(GameSession.TickKind.MOVEMENT_ADVANCED,second.simulation().kind());
        assertEquals(2,second.gameplay().simulationTick());
        assertEquals(2,second.frame().simulationTick());
        assertEquals(12,second.gameplay().player().interpolationProgress());
        assertSame(second.frame(),view.submittedFrame());

        coordinator.pause();
        AndroidGameplayRuntimeCoordinator.Update paused=coordinator.tickAndPublish(
                "stage:runtime",LegacyInputMasks.DOWN,input(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0,
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,true);
        assertEquals(GameSession.TickKind.PAUSED,paused.simulation().kind());
        assertEquals(second.gameplay().simulationTick(),paused.gameplay().simulationTick());
        assertSame(second.heroAnimation().animation(),paused.heroAnimation().animation());
        assertEquals(second.frame().simulationTick(),paused.frame().simulationTick());

        coordinator.resume();
        AndroidGameplayRuntimeCoordinator.Update resumed=coordinator.tickAndPublish(
                "stage:runtime",0,input(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0,
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,true);
        assertEquals(GameSession.TickKind.MOVEMENT_ADVANCED,resumed.simulation().kind());
        assertEquals(paused.gameplay().simulationTick()+1,resumed.gameplay().simulationTick());
        assertNotSame(paused.heroAnimation().animation(),resumed.heroAnimation().animation());
        assertEquals(resumed.gameplay().simulationTick(),resumed.frame().simulationTick());
    }

    @Test public void closeIsIdempotentAndPreventsFurtherRuntimeUpdates() {
        Context context=RuntimeEnvironment.getApplication();
        AndroidGameplaySceneView view=new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        view.measure(View.MeasureSpec.makeMeasureSpec(240,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(320,View.MeasureSpec.EXACTLY));
        view.layout(0,0,240,320);
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(
                new DemoTextureResourceRegistry(),path->new byte[0]);
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        DemoSpriteResource resource=heroResource();
        GameSession game=new GameSession(new StageGrid(4,4,new int[16],new int[16],new int[16]),
                1,1,(stage,fx,fy,tx,ty)->GameSession.MoveDecision.ACCEPTED);
        HeroAnimationSession animation=new HeroAnimationSession(resource.metadata(),0);
        AndroidGameplayRuntimeCoordinator coordinator=
                new AndroidGameplayRuntimeCoordinator(game,animation,publisher);
        coordinator.tickAndPublish("stage:close",0,input(),resource,
                0,0,16,16,-1,-1,new int[0],new int[0],0,
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0,false);
        assertNotNull(view.submittedFrame());

        coordinator.close();
        coordinator.close();
        assertTrue(coordinator.isClosed());
        assertNull(view.submittedFrame());
        coordinator.pause();
        try {
            coordinator.resume();
            fail("closed runtime must reject resume");
        } catch(IllegalStateException expected) { }
        try {
            coordinator.tickAndPublish("stage:late",0,input(),resource,
                    0,0,16,16,-1,-1,new int[0],new int[0],0,
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.emptyList(),0,0,false);
            fail("closed runtime must reject updates");
        } catch(IllegalStateException expected) { }
    }
}
