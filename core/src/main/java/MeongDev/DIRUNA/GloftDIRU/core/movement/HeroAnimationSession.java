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
        private final DemoSpriteAnimationTimeline.State auxiliaryAnimation;
        private final boolean auxiliaryActive;
        private final boolean auxiliaryCompletionPending;
        private final int flagsToClear;

        private Snapshot(DemoSpriteAnimationTimeline.State animation,
                int selectedAnimation, boolean auxiliaryAnimatorRequested,
                int flagsToSet, int changeTimer,
                DemoSpriteAnimationTimeline.State auxiliaryAnimation,
                boolean auxiliaryActive, boolean auxiliaryCompletionPending,
                int flagsToClear) {
            this.animation = animation;
            this.selectedAnimation = selectedAnimation;
            this.auxiliaryAnimatorRequested = auxiliaryAnimatorRequested;
            this.flagsToSet = flagsToSet;
            this.changeTimer = changeTimer;
            this.auxiliaryAnimation = auxiliaryAnimation;
            this.auxiliaryActive = auxiliaryActive;
            this.auxiliaryCompletionPending = auxiliaryCompletionPending;
            this.flagsToClear = flagsToClear;
        }

        public DemoSpriteAnimationTimeline.State animation() { return animation; }
        public int selectedAnimation() { return selectedAnimation; }
        public boolean auxiliaryAnimatorRequested() { return auxiliaryAnimatorRequested; }
        public int flagsToSet() { return flagsToSet; }
        public int changeTimer() { return changeTimer; }
        public DemoSpriteAnimationTimeline.State auxiliaryAnimation() { return auxiliaryAnimation; }
        public boolean auxiliaryActive() { return auxiliaryActive; }
        public boolean auxiliaryCompletionPending() { return auxiliaryCompletionPending; }
        public int flagsToClear() { return flagsToClear; }
    }

    private final DemoSpriteMetadataReader metadata;
    private final DemoSpriteMetadataReader auxiliaryMetadata;
    private DemoSpriteAnimationTimeline.State animation;
    private int selectedAnimation;
    private boolean auxiliaryAnimatorRequested;
    private int flagsToSet;
    private int changeTimer;
    private DemoSpriteAnimationTimeline.State auxiliaryAnimation;
    private boolean auxiliaryActive;
    private boolean auxiliaryCompletionPending;
    private int flagsToClear;

    /**
     * Synthetic-fixture convenience constructor. Production must provide the
     * separately decoded fire/auxiliary sprite metadata to the three-argument
     * constructor; the original game loads hero and fire from different chunks.
     */
    public HeroAnimationSession(DemoSpriteMetadataReader metadata, int initialAnimation) {
        this(metadata, metadata, initialAnimation);
    }

    public HeroAnimationSession(DemoSpriteMetadataReader heroMetadata,
            DemoSpriteMetadataReader auxiliaryMetadata, int initialAnimation) {
        if (heroMetadata == null) throw new IllegalArgumentException("hero metadata is required");
        // The original game loads the fire chunk conditionally. A null
        // auxiliary metadata value therefore means slot 3 is unavailable.
        this.metadata = heroMetadata;
        this.auxiliaryMetadata = auxiliaryMetadata;
        this.animation = DemoSpriteAnimationTimeline.initialState(heroMetadata, initialAnimation);
        this.selectedAnimation = initialAnimation;
    }

    /**
     * Resolve the audited gVoid(int) selector and apply its result to the
     * timeline. Sentinel 1000 requests the separate auxiliary animator while
     * preserving the current hero timeline.
     */
    public Snapshot select(int requestedAnimation, int kInt,
            boolean specialEnvironmentOverride, boolean tileBelowEmptyOrObject14) {
        if (auxiliaryActive || auxiliaryCompletionPending) {
            throw new IllegalStateException(
                    "hero selection is blocked until auxiliary animator handoff completes");
        }
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(requestedAnimation, selectedAnimation,
                        kInt, specialEnvironmentOverride, tileBelowEmptyOrObject14));
        if (result.startAuxiliaryAnimator() && auxiliaryMetadata == null) {
            throw new IllegalStateException(
                    "source requested auxiliary animation but fire resource is unavailable");
        }
        // Source sentinel 1000 starts animator slot 3; it does not replace
        // animator slot 0's current animation ID.
        if (result.applyToHeroAnimator()) {
            selectedAnimation = result.selectedAnimation();
        }
        auxiliaryAnimatorRequested = result.startAuxiliaryAnimator();
        flagsToSet = result.flagsToSet();
        flagsToClear = 0;
        changeTimer = result.changeTimer();
        if (result.startAuxiliaryAnimator()) {
            auxiliaryAnimation = DemoSpriteAnimationTimeline.initialState(auxiliaryMetadata,
                    result.auxiliaryAnimation());
            auxiliaryActive = true;
            auxiliaryCompletionPending = false;
        }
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
        flagsToClear = 0;
        if (!eligible) return snapshot();
        if (auxiliaryActive) {
            // YVoid selects slot 3 while 0x4000 is set. It tests animationEnded
            // before ticking; completion is handed back to the gameplay state
            // machine because cInt() derives the next hero animation.
            if (DemoSpriteAnimationTimeline.animationEnded(auxiliaryMetadata, auxiliaryAnimation)) {
                auxiliaryCompletionPending = true;
                flagsToClear = 0x4000 | 0x0800;
                return snapshot();
            }
            DemoSpriteAnimationTimeline.Tick auxiliaryTick =
                    DemoSpriteAnimationTimeline.tick(auxiliaryMetadata, auxiliaryAnimation);
            auxiliaryAnimation = auxiliaryTick.state();
            return snapshot();
        }
        DemoSpriteAnimationTimeline.Tick tick =
                DemoSpriteAnimationTimeline.tick(metadata, animation);
        animation = tick.state();
        return snapshot();
    }

    /**
     * Complete slot-3 handoff after the source animationEnded() condition.
     * The caller supplies the state-machine result corresponding to source cInt().
     */
    public Snapshot completeAuxiliary(int nextHeroAnimation) {
        if (!auxiliaryActive || !auxiliaryCompletionPending) {
            throw new IllegalStateException("auxiliary animation has not completed");
        }
        int previousHeroAnimation = selectedAnimation;
        animation = DemoSpriteAnimationTimeline.selectAnimation(
                metadata, animation, nextHeroAnimation);
        selectedAnimation = nextHeroAnimation;
        auxiliaryActive = false;
        auxiliaryCompletionPending = false;
        auxiliaryAnimatorRequested = false;
        flagsToSet = 0;
        flagsToClear = 0x4000 | 0x0800;
        changeTimer = nextHeroAnimation == previousHeroAnimation ? 0
                : HeroAnimationSelector.ANIMATION_CHANGE_TIMER;
        return snapshot();
    }

    /**
     * Resolve and apply the exact source cInt() result after slot-3 completion.
     * The caller supplies the current life count; returned sound/timer/flag
     * effects are data and must be applied by the owning gameplay session.
     */
    public Snapshot completeAuxiliaryFromSource(int lives, int kInt) {
        if (!auxiliaryActive || !auxiliaryCompletionPending) {
            throw new IllegalStateException("auxiliary animation has not completed");
        }
        HeroAnimationHandoffResolver.Result handoff =
                HeroAnimationHandoffResolver.resolve(lives, kInt);
        int previousHeroAnimation = selectedAnimation;
        if (handoff.applyHeroAnimation() && handoff.nextHeroAnimation() < 0) {
            // Source gVoid(-1) is a real selector call, but the current
            // deterministic timeline model only represents non-negative
            // animation table indices. Fail before changing slot ownership;
            // model this legacy sentinel explicitly in a later milestone.
            throw new UnsupportedOperationException(
                    "source cInt produced animation sentinel -1; timeline representation is pending");
        }
        if (handoff.applyHeroAnimation()) {
            animation = DemoSpriteAnimationTimeline.selectAnimation(
                    metadata, animation, handoff.nextHeroAnimation());
            selectedAnimation = handoff.nextHeroAnimation();
        }
        auxiliaryActive = false;
        auxiliaryCompletionPending = false;
        auxiliaryAnimatorRequested = false;
        flagsToSet = 0;
        flagsToClear = 0x4000 | 0x0800;
        changeTimer = handoff.applyHeroAnimation()
                && handoff.nextHeroAnimation() != previousHeroAnimation
                ? HeroAnimationSelector.ANIMATION_CHANGE_TIMER : 0;
        pendingHandoff = handoff;
        return snapshot();
    }

    private HeroAnimationHandoffResolver.Result pendingHandoff;

    /** Effects produced by the most recent source cInt handoff, or null. */
    public HeroAnimationHandoffResolver.Result pendingHandoff() {
        return pendingHandoff;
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
        auxiliaryAnimation = null;
        auxiliaryActive = false;
        auxiliaryCompletionPending = false;
        flagsToSet = 0;
        flagsToClear = 0;
        changeTimer = 0;
        pendingHandoff = null;
        return snapshot();
    }

    public Snapshot snapshot() {
        return new Snapshot(animation, selectedAnimation,
                auxiliaryAnimatorRequested, flagsToSet, changeTimer,
                auxiliaryAnimation, auxiliaryActive, auxiliaryCompletionPending,
                flagsToClear);
    }
}
