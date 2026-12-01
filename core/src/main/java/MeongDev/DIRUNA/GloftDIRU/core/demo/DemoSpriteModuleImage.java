package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable, renderer-neutral ARGB image for one decoded sprite module.
 * Pixel storage is detached both on input and output.
 */
public final class DemoSpriteModuleImage {
    private static final int MAX_PIXELS = 16 * 1024 * 1024;
    private final int width;
    private final int height;
    private final int[] argb;

    private DemoSpriteModuleImage(int width,int height,int[] pixels) {
        this.width=width;
        this.height=height;
        this.argb=pixels.clone();
    }

    public static DemoSpriteModuleImage of(int width,int height,int[] argb) {
        if(width<0||height<0||argb==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "non-negative dimensions and ARGB pixels are required");
        long expected=(long)width*height;
        if(expected>MAX_PIXELS)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "module image exceeds pixel limit");
        if(expected!=argb.length)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "ARGB buffer length does not match width x height");
        return new DemoSpriteModuleImage(width,height,argb);
    }

    public static DemoSpriteModuleImage decode(DemoSpriteModuleDataReader data,
            DemoSpriteMetadataReader metadata,int moduleIndex,
            DemoSpritePaletteReader palette,int paletteIndex) {
        if(metadata==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "sprite metadata is required");
        return of(metadata.moduleWidth(moduleIndex),metadata.moduleHeight(moduleIndex),
                DemoSpritePixelDecoder.decodeArgb(data,metadata,moduleIndex,palette,paletteIndex));
    }

    public int width(){return width;}
    public int height(){return height;}
    public int pixelCount(){return argb.length;}
    public int argbAt(int x,int y) {
        if(x<0||x>=width||y<0||y>=height)
            throw new IndexOutOfBoundsException("pixel ("+x+","+y+")");
        return argb[y*width+x];
    }
    public int[] copyArgb(){return argb.clone();}
}
