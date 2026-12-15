package MeongDev.DIRUNA.GloftDIRU.core.movement;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimationTimeline;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;

/**
 * Stateful, platform-neutral coordinator joining the audited hero animation
 * selector to the existing deterministic sprite animation timeline.
 *
 * The caller owns environment predicates, source tick cadence, resource
 * lifetime, and any auxiliary animator. This class owns only hero animation
 * selection and its immutable timeline state.
 */
public final class HeroAnimationSession {
    public static final class Snapshot {
        private final DemoSpriteAnimationTimeline.State animation;
        private final int selectedAnimation;
        private final boolean auxiliaryAnimatorRequested;
        private final int flagsToSet;
        private final int changeTimer;

        private Snapshot(DemoSpriteAnimationTimeline.State animation,
                int selectedAnimation, boolean auxiliaryAnimatorRequested,
                int flagsToSet, int changeTimer) {
            this.animation = animation;
            this.selectedAnimation = selectedAnimation;
            this.auxiliaryAnimatorRequested = auxiliaryAnimatorRequested;
            this.flagsToSet = flagsToSet;
            this.changeTimer = changeTimer;
        }

        public DemoSpriteAnimationTimeline.State animation() { return animation; }
        public int selectedAnimation() { return selectedAnimation; }
        public boolean auxiliaryAnimatorRequested() { return auxiliaryAnimatorRequested; }
        public int flagsToSet() { return flagsToSet; }
        public int changeTimer() { return changeTimer; }
    }

    private final DemoSpriteMetadataReader metadata;
    private DemoSpriteAnimationTimeline.State animation;
    private int selectedAnimation;
    private boolean auxiliaryAnimatorRequested;
    private int flagsToSet;
    private int changeTimer;

    public HeroAnimationSession(DemoSpriteMetadataReader metadata, int initialAnimation) {
        if (metadata == null) throw new IllegalArgumentException("hero metadata is required");
        this.metadata = metadata;
        this.animation = DemoSpriteAnimationTimeline.initialState(metadata, initialAnimation);
        this.selectedAnimation = initialAnimation;
    }

    /**
     * Resolve the audited gVoid(int) selector and apply its result to the
     * timeline. Sentinel 1000 requests the separate auxiliary animator while
     * preserving the current hero timeline.
     */
    public Snapshot select(int requestedAnimation, int kInt,
            boolean specialEnvironmentOverride, boolean tileBelowEmptyOrObject14) {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(requestedAnimation, selectedAnimation,
                        kInt, specialEnvironmentOverride, tileBelowEmptyOrObject14));
        // Source sentinel 1000 starts animator slot 3; it does not replace
        // animator slot 0's current animation ID.
        if (result.applyToHeroAnimator()) {
            selectedAnimation = result.selectedAnimation();
        }
        auxiliaryAnimatorRequested = result.startAuxiliaryAnimator();
        flagsToSet = result.flagsToSet();
        changeTimer = result.changeTimer();
        if (result.applyToHeroAnimator()) {
            animation = DemoSpriteAnimationTimeline.selectAnimation(
                    metadata, animation, result.selectedAnimation());
        }
        return snapshot();
    }

    /**
     * Advance one source animator tick only when the player state machine's
     * YVoid gate permits it. Rendering must never call this method.
     */
    public Snapshot tick(boolean eligible) {
        if (!eligible) return snapshot();
        DemoSpriteAnimationTimeline.Tick tick =
                DemoSpriteAnimationTimeline.tick(metadata, animation);
        animation = tick.state();
        return snapshot();
    }

    /** Compatibility/demo path; production callers should supply the source gate. */
    public Snapshot tick() {
        return tick(true);
    }

    /** Restore a previously captured timeline without advancing it. */
    public Snapshot restore(int animationIndex, int frameIndex, int frameTime) {
        animation = DemoSpriteAnimationTimeline.restoreState(
                metadata, animationIndex, frameIndex, frameTime);
        selectedAnimation = animationIndex;
        auxiliaryAnimatorRequested = false;
        flagsToSet = 0;
        changeTimer = 0;
        return snapshot();
    }

    public Snapshot snapshot() {
        return new Snapshot(animation, selectedAnimation,
                auxiliaryAnimatorRequested, flagsToSet, changeTimer);
    }
}
