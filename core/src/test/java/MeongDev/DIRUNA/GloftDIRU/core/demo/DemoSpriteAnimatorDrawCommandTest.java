package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorDrawCommandTest {
    private DemoSpriteAnimatorTransform.WorldPosition world(){
        return DemoSpriteAnimatorTransform.worldPosition(
                DemoSpriteAnimatorTransform.initial(10,20),new int[]{100,-5},new int[]{200,7});
    }

    @Test public void nullSpriteProducesNoCommand(){
        DemoSpriteAnimatorDrawCommand c=DemoSpriteAnimatorDrawCommand.resolve(
                false,0,1,2,world(),7);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE,c.kind());
    }

    @Test public void nonnegativeTimePrioritizesAnimationFrame(){
        DemoSpriteAnimatorDrawCommand c=DemoSpriteAnimatorDrawCommand.resolve(
                true,0,3,4,world(),7);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,c.kind());
        assertEquals(3,c.animationIndex());assertEquals(4,c.animationFrameIndex());
        assertEquals(105,c.x());assertEquals(227,c.y());assertEquals(7,c.flags());
    }

    @Test public void negativeTimeAndAnimationIndexPrioritizesModule(){
        DemoSpriteAnimatorDrawCommand c=DemoSpriteAnimatorDrawCommand.resolve(
                true,-1,5,4,world(),2);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.MODULE,c.kind());
        assertEquals(5,c.resourceIndex());
        assertEquals(-1,c.animationIndex());assertEquals(-1,c.animationFrameIndex());
    }

    @Test public void negativeTimeWithoutAnimationUsesCompositeFrame(){
        DemoSpriteAnimatorDrawCommand c=DemoSpriteAnimatorDrawCommand.resolve(
                true,-1,-1,6,world(),1);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,c.kind());
        assertEquals(6,c.resourceIndex());
    }

    @Test public void invalidNegativeSelectorsProduceNoCommand(){
        DemoSpriteAnimatorDrawCommand c=DemoSpriteAnimatorDrawCommand.resolve(
                true,-1,-1,-1,world(),0);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE,c.kind());
    }

    @Test public void requiresWorldPositionOnlyWhenSpriteExists(){
        DemoSpriteAnimatorDrawCommand none=DemoSpriteAnimatorDrawCommand.resolve(
                false,0,-1,-1,null,0);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE,none.kind());
        try{
            DemoSpriteAnimatorDrawCommand.resolve(true,0,0,0,null,0);
            fail("world position required");
        }catch(IllegalArgumentException expected){}
    }
}
