package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public final class DemoGameplayRenderFrameTest {
    private static DemoSpriteAnimatorDrawPlan nonePlan() {
        DemoSpriteAnimatorDrawCommand command = DemoSpriteAnimatorDrawCommand.resolve(
                false, -1, -1, -1, null, 0);
        return DemoSpriteAnimatorDrawPlan.resolve(command,
                new DemoSpriteMetadataReader(new byte[0]), new DemoSpriteModuleImage[0]);
    }

    @Test
    public void preservesSimulationTickAndPainterOrder() {
        DemoSpriteAnimatorDrawPlan first = DemoSpriteAnimatorDrawPlan.module(
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF112233}), 10, 20, 0);
        DemoSpriteAnimatorDrawPlan second = DemoSpriteAnimatorDrawPlan.module(
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF445566}), 30, 40, 0);
        List<DemoSpriteAnimatorDrawPlan> input = new ArrayList<DemoSpriteAnimatorDrawPlan>();
        input.add(first);
        input.add(second);

        DemoGameplayRenderFrame frame = new DemoGameplayRenderFrame(42, input);

        assertEquals(42L, frame.simulationTick());
        assertEquals(2, frame.drawPlanCount());
        assertSame(first, frame.drawPlan(0));
        assertSame(second, frame.drawPlan(1));
    }

    @Test
    public void detachesListStructureFromCaller() {
        List<DemoSpriteAnimatorDrawPlan> input =
                new ArrayList<DemoSpriteAnimatorDrawPlan>();
        DemoSpriteAnimatorDrawPlan plan = DemoSpriteAnimatorDrawPlan.module(
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF010203}), 0, 0, 0);
        input.add(plan);

        DemoGameplayRenderFrame frame = new DemoGameplayRenderFrame(7, input);
        input.clear();

        assertEquals(1, frame.drawPlanCount());
        assertSame(plan, frame.drawPlan(0));
    }

    @Test
    public void exposedPlanListIsUnmodifiable() {
        List<DemoSpriteAnimatorDrawPlan> input =
                new ArrayList<DemoSpriteAnimatorDrawPlan>();
        input.add(DemoSpriteAnimatorDrawPlan.module(
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF010203}), 0, 0, 0));
        DemoGameplayRenderFrame frame = new DemoGameplayRenderFrame(1, input);

        try {
            frame.drawPlans().clear();
            fail("frame draw-plan list must be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void allowsAnEmptyFrame() {
        DemoGameplayRenderFrame frame =
                new DemoGameplayRenderFrame(0, new ArrayList<DemoSpriteAnimatorDrawPlan>());
        assertEquals(0, frame.drawPlanCount());
    }

    @Test
    public void rejectsNegativeSimulationTick() {
        try {
            new DemoGameplayRenderFrame(-1, new ArrayList<DemoSpriteAnimatorDrawPlan>());
            fail("negative tick must be rejected");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }

    @Test
    public void rejectsNullListAndNullEntries() {
        try {
            new DemoGameplayRenderFrame(0, null);
            fail("null list must be rejected");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        List<DemoSpriteAnimatorDrawPlan> input =
                new ArrayList<DemoSpriteAnimatorDrawPlan>();
        input.add(null);
        try {
            new DemoGameplayRenderFrame(0, input);
            fail("null entry must be rejected");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
