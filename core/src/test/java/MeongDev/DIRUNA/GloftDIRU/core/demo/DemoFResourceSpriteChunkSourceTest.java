package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public final class DemoFResourceSpriteChunkSourceTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static void u32(ByteArrayOutputStream o,long v){
        u8(o,(int)v);u8(o,(int)(v>>>8));u8(o,(int)(v>>>16));u8(o,(int)(v>>>24));
    }

    private static byte[] spritePayload() {
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,2);u8(o,2);
        u16(o,0);
        u16(o,1);u8(o,0);u8(o,0);u16(o,0);
        u8(o,0);u8(o,0);u8(o,2);u8(o,2);
        u16(o,0);u16(o,0);
        u16(o,DemoSpritePaletteReader.PIXEL_FORMAT_8888);
        u8(o,1);u8(o,4);
        int[] colors={0xFFFF0000,0xFF00FF00,0xFF0000FF,0xFFFFFFFF};
        for(int color:colors)u32(o,color&0xffffffffL);
        u16(o,DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);
        u16(o,4);u8(o,0);u8(o,1);u8(o,2);u8(o,3);
        return o.toByteArray();
    }

    private static byte[] container(byte[][] chunks) {
        ByteArrayOutputStream directory=new ByteArrayOutputStream();
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        int offset=0;
        for(byte[] chunk:chunks) {
            u32(directory,offset);u32(directory,chunk.length);
            for(byte b:chunk)u8(data,b);
            offset+=chunk.length;
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        u8(out,chunks.length);
        for(byte b:directory.toByteArray())u8(out,b);
        for(byte b:data.toByteArray())u8(out,b);
        return out.toByteArray();
    }

    @Test public void readsTheRequestedLocalChunkFromItsResourceFile() {
        Map<String,byte[]> files=new HashMap<String,byte[]>();
        byte[][] chunks=new byte[9][];
        for(int i=0;i<chunks.length;i++)chunks[i]=new byte[]{(byte)i};
        chunks[8]=spritePayload();
        files.put("/gen2.f",container(chunks));

        DemoFResourceSpriteChunkSource source =
                new DemoFResourceSpriteChunkSource(files::get);
        byte[] actual=source.readSpritePayload("/gen2.f",8);
        assertArrayEquals(spritePayload(),actual);
    }

    @Test public void adapterCanFeedTheArchiveProviderEndToEnd() {
        Map<String,byte[]> files=new HashMap<String,byte[]>();
        byte[][] chunks=new byte[9][];
        for(int i=0;i<chunks.length;i++)chunks[i]=new byte[]{(byte)i};
        chunks[8]=spritePayload();
        files.put("/gen2.f",container(chunks));

        DemoFResourceSpriteChunkSource source =
                new DemoFResourceSpriteChunkSource(files::get);
        DemoSpriteResourceBinding binding=DemoSpriteResourceBinding.of(
                "stage:fixture","/gen2.f",8,45,
                DemoSpriteResourceBinding.PalettePolicy.FIXED,0,-1);
        DemoSpriteResourceRegistry registry=new DemoSpriteResourceRegistry();

        DemoSpriteLoadedResource loaded=DemoSpriteArchiveResourceProvider.load(
                binding,source,registry,0);
        assertSame(loaded,registry.require("stage:fixture",45));
        assertEquals(1,loaded.moduleCount());
        assertArrayEquals(new int[]{0xFFFF0000,0xFF00FF00,0xFF0000FF,0xFFFFFFFF},
                loaded.moduleImage(0).copyArgb());
    }

    @Test public void reportsMissingFileAndMissingChunkWithoutReturningNull() {
        DemoFResourceSpriteChunkSource source =
                new DemoFResourceSpriteChunkSource(path -> null);
        expect(DemoParseException.Code.MISSING_ID,
                ()->source.readSpritePayload("/missing.f",0));

        DemoFResourceSpriteChunkSource existing =
                new DemoFResourceSpriteChunkSource(path -> container(new byte[][]{{1}}));
        expect(DemoParseException.Code.MISSING_ID,
                ()->existing.readSpritePayload("/gen2.f",1));
    }

    @Test public void rejectsMalformedContainerBeforeReturningChunk() {
        DemoFResourceSpriteChunkSource source =
                new DemoFResourceSpriteChunkSource(path -> new byte[]{1,0,0});
        expect(DemoParseException.Code.TRUNCATED_HEADER,
                ()->source.readSpritePayload("/gen2.f",0));
    }

    @Test public void rejectsInvalidPathsAndNullFileSource() {
        expect(DemoParseException.Code.INVALID_ARGUMENT,
                ()->new DemoFResourceSpriteChunkSource(null));
        DemoFResourceSpriteChunkSource source =
                new DemoFResourceSpriteChunkSource(path -> container(new byte[][]{{1}}));
        expect(DemoParseException.Code.INVALID_ARGUMENT,
                ()->source.readSpritePayload("gen2.f",0));
    }

    private static void expect(DemoParseException.Code code,Runnable action) {
        try { action.run(); fail("expected " + code); }
        catch(DemoParseException e) { assertEquals(code,e.code()); }
    }
}
