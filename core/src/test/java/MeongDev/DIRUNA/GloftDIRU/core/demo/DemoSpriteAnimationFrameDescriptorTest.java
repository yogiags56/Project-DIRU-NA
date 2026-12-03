package MeongDev.DIRUNA.GloftDIRU.core.demo;

// Explicit references keep the production/test source contract visible in CI.
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoParseException;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimationFrameDescriptor;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteAnimationFrameDescriptorTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,2);u8(o,3); // one module
        u16(o,0); // no frame-module records
        u16(o,1); // one frame
        u8(o,0);u8(o,0);u16(o,0); // empty frame placement range
        u8(o,0);u8(o,0);u8(o,2);u8(o,3); // frame bounding box
        u16(o,1); // one animation-frame record
        u8(o,0);u8(o,7);u8(o,-3);u8(o,5);u8(o,2); // frame, duration, offsets, flags
        u16(o,1);u8(o,1);u8(o,0);u16(o,0); // one animation referencing record zero
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }
    @Test public void usesCallerOffsetsWhenOffsetFlagIsClear(){
        DemoSpriteAnimationFrameDescriptor d=DemoSpriteAnimationFrameDescriptor.resolve(
                metadata(),0,0,100,200,0x01,4,-2);
        assertEquals(0,d.frameIndex());assertEquals(7,d.duration());
        assertEquals(-3,d.sourceOffsetX());assertEquals(5,d.sourceOffsetY());
        assertEquals(96,d.drawBaseX());assertEquals(202,d.drawBaseY());
        assertEquals(0x03,d.drawFlags());
    }
    @Test public void resolvesAnimationOffsetsWithFlipDirectionExactlyAsSource(){
        DemoSpriteAnimationFrameDescriptor d=DemoSpriteAnimationFrameDescriptor.resolve(
                metadata(),0,0,100,200,DemoSpriteAnimationFrameDescriptor.FLAG_OFFSET_AF|DemoSpriteAnimationFrameDescriptor.FLAG_FLIP_X|DemoSpriteAnimationFrameDescriptor.FLAG_FLIP_Y,99,99);
        assertEquals(103,d.drawBaseX()); // baseX - signed record offsetX
        assertEquals(195,d.drawBaseY()); // baseY - signed record offsetY
        assertEquals(DemoSpriteAnimationFrameDescriptor.FLAG_OFFSET_AF|DemoSpriteAnimationFrameDescriptor.FLAG_FLIP_X,d.drawFlags()); // 0x23 XOR record flags 0x2
    }
    @Test public void resolvesUnflippedAnimationOffsetsByNegatingSourceOffsets(){
        DemoSpriteAnimationFrameDescriptor d=DemoSpriteAnimationFrameDescriptor.resolve(
                metadata(),0,0,100,200,DemoSpriteAnimationFrameDescriptor.FLAG_OFFSET_AF,0,0);
        assertEquals(97,d.drawBaseX()); // baseX - (+3)
        assertEquals(205,d.drawBaseY()); // baseY - (-5)
        assertEquals(DemoSpriteAnimationFrameDescriptor.FLAG_OFFSET_AF|2,d.drawFlags());
    }
    @Test public void createsReferencedFrameDescriptor(){
        DemoSpriteMetadataReader m=metadata();
        DemoSpriteAnimationFrameDescriptor d=DemoSpriteAnimationFrameDescriptor.resolve(m,0,0,0,0,0,0,0);
        assertEquals(0,d.frame(m).frameIndex());
    }
    @Test public void rejectsInvalidAnimationAndLocalFrameIndices(){
        final DemoSpriteMetadataReader m=metadata();
        try{DemoSpriteAnimationFrameDescriptor.resolve(m,1,0,0,0,0,0,0);fail("animation index");}
        catch(IndexOutOfBoundsException expected){}
        try{DemoSpriteAnimationFrameDescriptor.resolve(m,0,1,0,0,0,0,0);fail("local frame index");}
        catch(IndexOutOfBoundsException expected){}
        try{DemoSpriteAnimationFrameDescriptor.resolve(null,0,0,0,0,0,0,0);fail("null metadata");}
        catch(DemoParseException expected){}
    }
}
