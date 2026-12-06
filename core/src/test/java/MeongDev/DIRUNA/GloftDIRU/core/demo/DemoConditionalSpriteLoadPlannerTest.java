package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public final class DemoConditionalSpriteLoadPlannerTest {
    @Test public void foregroundCode8And9ProduceDistinctCapabilities() {
        DemoStageResourceFeatures code8 =
                DemoStageResourceFeatures.fromForegroundCodes(new int[]{8}, false);
        assertTrue(code8.hasWaterEnvironment());
        assertFalse(code8.requiresWaterBreathingPotion());

        DemoStageResourceFeatures code9 =
                DemoStageResourceFeatures.fromForegroundCodes(new int[]{9}, false);
        assertFalse(code9.hasWaterEnvironment());
        assertTrue(code9.requiresWaterBreathingPotion());
    }

    @Test public void code9SchedulesBothAuditedPotionResourceDestinations() {
        DemoStageResourceFeatures f =
                DemoStageResourceFeatures.fromForegroundCodes(new int[]{9}, false);
        List<DemoConditionalSpriteLoadPlanner.Request> plan =
                DemoConditionalSpriteLoadPlanner.plan(f, 0, 1, -1);
        assertEquals(2, plan.size());
        assertRequest(plan.get(0), 2, "/gen0.f", 2,
                DemoConditionalSpriteLoadPlanner.Kind.TEXTURE_SLOT, 24, 1);
        assertRequest(plan.get(1), 28, "/gen2.f", 8,
                DemoConditionalSpriteLoadPlanner.Kind.SPRITE_SLOT, 45, -1);
    }

    @Test public void code8SchedulesOnlyTheAdditionalWaterEnvironmentTexture() {
        DemoStageResourceFeatures f =
                DemoStageResourceFeatures.fromForegroundCodes(new int[]{8}, false);
        List<DemoConditionalSpriteLoadPlanner.Request> plan =
                DemoConditionalSpriteLoadPlanner.plan(f, 0, -1, 2);
        assertEquals(1, plan.size());
        assertRequest(plan.get(0), 2, "/gen0.f", 2,
                DemoConditionalSpriteLoadPlanner.Kind.TEXTURE_SLOT, 25, 2);
    }

    @Test public void fanPotIsIndependentlyConditional() {
        DemoStageResourceFeatures f =
                DemoStageResourceFeatures.fromForegroundCodes(new int[0], true);
        List<DemoConditionalSpriteLoadPlanner.Request> plan =
                DemoConditionalSpriteLoadPlanner.plan(f, 1, -1, -1);
        assertEquals(1, plan.size());
        assertRequest(plan.get(0), 24, "/gen2.f", 4,
                DemoConditionalSpriteLoadPlanner.Kind.SPRITE_SLOT, 57, -1);
    }

    @Test public void combinedFeaturesScheduleOnlyTheirRequiredChunks() {
        DemoStageResourceFeatures f =
                DemoStageResourceFeatures.fromForegroundCodes(new int[]{8, 9}, true);
        List<DemoConditionalSpriteLoadPlanner.Request> plan =
                DemoConditionalSpriteLoadPlanner.plan(f, 2, 1, 0);
        assertEquals(4, plan.size());
        assertEquals(2, plan.get(0).generatedChunkIndex());
        assertEquals(2, plan.get(1).generatedChunkIndex());
        assertEquals(25, plan.get(1).destinationSlot());
        assertEquals(24, plan.get(2).generatedChunkIndex());
        assertEquals(28, plan.get(3).generatedChunkIndex());
    }

    @Test public void planIsImmutableAndUnknownChunksAreNotInvented() {
        DemoStageResourceFeatures f =
                DemoStageResourceFeatures.fromForegroundCodes(new int[0], false);
        List<DemoConditionalSpriteLoadPlanner.Request> plan =
                DemoConditionalSpriteLoadPlanner.plan(f, 0, -1, -1);
        assertTrue(plan.isEmpty());
        try { plan.clear(); fail("immutable plan"); }
        catch (UnsupportedOperationException expected) { }
    }

    @Test public void rejectsInvalidInput() {
        try {
            DemoStageResourceFeatures.fromForegroundCodes(null, false);
            fail("null foreground");
        } catch (DemoParseException expected) { }
        try {
            DemoConditionalSpriteLoadPlanner.plan(null, 0, -1, -1);
            fail("null features");
        } catch (DemoParseException expected) { }
        try {
            DemoConditionalSpriteLoadPlanner.plan(
                    DemoStageResourceFeatures.of(false, false, false), -1, -1, -1);
            fail("negative world");
        } catch (DemoParseException expected) { }
    }

    private static void assertRequest(DemoConditionalSpriteLoadPlanner.Request r,
            int global, String path, int local,
            DemoConditionalSpriteLoadPlanner.Kind kind, int slot, int palette) {
        assertEquals(global, r.generatedChunkIndex());
        assertEquals(path, r.resourcePath());
        assertEquals(local, r.localChunkIndex());
        assertEquals(kind, r.kind());
        assertEquals(slot, r.destinationSlot());
        assertEquals(palette, r.paletteIndex());
    }
}
