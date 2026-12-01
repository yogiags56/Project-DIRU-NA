package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Deterministic reproduction of b_SpriteAnimator's animation clock.
 * One call to tick() represents exactly one legacy animator tick; this class
 * deliberately does not introduce wall-clock timing or rendering behavior.
 */
public final class DemoSpriteAnimationTimeline {
    public static final class State {
        private final int animationIndex;
        private final int frameIndex;
        private final int frameTime;

        private State(int animationIndex,int frameIndex,int frameTime) {
            this.animationIndex=animationIndex;
            this.frameIndex=frameIndex;
            this.frameTime=frameTime;
        }
        public int animationIndex(){return animationIndex;}
        public int frameIndex(){return frameIndex;}
        public int frameTime(){return frameTime;}
    }

    public static final class Tick {
        private final State state;
        private final boolean advanced;
        private final boolean looped;
        private Tick(State state,boolean advanced,boolean looped) {
            this.state=state;this.advanced=advanced;this.looped=looped;
        }
        public State state(){return state;}
        public boolean advanced(){return advanced;}
        public boolean looped(){return looped;}
        /** b_SpriteAnimator clears accumulated frame offsets only on wraparound. */
        public boolean resetFrameOffsets(){return looped;}
    }

    private DemoSpriteAnimationTimeline(){}

    public static State initialState(DemoSpriteMetadataReader metadata,int animationIndex) {
        requireAnimation(metadata,animationIndex);
        if(metadata.animationFrameCountForAnimation(animationIndex)==0)
            throw new IllegalArgumentException("animation must contain at least one frame");
        return new State(animationIndex,0,0);
    }

    /**
     * Reconstitute a legacy animator state, including negative crtTime values
     * used by callers to pause animation. Values are intentionally not clamped:
     * the original animator stores crtTime as a signed int.
     */
    public static State restoreState(DemoSpriteMetadataReader metadata,int animationIndex,
            int frameIndex,int frameTime) {
        requireAnimation(metadata,animationIndex);
        int count=metadata.animationFrameCountForAnimation(animationIndex);
        if(frameIndex<0||frameIndex>=count)
            throw new IndexOutOfBoundsException("animation frame index "+frameIndex);
        return new State(animationIndex,frameIndex,frameTime);
    }

    /**
     * Mirrors setAnimation(): selecting the current animation is a no-op;
     * changing it resets local frame, elapsed frame time and accumulated offsets.
     */
    public static State selectAnimation(DemoSpriteMetadataReader metadata,State current,
            int requestedAnimationIndex) {
        if(current==null)throw new IllegalArgumentException("current animation state is required");
        requireAnimation(metadata,requestedAnimationIndex);
        if(current.animationIndex==requestedAnimationIndex)return current;
        if(metadata.animationFrameCountForAnimation(requestedAnimationIndex)==0)
            throw new IllegalArgumentException("animation must contain at least one frame");
        return new State(requestedAnimationIndex,0,0);
    }

    /** Advance exactly one source animator tick. Negative frame time is paused. */
    public static Tick tick(DemoSpriteMetadataReader metadata,State current) {
        validateState(metadata,current);
        if(current.frameTime<0)return new Tick(current,false,false);
        int duration=duration(metadata,current);
        if(duration==0)return new Tick(current,false,false);
        int nextTime=current.frameTime+1;
        if(duration>nextTime)
            return new Tick(new State(current.animationIndex,current.frameIndex,nextTime),false,false);
        int count=metadata.animationFrameCountForAnimation(current.animationIndex);
        int nextFrame=current.frameIndex+1;
        boolean looped=nextFrame>=count;
        if(looped)nextFrame=0;
        return new Tick(new State(current.animationIndex,nextFrame,0),true,looped);
    }

    /** Exact b_SpriteAnimator.animationEnded() predicate for the current state. */
    public static boolean animationEnded(DemoSpriteMetadataReader metadata,State current) {
        validateState(metadata,current);
        int count=metadata.animationFrameCountForAnimation(current.animationIndex);
        if(current.frameIndex!=count-1)return false;
        int duration=duration(metadata,current);
        return duration==0||current.frameTime==duration-1;
    }

    private static int duration(DemoSpriteMetadataReader metadata,State state) {
        int record=metadata.animationFirstFrameIndex(state.animationIndex)+state.frameIndex;
        return metadata.animationFrameDuration(record);
    }

    private static void validateState(DemoSpriteMetadataReader metadata,State state) {
        if(state==null)throw new IllegalArgumentException("animation state is required");
        requireAnimation(metadata,state.animationIndex);
        int count=metadata.animationFrameCountForAnimation(state.animationIndex);
        if(state.frameIndex<0||state.frameIndex>=count)
            throw new IndexOutOfBoundsException("animation frame index "+state.frameIndex);
    }

    private static void requireAnimation(DemoSpriteMetadataReader metadata,int animationIndex) {
        if(metadata==null)throw new IllegalArgumentException("sprite metadata is required");
        if(animationIndex<0||animationIndex>=metadata.animationCount())
            throw new IndexOutOfBoundsException("animation index "+animationIndex);
    }
}
