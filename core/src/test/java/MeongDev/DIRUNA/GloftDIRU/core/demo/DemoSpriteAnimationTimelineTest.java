package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimationTimelineTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,0);                 // no modules
        u16(o,0);                 // no frame-module records
        u16(o,3);                 // three frames
        for(int i=0;i<3;i++){u8(o,0);u8(o,0);u16(o,0);}
        for(int i=0;i<3;i++){u8(o,0);u8(o,0);u8(o,0);u8(o,0);}
        u16(o,3);                 // three animation-frame records
        u8(o,0);u8(o,2);u8(o,0);u8(o,0);u8(o,0);
        u8(o,1);u8(o,1);u8(o,0);u8(o,0);u8(o,0);
        u8(o,2);u8(o,2);u8(o,0);u8(o,0);u8(o,0);
        u16(o,1);                 // one animation
        u8(o,3);u8(o,0);u16(o,0);// references all three records
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void advancesOnlyAfterTheSourceDurationBoundary(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State s=DemoSpriteAnimationTimeline.initialState(m,0);
        DemoSpriteAnimationTimeline.Tick first=DemoSpriteAnimationTimeline.tick(m,s);
        assertFalse(first.advanced());assertEquals(1,first.state().frameTime());
        DemoSpriteAnimationTimeline.Tick second=DemoSpriteAnimationTimeline.tick(m,first.state());
        assertTrue(second.advanced());assertEquals(1,second.state().frameIndex());
        assertEquals(0,second.state().frameTime());
    }

    @Test public void advancesAcrossFramesAndLoopsToZero(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State s=DemoSpriteAnimationTimeline.initialState(m,0);
        s=DemoSpriteAnimationTimeline.tick(m,s).state();
        s=DemoSpriteAnimationTimeline.tick(m,s).state(); // frame 1
        DemoSpriteAnimationTimeline.Tick third=DemoSpriteAnimationTimeline.tick(m,s);
        assertTrue(third.advanced());assertEquals(2,third.state().frameIndex());
        DemoSpriteAnimationTimeline.Tick fourth=DemoSpriteAnimationTimeline.tick(m,third.state());
        assertFalse(fourth.advanced());assertEquals(1,fourth.state().frameTime());
        DemoSpriteAnimationTimeline.Tick fifth=DemoSpriteAnimationTimeline.tick(m,fourth.state());
        assertTrue(fifth.advanced());assertTrue(fifth.looped());
        assertTrue(fifth.resetFrameOffsets());assertEquals(0,fifth.state().frameIndex());
        assertEquals(0,fifth.state().frameTime());
    }

    @Test public void identifiesLastFrameEndTickExactly(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State s=DemoSpriteAnimationTimeline.initialState(m,0);
        assertFalse(DemoSpriteAnimationTimeline.animationEnded(m,s));
        s=DemoSpriteAnimationTimeline.tick(m,s).state();
        s=DemoSpriteAnimationTimeline.tick(m,s).state();
        s=DemoSpriteAnimationTimeline.tick(m,s).state();
        assertEquals(2,s.frameIndex());
        assertFalse(DemoSpriteAnimationTimeline.animationEnded(m,s));
        s=DemoSpriteAnimationTimeline.tick(m,s).state();
        assertTrue(DemoSpriteAnimationTimeline.animationEnded(m,s));
    }

    @Test public void selectingSameAnimationIsNoOpAndNewAnimationStartsAtZero(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationTimeline.State s=DemoSpriteAnimationTimeline.initialState(m,0);
        assertSame(s,DemoSpriteAnimationTimeline.selectAnimation(m,s,0));
        assertEquals(0,DemoSpriteAnimationTimeline.selectAnimation(m,s,0).frameIndex());
    }

    @Test public void rejectsInvalidAnimationAndNullState(){
        DemoSpriteMetadataReader m=metadata();
        try{DemoSpriteAnimationTimeline.initialState(m,1);fail("invalid animation");}
        catch(IndexOutOfBoundsException expected){}
        try{DemoSpriteAnimationTimeline.tick(m,null);fail("null state");}
        catch(IllegalArgumentException expected){}
        try{DemoSpriteAnimationTimeline.initialState(null,0);fail("null metadata");}
        catch(IllegalArgumentException expected){}
    }
}
