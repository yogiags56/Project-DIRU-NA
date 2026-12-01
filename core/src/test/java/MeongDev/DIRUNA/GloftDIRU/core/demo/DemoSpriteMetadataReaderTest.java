package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteMetadataReaderTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static byte[] valid(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0); // source header
        u16(o,2); u8(o,16);u8(o,24);u8(o,8);u8(o,9); // modules
        u16(o,2); // frame-module records
        u8(o,0);u8(o,-3);u8(o,4);u8(o,1);
        u8(o,1);u8(o,5);u8(o,-6);u8(o,2);
        u16(o,1); // frames
        u8(o,2);u8(o,0);u16(o,0); // frame 0 references both frame modules
        u8(o,-2);u8(o,3);u8(o,20);u8(o,21); // bbox x/y/w/h
        u16(o,2); // animation frame records
        u8(o,0);u8(o,4);u8(o,-7);u8(o,8);u8(o,0x20);
        u8(o,0);u8(o,6);u8(o,0);u8(o,0);u8(o,0);
        u16(o,1); // animations
        u8(o,2);u8(o,0);u16(o,0);
        u16(o,0x6505); // palette pixel format follows metadata
        return o.toByteArray();
    }
    private static void expect(Runnable r){
        try{r.run();fail("expected malformed metadata rejection");}
        catch(DemoParseException expected){}
    }
    @Test public void parsesSourceAuditedMetadataAndSignedOffsets(){
        DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(valid());
        assertEquals(2,m.moduleCount());assertEquals(16,m.moduleWidth(0));assertEquals(24,m.moduleHeight(0));
        assertEquals(2,m.frameModuleCount());assertEquals(1,m.frameModuleId(1));
        assertEquals(-3,m.frameModuleOffsetX(0));assertEquals(-6,m.frameModuleOffsetY(1));
        assertEquals(1,m.frameCount());assertEquals(2,m.frameModuleCountForFrame(0));
        assertEquals(-2,m.frameBoxX(0));assertEquals(3,m.frameBoxY(0));
        assertEquals(20,m.frameBoxWidth(0));assertEquals(21,m.frameBoxHeight(0));
        assertEquals(2,m.animationFrameCount());assertEquals(4,m.animationFrameDuration(0));
        assertEquals(-7,m.animationFrameOffsetX(0));assertEquals(8,m.animationFrameOffsetY(0));
        assertEquals(1,m.animationCount());assertEquals(2,m.animationFrameCountForAnimation(0));
        assertTrue(m.imageDataOffset()<valid().length);
    }
    @Test public void rejectsTruncationAtEveryMetadataBoundary(){
        byte[] b=valid();
        for(int n=0;n<mMetadataEnd(b);n++){
            final byte[] truncated=java.util.Arrays.copyOf(b,n);
            expect(()->DemoSpriteMetadataReader.parse(truncated));
        }
    }
    private static int mMetadataEnd(byte[] b){return DemoSpriteMetadataReader.parse(b).imageDataOffset();}
    @Test public void rejectsFrameModuleReferenceOutsideModuleTable(){
        byte[] b=valid();b[18]=9;
        expect(()->DemoSpriteMetadataReader.parse(b));
    }
    @Test public void rejectsFrameAndAnimationRangesOutsideTables(){
        byte[] badFrame=valid();badFrame[27]=9;
        expect(()->DemoSpriteMetadataReader.parse(badFrame));
        byte[] badAnimation=valid();int p=DemoSpriteMetadataReader.parse(valid()).imageDataOffset()-4;
        badAnimation[p+2]=9;
        expect(()->DemoSpriteMetadataReader.parse(badAnimation));
    }
    @Test public void rejectsAnimationFrameReferenceOutsideFrameTable(){
        byte[] b=valid();int p=6+2+4+2+8+2+4+4+2;
        b[p]=9;
        expect(()->DemoSpriteMetadataReader.parse(b));
    }
    @Test public void rejectsNullAndProtectsAgainstCallerMutation(){
        expect(()->DemoSpriteMetadataReader.parse(null));
        byte[] b=valid();DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(b);
        b[8]=99;assertEquals(16,m.moduleWidth(0));
    }
}
