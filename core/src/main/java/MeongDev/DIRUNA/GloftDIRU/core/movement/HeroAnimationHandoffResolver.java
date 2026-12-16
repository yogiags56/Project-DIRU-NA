package MeongDev.DIRUNA.GloftDIRU.core.movement;

/**
 * Pure reconstruction of the no-argument legacy cInt() handoff helper.
 *
 * It resolves the hero animation requested after the auxiliary animator ends.
 * Sound playback and legacy timers are returned as effects; this class has no
 * audio, clock, or mutable gameplay-state dependency.
 */
public final class HeroAnimationHandoffResolver {
    public static final int NO_SOUND = -1;
    public static final int LIFE_DEPLETED_SOUND = 2;
    public static final int LIFE_DEPLETED_ANIMATION = 12;
    public static final int LIFE_DEPLETED_TIMER = 80;
    public static final int RETURN_TIMER = 40;
    public static final int DIRECTION_MASK = 0x7;
    public static final int CLEAR_MOVEMENT_FLAGS_MASK = 0x70;

    public static final class Result {
        private final int nextHeroAnimation;
        private final boolean applyHeroAnimation;
        private final int kIntAfter;
        private final int lByteAfter;
        private final int soundId;
        private final int aWIntOverride;
        private final int bLongOverride;

        private Result(int nextHeroAnimation, boolean applyHeroAnimation,
                int kIntAfter, int lByteAfter, int soundId,
                int aWIntOverride, int bLongOverride) {
            this.nextHeroAnimation = nextHeroAnimation;
            this.applyHeroAnimation = applyHeroAnimation;
            this.kIntAfter = kIntAfter;
            this.lByteAfter = lByteAfter;
            this.soundId = soundId;
            this.aWIntOverride = aWIntOverride;
            this.bLongOverride = bLongOverride;
        }

        /** -1 means the source does not call gVoid() for this handoff. */
        public int nextHeroAnimation() { return nextHeroAnimation; }
        public boolean applyHeroAnimation() { return applyHeroAnimation; }
        public int kIntAfter() { return kIntAfter; }
        public int lByteAfter() { return lByteAfter; }
        /** -1 means no sound side effect. */
        public int soundId() { return soundId; }
        /** -1 means aWInt is unchanged. */
        public int aWIntOverride() { return aWIntOverride; }
        /** -1 means bLong is unchanged. */
        public int bLongOverride() { return bLongOverride; }
    }

    private HeroAnimationHandoffResolver() { }

    /**
     * Source cInt(): when lives are depleted, choose animation 12, play sound
     * 2 and set aWInt=80. Otherwise choose direction-1, clear kInt mask 0x70,
     * and set bLong=40. A computed animation -1 is a no-animation sentinel:
     * YVoid() skips gVoid() when its next-animation value is -1. Both
     * branches reset lByte to zero.
     */
    public static Result resolve(int lives, int kInt) {
        if (lives <= 0) {
            return new Result(LIFE_DEPLETED_ANIMATION, true, kInt, 0,
                    LIFE_DEPLETED_SOUND, LIFE_DEPLETED_TIMER, -1);
        }
        int animation = (kInt & DIRECTION_MASK) - 1;
        return new Result(animation, animation != -1,
                kInt & ~CLEAR_MOVEMENT_FLAGS_MASK, 0,
                NO_SOUND, -1, RETURN_TIMER);
    }
}
