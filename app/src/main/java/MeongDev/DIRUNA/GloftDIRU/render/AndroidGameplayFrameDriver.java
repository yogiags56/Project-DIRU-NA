package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputDispatcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Supplies one explicit, immutable set of gameplay inputs to the runtime
 * coordinator for each Choreographer frame. It deliberately does not invent
 * stage geometry, camera values, source cadence or resource selection.
 */
public final class AndroidGameplayFrameDriver
        implements AndroidGameLoop.FrameListener,
        AndroidGameplayLifecycleOwner.RuntimeLifecycle {

    public interface FrameInputProvider {
        /** Return null to skip this display frame without advancing simulation. */
        FrameInput provide(long frameTimeNanos);
    }

    public static final class FrameInput {
        final String stageContextId;
        final int heldKeyMask;
        final LegacyInputDispatcher.Context inputContext;
        final DemoSpriteResource heroResource;
        final int stageOriginPixelX, stageOriginPixelY;
        final int tileWidthPixels, tileHeightPixels;
        final int moduleIndexWhenNotAnimating, compositeFrameIndexWhenNotAnimating;
        final int[] parentX, parentY;
        final int heroFlags;
        final List<DemoSpriteAnimatorDrawPlan> worldSpritesBeforeHero;
        final List<DemoSpriteAnimatorDrawPlan> foregroundSpritesAfterHero;
        final List<DemoTextureDrawPlan> texturePlans;
        final float cameraX, cameraY;
        final boolean heroAnimationTickEligible;

        public FrameInput(String stageContextId, int heldKeyMask,
                LegacyInputDispatcher.Context inputContext, DemoSpriteResource heroResource,
                int stageOriginPixelX, int stageOriginPixelY,
                int tileWidthPixels, int tileHeightPixels,
                int moduleIndexWhenNotAnimating, int compositeFrameIndexWhenNotAnimating,
                int[] parentX, int[] parentY, int heroFlags,
                List<DemoSpriteAnimatorDrawPlan> worldSpritesBeforeHero,
                List<DemoSpriteAnimatorDrawPlan> foregroundSpritesAfterHero,
                List<DemoTextureDrawPlan> texturePlans,
                float cameraX, float cameraY, boolean heroAnimationTickEligible) {
            if (stageContextId == null || stageContextId.trim().isEmpty()
                    || inputContext == null || heroResource == null
                    || parentX == null || parentY == null
                    || worldSpritesBeforeHero == null || foregroundSpritesAfterHero == null
                    || texturePlans == null) {
                throw new IllegalArgumentException("frame input contains a missing required value");
            }
            if (tileWidthPixels <= 0 || tileHeightPixels <= 0) {
                throw new IllegalArgumentException("tile dimensions must be positive");
            }
            this.stageContextId = stageContextId;
            this.heldKeyMask = heldKeyMask;
            this.inputContext = inputContext;
            this.heroResource = heroResource;
            this.stageOriginPixelX = stageOriginPixelX;
            this.stageOriginPixelY = stageOriginPixelY;
            this.tileWidthPixels = tileWidthPixels;
            this.tileHeightPixels = tileHeightPixels;
            this.moduleIndexWhenNotAnimating = moduleIndexWhenNotAnimating;
            this.compositeFrameIndexWhenNotAnimating = compositeFrameIndexWhenNotAnimating;
            this.parentX = parentX.clone();
            this.parentY = parentY.clone();
            this.heroFlags = heroFlags;
            this.worldSpritesBeforeHero = Collections.unmodifiableList(
                    new ArrayList<>(worldSpritesBeforeHero));
            this.foregroundSpritesAfterHero = Collections.unmodifiableList(
                    new ArrayList<>(foregroundSpritesAfterHero));
            this.texturePlans = Collections.unmodifiableList(new ArrayList<>(texturePlans));
            this.cameraX = cameraX;
            this.cameraY = cameraY;
            this.heroAnimationTickEligible = heroAnimationTickEligible;
        }
    }

    private final AndroidGameplayRuntimeCoordinator coordinator;
    private final FrameInputProvider inputProvider;
    private final Thread ownerThread;
    private boolean paused;
    private boolean closed;
    private boolean frameInProgress;
    private AndroidGameplayRuntimeCoordinator.Update lastUpdate;

    public AndroidGameplayFrameDriver(AndroidGameplayRuntimeCoordinator coordinator,
            FrameInputProvider inputProvider) {
        if (coordinator == null || inputProvider == null) {
            throw new IllegalArgumentException("coordinator and frame input provider are required");
        }
        this.coordinator = coordinator;
        this.inputProvider = inputProvider;
        this.ownerThread = Thread.currentThread();
    }

    @Override public void onFrame(long frameTimeNanos) {
        assertOwnerThread();
        if (closed || paused) return;
        if (frameInProgress) {
            throw new IllegalStateException("reentrant gameplay frame callback");
        }
        frameInProgress = true;
        try {
            FrameInput input = inputProvider.provide(frameTimeNanos);
            // The provider may synchronously trigger a lifecycle transition.
            // Never advance gameplay after pause/close has occurred.
            if (closed || paused || input == null) return;
            lastUpdate = coordinator.tickAndPublish(
                    input.stageContextId, input.heldKeyMask, input.inputContext, input.heroResource,
                    input.stageOriginPixelX, input.stageOriginPixelY,
                    input.tileWidthPixels, input.tileHeightPixels,
                    input.moduleIndexWhenNotAnimating, input.compositeFrameIndexWhenNotAnimating,
                    input.parentX, input.parentY, input.heroFlags,
                    input.worldSpritesBeforeHero, input.foregroundSpritesAfterHero,
                    input.texturePlans, input.cameraX, input.cameraY,
                    input.heroAnimationTickEligible);
        } finally {
            frameInProgress = false;
        }
    }

    @Override public void pause() {
        assertOwnerThread();
        if (closed || paused) return;
        paused = true;
        coordinator.pause();
    }

    @Override public void resume() {
        assertOwnerThread();
        if (closed) throw new IllegalStateException("closed frame driver cannot resume");
        if (paused) {
            coordinator.resume();
            paused = false;
        }
    }

    @Override public void close() {
        assertOwnerThread();
        if (closed) return;
        paused = true;
        closed = true;
        coordinator.close();
    }

    public AndroidGameplayRuntimeCoordinator.Update lastUpdate() {
        assertOwnerThread();
        return lastUpdate;
    }

    public boolean isPaused() {
        assertOwnerThread();
        return paused;
    }

    public boolean isClosed() {
        assertOwnerThread();
        return closed;
    }

    private void assertOwnerThread() {
        if (Thread.currentThread() != ownerThread) {
            throw new IllegalStateException("frame driver may only be used by its owner thread");
        }
    }
}
