package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable source-compatible b_SpriteAnimator timeline state.
 * One tick() call represents one legacy simulation update, never one display frame.
 */
public final class DemoSpriteAnimatorTimeline {
    private final int animationIndex;
    private final int animationFrameIndex;
    private final int crtTime;
    private final int frameOffsetX;
    private final int frameOffsetY;

    private DemoSpriteAnimatorTimeline(int animationIndex, int animationFrameIndex,
            int crtTime, int frameOffsetX, int frameOffsetY) {
        this.animationIndex = animationIndex;
        this.animationFrameIndex = animationFrameIndex;
        this.crtTime = crtTime;
        this.frameOffsetX = frameOffsetX;
        this.frameOffsetY = frameOffsetY;
    }

    /** Mirrors Java's zero-initialized animator fields. */
    public static DemoSpriteAnimatorTimeline initial() {
        return new DemoSpriteAnimatorTimeline(0, 0, 0, 0, 0);
    }

    public int animationIndex() { return animationIndex; }
    public int animationFrameIndex() { return animationFrameIndex; }
    /** Source field crtTime; negative values select the static-draw path. */
    public int crtTime() { return crtTime; }
    public int frameOffsetX() { return frameOffsetX; }
    public int frameOffsetY() { return frameOffsetY; }

    /** Mirrors setAnimation(): resets only when the requested index differs. */
    public DemoSpriteAnimatorTimeline setAnimation(int nextAnimationIndex) {
        if (nextAnimationIndex == animationIndex) return this;
        return new DemoSpriteAnimatorTimeline(nextAnimationIndex, 0, 0, 0, 0);
    }

    /** Explicitly models the legacy negative-time static-render sentinel. */
    public DemoSpriteAnimatorTimeline withCrtTime(int value) {
        if (value == crtTime) return this;
        return new DemoSpriteAnimatorTimeline(animationIndex, animationFrameIndex,
                value, frameOffsetX, frameOffsetY);
    }

    /** Mirrors one b_SpriteAnimator.tick() call. */
    public DemoSpriteAnimatorTimeline tick(
            boolean hasSprite, DemoSpriteMetadataReader metadata) {
        if (!hasSprite || crtTime < 0) return this;
        if (metadata == null)
            throw new IllegalArgumentException("sprite metadata is required");
        requireAnimation(metadata, animationIndex);

        int duration = metadata.animationFrameDuration(
                metadata.animationFirstFrameIndex(animationIndex) + animationFrameIndex);
        if (duration == 0) return this;

        int nextTime = crtTime + 1;
        if (duration > nextTime) {
            return new DemoSpriteAnimatorTimeline(animationIndex, animationFrameIndex,
                    nextTime, frameOffsetX, frameOffsetY);
        }

        int nextFrame = animationFrameIndex + 1;
        int frameCount = metadata.animationFrameCountForAnimation(animationIndex);
        if (nextFrame >= frameCount) {
            return new DemoSpriteAnimatorTimeline(animationIndex, 0, 0, 0, 0);
        }
        return new DemoSpriteAnimatorTimeline(animationIndex, nextFrame, 0,
                frameOffsetX, frameOffsetY);
    }

    /** Stores current signed offsets without changing timeline time. */
    public DemoSpriteAnimatorTimeline withFrameOffsets(int offsetX, int offsetY) {
        if (offsetX == frameOffsetX && offsetY == frameOffsetY) return this;
        return new DemoSpriteAnimatorTimeline(animationIndex, animationFrameIndex,
                crtTime, offsetX, offsetY);
    }

    /** Mirrors animationEnded(): final frame and final tick, or zero-duration final frame. */
    public boolean animationEnded(DemoSpriteMetadataReader metadata) {
        if (metadata == null)
            throw new IllegalArgumentException("sprite metadata is required");
        requireAnimation(metadata, animationIndex);
        if (animationFrameIndex != metadata.animationFrameCountForAnimation(animationIndex) - 1)
            return false;
        int duration = metadata.animationFrameDuration(
                metadata.animationFirstFrameIndex(animationIndex) + animationFrameIndex);
        return duration == 0 || crtTime == duration - 1;
    }

    private static void requireAnimation(DemoSpriteMetadataReader metadata, int index) {
        if (index < 0 || index >= metadata.animationCount())
            throw new IndexOutOfBoundsException("animation index " + index);
        if (metadata.animationFrameCountForAnimation(index) <= 0)
            throw new IllegalStateException("animation has no frames");
    }
}
