package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Bounded reader for the module-data encoding tag and length-prefixed payloads.
 * Pixel expansion is intentionally delegated to a separate decoder.
 */
public final class DemoSpriteModuleDataReader {
    public static final int ENCODE_FORMAT_I256=0x5602, ENCODE_FORMAT_I16=0x1600,
            ENCODE_FORMAT_I4=0x0400, ENCODE_FORMAT_I2=0x0200,
            ENCODE_FORMAT_I256RLE=0x56F2, ENCODE_FORMAT_I127RLE=0x27F1;
    private final int encodingFormat, moduleCount, dataOffset;
    private final byte[][] modules;

    private DemoSpriteModuleDataReader(int format,byte[][] modules,int offset){
        this.encodingFormat=format;this.moduleCount=modules.length;this.dataOffset=offset;
        this.modules=new byte[modules.length][];
        for(int i=0;i<modules.length;i++)this.modules[i]=modules[i].clone();
    }

    public static DemoSpriteModuleDataReader parse(byte[] payload,
            DemoSpriteMetadataReader metadata,DemoSpritePaletteReader palette){
        if(payload==null||metadata==null||palette==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "payload, metadata and palette are required");
        Cursor c=new Cursor(payload,palette.dataOffset());
        int format=c.u16();
        switch(format){
            case ENCODE_FORMAT_I256: case ENCODE_FORMAT_I16: case ENCODE_FORMAT_I4:
            case ENCODE_FORMAT_I2: case ENCODE_FORMAT_I256RLE: case ENCODE_FORMAT_I127RLE:
                break;
            default:c.fail("unsupported module encoding format 0x"+Integer.toHexString(format));
        }
        int count=metadata.moduleCount();
        int[] lengths=new int[count];
        long total=0;
        for(int i=0;i<count;i++){
            lengths[i]=c.u16();
            total+=lengths[i];
            if(total>Integer.MAX_VALUE)c.fail("module data total exceeds supported size");
        }
        if(total>c.remaining())c.fail("module payload lengths exceed sprite payload boundary");
        byte[][] modules=new byte[count][];
        for(int i=0;i<count;i++)modules[i]=c.bytes(lengths[i]);
        return new DemoSpriteModuleDataReader(format,modules,c.position);
    }

    public int encodingFormat(){return encodingFormat;}
    public int moduleCount(){return moduleCount;}
    public int moduleLength(int index){return module(index).length;}
    public byte[] moduleBytes(int index){return module(index).clone();}
    public int dataOffset(){return dataOffset;}
    private byte[] module(int i){
        if(i<0||i>=moduleCount)throw new IndexOutOfBoundsException("module "+i);
        return modules[i];
    }
    private static final class Cursor{
        final byte[] b;int position;
        Cursor(byte[] b,int p){this.b=b;position=p;}
        int remaining(){return position<=b.length?b.length-position:0;}
        int u8(){need(1);return b[position++]&255;}
        int u16(){return u8()|(u8()<<8);}
        byte[] bytes(int n){need(n);byte[] out=new byte[n];System.arraycopy(b,position,out,0,n);position+=n;return out;}
        void need(int n){if(n<0||position<0||position>b.length||n>b.length-position)fail("truncated module data");}
        void fail(String message){throw new DemoParseException(DemoParseException.Code.TRUNCATED_PAYLOAD,Math.min(Math.max(position,0),b.length),message);}
    }
}
