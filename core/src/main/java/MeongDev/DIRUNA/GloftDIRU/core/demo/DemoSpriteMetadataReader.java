package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Bounded parser for the source-audited structural metadata prefix of one
 * demoSpr.bin sprite payload. Image palettes and encoded module pixels remain
 * opaque and are deliberately not decoded by this class.
 */
public final class DemoSpriteMetadataReader {
    private final int moduleCount;
    private final int[] moduleWidths, moduleHeights;
    private final int frameModuleCount;
    private final int[] frameModuleIds, frameModuleOffsetX, frameModuleOffsetY, frameModuleFlags;
    private final int frameCount;
    private final int[] frameModuleCounts, frameFirstModuleIndices;
    private final int[] frameBoxX, frameBoxY, frameBoxWidth, frameBoxHeight;
    private final int animationFrameCount;
    private final int[] animationFrameIds, animationFrameDurations;
    private final int[] animationFrameOffsetX, animationFrameOffsetY, animationFrameFlags;
    private final int animationCount;
    private final int[] animationFrameCounts, animationFirstFrameIndices;
    private final int imageDataOffset;

    private DemoSpriteMetadataReader(byte[] b) {
        Cursor c = new Cursor(b);
        c.skip(6); // six-byte source header/signature
        moduleCount = c.u16();
        moduleWidths = new int[moduleCount];
        moduleHeights = new int[moduleCount];
        for (int i=0;i<moduleCount;i++) {
            moduleWidths[i]=c.u8();
            moduleHeights[i]=c.u8();
        }

        frameModuleCount = c.u16();
        frameModuleIds = new int[frameModuleCount];
        frameModuleOffsetX = new int[frameModuleCount];
        frameModuleOffsetY = new int[frameModuleCount];
        frameModuleFlags = new int[frameModuleCount];
        for (int i=0;i<frameModuleCount;i++) {
            frameModuleIds[i]=c.u8();
            frameModuleOffsetX[i]=c.s8();
            frameModuleOffsetY[i]=c.s8();
            frameModuleFlags[i]=c.u8();
            if (frameModuleIds[i]>=moduleCount) c.fail("frame module references missing module");
        }

        frameCount = c.u16();
        frameModuleCounts = new int[frameCount];
        frameFirstModuleIndices = new int[frameCount];
        frameBoxX = new int[frameCount]; frameBoxY = new int[frameCount];
        frameBoxWidth = new int[frameCount]; frameBoxHeight = new int[frameCount];
        for (int i=0;i<frameCount;i++) {
            frameModuleCounts[i]=c.u8();
            c.skip(1);
            frameFirstModuleIndices[i]=c.u16();
            range(c, frameFirstModuleIndices[i], frameModuleCounts[i], frameModuleCount,
                    "frame references missing frame-module records");
        }
        for (int i=0;i<frameCount;i++) {
            frameBoxX[i]=c.s8(); frameBoxY[i]=c.s8();
            frameBoxWidth[i]=c.u8(); frameBoxHeight[i]=c.u8();
        }

        animationFrameCount = c.u16();
        animationFrameIds = new int[animationFrameCount];
        animationFrameDurations = new int[animationFrameCount];
        animationFrameOffsetX = new int[animationFrameCount];
        animationFrameOffsetY = new int[animationFrameCount];
        animationFrameFlags = new int[animationFrameCount];
        for (int i=0;i<animationFrameCount;i++) {
            animationFrameIds[i]=c.u8();
            animationFrameDurations[i]=c.u8();
            animationFrameOffsetX[i]=c.s8();
            animationFrameOffsetY[i]=c.s8();
            animationFrameFlags[i]=c.u8();
            if (animationFrameIds[i]>=frameCount) c.fail("animation references missing frame");
        }

        animationCount = c.u16();
        animationFrameCounts = new int[animationCount];
        animationFirstFrameIndices = new int[animationCount];
        for (int i=0;i<animationCount;i++) {
            animationFrameCounts[i]=c.u8();
            c.skip(1);
            animationFirstFrameIndices[i]=c.u16();
            range(c, animationFirstFrameIndices[i], animationFrameCounts[i],
                    animationFrameCount, "animation references missing animation-frame records");
        }
        imageDataOffset = c.position;
    }

    public static DemoSpriteMetadataReader parse(byte[] payload) {
        if (payload==null) throw new DemoParseException(
                DemoParseException.Code.INVALID_ARGUMENT,0,"sprite payload is required");
        try { return new DemoSpriteMetadataReader(payload.clone()); }
        catch (DemoParseException e) { throw e; }
    }

    public int moduleCount(){return moduleCount;}
    public int moduleWidth(int i){return at(moduleWidths,i);}
    public int moduleHeight(int i){return at(moduleHeights,i);}
    public int frameModuleCount(){return frameModuleCount;}
    public int frameModuleId(int i){return at(frameModuleIds,i);}
    public int frameModuleOffsetX(int i){return at(frameModuleOffsetX,i);}
    public int frameModuleOffsetY(int i){return at(frameModuleOffsetY,i);}
    public int frameModuleFlags(int i){return at(frameModuleFlags,i);}
    public int frameCount(){return frameCount;}
    public int frameModuleCountForFrame(int i){return at(frameModuleCounts,i);}
    public int frameFirstModuleIndex(int i){return at(frameFirstModuleIndices,i);}
    public int frameBoxX(int i){return at(frameBoxX,i);}
    public int frameBoxY(int i){return at(frameBoxY,i);}
    public int frameBoxWidth(int i){return at(frameBoxWidth,i);}
    public int frameBoxHeight(int i){return at(frameBoxHeight,i);}
    public int animationFrameCount(){return animationFrameCount;}
    public int animationFrameId(int i){return at(animationFrameIds,i);}
    public int animationFrameDuration(int i){return at(animationFrameDurations,i);}
    public int animationFrameOffsetX(int i){return at(animationFrameOffsetX,i);}
    public int animationFrameOffsetY(int i){return at(animationFrameOffsetY,i);}
    public int animationFrameFlags(int i){return at(animationFrameFlags,i);}
    public int animationCount(){return animationCount;}
    public int animationFrameCountForAnimation(int i){return at(animationFrameCounts,i);}
    public int animationFirstFrameIndex(int i){return at(animationFirstFrameIndices,i);}
    /** Byte offset at which palette/module image data begins. */
    public int imageDataOffset(){return imageDataOffset;}

    private static int at(int[] a,int i) {
        if(i<0||i>=a.length) throw new IndexOutOfBoundsException("metadata index "+i);
        return a[i];
    }
    private static void range(Cursor c,int first,int count,int total,String message) {
        if(first>total||count>total-first)c.fail(message);
    }
    private static final class Cursor {
        final byte[] b; int position;
        Cursor(byte[] b){this.b=b;}
        int u8(){need(1);return b[position++]&255;}
        int s8(){need(1);return b[position++];}
        int u16(){int lo=u8();return lo|(u8()<<8);}
        void skip(int n){need(n);position+=n;}
        void need(int n){
            if(n<0||position<0||position>b.length||n>b.length-position)
                fail("truncated sprite metadata");
        }
        void fail(String message){
            throw new DemoParseException(DemoParseException.Code.TRUNCATED_PAYLOAD,
                    Math.min(position,b.length),message);
        }
    }
}
