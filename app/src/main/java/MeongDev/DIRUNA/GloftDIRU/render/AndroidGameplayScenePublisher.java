package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureSceneBridge;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;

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
        if (stageContextId == null || stageContextId.trim().isEmpty()) {
            throw new IllegalArgumentException("stage context ID is required");
        }

        // Build first: invalid input must not destroy the currently visible stage.
        AndroidGameplaySceneFrame next = AndroidGameplaySceneFrameFactory.create(
                gameplay, heroPlan, worldSpritesBeforeHero,
                foregroundSpritesAfterHero, texturePlans, cameraX, cameraY);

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

    @Override public void close() {
        endStage();
    }
}
