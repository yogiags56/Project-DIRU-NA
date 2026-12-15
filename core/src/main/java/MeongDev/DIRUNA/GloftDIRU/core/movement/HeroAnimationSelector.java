package MeongDev.DIRUNA.GloftDIRU.core.movement;

/**
 * Pure, source-audited reconstruction of the hero animation selector gVoid(int).
 *
 * Callers evaluate the original environment predicates and provide them here;
 * this class does not inspect or mutate stage state. Animation IDs remain
 * opaque source values until visual fixtures establish their appearance.
 */
public final class HeroAnimationSelector {
    public static final int AUXILIARY_ANIMATOR_FLAG = 0x4000;
    public static final int AUXILIARY_ANIMATION = 0;
    public static final int ANIMATION_CHANGE_TIMER = 70;
    public static final int LOCKED_HERO_ANIMATION = 19;
    public static final int AUXILIARY_ANIMATOR_ACTIVE_FLAG = 0x4000;
    public static final int MOVEMENT_STATE_LOCK_FLAG = 0x0800;

    public static final class Inputs {
        private final int requestedAnimation;
        private final int currentHeroAnimation;
        private final int kInt;
        private final boolean specialEnvironmentOverride;
        private final boolean tileBelowEmptyOrObject14;

        public Inputs(int requestedAnimation, int currentHeroAnimation, int kInt,
                boolean specialEnvironmentOverride, boolean tileBelowEmptyOrObject14) {
            if (requestedAnimation < 0 || currentHeroAnimation < 0) {
                throw new IllegalArgumentException("animation IDs must be non-negative");
            }
            this.requestedAnimation = requestedAnimation;
            this.currentHeroAnimation = currentHeroAnimation;
            this.kInt = kInt;
            this.specialEnvironmentOverride = specialEnvironmentOverride;
            this.tileBelowEmptyOrObject14 = tileBelowEmptyOrObject14;
        }
    }

    public static final class Result {
        private final int selectedAnimation;
        private final boolean applyToHeroAnimator;
        private final boolean animationChanged;
        private final int changeTimer;
        private final boolean startAuxiliaryAnimator;
        private final int auxiliaryAnimation;
        private final int flagsToSet;

        private Result(int selectedAnimation, boolean applyToHeroAnimator,
                boolean animationChanged, int changeTimer,
                boolean startAuxiliaryAnimator, int auxiliaryAnimation, int flagsToSet) {
            this.selectedAnimation = selectedAnimation;
            this.applyToHeroAnimator = applyToHeroAnimator;
            this.animationChanged = animationChanged;
            this.changeTimer = changeTimer;
            this.startAuxiliaryAnimator = startAuxiliaryAnimator;
            this.auxiliaryAnimation = auxiliaryAnimation;
            this.flagsToSet = flagsToSet;
        }

        /** Final numeric source selector value; deliberately not a semantic animation name. */
        public int selectedAnimation() { return selectedAnimation; }
        /** False for source sentinel 1000, which targets the auxiliary animator instead. */
        public boolean applyToHeroAnimator() { return applyToHeroAnimator; }
        public boolean animationChanged() { return animationChanged; }
        /** Returns 70 when the selected value differs from the previous hero animation, else 0. */
        public int changeTimer() { return changeTimer; }
        public boolean startAuxiliaryAnimator() { return startAuxiliaryAnimator; }
        public int auxiliaryAnimation() { return auxiliaryAnimation; }
        /** Bit mask to OR into kInt; this selector does not mutate caller state. */
        public int flagsToSet() { return flagsToSet; }
    }

    private HeroAnimationSelector() { }

    public static Result resolve(Inputs inputs) {
        if (inputs == null) throw new IllegalArgumentException("selector inputs are required");

        // Source gVoid(int) refuses to change the hero animator while any
        // of these three guards is active.
        if (inputs.currentHeroAnimation == LOCKED_HERO_ANIMATION
                || (inputs.kInt & AUXILIARY_ANIMATOR_ACTIVE_FLAG) != 0
                || (inputs.kInt & MOVEMENT_STATE_LOCK_FLAG) != 0) {
            return new Result(inputs.currentHeroAnimation, false, false,
                    0, false, -1, 0);
        }

        int selected = inputs.requestedAnimation;
        if (inputs.specialEnvironmentOverride && hasSpecialOverride(selected)) {
            selected = 36 + (inputs.kInt & 0x7) - 1;
        } else if (inputs.tileBelowEmptyOrObject14) {
            selected = mapBelowTileOverride(selected);
        }

        boolean changed = selected != inputs.currentHeroAnimation;
        if (selected == 1000) {
            return new Result(selected, false, changed,
                    changed ? ANIMATION_CHANGE_TIMER : 0,
                    true, AUXILIARY_ANIMATION, AUXILIARY_ANIMATOR_FLAG);
        }
        return new Result(selected, true, changed,
                changed ? ANIMATION_CHANGE_TIMER : 0, false, -1, 0);
    }

    private static boolean hasSpecialOverride(int animation) {
        return (animation >= 0 && animation <= 9)
                || animation == 11 || (animation >= 24 && animation <= 27);
    }

    private static int mapBelowTileOverride(int animation) {
        switch (animation) {
            case 14: return 28;
            case 16: return 29;
            case 42: return 46;
            case 44: return 45;
            case 1: return 35;
            case 3: return 34;
            case 0: return 0;
            case 2: return 2;
            case 22: return 31;
            case 20: return 30;
            case 23: return 33;
            case 21: return 32;
            default: return animation;
        }
    }
}
