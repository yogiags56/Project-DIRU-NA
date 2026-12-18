package MeongDev.DIRUNA.GloftDIRU.core.movement;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorFrameResolver;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorTransform;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;

/**
 * Builds the hero's renderer-neutral draw plan from one gameplay projection
 * and one animation snapshot. Grid-to-pixel scale is explicit configuration:
 * this adapter does not guess retail tile dimensions or stage origin.
 *
 * Ordinary movement uses the existing 18 -> 12 -> 6 -> 0 progress clock.
 * The visual offset is a deterministic integer fraction of one configured
 * tile displacement; special/scripted movement must supply a different
 * projection path rather than being silently treated as ordinary movement.
 */
public final class HeroSceneDrawPlanFactory {
    private HeroSceneDrawPlanFactory() { }

    public static DemoSpriteAnimatorDrawPlan resolve(
            GameplayRenderSnapshot gameplay,
            HeroAnimationSession.Snapshot hero,
            DemoSpriteResource resource,
            int stageOriginPixelX, int stageOriginPixelY,
            int tileWidthPixels, int tileHeightPixels,
            int moduleIndexWhenNotAnimating,
            int compositeFrameIndexWhenNotAnimating,
            int[] parentX, int[] parentY, int flags) {
        if (gameplay == null || hero == null || resource == null) {
            throw new IllegalArgumentException("gameplay, hero animation and sprite resource are required");
        }
        if (tileWidthPixels <= 0 || tileHeightPixels <= 0) {
            throw new IllegalArgumentException("tile pixel dimensions must be positive");
        }

        PlayerMotionState player = gameplay.player();
        long x = (long) stageOriginPixelX + (long) player.tileX() * tileWidthPixels;
        long y = (long) stageOriginPixelY + (long) player.tileY() * tileHeightPixels;

        int direction = player.activeDirection();
        int progress = player.interpolationProgress();
        if (direction == 0) {
            if (progress != 0) throw new IllegalArgumentException("inactive player cannot have movement progress");
        } else {
            int elapsed = OrdinaryMovementInterpolation.INITIAL_PROGRESS - progress;
            long dx = ((long) tileWidthPixels * elapsed) / OrdinaryMovementInterpolation.INITIAL_PROGRESS;
            long dy = ((long) tileHeightPixels * elapsed) / OrdinaryMovementInterpolation.INITIAL_PROGRESS;
            switch (direction) {
                case 1: y -= dy; break; // UP
                case 2: x += dx; break; // RIGHT
                case 3: y += dy; break; // DOWN
                case 4: x -= dx; break; // LEFT
                default: throw new IllegalArgumentException("unsupported ordinary movement direction");
            }
        }
        if (x < Integer.MIN_VALUE || x > Integer.MAX_VALUE
                || y < Integer.MIN_VALUE || y > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("hero pixel position exceeds integer range");
        }

        DemoSpriteAnimatorTransform.Position local =
                DemoSpriteAnimatorTransform.initial((int) x, (int) y);
        return DemoSpriteAnimatorFrameResolver.resolvePlan(true, hero.animation(),
                moduleIndexWhenNotAnimating, compositeFrameIndexWhenNotAnimating,
                local, parentX, parentY, flags, resource);
    }
}
