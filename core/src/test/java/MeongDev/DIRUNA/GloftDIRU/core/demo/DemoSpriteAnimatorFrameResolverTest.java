package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorFrameResolverTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,0);u16(o,0);u16(o,2);
        for(int i=0;i<2;i++){u8(o,0);u8(o,0);u16(o,0);}
        for(int i=0;i<2;i++){u8(o,0);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,2);
        u8(o,0);u8(o,2);u8(o,0);u8(o,0);u8(o,0);
        u8(o,1);u8(o,3);u8(o,0);u8(o,0);u8(o,0);
        u16(o,1);u8(o,2);u8(o,0);u16(o,0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void resolvesAnimatedFrameUsingHierarchyWorldPosition(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State state=
                DemoSpriteAnimationTimeline.initialState(m,0);
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorFrameResolver.resolve(
                true,state,-1,-1,DemoSpriteAnimatorTransform.initial(10,20),
                new int[]{100,-5},new int[]{200,7},3);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,command.kind());
        assertEquals(105,command.x());assertEquals(227,command.y());
        assertEquals(0,command.animationIndex());assertEquals(0,command.animationFrameIndex());
        assertEquals(3,command.flags());
    }

    @Test public void negativeClockSelectsModuleDrawPath(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State paused=
                DemoSpriteAnimationTimeline.restoreState(m,0,1,-1);
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorFrameResolver.resolve(
                true,paused,0,-1,DemoSpriteAnimatorTransform.initial(4,8),
                new int[]{16},new int[]{32},1);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.MODULE,command.kind());
        assertEquals(0,command.resourceIndex());
        assertEquals(20,command.x());assertEquals(40,command.y());
        assertEquals(1,command.flags());
    }

    @Test public void resolvesSnapshotThroughToRendererNeutralAnimationPlan(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State state=
                DemoSpriteAnimationTimeline.initialState(m,0);
        DemoSpriteAnimatorDrawPlan plan=DemoSpriteAnimatorFrameResolver.resolvePlan(
                true,state,-1,-1,DemoSpriteAnimatorTransform.initial(10,20),
                new int[]{100},new int[]{200},0,m,new DemoSpriteModuleImage[0]);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,plan.kind());
        assertNotNull(plan.animationFrame());
        assertNotNull(plan.composition());
        assertEquals(110,plan.animationFrame().drawBaseX());
        assertEquals(220,plan.animationFrame().drawBaseY());
    }

    @Test public void absentSpriteDoesNotRequireAnimationOrHierarchy(){
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorFrameResolver.resolve(
                false,null,-1,-1,null,null,null,0);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE,command.kind());
    }

    @Test public void rejectsMissingInputsForPresentSprite(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State state=
                DemoSpriteAnimationTimeline.initialState(m,0);
        try{
            DemoSpriteAnimatorFrameResolver.resolve(true,null,-1,-1,
                    DemoSpriteAnimatorTransform.initial(0,0),new int[0],new int[0],0);
            fail("animation state required");
        }catch(IllegalArgumentException expected){}
        try{
            DemoSpriteAnimatorFrameResolver.resolve(true,state,-1,-1,
                    DemoSpriteAnimatorTransform.initial(0,0),new int[0],null,0);
            fail("parent Y required");
        }catch(IllegalArgumentException expected){}
    }
}
