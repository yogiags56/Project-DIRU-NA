package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteArchiveResourceProviderTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}

    private static byte[] payload() {
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,2);u8(o,2);                 // one 2x2 module
        u16(o,0);                                  // no frame-module records
        u16(o,1);u8(o,0);u8(o,0);u16(o,0);       // one frame
        u8(o,0);u8(o,0);u8(o,2);u8(o,2);         // frame bounds
        u16(o,0);                                  // no animation-frame records
        u16(o,0);                                  // no animations
        u16(o,DemoSpritePaletteReader.PIXEL_FORMAT_8888);
        u8(o,2);u8(o,4);                          // two palettes, four colors each
        int[] palette0={0xFFFF0000,0xFF00FF00,0xFF0000FF,0xFFFFFFFF};
        int[] palette1={0xFF101010,0xFF202020,0xFF303030,0xFF404040};
        for(int c:palette0)write32(o,c);
        for(int c:palette1)write32(o,c);
        u16(o,DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);
        u16(o,4);u8(o,0);u8(o,1);u8(o,2);u8(o,3);
        return o.toByteArray();
    }

    private static void write32(ByteArrayOutputStream o,int v){
        u8(o,v);u8(o,v>>>8);u8(o,v>>>16);u8(o,v>>>24);
    }

    private static DemoSpriteResourceBinding binding(int slot) {
        return DemoSpriteResourceBinding.of("fixture:stage","/gen2.f",8,slot,
                DemoSpriteResourceBinding.PalettePolicy.FIXED,1,-1);
    }

    private static final class Source
            implements DemoSpriteArchiveResourceProvider.SpriteChunkSource {
        final byte[] bytes=payload();
        String path;int chunk;int calls;
        boolean fail;
        @Override public byte[] readSpritePayload(String resourcePath,int chunkIndex) {
            path=resourcePath;chunk=chunkIndex;calls++;
            if(fail)return null;
            return bytes.clone();
        }
    }

    @Test public void decodesAllModulesAndInstallsOnlyAfterSuccess() {
        Source source=new Source();
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        DemoSpriteLoadedResource loaded=DemoSpriteArchiveResourceProvider.load(
                binding(45),source,registry,1);
        assertEquals("/gen2.f",source.path);
        assertEquals(8,source.chunk);
        assertEquals(1,source.calls);
        assertSame(loaded,registry.require("fixture:stage",45));
        assertEquals(1,loaded.selectedPaletteIndex());
        assertArrayEquals(new int[]{0xFF101010,0xFF202020,0xFF303030,0xFF404040},
                loaded.moduleImage(0).copyArgb());
    }

    @Test public void failedReadDoesNotReplacePreviouslyInstalledResource() {
        Source source=new Source();
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        DemoSpriteLoadedResource original=DemoSpriteArchiveResourceProvider.load(
                binding(45),source,registry,0);
        long generation=registry.generation();
        source.fail=true;
        try {
            DemoSpriteArchiveResourceProvider.load(binding(45),source,registry,1);
            fail("missing chunk must fail");
        } catch(DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID,expected.code());
        }
        assertSame(original,registry.require("fixture:stage",45));
        assertEquals(generation,registry.generation());
    }

    @Test public void malformedPayloadDoesNotPublishPartialResource() {
        Source source=new Source();
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        // The six-byte sprite signature precedes the little-endian module count.
        source.bytes[6]=0;
        source.bytes[7]=0;
        try {
            DemoSpriteArchiveResourceProvider.load(binding(45),source,registry,0);
            fail("zero-module sprite must fail");
        } catch(DemoParseException expected) { }
        assertEquals(0,registry.size());
        assertEquals(0,registry.generation());
    }

    @Test public void plannedRequestMustMatchManifestIdentity() {
        DemoSpriteResourceBinding b=binding(45);
        DemoSpriteResourceManifest manifest=DemoSpriteResourceManifest.of(b);
        DemoConditionalSpriteLoadPlanner.Request request =
                DemoConditionalSpriteLoadPlanner.plan(
                        DemoStageResourceFeatures.fromForegroundCodes(new int[]{9},false),
                        0,0,-1).get(1);
        Source source=new Source();
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        DemoSpriteLoadedResource loaded=DemoSpriteArchiveResourceProvider.load(
                "fixture:stage",request,manifest,source,registry,0);
        assertSame(loaded,registry.require("fixture:stage",45));
    }

    @Test public void rejectsTextureRequestsAndMismatchedManifest() {
        DemoSpriteResourceManifest manifest=DemoSpriteResourceManifest.of(binding(45));
        DemoConditionalSpriteLoadPlanner.Request texture =
                DemoConditionalSpriteLoadPlanner.plan(
                        DemoStageResourceFeatures.fromForegroundCodes(new int[]{9},false),
                        0,0,-1).get(0);
        try {
            DemoSpriteArchiveResourceProvider.load("fixture:stage",texture,manifest,
                    new Source(),new DemoSpriteResourceRegistry(),0);
            fail("texture request is not a sprite");
        } catch(DemoParseException expected) { }
        DemoSpriteResourceBinding wrong=DemoSpriteResourceBinding.of(
                "fixture:stage","/gen1.f",8,45,
                DemoSpriteResourceBinding.PalettePolicy.NONE,-1,-1);
        try {
            DemoSpriteArchiveResourceProvider.load("fixture:stage",
                    DemoConditionalSpriteLoadPlanner.plan(
                            DemoStageResourceFeatures.fromForegroundCodes(new int[]{9},false),
                            0,0,-1).get(1),
                    DemoSpriteResourceManifest.of(wrong),new Source(),
                    new DemoSpriteResourceRegistry(),0);
            fail("mismatched path must fail");
        } catch(DemoParseException expected) { }
    }

    @Test public void invalidPaletteFailsWithoutPublishing() {
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();
        try {
            DemoSpriteArchiveResourceProvider.load(binding(45),new Source(),registry,2);
            fail("palette outside table");
        } catch(DemoParseException expected) { }
        assertEquals(0,registry.size());
    }
}
