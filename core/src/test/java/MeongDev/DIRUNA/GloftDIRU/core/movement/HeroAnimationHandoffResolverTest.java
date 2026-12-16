package MeongDev.DIRUNA.GloftDIRU.core.movement;

import org.junit.Test;
import static org.junit.Assert.*;

public final class HeroAnimationHandoffResolverTest {
    @Test public void depletedLivesUsesDeathReturnAnimationAndSound() {
        HeroAnimationHandoffResolver.Result result =
                HeroAnimationHandoffResolver.resolve(0, 0x57);
        assertEquals(12, result.nextHeroAnimation());
        assertTrue(result.applyHeroAnimation());
        assertEquals(0x57, result.kIntAfter());
        assertEquals(0, result.lByteAfter());
        assertEquals(2, result.soundId());
        assertEquals(80, result.aWIntOverride());
        assertEquals(-1, result.bLongOverride());
    }

    @Test public void positiveLivesUsesDirectionMinusOneAndClearsMovementFlags() {
        for (int direction = 1; direction <= 7; direction++) {
            int kInt = 0xA570 | direction;
            HeroAnimationHandoffResolver.Result result =
                    HeroAnimationHandoffResolver.resolve(3, kInt);
            assertEquals(direction - 1, result.nextHeroAnimation());
            assertTrue(result.applyHeroAnimation());
            assertEquals(kInt & ~0x70, result.kIntAfter());
            assertEquals(0, result.lByteAfter());
            assertEquals(-1, result.soundId());
            assertEquals(-1, result.aWIntOverride());
            assertEquals(40, result.bLongOverride());
        }
    }

    @Test public void zeroDirectionWithPositiveLivesDoesNotCallHeroSelector() {
        HeroAnimationHandoffResolver.Result result =
                HeroAnimationHandoffResolver.resolve(1, 0x70);
        assertEquals(-1, result.nextHeroAnimation());
        assertFalse(result.applyHeroAnimation());
        assertEquals(0, result.kIntAfter() & 0x70);
        assertEquals(0, result.lByteAfter());
        assertEquals(40, result.bLongOverride());
    }

    @Test public void depletedLivesDoesNotClearDirectionFlagsInSourceHelper() {
        HeroAnimationHandoffResolver.Result result =
                HeroAnimationHandoffResolver.resolve(-1, 0x57);
        assertEquals(0x57, result.kIntAfter());
        assertEquals(12, result.nextHeroAnimation());
    }
}
