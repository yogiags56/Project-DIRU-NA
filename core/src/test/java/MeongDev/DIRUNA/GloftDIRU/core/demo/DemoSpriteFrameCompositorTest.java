package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteFrameCompositorTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static DemoSpriteMetadataReader metadata(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,2);u8(o,3);u8(o,4);u8(o,5);u8(o,6);
        u16(o,2);
        u8(o,0);u8(o,7);u8(o,-3);u8(o,1);
        u8(o,1);u8(o,-2);u8(o,5);u8(o,2);
        u16(o,1);u8(o,2);u8(o,0);u16(o,0);
        u8(o,0);u8(o,0);u8(o,10);u8(o,10);
        u16(o,0);u16(o,0);u8(o,0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }
    @Test public void placesLayersInSourceOrderWithoutFlip(){
        DemoSpriteFrameDescriptor frame=DemoSpriteFrameDescriptor.from(metadata(),0);
        DemoSpriteModuleImage[] images={DemoSpriteModuleImage.of(3,4,new int[12]),DemoSpriteModuleImage.of(5,6,new int[30])};
        DemoSpriteFrameCompositor.Composition c=DemoSpriteFrameCompositor.compose(frame,images,100,200,0);
        assertEquals(2,c.layerCount());
        assertEquals(0,c.layer(0).moduleId());assertEquals(107,c.layer(0).x());assertEquals(197,c.layer(0).y());
        assertEquals(1,c.layer(1).moduleId());assertEquals(98,c.layer(1).x());assertEquals(205,c.layer(1).y());
        assertEquals(1,c.layer(0).flags());assertEquals(2,c.layer(1).flags());
    }
    @Test public void appliesGlobalFlipOffsetsAndXorModuleFlags(){
        DemoSpriteFrameDescriptor frame=DemoSpriteFrameDescriptor.from(metadata(),0);
        DemoSpriteModuleImage[] images={DemoSpriteModuleImage.of(3,4,new int[12]),DemoSpriteModuleImage.of(5,6,new int[30])};
        DemoSpriteFrameCompositor.Composition c=DemoSpriteFrameCompositor.compose(frame,images,100,200,3);
        assertEquals(97,c.layer(0).x());assertEquals(199,c.layer(0).y());
        assertEquals(93,c.layer(1).x());assertEquals(189,c.layer(1).y());
        assertEquals(2,c.layer(0).flags());assertEquals(1,c.layer(1).flags());
        assertTrue(c.layer(0).flipY());assertFalse(c.layer(0).flipX());
    }
    @Test public void rejectsMissingModuleImageAndNullArguments(){
        DemoSpriteFrameDescriptor frame=DemoSpriteFrameDescriptor.from(metadata(),0);
        try{DemoSpriteFrameCompositor.compose(frame,new DemoSpriteModuleImage[0],0,0,0);fail("missing image");}
        catch(DemoParseException expected){}
        try{DemoSpriteFrameCompositor.compose(null,new DemoSpriteModuleImage[0],0,0,0);fail("null frame");}
        catch(DemoParseException expected){}
    }
}
