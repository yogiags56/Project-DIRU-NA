package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Builds a source-routed draw command from one animator timeline snapshot.
 *
 * The builder does not advance time or apply frame offsets. The caller must
 * supply the already-resolved animator position and parent coordinates once,
 * avoiding duplicate offset application between transform and frame resolver.
 */
public final class DemoSpriteAnimatorDrawCommandBuilder {
    private DemoSpriteAnimatorDrawCommandBuilder() { }

    public static DemoSpriteAnimatorDrawCommand build(boolean hasSprite,
            DemoSpriteAnimatorTimeline timeline,
            DemoSpriteAnimatorTransform.Position localPosition,
            int[] parentX, int[] parentY, int flags) {
        if (timeline == null)
            throw new IllegalArgumentException("animator timeline is required");
        if (!hasSprite) {
            return DemoSpriteAnimatorDrawCommand.resolve(
                    false, timeline.crtTime(), timeline.animationIndex(),
                    timeline.animationFrameIndex(), null, flags);
        }
        if (localPosition == null || parentX == null || parentY == null)
            throw new IllegalArgumentException("position and parent coordinates are required");

        DemoSpriteAnimatorTransform.WorldPosition world =
                DemoSpriteAnimatorTransform.worldPosition(localPosition, parentX, parentY);
        return DemoSpriteAnimatorDrawCommand.resolve(true, timeline.crtTime(),
                timeline.animationIndex(), timeline.animationFrameIndex(), world, flags);
    }
}
