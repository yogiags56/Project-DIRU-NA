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
        private final HeroLegacyState legacyState;
        private final HeroAnimationHandoffResolver.Result pendingHandoff;
        private final int pendingSoundId;

        private Snapshot(DemoSpriteAnimationTimeline.State animation,
                int selectedAnimation, boolean auxiliaryAnimatorRequested,
                int flagsToSet, int changeTimer,
                DemoSpriteAnimationTimeline.State auxiliaryAnimation,
                boolean auxiliaryActive, boolean auxiliaryCompletionPending,
                int flagsToClear, HeroLegacyState legacyState,
                HeroAnimationHandoffResolver.Result pendingHandoff, int pendingSoundId) {
            this.animation = animation;
            this.selectedAnimation = selectedAnimation;
            this.auxiliaryAnimatorRequested = auxiliaryAnimatorRequested;
            this.flagsToSet = flagsToSet;
            this.changeTimer = changeTimer;
            this.auxiliaryAnimation = auxiliaryAnimation;
            this.auxiliaryActive = auxiliaryActive;
            this.auxiliaryCompletionPending = auxiliaryCompletionPending;
            this.flagsToClear = flagsToClear;
            this.legacyState = legacyState;
            this.pendingHandoff = pendingHandoff;
            this.pendingSoundId = pendingSoundId;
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
        public HeroLegacyState legacyState() { return legacyState; }
        public HeroAnimationHandoffResolver.Result pendingHandoff() { return pendingHandoff; }
        public int pendingSoundId() { return pendingSoundId; }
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
    private HeroLegacyState legacyState;
    private int pendingSoundId = HeroAnimationHandoffResolver.NO_SOUND;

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
        this(heroMetadata, auxiliaryMetadata, initialAnimation, null);
    }

    public HeroAnimationSession(DemoSpriteMetadataReader heroMetadata,
            DemoSpriteMetadataReader auxiliaryMetadata, int initialAnimation,
            HeroLegacyState initialLegacyState) {
        if (heroMetadata == null) throw new IllegalArgumentException("hero metadata is required");
        // The original game loads the fire chunk conditionally. A null
        // auxiliary metadata value therefore means slot 3 is unavailable.
        this.metadata = heroMetadata;
        this.auxiliaryMetadata = auxiliaryMetadata;
        this.animation = DemoSpriteAnimationTimeline.initialState(heroMetadata, initialAnimation);
        this.selectedAnimation = initialAnimation;
        this.legacyState = initialLegacyState;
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
    /**
     * Compatibility adapter for tests/callers that have not yet attached the
     * source state. Production handoff must use the attached-state method.
     */
    @Deprecated
    public Snapshot completeAuxiliaryFromSource(int lives, int kInt) {
        if (legacyState != null) {
            throw new IllegalStateException(
                    "attached legacy state is authoritative; use completeAuxiliaryFromAttachedSourceState()");
        }
        if (!auxiliaryActive || !auxiliaryCompletionPending) {
            throw new IllegalStateException("auxiliary animation has not completed");
        }
        HeroAnimationHandoffResolver.Result handoff =
                HeroAnimationHandoffResolver.resolve(lives, kInt);
        int previousAnimation = selectedAnimation;
        DemoSpriteAnimationTimeline.State nextTimeline = animation;
        if (handoff.applyHeroAnimation()) {
            nextTimeline = DemoSpriteAnimationTimeline.selectAnimation(
                    metadata, animation, handoff.nextHeroAnimation());
        }
        // Commit only after all potentially failing timeline work succeeds.
        animation = nextTimeline;
        if (handoff.applyHeroAnimation()) selectedAnimation = handoff.nextHeroAnimation();
        auxiliaryActive = false;
        auxiliaryCompletionPending = false;
        auxiliaryAnimatorRequested = false;
        flagsToSet = 0;
        flagsToClear = 0x4000 | 0x0800;
        changeTimer = handoff.applyHeroAnimation()
                && selectedAnimation != previousAnimation
                ? HeroAnimationSelector.ANIMATION_CHANGE_TIMER : 0;
        pendingHandoff = handoff;
        pendingSoundId = handoff.soundId();
        return snapshot();
    }

    private HeroAnimationHandoffResolver.Result pendingHandoff;

    /** Attach the immutable source-backed hero fields used by cInt(). */
    public void attachLegacyState(HeroLegacyState state) {
        if (state == null) throw new IllegalArgumentException("legacy state is required");
        legacyState = state;
    }

    /**
     * Complete auxiliary handoff from the attached source-state projection.
     * The new field state is committed only after animation selection succeeds.
     */
    public Snapshot completeAuxiliaryFromAttachedSourceState() {
        if (!auxiliaryActive || !auxiliaryCompletionPending) {
            throw new IllegalStateException("auxiliary animation has not completed");
        }
        if (legacyState == null) {
            throw new IllegalStateException("legacy hero state is not attached");
        }
        HeroAnimationHandoffResolver.Result handoff =
                HeroAnimationHandoffResolver.resolve(legacyState.lives(), legacyState.kInt());
        HeroLegacyState.AppliedHandoff applied = legacyState.apply(handoff);
        int previousAnimation = selectedAnimation;
        if (handoff.applyHeroAnimation()) {
            animation = DemoSpriteAnimationTimeline.selectAnimation(
                    metadata, animation, handoff.nextHeroAnimation());
            selectedAnimation = handoff.nextHeroAnimation();
        }
        legacyState = applied.state();
        auxiliaryActive = false;
        auxiliaryCompletionPending = false;
        auxiliaryAnimatorRequested = false;
        flagsToSet = 0;
        flagsToClear = 0x4000 | 0x0800;
        changeTimer = handoff.applyHeroAnimation()
                && selectedAnimation != previousAnimation
                ? HeroAnimationSelector.ANIMATION_CHANGE_TIMER : 0;
        pendingHandoff = handoff;
        pendingSoundId = applied.soundId();
        return snapshot();
    }

    /** Sound effect produced by the most recent attached-state handoff, or -1. */
    public int pendingSoundId() { return pendingSoundId; }

    /**
     * Consume the pending sound event exactly once. The event is cleared before
     * returning so a later snapshot/restore cannot replay an already dispatched
     * effect. Playback remains the responsibility of the platform audio layer.
     */
    public int consumePendingSoundId() {
        int soundId = pendingSoundId;
        pendingSoundId = HeroAnimationHandoffResolver.NO_SOUND;
        return soundId;
    }

    /** Current immutable legacy hero-state projection, or null if not attached. */
    public HeroLegacyState legacyState() { return legacyState; }

    /** Effects produced by the most recent source cInt handoff, or null. */
    public HeroAnimationHandoffResolver.Result pendingHandoff() {
        return pendingHandoff;
    }

    /** Compatibility/demo path; production callers should supply the source gate. */
    public Snapshot tick() {
        return tick(true);
    }

    /**
     * Restore a complete immutable animator snapshot. Both hero and auxiliary
     * timelines are validated into local candidates before any session field
     * is changed, so a missing resource or invalid frame cannot half-restore
     * the animation owner.
     */
    public Snapshot restore(Snapshot saved) {
        if (saved == null) throw new IllegalArgumentException("animation snapshot is required");
        if (saved.auxiliaryCompletionPending && !saved.auxiliaryActive) {
            throw new IllegalArgumentException("completed auxiliary state must remain active until handoff");
        }
        DemoSpriteAnimationTimeline.State restoredHero =
                DemoSpriteAnimationTimeline.restoreState(metadata,
                        saved.animation.animationIndex(), saved.animation.frameIndex(),
                        saved.animation.frameTime());
        if (saved.selectedAnimation != restoredHero.animationIndex()) {
            throw new IllegalArgumentException("selected animation does not match hero timeline");
        }
        DemoSpriteAnimationTimeline.State restoredAuxiliary = null;
        if (saved.auxiliaryAnimation != null) {
            if (auxiliaryMetadata == null) {
                throw new IllegalStateException("auxiliary metadata is unavailable for snapshot restore");
            }
            restoredAuxiliary = DemoSpriteAnimationTimeline.restoreState(auxiliaryMetadata,
                    saved.auxiliaryAnimation.animationIndex(),
                    saved.auxiliaryAnimation.frameIndex(),
                    saved.auxiliaryAnimation.frameTime());
        }
        if (saved.auxiliaryActive && restoredAuxiliary == null) {
            throw new IllegalArgumentException("active auxiliary snapshot has no timeline");
        }

        animation = restoredHero;
        selectedAnimation = saved.selectedAnimation;
        auxiliaryAnimatorRequested = saved.auxiliaryAnimatorRequested;
        flagsToSet = saved.flagsToSet;
        changeTimer = saved.changeTimer;
        auxiliaryAnimation = restoredAuxiliary;
        auxiliaryActive = saved.auxiliaryActive;
        auxiliaryCompletionPending = saved.auxiliaryCompletionPending;
        flagsToClear = saved.flagsToClear;
        legacyState = saved.legacyState;
        pendingHandoff = saved.pendingHandoff;
        pendingSoundId = saved.pendingSoundId;
        return snapshot();
    }

    /** Restore a simple hero-only timeline, explicitly discarding auxiliary state. */
    public Snapshot restore(int animationIndex, int frameIndex, int frameTime) {
        DemoSpriteAnimationTimeline.State restored = DemoSpriteAnimationTimeline.restoreState(
                metadata, animationIndex, frameIndex, frameTime);
        animation = restored;
        selectedAnimation = animationIndex;
        auxiliaryAnimatorRequested = false;
        auxiliaryAnimation = null;
        auxiliaryActive = false;
        auxiliaryCompletionPending = false;
        flagsToSet = 0;
        flagsToClear = 0;
        changeTimer = 0;
        pendingHandoff = null;
        pendingSoundId = HeroAnimationHandoffResolver.NO_SOUND;
        return snapshot();
    }

    public Snapshot snapshot() {
        return new Snapshot(animation, selectedAnimation,
                auxiliaryAnimatorRequested, flagsToSet, changeTimer,
                auxiliaryAnimation, auxiliaryActive, auxiliaryCompletionPending,
                flagsToClear, legacyState, pendingHandoff, pendingSoundId);
    }
}
