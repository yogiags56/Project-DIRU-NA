package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Joins the validated animator clock and hierarchy transform to the
 * renderer-neutral draw-command selector.
 *
 * The source draw() order is: reject a null sprite; sum local and ancestor
 * positions; select animation-frame drawing when crtTime >= 0, otherwise
 * module drawing when animationIndex >= 0, otherwise composite-frame drawing
 * when animationFrameIndex >= 0.
 *
 * This adapter consumes an animation Timeline.State, so its animation index
 * and frame index must already have been validated against sprite metadata.
 * It deliberately does not call applyFrameOffset(): the legacy draw() method
 * does not call it, and drawAnimationFrame() owns FLAG_OFFSET_AF handling.
 */
public final class DemoSpriteAnimatorFrameResolver {
    private DemoSpriteAnimatorFrameResolver() {}

    /** Resolves a draw plan directly from the immutable decoded resource boundary. */
    public static DemoSpriteAnimatorDrawPlan resolvePlan(boolean hasSprite,
            DemoSpriteAnimationTimeline.State animation,
            int moduleIndexWhenNotAnimating, int compositeFrameIndexWhenNotAnimating,
            DemoSpriteAnimatorTransform.Position local,
            int[] parentX, int[] parentY, int flags, DemoSpriteResource resource) {
        if (resource == null) {
            throw new IllegalArgumentException("decoded sprite resource is required");
        }
        return resolvePlan(hasSprite, animation, moduleIndexWhenNotAnimating,
                compositeFrameIndexWhenNotAnimating, local, parentX, parentY, flags,
                resource.metadata(), resource.copyModuleImages());
    }

    /** Resolves the complete renderer-neutral plan from one validated animator snapshot. */
    public static DemoSpriteAnimatorDrawPlan resolvePlan(boolean hasSprite,
            DemoSpriteAnimationTimeline.State animation,
            int moduleIndexWhenNotAnimating, int compositeFrameIndexWhenNotAnimating,
            DemoSpriteAnimatorTransform.Position local,
            int[] parentX, int[] parentY, int flags,
            DemoSpriteMetadataReader metadata, DemoSpriteModuleImage[] moduleImages) {
        if (metadata == null || moduleImages == null) {
            throw new IllegalArgumentException("sprite metadata and module images are required");
        }
        DemoSpriteAnimatorDrawCommand command =
                resolve(hasSprite, animation, moduleIndexWhenNotAnimating,
                        compositeFrameIndexWhenNotAnimating, local, parentX, parentY, flags);
        return DemoSpriteAnimatorDrawPlan.resolve(command, metadata, moduleImages);
    }

    public static DemoSpriteAnimatorDrawCommand resolve(boolean hasSprite,
            DemoSpriteAnimationTimeline.State animation,
            int moduleIndexWhenNotAnimating, int compositeFrameIndexWhenNotAnimating,
            DemoSpriteAnimatorTransform.Position local,
            int[] parentX, int[] parentY, int flags) {
        if (!hasSprite) {
            return DemoSpriteAnimatorDrawCommand.resolve(
                    false, 0, -1, -1, null, flags);
        }
        if (animation == null || local == null || parentX == null || parentY == null) {
            throw new IllegalArgumentException(
                    "sprite animation and hierarchy position are required");
        }
        DemoSpriteAnimatorTransform.WorldPosition world =
                DemoSpriteAnimatorTransform.worldPosition(local, parentX, parentY);
        boolean animated = animation.frameTime() >= 0;
        int moduleOrAnimationIndex = animated
                ? animation.animationIndex() : moduleIndexWhenNotAnimating;
        int frameIndex = animated
                ? animation.frameIndex() : compositeFrameIndexWhenNotAnimating;
        return DemoSpriteAnimatorDrawCommand.resolve(true,
                animation.frameTime(), moduleOrAnimationIndex, frameIndex, world, flags);
    }
}
