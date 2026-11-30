package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpriteModuleDataReaderTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static byte[] metadataBytes(){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,2);u8(o,2); // one module
        u16(o,0); // frame modules
        u16(o,0); // frames
        u16(o,0); // animation frames
        u16(o,0); // animations
        return o.toByteArray();
    }
    private static byte[] payload(int encoding,int[] modules){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        byte[] prefix=metadataBytes();o.write(prefix,0,prefix.length);
        u16(o,DemoSpritePaletteReader.PIXEL_FORMAT_8888);u8(o,1);u8(o,1);u8(o,0);u8(o,0);u8(o,0);u8(o,0);
        u16(o,encoding);
        for(int[] ignored: new int[modules.length][])u16(o,ignored==null?0:0);
        for(int[] ignored: new int[modules.length][]){} 
        // lengths and payloads are appended in module order
        return appendModuleData(o,modules);
    }
    private static byte[] appendModuleData(ByteArrayOutputStream base,int[][] modules){
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] prefix=base.toByteArray();out.write(prefix,0,prefix.length);
        // Remove the placeholder length table from helper construction: use this helper only with
        // a prefix ending immediately after the encoding tag.
        return out.toByteArray();
    }
    private static byte[] make(int encoding,int[][] modules){
        ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] p=metadataBytes();o.write(p,0,p.length);
        u16(o,0x8888);u8(o,1);u8(o,1);u8(o,0);u8(o,0);u8(o,0);u8(o,0);
        u16(o,encoding);
        for(int[] m:modules)u16(o,m.length);
        for(int[] m:modules)for(int v:m)u8(o,v);
        return o.toByteArray();
    }
    private static DemoSpriteModuleDataReader parse(int encoding,int[][] modules){
        byte[] b=make(encoding,modules);DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(b);
        DemoSpritePaletteReader p=DemoSpritePaletteReader.parse(b,m);
        return DemoSpriteModuleDataReader.parse(b,m,p);
    }
    @Test public void readsAllSourceDefinedEncodingTagsAndModulePayloads(){
        int[] formats={0x5602,0x1600,0x0400,0x0200,0x56f2,0x27f1};
        for(int format:formats){DemoSpriteModuleDataReader r=parse(format,new int[][]{{1,2,3},{4,5}});
            assertEquals(format,r.encodingFormat());assertEquals(2,r.moduleCount());
            assertEquals(3,r.moduleLength(0));assertEquals(2,r.moduleLength(1));
            assertArrayEquals(new byte[]{1,2,3},r.moduleBytes(0));
        }
    }
    @Test public void rejectsTruncatedLengthTableAndPayload(){
        final byte[] noLength=make(0x5602,new int[][]{{1}});
        final byte[] truncatedTable=java.util.Arrays.copyOf(noLength,noLength.length-3);
        try{DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(truncatedTable);DemoSpritePaletteReader p=DemoSpritePaletteReader.parse(truncatedTable,m);DemoSpriteModuleDataReader.parse(truncatedTable,m,p);fail("truncated module record");}catch(DemoParseException expected){}
    }
    @Test public void rejectsUnknownEncodingAndExcessiveDeclaredLength(){
        final byte[] unknown=make(0x1234,new int[][]{{1}});
        try{DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(unknown);DemoSpritePaletteReader p=DemoSpritePaletteReader.parse(unknown,m);DemoSpriteModuleDataReader.parse(unknown,m,p);fail("unknown encoding");}catch(DemoParseException expected){}
        final byte[] bad=make(0x5602,new int[][]{{1}});bad[bad.length-3]=(byte)0xff;bad[bad.length-2]=(byte)0x7f;
        try{DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(bad);DemoSpritePaletteReader p=DemoSpritePaletteReader.parse(bad,m);DemoSpriteModuleDataReader.parse(bad,m,p);fail("length past end");}catch(DemoParseException expected){}
    }
    @Test public void rejectsMissingArgumentsAndProtectsReturnedBytes(){
        try{DemoSpriteModuleDataReader.parse(null,null,null);fail("null args");}catch(DemoParseException expected){}
        DemoSpriteModuleDataReader r=parse(0x5602,new int[][]{{7,8}});
        byte[] copy=r.moduleBytes(0);copy[0]=99;assertEquals(7,r.moduleBytes(0)[0]);
        try{r.moduleBytes(1);fail("index bounds");}catch(IndexOutOfBoundsException expected){}
    }
}
