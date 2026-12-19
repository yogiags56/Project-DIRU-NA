package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureSceneBridge;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;
import MeongDev.DIRUNA.GloftDIRU.core.movement.HeroAnimationSession;

import java.util.List;

/**
 * Owns publication and texture-context cleanup for one Android gameplay scene.
 *
 * The gameplay loop supplies immutable snapshots and already-resolved draw
 * plans. This class atomically replaces the visible frame and releases the
 * previous stage's decoded texture registry entries on stage changes.
 */
public final class AndroidGameplayScenePublisher implements AutoCloseable {
    private final AndroidGameplaySceneView sceneView;
    private final DemoTextureSceneBridge textureBridge;
    private String activeStageContextId;
    private boolean closed;

    public AndroidGameplayScenePublisher(AndroidGameplaySceneView sceneView,
            DemoTextureSceneBridge textureBridge) {
        if (sceneView == null || textureBridge == null) {
            throw new IllegalArgumentException("scene view and texture bridge are required");
        }
        this.sceneView = sceneView;
        this.textureBridge = textureBridge;
    }

    public synchronized AndroidGameplaySceneFrame publish(
            String stageContextId,
            GameplayRenderSnapshot gameplay,
            DemoSpriteAnimatorDrawPlan heroPlan,
            List<DemoSpriteAnimatorDrawPlan> worldSpritesBeforeHero,
            List<DemoSpriteAnimatorDrawPlan> foregroundSpritesAfterHero,
            List<DemoTextureDrawPlan> texturePlans,
            float cameraX, float cameraY) {
        assertOpen();
        if (stageContextId == null || stageContextId.trim().isEmpty()) {
            throw new IllegalArgumentException("stage context ID is required");
        }

        // Build first: invalid input must not destroy the currently visible stage.
        AndroidGameplaySceneFrame next = AndroidGameplaySceneFrameFactory.create(
                gameplay, heroPlan, worldSpritesBeforeHero,
                foregroundSpritesAfterHero, texturePlans, cameraX, cameraY);
        return publishFrame(stageContextId, next);
    }

    /**
     * Resolve the hero from the supplied gameplay and animation snapshots, then
     * publish it through the same stage-aware lifecycle path.
     *
     * Geometry remains explicit: this method never guesses retail tile size,
     * stage origin, hierarchy offsets, or source sprite flags.
     */
    public synchronized AndroidGameplaySceneFrame publishWithHero(
            String stageContextId,
            GameplayRenderSnapshot gameplay,
            HeroAnimationSession.Snapshot heroAnimation,
            DemoSpriteResource heroResource,
            int stageOriginPixelX, int stageOriginPixelY,
            int tileWidthPixels, int tileHeightPixels,
            int moduleIndexWhenNotAnimating,
            int compositeFrameIndexWhenNotAnimating,
            int[] parentX, int[] parentY, int heroFlags,
            List<DemoSpriteAnimatorDrawPlan> worldSpritesBeforeHero,
            List<DemoSpriteAnimatorDrawPlan> foregroundSpritesAfterHero,
            List<DemoTextureDrawPlan> texturePlans,
            float cameraX, float cameraY) {
        assertOpen();
        if (stageContextId == null || stageContextId.trim().isEmpty()) {
            throw new IllegalArgumentException("stage context ID is required");
        }
        AndroidGameplaySceneFrame next = AndroidGameplaySceneFrameFactory.createWithHero(
                gameplay, heroAnimation, heroResource,
                stageOriginPixelX, stageOriginPixelY, tileWidthPixels, tileHeightPixels,
                moduleIndexWhenNotAnimating, compositeFrameIndexWhenNotAnimating,
                parentX, parentY, heroFlags,
                worldSpritesBeforeHero, foregroundSpritesAfterHero, texturePlans,
                cameraX, cameraY);
        return publishFrame(stageContextId, next);
    }

    private AndroidGameplaySceneFrame publishFrame(
            String stageContextId, AndroidGameplaySceneFrame next) {
        if (activeStageContextId != null
                && !activeStageContextId.equals(stageContextId)) {
            String previous = activeStageContextId;
            sceneView.clearScene();
            textureBridge.releaseContext(previous);
        }
        sceneView.submitFrame(next);
        activeStageContextId = stageContextId;
        return next;
    }

    /** Clear the visible frame and release every texture owned by the active stage. */
    public synchronized int endStage() {
        sceneView.clearScene();
        if (activeStageContextId == null) return 0;
        String previous = activeStageContextId;
        activeStageContextId = null;
        return textureBridge.releaseContext(previous);
    }

    public synchronized String activeStageContextId() {
        return activeStageContextId;
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    @Override public synchronized void close() {
        if (closed) return;
        // Make teardown terminal before releasing stage-owned resources.
        closed = true;
        endStage();
    }

    private void assertOpen() {
        if (closed) throw new IllegalStateException("closed scene publisher cannot publish");
    }
}
