package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Renderer-neutral representation of the draw routing in b_SpriteAnimator.draw().
 * This class chooses the legacy draw operation; it does not render pixels.
 */
public final class DemoSpriteAnimatorDrawCommand {
    public enum Kind { NONE, ANIMATION_FRAME, MODULE, COMPOSITE_FRAME }

    private final Kind kind;
    private final int resourceIndex,x,y,flags,animationIndex,animationFrameIndex;

    private DemoSpriteAnimatorDrawCommand(Kind kind,int resourceIndex,int x,int y,int flags,
            int animationIndex,int animationFrameIndex){
        this.kind=kind;this.resourceIndex=resourceIndex;this.x=x;this.y=y;this.flags=flags;
        this.animationIndex=animationIndex;this.animationFrameIndex=animationFrameIndex;
    }

    public Kind kind(){return kind;}
    public int resourceIndex(){return resourceIndex;}
    public int x(){return x;}
    public int y(){return y;}
    public int flags(){return flags;}
    public int animationIndex(){return animationIndex;}
    public int animationFrameIndex(){return animationFrameIndex;}

    /**
     * Exact priority from b_SpriteAnimator.draw():
     * no sprite -> no command; nonnegative crtTime -> animation frame;
     * otherwise nonnegative animation index -> module; otherwise
     * nonnegative animation-frame index -> composite frame.
     */
    public static DemoSpriteAnimatorDrawCommand resolve(boolean hasSprite,int crtTime,
            int animationIndex,int animationFrameIndex,
            DemoSpriteAnimatorTransform.WorldPosition world,int flags){
        if(!hasSprite)return none();
        if(world==null)throw new IllegalArgumentException("world position is required");
        if(crtTime>=0)
            return new DemoSpriteAnimatorDrawCommand(Kind.ANIMATION_FRAME,-1,
                    world.x(),world.y(),flags,animationIndex,animationFrameIndex);
        if(animationIndex>=0)
            return new DemoSpriteAnimatorDrawCommand(Kind.MODULE,animationIndex,
                    world.x(),world.y(),flags,-1,-1);
        if(animationFrameIndex>=0)
            return new DemoSpriteAnimatorDrawCommand(Kind.COMPOSITE_FRAME,animationFrameIndex,
                    world.x(),world.y(),flags,-1,-1);
        return none();
    }

    private static DemoSpriteAnimatorDrawCommand none(){
        return new DemoSpriteAnimatorDrawCommand(Kind.NONE,-1,0,0,0,-1,-1);
    }
}
