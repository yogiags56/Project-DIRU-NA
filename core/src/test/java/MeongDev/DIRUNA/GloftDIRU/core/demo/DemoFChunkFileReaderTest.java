package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoFChunkFileReaderTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u32(ByteArrayOutputStream o,long v){
        u8(o,(int)v);u8(o,(int)(v>>>8));u8(o,(int)(v>>>16));u8(o,(int)(v>>>24));
    }

    private static byte[] file(byte[][] chunks) {
        ByteArrayOutputStream directory=new ByteArrayOutputStream();
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        int offset=0;
        for(byte[] chunk:chunks) {
            u32(directory,offset);
            u32(directory,chunk.length);
            for(byte b:chunk)u8(data,b);
            offset+=chunk.length;
        }
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        u8(out,chunks.length);
        byte[] d=directory.toByteArray(), p=data.toByteArray();
        for(byte b:d)u8(out,b);
        for(byte b:p)u8(out,b);
        return out.toByteArray();
    }

    @Test public void parsesDirectoryAndUsesDataRelativeOffsets() {
        byte[] bytes=file(new byte[][]{{1,2,3},{},{9,8,7,6}});
        DemoFChunkFileReader r=DemoFChunkFileReader.parse(bytes);
        assertEquals(3,r.chunkCount());
        assertEquals(25,r.dataOffset());
        assertEquals(0,r.chunkOffset(0));
        assertEquals(3,r.chunkLength(0));
        assertEquals(3,r.chunkOffset(1));
        assertEquals(0,r.chunkLength(1));
        assertEquals(3,r.chunkOffset(2));
        assertArrayEquals(new byte[]{1,2,3},r.copyChunk(0));
        assertArrayEquals(new byte[0],r.copyChunk(1));
        assertArrayEquals(new byte[]{9,8,7,6},r.copyChunk(2));
    }

    @Test public void chunkPayloadCopiesAreDetached() {
        byte[] bytes=file(new byte[][]{{4,5}});
        DemoFChunkFileReader r=DemoFChunkFileReader.parse(bytes);
        bytes[9]=99;
        byte[] first=r.copyChunk(0);
        first[0]=88;
        assertArrayEquals(new byte[]{4,5},r.copyChunk(0));
    }

    @Test public void rejectsMissingCountAndTruncatedDirectory() {
        expect(DemoParseException.Code.TRUNCATED_HEADER,
                ()->DemoFChunkFileReader.parse(new byte[0]));
        expect(DemoParseException.Code.TRUNCATED_HEADER,
                ()->DemoFChunkFileReader.parse(new byte[]{1,0,0,0}));
    }

    @Test public void rejectsChunkOffsetBeyondDataSection() {
        byte[] b=file(new byte[][]{{1}});
        b[1]=2;
        expect(DemoParseException.Code.TRUNCATED_PAYLOAD,
                ()->DemoFChunkFileReader.parse(b));
    }

    @Test public void rejectsChunkLengthBeyondDataSection() {
        byte[] b=file(new byte[][]{{1}});
        b[5]=2;
        expect(DemoParseException.Code.TRUNCATED_PAYLOAD,
                ()->DemoFChunkFileReader.parse(b));
    }

    @Test public void rejectsOutOfRangeChunkIndices() {
        DemoFChunkFileReader r=DemoFChunkFileReader.parse(file(new byte[][]{{1}}));
        expect(DemoParseException.Code.MISSING_ID,()->r.copyChunk(-1));
        expect(DemoParseException.Code.MISSING_ID,()->r.copyChunk(1));
    }

    @Test public void supportsUnsignedChunkCountAndLengths() {
        byte[] bytes=file(new byte[][]{{1,2},{3}});
        DemoFChunkFileReader r=DemoFChunkFileReader.parse(bytes);
        assertEquals(2,r.chunkCount());
        assertEquals(2,r.chunkLength(0));
    }

    private static void expect(DemoParseException.Code code,Runnable action) {
        try { action.run(); fail("expected " + code); }
        catch(DemoParseException e) { assertEquals(code,e.code()); }
    }
}
