package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class AndroidSpriteResourceSessionTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static void u32(ByteArrayOutputStream o,long v){u16(o,(int)v);u16(o,(int)(v>>>16));}

    private static byte[] payload() {
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,8);u8(o,1);
        u16(o,0);u16(o,0);u16(o,0);u16(o,0);
        u16(o,0x8888);u8(o,1);u8(o,255);
        for(int i=0;i<255;i++)u32(o,0xff000000L|i);
        u16(o,MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);
        u16(o,8);
        for(int i=0;i<8;i++)u8(o,i);
        return o.toByteArray();
    }

    @Test public void drawsDecodedModuleThroughLogicalViewport() {
        AndroidSpriteResourceSession session = new AndroidSpriteResourceSession(
                payload(),0,new LogicalViewport(8,8));
        Bitmap target=Bitmap.createBitmap(8,8,Bitmap.Config.ARGB_8888);
        session.drawModule(new Canvas(target),0,1,2,0,0f,0f);
        assertEquals(0xff000000,target.getPixel(1,2));
        assertEquals(0xff000007,target.getPixel(8-1,2));
        assertEquals(1,session.cachedBitmapCount());
        session.close();
        assertTrue(session.isClosed());
        assertEquals(0,target.getPixel(0,0));
        target.recycle();
    }

    @Test public void closeIsIdempotentAndClosedSessionRejectsDraw() {
        AndroidSpriteResourceSession session =
                new AndroidSpriteResourceSession(payload(),0);
        session.close();
        session.close();
        assertTrue(session.isClosed());
        try {
            session.drawModule(new Canvas(Bitmap.createBitmap(2,2,Bitmap.Config.ARGB_8888)),
                    0,0,0,0,0f,0f);
            fail("closed resource session must reject drawing");
        } catch(IllegalStateException expected) {
            assertEquals("sprite resource session is closed",expected.getMessage());
        }
    }

    @Test public void rejectsInvalidResourceBeforeSessionCanBeUsed() {
        try {
            new AndroidSpriteResourceSession(payload(),1);
            fail("invalid palette index must be rejected");
        } catch(MeongDev.DIRUNA.GloftDIRU.core.demo.DemoParseException expected) {}
    }
}
