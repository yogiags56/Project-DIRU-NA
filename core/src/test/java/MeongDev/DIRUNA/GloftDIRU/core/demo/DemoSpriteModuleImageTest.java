package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoSpriteModuleImageTest {
    @Test public void storesDimensionsAndReturnsDefensivePixelCopies() {
        int[] source={0xff112233,0x00123456};
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(2,1,source);
        source[0]=0;
        assertEquals(2,image.width());assertEquals(1,image.height());
        assertEquals(2,image.pixelCount());assertEquals(0xff112233,image.argbAt(0,0));
        int[] copy=image.copyArgb();copy[1]=0;
        assertEquals(0x00123456,image.argbAt(1,0));
    }
    @Test public void rejectsDimensionBufferMismatch() {
        try{DemoSpriteModuleImage.of(2,2,new int[]{1,2,3});fail("wrong pixel count");}
        catch(DemoParseException expected){}
    }
    @Test public void rejectsNegativeDimensionsAndNullPixels() {
        try{DemoSpriteModuleImage.of(-1,1,new int[0]);fail("negative width");}
        catch(DemoParseException expected){}
        try{DemoSpriteModuleImage.of(1,1,null);fail("null pixels");}
        catch(DemoParseException expected){}
    }
    @Test public void rejectsOutOfBoundsPixelCoordinates() {
        DemoSpriteModuleImage image=DemoSpriteModuleImage.of(1,1,new int[]{7});
        try{image.argbAt(1,0);fail("x bounds");}catch(IndexOutOfBoundsException expected){}
        try{image.argbAt(0,-1);fail("y bounds");}catch(IndexOutOfBoundsException expected){}
    }
}
