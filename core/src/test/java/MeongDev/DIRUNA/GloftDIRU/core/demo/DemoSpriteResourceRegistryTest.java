package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import static org.junit.Assert.*;

public final class DemoSpriteResourceRegistryTest {
    private static void u8(ByteArrayOutputStream o, int v) { o.write(v & 255); }
    private static void u16(ByteArrayOutputStream o, int v) { u8(o, v); u8(o, v >>> 8); }

    private static DemoSpriteMetadataReader metadata() {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i=0;i<6;i++) u8(o,0);
        u16(o,1); u8(o,2); u8(o,2);
        u16(o,0); u16(o,0); u16(o,0);
        u16(o,0); u16(o,1); u8(o,0); u8(o,0); u8(o,2); u8(o,2);
        u16(o,0); u16(o,0);
        u16(o,0x6505);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    private static DemoSpritePaletteReader palette(DemoSpriteMetadataReader m) {
        byte[] b = new byte[m.imageDataOffset()+4];
        b[m.imageDataOffset()] = 0x05;
        b[m.imageDataOffset()+1] = 0x65;
        b[m.imageDataOffset()+2] = 1;
        b[m.imageDataOffset()+3] = 0;
        return DemoSpritePaletteReader.parse(b,m);
    }

    private static DemoSpriteResourceBinding binding(String context, int slot) {
        return DemoSpriteResourceBinding.of(context,"/fixture.f",0,slot,
                DemoSpriteResourceBinding.PalettePolicy.NONE,-1,-1);
    }

    private static DemoSpriteLoadedResource resource(String context,int slot) {
        DemoSpriteMetadataReader m=metadata();
        return DemoSpriteLoadedResource.of(binding(context,slot),m,palette(m),
                new DemoSpriteModuleImage[]{DemoSpriteModuleImage.of(2,2,
                        new int[]{1,2,3,4})});
    }

    @Test public void installsAndRetrievesByContextAndSlot() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        DemoSpriteLoadedResource loaded=resource("world:0",5);
        r.install(loaded);
        assertSame(loaded,r.require("world:0",5));
        assertTrue(r.contains("world:0",5));
        assertEquals(1,r.size());
        assertEquals(1,r.generation());
    }

    @Test public void sameLegacySlotCanBeInstalledInDifferentContexts() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        r.install(resource("encounter:anaconda",5));
        r.install(resource("encounter:yetti",5));
        assertEquals(2,r.size());
        assertEquals("encounter:anaconda",r.require("encounter:anaconda",5).binding().contextId());
        assertEquals("encounter:yetti",r.require("encounter:yetti",5).binding().contextId());
    }

    @Test public void replacingSlotPublishesNewResourceAndAdvancesGeneration() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        DemoSpriteLoadedResource first=resource("world:0",5);
        DemoSpriteLoadedResource second=resource("world:0",5);
        r.install(first); long before=r.generation(); r.install(second);
        assertSame(second,r.require("world:0",5));
        assertEquals(before+1,r.generation());
        assertEquals(1,r.size());
    }

    @Test public void releasesOneSlotWithoutTouchingOtherContexts() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        r.install(resource("world:0",5)); r.install(resource("world:1",5));
        assertTrue(r.release("world:0",5));
        assertFalse(r.contains("world:0",5));
        assertTrue(r.contains("world:1",5));
        assertFalse(r.release("world:0",5));
    }

    @Test public void releasesEntireContextAndCountsRemovedResources() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        r.install(resource("world:0",1)); r.install(resource("world:0",2));
        r.install(resource("world:1",1));
        assertEquals(2,r.releaseContext("world:0"));
        assertEquals(1,r.size());
        assertTrue(r.contains("world:1",1));
    }

    @Test public void clearReleasesAllAndIsIdempotent() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        r.install(resource("world:0",1)); r.install(resource("world:1",1));
        assertEquals(2,r.clear());
        assertEquals(0,r.size());
        assertEquals(0,r.clear());
    }

    @Test public void snapshotIsImmutableAndStableAcrossRelease() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        DemoSpriteLoadedResource loaded=resource("world:0",1);
        r.install(loaded);
        Map<String,DemoSpriteLoadedResource> snapshot=r.snapshot();
        r.release("world:0",1);
        assertEquals(1,snapshot.size());
        assertSame(loaded,snapshot.values().iterator().next());
        try { snapshot.clear(); fail("snapshot must be immutable"); }
        catch (UnsupportedOperationException expected) { }
    }

    @Test public void validatesLoadedImageCountAndDimensions() {
        DemoSpriteMetadataReader m=metadata();
        try {
            DemoSpriteLoadedResource.of(binding("world:0",1),m,palette(m),
                    new DemoSpriteModuleImage[0]);
            fail("module count mismatch");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.INVALID_COUNT,expected.code());
        }
        try {
            DemoSpriteLoadedResource.of(binding("world:0",1),m,palette(m),
                    new DemoSpriteModuleImage[]{DemoSpriteModuleImage.of(1,4,new int[]{1,2,3,4})});
            fail("module dimensions mismatch");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.INVALID_ARGUMENT,expected.code());
        }
    }

    @Test public void missingResourceAndInvalidContextFailClosed() {
        DemoSpriteResourceRegistry r=new DemoSpriteResourceRegistry();
        try { r.require("world:0",1); fail("missing resource"); }
        catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID,expected.code());
        }
        try { r.releaseContext(" "); fail("invalid context"); }
        catch (DemoParseException expected) { }
    }
}
