package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteResourceTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static void u32(ByteArrayOutputStream o,long v){u16(o,(int)v);u16(o,(int)(v>>>16));}

    private static byte[] payload() {
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,8);u8(o,1); // one 8x1 module
        u16(o,0); // frame-module count
        u16(o,0); // frame count
        u16(o,0); // animation-frame count
        u16(o,0); // animation count
        u16(o,0x8888);u8(o,1);u8(o,255);
        for(int i=0;i<255;i++)u32(o,0xff000000L|i);
        u16(o,DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);
        u16(o,8);
        for(int i=0;i<8;i++)u8(o,i);
        return o.toByteArray();
    }

    @Test public void decodesAuditedPayloadIntoRendererReadyModules() {
        DemoSpriteResource resource=DemoSpriteResource.decode(payload(),0);
        assertEquals(1,resource.moduleCount());
        assertEquals(0,resource.paletteIndex());
        DemoSpriteModuleImage image=resource.moduleImage(0);
        assertEquals(8,image.width());
        assertEquals(1,image.height());
        assertEquals(0xff000000,image.argbAt(0,0));
        assertEquals(0xff000007,image.argbAt(7,0));
        assertSame(resource.metadata(),resource.metadata());
    }

    @Test public void decodedResourceCanEnterAnimatorDrawPlanBoundary() {
        DemoSpriteResource resource=DemoSpriteResource.decode(payload(),0);
        DemoSpriteAnimatorDrawPlan plan=DemoSpriteAnimatorFrameResolver.resolvePlan(
                false,null,-1,-1,null,null,null,0,resource);
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.NONE,plan.kind());
    }

    @Test public void returnsDetachedModuleImageArray() {
        DemoSpriteResource resource=DemoSpriteResource.decode(payload(),0);
        DemoSpriteModuleImage[] images=resource.copyModuleImages();
        images[0]=null;
        assertNotNull(resource.moduleImage(0));
    }

    @Test public void rejectsUnavailablePaletteAndNullPayload() {
        try { DemoSpriteResource.decode(payload(),1); fail("palette index outside resource"); }
        catch(DemoParseException expected) {}
        try { DemoSpriteResource.decode(null,0); fail("null sprite payload"); }
        catch(DemoParseException expected) {}
    }
}
