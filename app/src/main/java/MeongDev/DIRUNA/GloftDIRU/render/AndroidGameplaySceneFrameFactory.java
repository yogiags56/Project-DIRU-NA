package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.movement.GameplayRenderSnapshot;
import MeongDev.DIRUNA.GloftDIRU.core.movement.HeroAnimationSession;
import MeongDev.DIRUNA.GloftDIRU.core.movement.HeroSceneDrawPlanFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Publishes one immutable gameplay projection as an Android scene frame.
 *
 * Texture plans are rendered first by AndroidGameplaySceneView. Sprite plans
 * are then ordered as world sprites behind the hero, hero, and foreground
 * sprites in front of the hero. The caller remains responsible for supplying
 * source-correct world ordering and verified stage geometry.
 */
public final class AndroidGameplaySceneFrameFactory {
    private AndroidGameplaySceneFrameFactory() { }

    public static AndroidGameplaySceneFrame create(
            GameplayRenderSnapshot gameplay,
            DemoSpriteAnimatorDrawPlan heroPlan,
            List<DemoSpriteAnimatorDrawPlan> worldSpritesBeforeHero,
            List<DemoSpriteAnimatorDrawPlan> foregroundSpritesAfterHero,
            List<DemoTextureDrawPlan> texturePlans,
            float cameraX, float cameraY) {
        if (gameplay == null || heroPlan == null
                || worldSpritesBeforeHero == null
                || foregroundSpritesAfterHero == null || texturePlans == null) {
            throw new IllegalArgumentException("gameplay, hero plan and scene layer lists are required");
        }
        List<DemoSpriteAnimatorDrawPlan> ordered =
                new ArrayList<DemoSpriteAnimatorDrawPlan>(
                        worldSpritesBeforeHero.size() + 1 + foregroundSpritesAfterHero.size());
        appendValidated(ordered, worldSpritesBeforeHero, "world sprite");
        ordered.add(heroPlan);
        appendValidated(ordered, foregroundSpritesAfterHero, "foreground sprite");

        DemoGameplayRenderFrame renderFrame =
                new DemoGameplayRenderFrame(gameplay.simulationTick(), ordered);
        return new AndroidGameplaySceneFrame(renderFrame, cameraX, cameraY, texturePlans);
    }

    /** Resolve the hero from the same gameplay/animation snapshot used for the published frame. */
    public static AndroidGameplaySceneFrame createWithHero(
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
        if (gameplay == null || heroAnimation == null || heroResource == null) {
            throw new IllegalArgumentException("gameplay, hero animation and resource are required");
        }
        DemoSpriteAnimatorDrawPlan heroPlan = HeroSceneDrawPlanFactory.resolve(
                gameplay, heroAnimation, heroResource,
                stageOriginPixelX, stageOriginPixelY, tileWidthPixels, tileHeightPixels,
                moduleIndexWhenNotAnimating, compositeFrameIndexWhenNotAnimating,
                parentX, parentY, heroFlags);
        return create(gameplay, heroPlan, worldSpritesBeforeHero,
                foregroundSpritesAfterHero, texturePlans, cameraX, cameraY);
    }

    private static void appendValidated(List<DemoSpriteAnimatorDrawPlan> target,
            List<DemoSpriteAnimatorDrawPlan> source, String label) {
        for (int i = 0; i < source.size(); i++) {
            DemoSpriteAnimatorDrawPlan plan = source.get(i);
            if (plan == null) {
                throw new IllegalArgumentException(label + " plan at index " + i + " is null");
            }
            target.add(plan);
        }
    }
}
