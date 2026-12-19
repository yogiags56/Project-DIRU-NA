package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleDataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpritePaletteReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureResourceRegistry;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureSceneBridge;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;
import MeongDev.DIRUNA.GloftDIRU.core.movement.HeroAnimationSession;
import MeongDev.DIRUNA.GloftDIRU.core.movement.PlayerMotionState;
import MeongDev.DIRUNA.GloftDIRU.core.stage.StageGrid;

import android.content.Context;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class AndroidGameplayScenePublisherTest {
    private static AndroidGameplaySceneView view(Context context) {
        AndroidGameplaySceneView view = new AndroidGameplaySceneView(context,
                new AndroidLogicalViewport(new LogicalViewport(240,320)),
                new AndroidSpriteCanvasRenderer(new AndroidSpriteBitmapCache(1024)));
        view.measure(View.MeasureSpec.makeMeasureSpec(240,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(320,View.MeasureSpec.EXACTLY));
        view.layout(0,0,240,320);
        return view;
    }

    private static GameplayRenderSnapshot gameplay() {
        return new GameplayRenderSnapshot(new StageGrid(4,4,new int[16],new int[16],new int[16]),
                new PlayerMotionState(1,1,0,0,0),1);
    }

    private static DemoSpriteAnimatorDrawPlan hero() {
        return DemoSpriteAnimatorDrawPlan.module(
                DemoSpriteModuleImage.of(1,1,new int[]{0xffabcdef}),0,0,0);
    }

    private static DemoTextureImage texture(String context,int slot) {
        return DemoTextureImage.of(context,"/0.f",3,slot,0,0,
                DemoSpriteModuleImage.of(1,1,new int[]{0xff123456}));
    }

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

    @Test public void publishWithHeroResolvesAnimationAndPublishesOnStageContext(){
        DemoTextureResourceRegistry registry=new DemoTextureResourceRegistry();
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(registry,path->new byte[0]);
        AndroidGameplaySceneView view=view(RuntimeEnvironment.getApplication());
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        DemoSpriteResource resource=heroResource();
        HeroAnimationSession animation=new HeroAnimationSession(resource.metadata(),0);

        AndroidGameplaySceneFrame frame=publisher.publishWithHero("stage:hero",gameplay(),
                animation.snapshot(),resource,5,7,16,20,-1,-1,
                new int[0],new int[0],0,
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),12,9);

        assertSame(frame,view.submittedFrame());
        assertEquals("stage:hero",publisher.activeStageContextId());
        assertEquals(12f,frame.cameraX(),0f);
        assertEquals(9f,frame.cameraY(),0f);
        assertEquals(1,frame.renderFrame().drawPlanCount());
        assertEquals(21,frame.renderFrame().drawPlan(0).x());
        assertEquals(27,frame.renderFrame().drawPlan(0).y());
    }

    @Test public void stageSwitchClearsOldFrameAndReleasesOnlyPreviousContext() {
        DemoTextureResourceRegistry registry=new DemoTextureResourceRegistry();
        registry.install(texture("stage:old",8));
        registry.install(texture("stage:new",8));
        registry.install(texture("stage:other",9));
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(registry,path->new byte[0]);
        AndroidGameplaySceneView view=view(RuntimeEnvironment.getApplication());
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);

        publisher.publish("stage:old",gameplay(),hero(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0);
        assertNotNull(view.submittedFrame());

        publisher.publish("stage:new",gameplay(),hero(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0);
        assertEquals("stage:new",publisher.activeStageContextId());
        assertNotNull(view.submittedFrame());
        assertEquals(2,registry.size());
        assertNotNull(registry.require("stage:new",8));
        assertNotNull(registry.require("stage:other",9));
        try {
            registry.require("stage:old",8);
            fail("previous stage resources should be released");
        } catch(RuntimeException expected) { }
    }

    @Test public void endStageClearsFrameAndReleasesActiveContextOnly() {
        DemoTextureResourceRegistry registry=new DemoTextureResourceRegistry();
        registry.install(texture("stage:a",8));
        registry.install(texture("stage:b",8));
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(registry,path->new byte[0]);
        AndroidGameplaySceneView view=view(RuntimeEnvironment.getApplication());
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        publisher.publish("stage:a",gameplay(),hero(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0);

        assertEquals(1,publisher.endStage());
        assertNull(publisher.activeStageContextId());
        assertNull(view.submittedFrame());
        assertEquals(1,registry.size());
        assertNotNull(registry.require("stage:b",8));
        assertEquals(0,publisher.endStage());
    }

    @Test public void invalidNextFrameDoesNotDestroyCurrentStage() {
        DemoTextureResourceRegistry registry=new DemoTextureResourceRegistry();
        registry.install(texture("stage:a",8));
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(registry,path->new byte[0]);
        AndroidGameplaySceneView view=view(RuntimeEnvironment.getApplication());
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        AndroidGameplaySceneFrame current=publisher.publish("stage:a",gameplay(),hero(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0);

        try {
            publisher.publish("stage:b",gameplay(),null,
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.emptyList(),0,0);
            fail("invalid hero plan rejected");
        } catch(IllegalArgumentException expected) { }
        assertSame(current,view.submittedFrame());
        assertEquals("stage:a",publisher.activeStageContextId());
        assertNotNull(registry.require("stage:a",8));
    }

    @Test public void closeIsIdempotentAndReleasesActiveStageResources() {
        DemoTextureResourceRegistry registry=new DemoTextureResourceRegistry();
        registry.install(texture("stage:closing",8));
        registry.install(texture("stage:unrelated",9));
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(registry,path->new byte[0]);
        AndroidGameplaySceneView view=view(RuntimeEnvironment.getApplication());
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        publisher.publish("stage:closing",gameplay(),hero(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                Collections.emptyList(),0,0);
        assertNotNull(view.submittedFrame());

        publisher.close();
        publisher.close();
        assertTrue(publisher.isClosed());
        assertNull(publisher.activeStageContextId());
        assertNull(view.submittedFrame());
        assertEquals(1,registry.size());
        assertNotNull(registry.require("stage:unrelated",9));
        assertEquals(0,publisher.endStage());
    }

    @Test public void closedPublisherRejectsBothPublishPaths() {
        DemoTextureResourceRegistry registry=new DemoTextureResourceRegistry();
        DemoTextureSceneBridge bridge=new DemoTextureSceneBridge(registry,path->new byte[0]);
        AndroidGameplaySceneView view=view(RuntimeEnvironment.getApplication());
        AndroidGameplayScenePublisher publisher=new AndroidGameplayScenePublisher(view,bridge);
        publisher.close();

        try {
            publisher.publish("stage:late",gameplay(),hero(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.emptyList(),0,0);
            fail("closed publisher must reject ordinary publication");
        } catch(IllegalStateException expected) { }
        try {
            DemoSpriteResource resource=heroResource();
            publisher.publishWithHero("stage:late",gameplay(),
                    new HeroAnimationSession(resource.metadata(),0).snapshot(),resource,
                    0,0,16,16,-1,-1,new int[0],new int[0],0,
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.emptyList(),0,0);
            fail("closed publisher must reject hero publication");
        } catch(IllegalStateException expected) { }
        assertNull(view.submittedFrame());
        assertNull(publisher.activeStageContextId());
    }
}
