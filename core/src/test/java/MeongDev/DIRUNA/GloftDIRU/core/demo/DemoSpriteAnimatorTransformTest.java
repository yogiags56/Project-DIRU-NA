package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimatorTransformTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,0);u16(o,0);u16(o,1);
        u8(o,0);u8(o,0);u16(o,0);
        u8(o,0);u8(o,0);u8(o,0);u8(o,0);
        u16(o,2);
        u8(o,0);u8(o,2);u8(o,-3);u8(o,5);u8(o,0);
        u8(o,0);u8(o,2);u8(o,4);u8(o,-6);u8(o,0);
        u16(o,1);u8(o,2);u8(o,0);u16(o,0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void appliesSignedOffsetsWithoutFlips(){
        DemoSpriteAnimatorTransform.Position p=DemoSpriteAnimatorTransform.applyFrameOffset(
                metadata(),0,0,0,DemoSpriteAnimatorTransform.initial(100,200));
        assertEquals(97,p.x());assertEquals(205,p.y());
        assertEquals(-3,p.frameOffsetX());assertEquals(5,p.frameOffsetY());
    }

    @Test public void flipsEachOffsetIndependently(){
        DemoSpriteAnimatorTransform.Position x=DemoSpriteAnimatorTransform.applyFrameOffset(
                metadata(),0,0,DemoSpriteAnimatorTransform.FLAG_FLIP_X,
                DemoSpriteAnimatorTransform.initial(100,200));
        assertEquals(103,x.x());assertEquals(205,x.y());
        DemoSpriteAnimatorTransform.Position y=DemoSpriteAnimatorTransform.applyFrameOffset(
                metadata(),0,0,DemoSpriteAnimatorTransform.FLAG_FLIP_Y,
                DemoSpriteAnimatorTransform.initial(100,200));
        assertEquals(97,y.x());assertEquals(195,y.y());
        DemoSpriteAnimatorTransform.Position both=DemoSpriteAnimatorTransform.applyFrameOffset(
                metadata(),0,0,3,DemoSpriteAnimatorTransform.initial(100,200));
        assertEquals(103,both.x());assertEquals(195,both.y());
    }

    @Test public void applyingNewFrameOffsetReplacesStoredOffsetAndAccumulatesPosition(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimatorTransform.Position p=DemoSpriteAnimatorTransform.initial(10,20);
        p=DemoSpriteAnimatorTransform.applyFrameOffset(m,0,0,0,p);
        assertEquals(7,p.x());assertEquals(25,p.y());
        p=DemoSpriteAnimatorTransform.applyFrameOffset(m,0,1,0,p);
        assertEquals(11,p.x());assertEquals(19,p.y());
        assertEquals(4,p.frameOffsetX());assertEquals(-6,p.frameOffsetY());
    }

    @Test public void resetClearsOnlyStoredFrameOffsets(){
        DemoSpriteAnimatorTransform.Position p=DemoSpriteAnimatorTransform.applyFrameOffset(
                metadata(),0,0,0,DemoSpriteAnimatorTransform.initial(10,20));
        DemoSpriteAnimatorTransform.Position reset=DemoSpriteAnimatorTransform.resetFrameOffsets(p);
        assertEquals(p.x(),reset.x());assertEquals(p.y(),reset.y());
        assertEquals(0,reset.frameOffsetX());assertEquals(0,reset.frameOffsetY());
    }

    @Test public void sumsParentPositionsFromRootToLeaf(){
        DemoSpriteAnimatorTransform.WorldPosition p=DemoSpriteAnimatorTransform.worldPosition(
                DemoSpriteAnimatorTransform.initial(10,20),new int[]{100,-5,3},new int[]{200,7,-2});
        assertEquals(108,p.x());assertEquals(225,p.y());
    }

    @Test public void rejectsInvalidInputsAndMismatchedParentArrays(){
        try{DemoSpriteAnimatorTransform.applyFrameOffset(null,0,0,0,
                DemoSpriteAnimatorTransform.initial(0,0));fail("null metadata");}
        catch(IllegalArgumentException expected){}
        try{DemoSpriteAnimatorTransform.worldPosition(
                DemoSpriteAnimatorTransform.initial(0,0),new int[]{1},new int[0]);fail("array lengths");}
        catch(IllegalArgumentException expected){}
        try{DemoSpriteAnimatorTransform.applyFrameOffset(metadata(),0,2,0,
                DemoSpriteAnimatorTransform.initial(0,0));fail("frame index");}
        catch(IndexOutOfBoundsException expected){}
    }
}
