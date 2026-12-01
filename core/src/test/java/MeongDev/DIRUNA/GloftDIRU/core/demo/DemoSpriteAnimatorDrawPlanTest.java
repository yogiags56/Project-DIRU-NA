package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorDrawPlanTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,2);u8(o,3);
        u16(o,0);
        u16(o,1);u8(o,0);u8(o,0);u16(o,0);
        u8(o,0);u8(o,0);u8(o,2);u8(o,3);
        u16(o,1);u8(o,0);u8(o,7);u8(o,-3);u8(o,5);u8(o,2);
        u16(o,1);u8(o,1);u8(o,0);u16(o,0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }
    private static DemoSpriteModuleImage[] images(){
        return new DemoSpriteModuleImage[]{DemoSpriteModuleImage.of(2,3,
                new int[]{0xff000001,0xff000002,0xff000003,
                          0xff000004,0xff000005,0xff000006})};
    }
    private static DemoSpriteAnimatorTransform.WorldPosition world(){
        return DemoSpriteAnimatorTransform.worldPosition(
                DemoSpriteAnimatorTransform.initial(10,20),new int[]{100},new int[]{200});
    }

    @Test public void resolvesNoOpCommandWithoutComposition(){
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorDrawCommand.resolve(
                false,0,-1,-1,null,0);
        DemoSpriteAnimatorDrawPlan plan=DemoSpriteAnimatorDrawPlan.resolve(
                command,metadata(),images());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE,plan.kind());
        assertNull(plan.module());assertNull(plan.composition());
    }

    @Test public void resolvesModuleCommandToDecodedImage(){
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorDrawCommand.resolve(
                true,-1,0,-1,world(),3);
        DemoSpriteAnimatorDrawPlan plan=DemoSpriteAnimatorDrawPlan.resolve(
                command,metadata(),images());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.MODULE,plan.kind());
        assertNotNull(plan.module());assertEquals(2,plan.module().width());
        assertEquals(3,plan.module().height());
        assertEquals(110,plan.x());assertEquals(220,plan.y());assertEquals(3,plan.flags());
    }

    @Test public void resolvesCompositeFrameToComposition(){
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorDrawCommand.resolve(
                true,-1,-1,0,world(),0);
        DemoSpriteAnimatorDrawPlan plan=DemoSpriteAnimatorDrawPlan.resolve(
                command,metadata(),images());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,plan.kind());
        assertNotNull(plan.composition());assertEquals(0,plan.composition().layerCount());
        assertEquals(110,plan.composition().baseX());assertEquals(220,plan.composition().baseY());
    }

    @Test public void resolvesAnimationFrameAndUsesDescriptorDrawArguments(){
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorDrawCommand.resolve(
                true,0,0,0,world(),0);
        DemoSpriteAnimatorDrawPlan plan=DemoSpriteAnimatorDrawPlan.resolve(
                command,metadata(),images());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,plan.kind());
        assertNotNull(plan.animationFrame());assertNotNull(plan.composition());
        assertEquals(7,plan.animationFrame().duration());
        assertEquals(0,plan.animationFrame().frameIndex());
        assertEquals(0,plan.composition().layerCount());
    }

    @Test public void rejectsMissingDependenciesAndModuleImage(){
        DemoSpriteAnimatorDrawCommand command=DemoSpriteAnimatorDrawCommand.resolve(
                true,-1,0,-1,world(),0);
        try{DemoSpriteAnimatorDrawPlan.resolve(null,metadata(),images());fail("command");}
        catch(DemoParseException expected){}
        try{DemoSpriteAnimatorDrawPlan.resolve(command,null,images());fail("metadata");}
        catch(DemoParseException expected){}
        try{DemoSpriteAnimatorDrawPlan.resolve(command,metadata(),new DemoSpriteModuleImage[0]);fail("image");}
        catch(DemoParseException expected){}
    }
}
