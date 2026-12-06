package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable source-compatible b_SpriteAnimator timeline state.
 *
 * One call to tick() represents exactly one legacy simulation update, not
 * one Android display frame. Animation duration is read from sprite metadata.
 */
public final class DemoSpriteAnimatorTimeline {
    private final int animationIndex;
    private final int animationFrameIndex;
    private final int elapsedTick;
    private final int frameOffsetX;
    private final int frameOffsetY;

    private DemoSpriteAnimatorTimeline(int animationIndex, int animationFrameIndex,
            int elapsedTick, int frameOffsetX, int frameOffsetY) {
        this.animationIndex = animationIndex;
        this.animationFrameIndex = animationFrameIndex;
        this.elapsedTick = elapsedTick;
        this.frameOffsetX = frameOffsetX;
        this.frameOffsetY = frameOffsetY;
    }

    /** Mirrors Java's zero-initialized animator fields. */
    public static DemoSpriteAnimatorTimeline initial() {
        return new DemoSpriteAnimatorTimeline(0, 0, 0, 0, 0);
    }

    public int animationIndex() { return animationIndex; }
    public int animationFrameIndex() { return animationFrameIndex; }
    public int elapsedTick() { return elapsedTick; }
    public int frameOffsetX() { return frameOffsetX; }
    public int frameOffsetY() { return frameOffsetY; }

    /**
     * Mirrors setAnimation(): changing the index resets frame, timer and
     * offsets; selecting the current index leaves every field untouched.
     */
    public DemoSpriteAnimatorTimeline setAnimation(int nextAnimationIndex) {
        if (nextAnimationIndex == animationIndex) return this;
        if (nextAnimationIndex < -1)
            throw new IllegalArgumentException("animation index must be -1 or non-negative");
        return new DemoSpriteAnimatorTimeline(nextAnimationIndex, 0, 0, 0, 0);
    }

    /**
     * Mirrors one b_SpriteAnimator.tick() call.
     *
     * A missing sprite and negative crtTime are no-ops. Duration zero is
     * non-advancing. Positive duration advances after exactly that many
     * calls, then wraps to frame zero and clears stored frame offsets.
     */
    public DemoSpriteAnimatorTimeline tick(
            boolean hasSprite, DemoSpriteMetadataReader metadata) {
        if (!hasSprite || elapsedTick < 0) return this;
        if (metadata == null)
            throw new IllegalArgumentException("sprite metadata is required");
        requireAnimation(metadata, animationIndex);

        int duration = metadata.animationFrameDuration(
                metadata.animationFirstFrameIndex(animationIndex) + animationFrameIndex);
        if (duration == 0) return this;

        int nextElapsed = elapsedTick + 1;
        if (duration > nextElapsed) {
            return new DemoSpriteAnimatorTimeline(animationIndex, animationFrameIndex,
                    nextElapsed, frameOffsetX, frameOffsetY);
        }

        int nextFrame = animationFrameIndex + 1;
        int frameCount = metadata.animationFrameCountForAnimation(animationIndex);
        if (nextFrame >= frameCount) {
            return new DemoSpriteAnimatorTimeline(animationIndex, 0, 0, 0, 0);
        }
        return new DemoSpriteAnimatorTimeline(animationIndex, nextFrame, 0,
                frameOffsetX, frameOffsetY);
    }

    /** Stores the current signed frame offsets without changing timeline time. */
    public DemoSpriteAnimatorTimeline withFrameOffsets(int offsetX, int offsetY) {
        if (offsetX == frameOffsetX && offsetY == frameOffsetY) return this;
        return new DemoSpriteAnimatorTimeline(animationIndex, animationFrameIndex,
                elapsedTick, offsetX, offsetY);
    }

    /**
     * Mirrors animationEnded(): true only on the final tick of the final
     * frame. Duration zero is considered ended while on the final frame.
     */
    public boolean animationEnded(DemoSpriteMetadataReader metadata) {
        if (metadata == null)
            throw new IllegalArgumentException("sprite metadata is required");
        requireAnimation(metadata, animationIndex);
        if (animationFrameIndex != metadata.animationFrameCountForAnimation(animationIndex) - 1)
            return false;
        int duration = metadata.animationFrameDuration(
                metadata.animationFirstFrameIndex(animationIndex) + animationFrameIndex);
        return duration == 0 || elapsedTick == duration - 1;
    }

    private static void requireAnimation(DemoSpriteMetadataReader metadata, int index) {
        if (index < 0 || index >= metadata.animationCount())
            throw new IndexOutOfBoundsException("animation index " + index);
        int count = metadata.animationFrameCountForAnimation(index);
        if (count <= 0)
            throw new IllegalStateException("animation has no frames");
    }
}
