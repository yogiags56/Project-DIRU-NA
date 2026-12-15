package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureResourceRegistry;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureSceneBridge;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;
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
}
