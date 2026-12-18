package MeongDev.DIRUNA.GloftDIRU.core.movement;

/**
 * Immutable, platform-neutral subset of legacy player fields required by the
 * auxiliary-animation cInt() handoff. This is deliberately not the complete
 * player state or a replacement for GameSession.
 */
public final class HeroLegacyState {
    private final int lives;
    private final int kInt;
    private final int lByte;
    private final int heroAnimation;
    private final int aWInt;
    private final long bLong;

    public HeroLegacyState(int lives, int kInt, int lByte, int heroAnimation,
            int aWInt, long bLong) {
        this.lives = lives;
        this.kInt = kInt;
        this.lByte = lByte;
        this.heroAnimation = heroAnimation;
        this.aWInt = aWInt;
        this.bLong = bLong;
    }

    public int lives() { return lives; }
    public int kInt() { return kInt; }
    public int lByte() { return lByte; }
    public int heroAnimation() { return heroAnimation; }
    public int aWInt() { return aWInt; }
    public long bLong() { return bLong; }

    /**
     * Atomically applies the state fields returned by the source cInt()
     * resolver. Audio remains an effect returned separately to the caller.
     */
    public AppliedHandoff apply(HeroAnimationHandoffResolver.Result result) {
        if (result == null) throw new IllegalArgumentException("handoff result is required");
        int nextAnimation = result.applyHeroAnimation()
                ? result.nextHeroAnimation() : heroAnimation;
        int nextAw = result.aWIntOverride() >= 0
                ? result.aWIntOverride() : aWInt;
        long nextBLong = result.bLongOverride() >= 0
                ? result.bLongOverride() : bLong;
        HeroLegacyState next = new HeroLegacyState(lives,
                result.kIntAfter(), result.lByteAfter(),
                nextAnimation, nextAw, nextBLong);
        return new AppliedHandoff(next, result.soundId());
    }

    public static final class AppliedHandoff {
        private final HeroLegacyState state;
        private final int soundId;
        private AppliedHandoff(HeroLegacyState state, int soundId) {
            this.state = state;
            this.soundId = soundId;
        }
        public HeroLegacyState state() { return state; }
        /** -1 means the source handoff does not request sound playback. */
        public int soundId() { return soundId; }
    }
}
