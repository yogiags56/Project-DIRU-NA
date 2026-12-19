package MeongDev.DIRUNA.GloftDIRU.core.movement;

import org.junit.Test;
import static org.junit.Assert.*;

public final class HeroLegacyStateTest {
    @Test public void positiveLivesHandoffAtomicallyUpdatesDirectionFlagsAndTimer() {
        HeroLegacyState before = new HeroLegacyState(3, 0xA575, 7, 6, 12, 99L);
        HeroAnimationHandoffResolver.Result result =
                HeroAnimationHandoffResolver.resolve(before.lives(), before.kInt());
        HeroLegacyState.AppliedHandoff applied = before.apply(result);
        HeroLegacyState after = applied.state();
        assertNotSame(before, after);
        assertEquals(3, after.lives());
        assertEquals(0xA505, after.kInt());
        assertEquals(0, after.lByte());
        assertEquals(4, after.heroAnimation());
        assertEquals(12, after.aWInt());
        assertEquals(40L, after.bLong());
        assertEquals(HeroAnimationHandoffResolver.NO_SOUND, applied.soundId());
    }

    @Test public void zeroDirectionKeepsHeroAnimationButStillAppliesOtherFields() {
        HeroLegacyState before = new HeroLegacyState(2, 0x70, 5, 9, 12, 99L);
        HeroAnimationHandoffResolver.Result result =
                HeroAnimationHandoffResolver.resolve(before.lives(), before.kInt());
        HeroLegacyState.AppliedHandoff applied = before.apply(result);
        HeroLegacyState after = applied.state();
        assertEquals(9, after.heroAnimation());
        assertEquals(0, after.kInt() & 0x70);
        assertEquals(0, after.lByte());
        assertEquals(40L, after.bLong());
        assertEquals(-1, applied.soundId());
    }

    @Test public void depletedLivesAppliesDeathAnimationAndAwTimerWithoutClearingFlags() {
        HeroLegacyState before = new HeroLegacyState(0, 0xA575, 3, 4, 12, 99L);
        HeroAnimationHandoffResolver.Result result =
                HeroAnimationHandoffResolver.resolve(before.lives(), before.kInt());
        HeroLegacyState.AppliedHandoff applied = before.apply(result);
        HeroLegacyState after = applied.state();
        assertEquals(12, after.heroAnimation());
        assertEquals(0xA575, after.kInt());
        assertEquals(0, after.lByte());
        assertEquals(80, after.aWInt());
        assertEquals(99L, after.bLong());
        assertEquals(2, applied.soundId());
    }

    @Test public void rejectsNullHandoffWithoutMutatingOriginalState() {
        HeroLegacyState before = new HeroLegacyState(1, 0x70, 4, 2, 8, 40L);
        try {
            before.apply(null);
            fail("handoff result is required");
        } catch (IllegalArgumentException expected) { }
        assertEquals(0x70, before.kInt());
        assertEquals(4, before.lByte());
        assertEquals(2, before.heroAnimation());
    }
}
