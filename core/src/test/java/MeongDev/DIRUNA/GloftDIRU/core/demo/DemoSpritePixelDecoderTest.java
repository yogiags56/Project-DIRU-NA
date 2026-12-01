package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoSpritePixelDecoderTest {
    private static void u8(ByteArrayOutputStream o,int v){o.write(v&255);}
    private static void u16(ByteArrayOutputStream o,int v){u8(o,v);u8(o,v>>>8);}
    private static void u32(ByteArrayOutputStream o,long v){u16(o,(int)v);u16(o,(int)(v>>>16));}
    private static byte[] payload(int encoding,int[] encoded){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        for(int i=0;i<6;i++)u8(o,0);
        u16(o,1);u8(o,8);u8(o,1); // one 8x1 module
        u16(o,0);u16(o,0);u16(o,0);u16(o,0);
        u16(o,0x8888);u8(o,1);u8(o,256);
        for(int i=0;i<256;i++)u32(o,0xff000000L|i);
        u16(o,encoding);u16(o,encoded.length);
        for(int v:encoded)u8(o,v);
        return o.toByteArray();
    }
    private static int[] decode(int encoding,int... encoded){
        byte[] b=payload(encoding,encoded);
        DemoSpriteMetadataReader m=DemoSpriteMetadataReader.parse(b);
        DemoSpritePaletteReader p=DemoSpritePaletteReader.parse(b,m);
        DemoSpriteModuleDataReader d=DemoSpriteModuleDataReader.parse(b,m,p);
        return DemoSpritePixelDecoder.decodeArgb(d,m,0,p,0);
    }
    private static int[] expected(int... indices){
        int[] out=new int[indices.length];for(int i=0;i<indices.length;i++)out[i]=0xff000000|indices[i];return out;
    }
    @Test public void decodesI256ByteIndices(){assertArrayEquals(expected(0,1,2,3,4,5,6,7),decode(0x5602,0,1,2,3,4,5,6,7));}
    @Test public void decodesI16HighNibbleFirst(){assertArrayEquals(expected(1,2,3,4,5,6,7,8),decode(0x1600,0x12,0x34,0x56,0x78));}
    @Test public void decodesI4MostSignificantPairFirst(){assertArrayEquals(expected(0,1,2,3,3,2,1,0),decode(0x0400,0x1b,0xe4));}
    @Test public void decodesI2MostSignificantBitFirst(){assertArrayEquals(expected(1,0,1,1,0,0,1,0),decode(0x0200,0xb2));}
    @Test public void decodesI256RleLiteralAndRepeatRuns(){assertArrayEquals(expected(1,2,3,4,4,4,4,4),decode(0x56f2,0x83,1,2,3,5,4));}
    @Test public void decodesI127RleRepeatAndLiteralPixels(){assertArrayEquals(expected(7,7,7,7,7,9,10,11),decode(0x27f1,0x85,7,9,10,11));}
    @Test public void rejectsTruncatedInputAndInvalidPaletteIndex(){
        try{decode(0x5602,1,2,3);fail("truncated raw data");}catch(DemoParseException expected){}
        try{decode(0x56f2,0x82);fail("truncated literal run");}catch(DemoParseException expected){}
        try{decode(0x5602,0,1,2,3,4,5,6,255);fail("index outside palette");}catch(IndexOutOfBoundsException expected){}
    }
    @Test public void rejectsRleRunsThatExceedOutputAndZeroRuns(){
        try{decode(0x56f2,0x89,1);fail("literal run overrun");}catch(DemoParseException expected){}
        try{decode(0x56f2,0,1);fail("zero repeat run");}catch(DemoParseException expected){}
        try{decode(0x27f1,0x80,1);fail("zero repeat run");}catch(DemoParseException expected){}
    }
}
