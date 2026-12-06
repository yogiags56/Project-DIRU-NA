package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoSpriteResourceManifestTest {
    private static DemoSpriteResourceBinding hero() {
        return DemoSpriteResourceBinding.of("gameplay:hero", "/o.f", 0, 0,
                DemoSpriteResourceBinding.PalettePolicy.HERO_SAVE_BYTE_MINUS_FOUR,
                -1, -1);
    }

    private static DemoSpriteResourceBinding anacondaSecondary() {
        return DemoSpriteResourceBinding.of("encounter:great-anaconda:generic",
                "/gen1.f", 0, 4, DemoSpriteResourceBinding.PalettePolicy.NONE,
                -1, 0);
    }

    @Test public void bindsHeroToAuditedResourceAndDynamicPaletteRule() {
        DemoSpriteResourceBinding b = hero();
        assertEquals("/o.f", b.resourcePath());
        assertEquals(0, b.chunkIndex());
        assertEquals(0, b.legacySlot());
        assertEquals(2, b.paletteIndexFor(6));
        assertEquals(0, b.paletteIndexFor(4));
        assertEquals(-1, b.initialAnimationIndex());
    }

    @Test public void rejectsHeroPaletteSelectorBelowZero() {
        try {
            hero().paletteIndexFor(3);
            fail("negative derived palette must fail closed");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.INVALID_ARGUMENT, expected.code());
        }
    }

    @Test public void recordsAuditedGreatAnacondaSecondaryAnimatorSource() {
        DemoSpriteResourceBinding b = anacondaSecondary();
        assertEquals("/gen1.f", b.resourcePath());
        assertEquals(0, b.chunkIndex());
        assertEquals(4, b.legacySlot());
        assertEquals(0, b.initialAnimationIndex());
        assertEquals(-1, b.paletteIndexFor(0));
    }

    @Test public void sameLegacySlotCanReferToDifferentContextResources() {
        DemoSpriteResourceBinding a = anacondaSecondary();
        DemoSpriteResourceBinding b = DemoSpriteResourceBinding.of(
                "encounter:yetti", "/mm1.f", 0, 5,
                DemoSpriteResourceBinding.PalettePolicy.NONE, -1, 0);
        DemoSpriteResourceManifest manifest = DemoSpriteResourceManifest.of(a, b);
        assertEquals(2, manifest.size());
        assertSame(a, manifest.require("encounter:great-anaconda:generic", 4));
        assertSame(b, manifest.require("encounter:yetti", 5));
    }

    @Test public void reusedSlotInDifferentContextsDoesNotCollide() {
        DemoSpriteResourceBinding a = DemoSpriteResourceBinding.of(
                "encounter:great-anaconda", "/b0.f", 0, 5,
                DemoSpriteResourceBinding.PalettePolicy.NONE, -1, -1);
        DemoSpriteResourceBinding b = DemoSpriteResourceBinding.of(
                "encounter:yetti", "/mm1.f", 0, 5,
                DemoSpriteResourceBinding.PalettePolicy.NONE, -1, 0);
        DemoSpriteResourceManifest manifest = DemoSpriteResourceManifest.of(a, b);
        assertEquals("/b0.f", manifest.require("encounter:great-anaconda", 5).resourcePath());
        assertEquals("/mm1.f", manifest.require("encounter:yetti", 5).resourcePath());
    }

    @Test public void duplicateContextAndSlotIsRejected() {
        try {
            DemoSpriteResourceManifest.of(anacondaSecondary(), anacondaSecondary());
            fail("duplicate binding must be rejected");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.DUPLICATE_ID, expected.code());
        }
    }

    @Test public void missingBindingFailsClosed() {
        DemoSpriteResourceManifest manifest = DemoSpriteResourceManifest.of(hero());
        assertFalse(manifest.contains("gameplay:hero", 1));
        try {
            manifest.require("gameplay:hero", 1);
            fail("missing resource binding");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID, expected.code());
        }
    }

    @Test public void invalidBindingArgumentsAreRejected() {
        try {
            DemoSpriteResourceBinding.of("", "/o.f", 0, 0,
                    DemoSpriteResourceBinding.PalettePolicy.NONE, -1, -1);
            fail("empty context");
        } catch (DemoParseException expected) { }
        try {
            DemoSpriteResourceBinding.of("hero", "o.f", 0, 0,
                    DemoSpriteResourceBinding.PalettePolicy.NONE, -1, -1);
            fail("resource path must be absolute");
        } catch (DemoParseException expected) { }
        try {
            DemoSpriteResourceBinding.of("hero", "/o.f", 0, 0,
                    DemoSpriteResourceBinding.PalettePolicy.FIXED, -1, -1);
            fail("fixed palette required");
        } catch (DemoParseException expected) { }
    }
}
