package MeongDev.DIRUNA.GloftDIRU.core.movement;

import org.junit.Test;
import static org.junit.Assert.*;

public final class HeroAnimationSelectorTest {
    @Test public void lockedHeroAnimationRejectsNewSelection() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(4, 19, 0, false, false));
        assertEquals(19, result.selectedAnimation());
        assertFalse(result.applyToHeroAnimator());
        assertFalse(result.animationChanged());
        assertFalse(result.startAuxiliaryAnimator());
        assertEquals(0, result.changeTimer());
    }

    @Test public void activeAuxiliaryAnimatorRejectsNewHeroSelection() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(4, 2, 0x4000, false, false));
        assertEquals(2, result.selectedAnimation());
        assertFalse(result.applyToHeroAnimator());
        assertEquals(0, result.flagsToSet());
    }

    @Test public void movementStateLockRejectsNewHeroSelection() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(4, 2, 0x0800, true, true));
        assertEquals(2, result.selectedAnimation());
        assertFalse(result.applyToHeroAnimator());
        assertFalse(result.startAuxiliaryAnimator());
        assertEquals(0, result.changeTimer());
    }

    @Test public void mapsDocumentedBelowTileOverrides() {
        int[] requested = {14,16,42,44,1,3,0,2,22,20,23,21,7};
        int[] expected  = {28,29,46,45,35,34,0,2,31,30,33,32,7};
        for (int i = 0; i < requested.length; i++) {
            HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                    new HeroAnimationSelector.Inputs(requested[i], 99, 0, false, true));
            assertEquals("requested " + requested[i], expected[i], result.selectedAnimation());
            assertTrue(result.applyToHeroAnimator());
        }
    }

    @Test public void specialEnvironmentOverrideUsesLowThreeBitsOfKInt() {
        int[] kValues = {0,1,2,3,4,5,6,7};
        for (int k : kValues) {
            HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                    new HeroAnimationSelector.Inputs(5, 0, k, true, true));
            assertEquals(35 + k, result.selectedAnimation());
        }
    }

    @Test public void specialEnvironmentOverrideOnlyCoversAuditedIncomingIDs() {
        int[] covered = {0,9,11,24,25,26,27};
        for (int requested : covered) {
            HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                    new HeroAnimationSelector.Inputs(requested, requested, 3, true, false));
            assertEquals(38, result.selectedAnimation());
        }
        int[] notCovered = {10,12,23,28,100};
        for (int requested : notCovered) {
            HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                    new HeroAnimationSelector.Inputs(requested, requested, 3, true, false));
            assertEquals(requested, result.selectedAnimation());
        }
    }

    @Test public void specialEnvironmentBranchPrecedesBelowTileMapping() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(1, 0, 2, true, true));
        assertEquals(37, result.selectedAnimation());
    }

    @Test public void unchangedAnimationDoesNotRestartChangeTimer() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(14, 28, 0, false, true));
        assertEquals(28, result.selectedAnimation());
        assertFalse(result.animationChanged());
        assertEquals(0, result.changeTimer());
    }

    @Test public void changedAnimationStartsSourceChangeTimer() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(14, 0, 0, false, true));
        assertTrue(result.animationChanged());
        assertEquals(70, result.changeTimer());
    }

    @Test public void sentinel1000TargetsAuxiliaryAnimatorInsteadOfHero() {
        HeroAnimationSelector.Result result = HeroAnimationSelector.resolve(
                new HeroAnimationSelector.Inputs(1000, 2, 0, false, false));
        assertEquals(1000, result.selectedAnimation());
        assertFalse(result.applyToHeroAnimator());
        assertTrue(result.startAuxiliaryAnimator());
        assertEquals(0, result.auxiliaryAnimation());
        assertEquals(0x4000, result.flagsToSet());
        assertEquals(70, result.changeTimer());
    }

    @Test public void rejectsNullInputsAndNegativeAnimationIDs() {
        try {
            HeroAnimationSelector.resolve(null);
            fail("null inputs must be rejected");
        } catch (IllegalArgumentException expected) { }
        try {
            new HeroAnimationSelector.Inputs(-1, 0, 0, false, false);
            fail("negative animation IDs must be rejected");
        } catch (IllegalArgumentException expected) { }
    }
}
