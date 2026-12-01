package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Resolves a renderer-neutral animator command into decoded module or frame
 * composition data. Android drawing remains the responsibility of a backend.
 */
public final class DemoSpriteAnimatorDrawPlan {
    private final DemoSpriteAnimatorDrawCommand.Kind kind;
    private final int x,y,flags;
    private final DemoSpriteModuleImage module;
    private final DemoSpriteAnimationFrameDescriptor animationFrame;
    private final DemoSpriteFrameCompositor.Composition composition;

    private DemoSpriteAnimatorDrawPlan(DemoSpriteAnimatorDrawCommand.Kind kind,
            int x,int y,int flags,DemoSpriteModuleImage module,
            DemoSpriteAnimationFrameDescriptor animationFrame,
            DemoSpriteFrameCompositor.Composition composition) {
        this.kind=kind;this.x=x;this.y=y;this.flags=flags;this.module=module;
        this.animationFrame=animationFrame;this.composition=composition;
    }

    public DemoSpriteAnimatorDrawCommand.Kind kind(){return kind;}
    public int x(){return x;}
    public int y(){return y;}
    public int flags(){return flags;}
    public DemoSpriteModuleImage module(){return module;}
    public DemoSpriteAnimationFrameDescriptor animationFrame(){return animationFrame;}
    public DemoSpriteFrameCompositor.Composition composition(){return composition;}

    /** Creates a direct module draw plan for renderer tests and standalone module sprites. */
    public static DemoSpriteAnimatorDrawPlan module(DemoSpriteModuleImage image,
            int x,int y,int flags) {
        if(image==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "module image is required");
        return new DemoSpriteAnimatorDrawPlan(DemoSpriteAnimatorDrawCommand.Kind.MODULE,
                x,y,flags,image,null,null);
    }

    public static DemoSpriteAnimatorDrawPlan resolve(DemoSpriteAnimatorDrawCommand command,
            DemoSpriteMetadataReader metadata,DemoSpriteModuleImage[] moduleImages) {
        if(command==null||metadata==null||moduleImages==null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,0,
                    "draw command, metadata and module images are required");
        switch(command.kind()) {
            case NONE:
                return new DemoSpriteAnimatorDrawPlan(command.kind(),0,0,0,null,null,null);
            case MODULE: {
                int id=command.resourceIndex();
                if(id<0||id>=moduleImages.length||moduleImages[id]==null)
                    throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,id,
                            "draw command references a missing module image");
                return new DemoSpriteAnimatorDrawPlan(command.kind(),command.x(),command.y(),
                        command.flags(),moduleImages[id],null,null);
            }
            case COMPOSITE_FRAME: {
                DemoSpriteFrameDescriptor frame=DemoSpriteFrameDescriptor.from(
                        metadata,command.resourceIndex());
                DemoSpriteFrameCompositor.Composition composition=
                        DemoSpriteFrameCompositor.compose(frame,moduleImages,
                                command.x(),command.y(),command.flags());
                return new DemoSpriteAnimatorDrawPlan(command.kind(),command.x(),command.y(),
                        command.flags(),null,null,composition);
            }
            case ANIMATION_FRAME: {
                DemoSpriteAnimationFrameDescriptor animationFrame=
                        DemoSpriteAnimationFrameDescriptor.resolve(metadata,
                                command.animationIndex(),command.animationFrameIndex(),
                                command.x(),command.y(),command.flags(),0,0);
                DemoSpriteFrameDescriptor frame=animationFrame.frame(metadata);
                DemoSpriteFrameCompositor.Composition composition=
                        DemoSpriteFrameCompositor.compose(frame,moduleImages,
                                animationFrame.drawBaseX(),animationFrame.drawBaseY(),
                                animationFrame.drawFlags());
                return new DemoSpriteAnimatorDrawPlan(command.kind(),command.x(),command.y(),
                        command.flags(),null,animationFrame,composition);
            }
            default:
                throw new IllegalStateException("unsupported draw command kind "+command.kind());
        }
    }
}
