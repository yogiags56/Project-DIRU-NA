package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Source-compatible, bounded decoder from packed module indices to ARGB pixels.
 * Bit order and RLE commands mirror f_Sprite.parseImageData().
 */
public final class DemoSpritePixelDecoder {
    private static final int MAX_PIXELS = 16 * 1024 * 1024;
    private DemoSpritePixelDecoder() {}

    public static int[] decodeArgb(DemoSpriteModuleDataReader data,
            DemoSpriteMetadataReader metadata,int moduleIndex,
            DemoSpritePaletteReader palette,int paletteIndex) {
        if(data==null||metadata==null||palette==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "module data, metadata and palette are required");
        if(moduleIndex<0||moduleIndex>=metadata.moduleCount()
                ||moduleIndex>=data.moduleCount())
            throw new IndexOutOfBoundsException("module "+moduleIndex);
        int width=metadata.moduleWidth(moduleIndex),height=metadata.moduleHeight(moduleIndex);
        long pixels=(long)width*height;
        if(pixels>MAX_PIXELS)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "module dimensions exceed decoder pixel limit");
        int[] output=new int[(int)pixels];
        if(pixels==0)return output;
        byte[] input=data.moduleBytes(moduleIndex);
        Cursor c=new Cursor(input);
        int format=data.encodingFormat(),out=0;
        while(out<output.length) {
            if(format==DemoSpriteModuleDataReader.ENCODE_FORMAT_I256) {
                output[out++]=color(palette,paletteIndex,c.u8());
            } else if(format==DemoSpriteModuleDataReader.ENCODE_FORMAT_I16) {
                int packed=c.u8();
                output[out++]=color(palette,paletteIndex,(packed>>>4)&15);
                if(out<output.length)output[out++]=color(palette,paletteIndex,packed&15);
            } else if(format==DemoSpriteModuleDataReader.ENCODE_FORMAT_I4) {
                int packed=c.u8();
                for(int shift=6;shift>=0&&out<output.length;shift-=2)
                    output[out++]=color(palette,paletteIndex,(packed>>>shift)&3);
            } else if(format==DemoSpriteModuleDataReader.ENCODE_FORMAT_I2) {
                int packed=c.u8();
                for(int shift=7;shift>=0&&out<output.length;shift--)
                    output[out++]=color(palette,paletteIndex,(packed>>>shift)&1);
            } else if(format==DemoSpriteModuleDataReader.ENCODE_FORMAT_I127RLE) {
                int command=c.u8();
                if(command>127) {
                    int run=command-128;
                    int argb=color(palette,paletteIndex,c.u8());
                    if(run==0||run>output.length-out)c.fail("I127RLE run exceeds remaining pixels");
                    for(int i=0;i<run;i++)output[out++]=argb;
                } else output[out++]=color(palette,paletteIndex,command);
            } else if(format==DemoSpriteModuleDataReader.ENCODE_FORMAT_I256RLE) {
                int command=c.u8();
                if(command>127) {
                    int run=command-128;
                    if(run==0||run>output.length-out)c.fail("I256RLE literal run exceeds remaining pixels");
                    for(int i=0;i<run;i++)output[out++]=color(palette,paletteIndex,c.u8());
                } else {
                    int run=command;
                    int argb=color(palette,paletteIndex,c.u8());
                    if(run==0||run>output.length-out)c.fail("I256RLE repeat run exceeds remaining pixels");
                    for(int i=0;i<run;i++)output[out++]=argb;
                }
            } else {
                throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                        "unsupported module encoding");
            }
        }
        return output;
    }

    private static int color(DemoSpritePaletteReader palette,int paletteIndex,int colorIndex) {
        return palette.color(paletteIndex,colorIndex);
    }
    private static final class Cursor {
        final byte[] bytes;int position;
        Cursor(byte[] bytes){this.bytes=bytes;}
        int u8(){if(position>=bytes.length)fail("truncated encoded pixel data");return bytes[position++]&255;}
        void fail(String message){throw new DemoParseException(
                DemoParseException.Code.TRUNCATED_PAYLOAD,position,message);}
    }
}
