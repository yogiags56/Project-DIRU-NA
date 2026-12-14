package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;
import MeongDev.DIRUNA.GloftDIRU.core.movement.PlayerMotionState;
import MeongDev.DIRUNA.GloftDIRU.core.stage.StageGrid;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public final class AndroidGameplaySceneFrameFactoryTest {
    private static GameplayRenderSnapshot gameplay() {
        return new GameplayRenderSnapshot(
                new StageGrid(4,4,new int[16],new int[16],new int[16]),
                new PlayerMotionState(1,2,0,0,0),73);
    }

    private static DemoSpriteAnimatorDrawPlan sprite(int color) {
        return DemoSpriteAnimatorDrawPlan.module(
                DemoSpriteModuleImage.of(1,1,new int[]{color}),0,0,0);
    }

    @Test public void composesTextureWorldHeroAndForegroundInPainterOrder() {
        DemoSpriteAnimatorDrawPlan behind=sprite(0xff112233);
        DemoSpriteAnimatorDrawPlan hero=sprite(0xff445566);
        DemoSpriteAnimatorDrawPlan foreground=sprite(0xff778899);
        DemoTextureDrawPlan texture=DemoTextureDrawPlan.at(
                DemoTextureImage.of("stage:a","/0.f",3,8,0,0,
                        DemoSpriteModuleImage.of(1,1,new int[]{0xffabcdef})),0,0);

        AndroidGameplaySceneFrame frame=AndroidGameplaySceneFrameFactory.create(
                gameplay(),hero,Collections.singletonList(behind),
                Collections.singletonList(foreground),Collections.singletonList(texture),12,9);

        assertEquals(73,frame.simulationTick());
        assertEquals(12f,frame.cameraX(),0f);
        assertEquals(9f,frame.cameraY(),0f);
        assertEquals(1,frame.textureDrawPlanCount());
        assertSame(texture,frame.textureDrawPlan(0));
        assertEquals(3,frame.renderFrame().drawPlanCount());
        assertSame(behind,frame.renderFrame().drawPlan(0));
        assertSame(hero,frame.renderFrame().drawPlan(1));
        assertSame(foreground,frame.renderFrame().drawPlan(2));
    }

    @Test public void snapshotsMutableLayerListsAtPublication() {
        DemoSpriteAnimatorDrawPlan behind=sprite(0xff010101);
        DemoSpriteAnimatorDrawPlan hero=sprite(0xff020202);
        DemoSpriteAnimatorDrawPlan foreground=sprite(0xff030303);
        List<DemoSpriteAnimatorDrawPlan> before=new ArrayList<>(Collections.singletonList(behind));
        List<DemoSpriteAnimatorDrawPlan> after=new ArrayList<>(Collections.singletonList(foreground));
        AndroidGameplaySceneFrame frame=AndroidGameplaySceneFrameFactory.create(
                gameplay(),hero,before,after,Collections.<DemoTextureDrawPlan>emptyList(),0,0);
        before.clear();after.clear();
        assertEquals(3,frame.renderFrame().drawPlanCount());
        assertSame(behind,frame.renderFrame().drawPlan(0));
        assertSame(foreground,frame.renderFrame().drawPlan(2));
    }

    @Test public void rejectsNullPlansAndInvalidInputs() {
        try {
            AndroidGameplaySceneFrameFactory.create(gameplay(),null,
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoTextureDrawPlan>emptyList(),0,0);
            fail("hero plan required");
        } catch(IllegalArgumentException expected) { }
        try {
            AndroidGameplaySceneFrameFactory.create(gameplay(),sprite(1),
                    Arrays.asList((DemoSpriteAnimatorDrawPlan)null),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoTextureDrawPlan>emptyList(),0,0);
            fail("null world plan rejected");
        } catch(IllegalArgumentException expected) { }
        try {
            AndroidGameplaySceneFrameFactory.create(gameplay(),sprite(1),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoSpriteAnimatorDrawPlan>emptyList(),
                    Collections.<DemoTextureDrawPlan>emptyList(),Float.NaN,0);
            fail("nonfinite camera rejected");
        } catch(IllegalArgumentException expected) { }
    }
}
