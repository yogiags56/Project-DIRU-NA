package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable, renderer-neutral reproduction of b_SpriteAnimator position and
 * applyFrameOffset behavior. Parent coordinates are supplied root-to-leaf.
 */
public final class DemoSpriteAnimatorTransform {
    public static final int FLAG_FLIP_X=1;
    public static final int FLAG_FLIP_Y=2;

    public static final class Position {
        private final int x,y,frameOffsetX,frameOffsetY;
        private Position(int x,int y,int ox,int oy){
            this.x=x;this.y=y;this.frameOffsetX=ox;this.frameOffsetY=oy;
        }
        public int x(){return x;}
        public int y(){return y;}
        public int frameOffsetX(){return frameOffsetX;}
        public int frameOffsetY(){return frameOffsetY;}
    }

    public static final class WorldPosition {
        private final int x,y;
        private WorldPosition(int x,int y){this.x=x;this.y=y;}
        public int x(){return x;}
        public int y(){return y;}
    }

    private DemoSpriteAnimatorTransform(){}

    public static Position initial(int x,int y){
        return new Position(x,y,0,0);
    }

    /**
     * Mirrors applyFrameOffset(): reads the active animation-frame record,
     * negates each signed offset when its corresponding flip flag is set,
     * overwrites the stored frame offsets, and adds them to local x/y.
     */
    public static Position applyFrameOffset(DemoSpriteMetadataReader metadata,
            int animationIndex,int animationFrameIndex,int flags,Position current){
        if(metadata==null||current==null)
            throw new IllegalArgumentException("metadata and current position are required");
        if(animationIndex<0||animationIndex>=metadata.animationCount())
            throw new IndexOutOfBoundsException("animation index "+animationIndex);
        int count=metadata.animationFrameCountForAnimation(animationIndex);
        if(animationFrameIndex<0||animationFrameIndex>=count)
            throw new IndexOutOfBoundsException("animation frame index "+animationFrameIndex);
        int record=metadata.animationFirstFrameIndex(animationIndex)+animationFrameIndex;
        int offsetX=metadata.animationFrameOffsetX(record);
        int offsetY=metadata.animationFrameOffsetY(record);
        if((flags&FLAG_FLIP_X)!=0)offsetX=-offsetX;
        if((flags&FLAG_FLIP_Y)!=0)offsetY=-offsetY;
        return new Position(current.x+offsetX,current.y+offsetY,offsetX,offsetY);
    }

    /** Mirrors the offset-field reset in setAnimation() and animation looping. */
    public static Position resetFrameOffsets(Position current){
        if(current==null)throw new IllegalArgumentException("current position is required");
        return new Position(current.x,current.y,0,0);
    }

    /**
     * Mirrors draw(): starts at this animator's local position and adds each
     * ancestor's local x/y until the root. Arrays are ordered root-to-leaf.
     */
    public static WorldPosition worldPosition(Position local,int[] parentX,int[] parentY){
        if(local==null||parentX==null||parentY==null)
            throw new IllegalArgumentException("local position and parent coordinates are required");
        if(parentX.length!=parentY.length)
            throw new IllegalArgumentException("parent coordinate arrays must have equal lengths");
        int x=local.x,y=local.y;
        for(int i=0;i<parentX.length;i++){
            x+=parentX[i];
            y+=parentY[i];
        }
        return new WorldPosition(x,y);
    }
}
