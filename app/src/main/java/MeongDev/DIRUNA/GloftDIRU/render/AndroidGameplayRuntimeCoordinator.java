package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputDispatcher;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameSession;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;
import MeongDev.DIRUNA.GloftDIRU.core.movement.HeroAnimationSession;

import java.util.List;

/**
 * Coordinates one deterministic GameSession update, one hero-animation tick,
 * and publication of the resulting immutable snapshots.
 *
 * The caller still owns animation selection, source-specific cadence decisions,
 * collision policy, stage geometry, camera tracking, and non-hero scene layers.
 */
public final class AndroidGameplayRuntimeCoordinator {
    public static final class Update {
        private final GameSession.TickResult simulation;
        private final GameplayRenderSnapshot gameplay;
        private final HeroAnimationSession.Snapshot heroAnimation;
        private final AndroidGameplaySceneFrame frame;

        private Update(GameSession.TickResult simulation, GameplayRenderSnapshot gameplay,
                HeroAnimationSession.Snapshot heroAnimation, AndroidGameplaySceneFrame frame) {
            this.simulation=simulation;
            this.gameplay=gameplay;
            this.heroAnimation=heroAnimation;
            this.frame=frame;
        }
        public GameSession.TickResult simulation(){return simulation;}
        public GameplayRenderSnapshot gameplay(){return gameplay;}
        public HeroAnimationSession.Snapshot heroAnimation(){return heroAnimation;}
        public AndroidGameplaySceneFrame frame(){return frame;}
    }

    private final GameSession gameSession;
    private final HeroAnimationSession heroAnimationSession;
    private final AndroidGameplayScenePublisher publisher;
    private final Thread ownerThread;
    private boolean closed;

    public AndroidGameplayRuntimeCoordinator(GameSession gameSession,
            HeroAnimationSession heroAnimationSession,
            AndroidGameplayScenePublisher publisher) {
        if(gameSession==null||heroAnimationSession==null||publisher==null)
            throw new IllegalArgumentException("game session, hero animation session and publisher are required");
        this.gameSession=gameSession;
        this.heroAnimationSession=heroAnimationSession;
        this.publisher=publisher;
        this.ownerThread=Thread.currentThread();
    }

    /**
     * Advance simulation once and advance the hero timeline only when the
     * source YVoid state-machine gate permits it, then publish the matching tick. Geometry and scene layers remain explicit
     * inputs until their source/runtime providers are implemented.
     */
    public synchronized Update tickAndPublish(
            String stageContextId,
            int heldKeyMask,
            LegacyInputDispatcher.Context inputContext,
            DemoSpriteResource heroResource,
            int stageOriginPixelX,int stageOriginPixelY,
            int tileWidthPixels,int tileHeightPixels,
            int moduleIndexWhenNotAnimating,int compositeFrameIndexWhenNotAnimating,
            int[] parentX,int[] parentY,int heroFlags,
            List<DemoSpriteAnimatorDrawPlan> worldSpritesBeforeHero,
            List<DemoSpriteAnimatorDrawPlan> foregroundSpritesAfterHero,
            List<DemoTextureDrawPlan> texturePlans,
            float cameraX,float cameraY,
            boolean heroAnimationTickEligible) {
        assertOwnerThread();
        if(closed)throw new IllegalStateException("closed gameplay runtime cannot advance");
        if(heroResource==null)throw new IllegalArgumentException("hero resource is required");
        GameSession.TickResult simulation=gameSession.tick(heldKeyMask,inputContext);
        GameplayRenderSnapshot gameplay=gameSession.renderSnapshot();
        HeroAnimationSession.Snapshot animation=heroAnimationSession.tick(
                heroAnimationTickEligible && !gameSession.isPaused());
        AndroidGameplaySceneFrame frame=publisher.publishWithHero(
                stageContextId,gameplay,animation,heroResource,
                stageOriginPixelX,stageOriginPixelY,tileWidthPixels,tileHeightPixels,
                moduleIndexWhenNotAnimating,compositeFrameIndexWhenNotAnimating,
                parentX,parentY,heroFlags,worldSpritesBeforeHero,
                foregroundSpritesAfterHero,texturePlans,cameraX,cameraY);
        if(frame.simulationTick()!=gameplay.simulationTick())
            throw new IllegalStateException("published frame tick does not match gameplay snapshot");
        return new Update(simulation,gameplay,animation,frame);
    }

    /** Pause simulation and suppress hero animator ticks until resumed. */
    public synchronized void pause() {
        assertOwnerThread();
        if(closed)return;
        gameSession.pause();
    }

    /** Resume from the retained simulation and animator state. */
    public synchronized void resume() {
        assertOwnerThread();
        if(closed)throw new IllegalStateException("closed gameplay runtime cannot resume");
        gameSession.resume();
    }

    /** Permanently release stage-scoped scene resources and stop future updates. */
    public synchronized void close() {
        assertOwnerThread();
        if(closed)return;
        // Mark terminal before releasing resources so reentrant callers cannot
        // start another simulation update while teardown is in progress.
        closed=true;
        gameSession.pause();
        publisher.close();
    }

    public synchronized boolean isClosed() {
        assertOwnerThread();
        return closed;
    }

    private void assertOwnerThread(){
        if(Thread.currentThread()!=ownerThread)
            throw new IllegalStateException("runtime coordinator may only be used by its owner thread");
    }
}
