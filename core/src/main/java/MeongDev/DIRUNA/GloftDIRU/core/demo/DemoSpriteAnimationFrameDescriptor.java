package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Resolves one animation-frame record into the exact drawFrame arguments used
 * by f_Sprite.drawAnimationFrame(). This class does not advance animation time.
 */
public final class DemoSpriteAnimationFrameDescriptor {
    public static final int FLAG_FLIP_X=1;
    public static final int FLAG_FLIP_Y=2;
    public static final int FLAG_OFFSET_AF=0x20;

    private final int animationIndex;
    private final int animationFrameIndex;
    private final int frameIndex;
    private final int duration;
    private final int sourceOffsetX;
    private final int sourceOffsetY;
    private final int sourceFlags;
    private final int drawBaseX;
    private final int drawBaseY;
    private final int drawFlags;

    private DemoSpriteAnimationFrameDescriptor(int animationIndex,int animationFrameIndex,
            int frameIndex,int duration,int sourceOffsetX,int sourceOffsetY,int sourceFlags,
            int drawBaseX,int drawBaseY,int drawFlags) {
        this.animationIndex=animationIndex;
        this.animationFrameIndex=animationFrameIndex;
        this.frameIndex=frameIndex;
        this.duration=duration;
        this.sourceOffsetX=sourceOffsetX;
        this.sourceOffsetY=sourceOffsetY;
        this.sourceFlags=sourceFlags;
        this.drawBaseX=drawBaseX;
        this.drawBaseY=drawBaseY;
        this.drawFlags=drawFlags;
    }

    public static DemoSpriteAnimationFrameDescriptor resolve(
            DemoSpriteMetadataReader metadata,int animationIndex,int animationFrameIndex,
            int baseX,int baseY,int flags,int offsetX,int offsetY) {
        if(metadata==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "sprite metadata is required");
        if(animationIndex<0||animationIndex>=metadata.animationCount())
            throw new IndexOutOfBoundsException("animation index "+animationIndex);
        int count=metadata.animationFrameCountForAnimation(animationIndex);
        if(animationFrameIndex<0||animationFrameIndex>=count)
            throw new IndexOutOfBoundsException("animation frame index "+animationFrameIndex);
        int record=metadata.animationFirstFrameIndex(animationIndex)+animationFrameIndex;
        int frameIndex=metadata.animationFrameId(record);
        int duration=metadata.animationFrameDuration(record);
        int recordOffsetX=metadata.animationFrameOffsetX(record);
        int recordOffsetY=metadata.animationFrameOffsetY(record);
        int recordFlags=metadata.animationFrameFlags(record)&0xF;
        int resolvedOffsetX=offsetX;
        int resolvedOffsetY=offsetY;
        if((flags&FLAG_OFFSET_AF)!=0) {
            resolvedOffsetX=((flags&FLAG_FLIP_X)!=0)?recordOffsetX:-recordOffsetX;
            resolvedOffsetY=((flags&FLAG_FLIP_Y)!=0)?recordOffsetY:-recordOffsetY;
        }
        return new DemoSpriteAnimationFrameDescriptor(animationIndex,animationFrameIndex,
                frameIndex,duration,recordOffsetX,recordOffsetY,recordFlags,
                baseX-resolvedOffsetX,baseY-resolvedOffsetY,flags^recordFlags);
    }

    public int animationIndex(){return animationIndex;}
    public int animationFrameIndex(){return animationFrameIndex;}
    public int frameIndex(){return frameIndex;}
    public int duration(){return duration;}
    public int sourceOffsetX(){return sourceOffsetX;}
    public int sourceOffsetY(){return sourceOffsetY;}
    public int sourceFlags(){return sourceFlags;}
    public int drawBaseX(){return drawBaseX;}
    public int drawBaseY(){return drawBaseY;}
    public int drawFlags(){return drawFlags;}
    public DemoSpriteFrameDescriptor frame(DemoSpriteMetadataReader metadata) {
        return DemoSpriteFrameDescriptor.from(metadata,frameIndex);
    }
}
