package MeongDev.DIRUNA.GloftDIRU.core.stage;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoParseException;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawCommand;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteLoadedResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceRegistry;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorTransform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bridges the audited stage foreground projection to immutable draw plans.
 * This deliberately renders only source-mapped foreground branches.
 */
public final class StageForegroundRenderBridge {
    public static final class BuiltFrame {
        private final DemoGameplayRenderFrame frame;
        private final int unsupportedForegroundCells;
        private final int suppressedDoorCells;
        private final int emptyCells;

        private BuiltFrame(DemoGameplayRenderFrame frame,
                StageForegroundRenderResolver.Result resolved) {
            this.frame = frame;
            this.unsupportedForegroundCells = resolved.unsupportedForegroundCells();
            this.suppressedDoorCells = resolved.suppressedDoorCells();
            this.emptyCells = resolved.emptyCells();
        }

        public DemoGameplayRenderFrame frame() { return frame; }
        public int drawPlanCount() { return frame.drawPlanCount(); }
        public int unsupportedForegroundCells() { return unsupportedForegroundCells; }
        public int suppressedDoorCells() { return suppressedDoorCells; }
        public int emptyCells() { return emptyCells; }
    }

    private StageForegroundRenderBridge() { }

    /**
     * Resolves all supported cells in row-major painter order. Missing resource
     * slots or invalid frame/animation references fail closed before a frame is
     * published. The registry is read through one immutable snapshot.
     */
    public static BuiltFrame build(LegacyStagePreprocessingResult preprocessing,
            int worldIndex, int stageIndex, String resourceContext,
            DemoSpriteResourceRegistry registry, long simulationTick) {
        if (preprocessing == null || registry == null
                || resourceContext == null || resourceContext.trim().isEmpty()
                || simulationTick < 0) {
            throw new IllegalArgumentException(
                    "stage, resource context, registry and non-negative tick are required");
        }

        StageForegroundRenderResolver.Result resolved =
                StageForegroundRenderResolver.resolve(preprocessing, worldIndex, stageIndex);
        DemoSpriteResourceRegistry.Snapshot snapshot = registry.snapshotState();
        Map<String, DemoSpriteLoadedResource> resources = snapshot.resources();
        Map<Integer, DemoSpriteLoadedResource> resourcesBySlot =
                new HashMap<Integer, DemoSpriteLoadedResource>();
        Map<Integer, DemoSpriteModuleImage[]> imagesBySlot =
                new HashMap<Integer, DemoSpriteModuleImage[]>();

        List<DemoSpriteAnimatorDrawPlan> plans =
                new ArrayList<DemoSpriteAnimatorDrawPlan>(resolved.drawCount());
        int[] noParents = new int[0];

        for (StageForegroundRenderResolver.CellDraw cell : resolved.draws()) {
            int slot = cell.spriteSlot();
            DemoSpriteLoadedResource resource = resourcesBySlot.get(slot);
            if (resource == null) {
                resource = findResource(resources, resourceContext, slot);
                resourcesBySlot.put(slot, resource);
                imagesBySlot.put(slot, resource.copyModuleImages());
            }

            DemoSpriteAnimatorTransform.WorldPosition position =
                    DemoSpriteAnimatorTransform.worldPosition(
                            DemoSpriteAnimatorTransform.initial(cell.pixelX(), cell.pixelY()),
                            noParents, noParents);

            DemoSpriteAnimatorDrawCommand command;
            if (cell.kind() == StageForegroundRenderResolver.DrawKind.FRAME) {
                command = DemoSpriteAnimatorDrawCommand.resolve(true, -1, -1,
                        cell.frameIndex(), position, 0);
            } else {
                command = DemoSpriteAnimatorDrawCommand.resolve(true, 0,
                        cell.animationIndex(), cell.frameIndex(), position, 0);
            }

            plans.add(DemoSpriteAnimatorDrawPlan.resolve(
                    command, resource.metadata(), imagesBySlot.get(slot)));
        }

        return new BuiltFrame(
                new DemoGameplayRenderFrame(simulationTick, plans), resolved);
    }

    private static DemoSpriteLoadedResource findResource(
            Map<String, DemoSpriteLoadedResource> resources,
            String context, int slot) {
        String key = context + "#" + slot;
        DemoSpriteLoadedResource resource = resources.get(key);
        if (resource == null) {
            throw new DemoParseException(DemoParseException.Code.MISSING_ID, slot,
                    "stage renderer requires unloaded sprite slot " + slot
                            + " in context " + context);
        }
        return resource;
    }
}
