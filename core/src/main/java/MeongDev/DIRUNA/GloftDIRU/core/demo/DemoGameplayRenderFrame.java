package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable, renderer-neutral input for one completed logical render frame.
 *
 * The caller supplies draw plans in authoritative painter order. This object
 * snapshots the list structure and retains only immutable draw plans; it does
 * not advance simulation, resolve animation, or perform Android drawing.
 */
public final class DemoGameplayRenderFrame {
    private final long simulationTick;
    private final List<DemoSpriteAnimatorDrawPlan> drawPlans;

    public DemoGameplayRenderFrame(long simulationTick,
            List<DemoSpriteAnimatorDrawPlan> drawPlans) {
        if (simulationTick < 0) {
            throw new IllegalArgumentException("simulation tick cannot be negative");
        }
        if (drawPlans == null) {
            throw new IllegalArgumentException("draw plans are required");
        }

        List<DemoSpriteAnimatorDrawPlan> copy =
                new ArrayList<DemoSpriteAnimatorDrawPlan>(drawPlans.size());
        for (int i = 0; i < drawPlans.size(); i++) {
            DemoSpriteAnimatorDrawPlan plan = drawPlans.get(i);
            if (plan == null) {
                throw new IllegalArgumentException("draw plan at index " + i + " is null");
            }
            copy.add(plan);
        }

        this.simulationTick = simulationTick;
        this.drawPlans = Collections.unmodifiableList(copy);
    }

    /** Tick of the immutable simulation projection used to build this frame. */
    public long simulationTick() {
        return simulationTick;
    }

    /** Number of draw plans, including explicit NONE plans. */
    public int drawPlanCount() {
        return drawPlans.size();
    }

    /** Returns one immutable plan in the original painter order. */
    public DemoSpriteAnimatorDrawPlan drawPlan(int index) {
        return drawPlans.get(index);
    }

    /** Returns an immutable list preserving the supplied painter order. */
    public List<DemoSpriteAnimatorDrawPlan> drawPlans() {
        return drawPlans;
    }
}
