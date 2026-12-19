package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoHeroSpriteResourceManifestTest {
    @Test public void heroBindingUsesAuditedResourceAndAnimatorSlot() {
        DemoSpriteResourceBinding binding = DemoHeroSpriteResourceManifest.hero("stage:angkor");
        assertEquals("/o.f", binding.resourcePath());
        assertEquals(0, binding.chunkIndex());
        assertEquals(0, binding.legacySlot());
        assertEquals(DemoSpriteResourceBinding.PalettePolicy.HERO_SAVE_BYTE_MINUS_FOUR,
                binding.palettePolicy());
        assertEquals(-1, binding.initialAnimationIndex());
    }

    @Test public void paletteIndexUsesSaveByteEightMinusFour() {
        assertEquals(0, DemoHeroSpriteResourceManifest.heroPaletteIndex(4));
        assertEquals(3, DemoHeroSpriteResourceManifest.heroPaletteIndex(7));
        assertEquals(12, DemoHeroSpriteResourceManifest.heroPaletteIndex(16));
    }

    @Test public void rejectsPaletteSelectorBelowFour() {
        try {
            DemoHeroSpriteResourceManifest.heroPaletteIndex(3);
            fail("negative resolved palette must be rejected");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.INVALID_ARGUMENT, expected.code());
        }
    }

    @Test public void missingHeroArchiveDoesNotPublishPartialResource() {
        DemoSpriteResourceRegistry registry = new DemoSpriteResourceRegistry();
        DemoSpriteArchiveResourceProvider.SpriteChunkSource source =
                new DemoSpriteArchiveResourceProvider.SpriteChunkSource() {
                    @Override public byte[] readSpritePayload(String path, int chunk) {
                        assertEquals("/o.f", path);
                        assertEquals(0, chunk);
                        return null;
                    }
                };
        try {
            DemoHeroSpriteResourceManifest.loadHero("stage:angkor", 4, source, registry);
            fail("missing archive must not install hero resource");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID, expected.code());
        }
        assertEquals(0, registry.size());
        assertFalse(registry.contains("stage:angkor", 0));
    }

    @Test public void contextsDoNotShareHeroAnimatorSlot() {
        DemoSpriteResourceBinding first = DemoHeroSpriteResourceManifest.hero("stage:a");
        DemoSpriteResourceBinding second = DemoHeroSpriteResourceManifest.hero("stage:b");
        assertNotEquals(first.contextId(), second.contextId());
        assertEquals(first.legacySlot(), second.legacySlot());
    }
}
