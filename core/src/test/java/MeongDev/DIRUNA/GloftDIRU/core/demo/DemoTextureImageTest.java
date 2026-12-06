package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoTextureImageTest {
    @Test public void preservesTextureProvenanceAndPixelData() {
        int[] pixels = {0xFF112233, 0x80445566};
        DemoSpriteModuleImage decoded = DemoSpriteModuleImage.of(2, 1, pixels);
        DemoTextureImage image = DemoTextureImage.of(
                "world:angkor", "/0.f", 3, 8, 0, 0, decoded);

        pixels[0] = 0;
        assertEquals("world:angkor", image.contextId());
        assertEquals("/0.f", image.resourcePath());
        assertEquals(3, image.chunkIndex());
        assertEquals(8, image.legacyTextureSlot());
        assertEquals(0, image.paletteIndex());
        assertEquals(0, image.imageIndex());
        assertEquals(2, image.width());
        assertEquals(1, image.height());
        assertEquals(0xFF112233, image.argbAt(0, 0));
        assertEquals("world:angkor|/0.f|3|8|0|0", image.resourceKey());

        int[] copy = image.copyArgb();
        copy[0] = 0;
        assertEquals(0xFF112233, image.argbAt(0, 0));
    }

    @Test public void textureDrawPlanRetainsImageAndPosition() {
        DemoTextureImage image = DemoTextureImage.of("world:angkor",
                "/0.f", 3, 8, 0, 0,
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFFFFFFFF}));
        DemoTextureDrawPlan plan = DemoTextureDrawPlan.at(image, -24, 48);
        assertSame(image, plan.image());
        assertEquals(-24, plan.x());
        assertEquals(48, plan.y());
    }

    @Test public void rejectsMissingOrInvalidTextureProvenance() {
        DemoSpriteModuleImage pixels = DemoSpriteModuleImage.of(1, 1, new int[]{1});
        try { DemoTextureImage.of("", "/0.f", 3, 8, 0, 0, pixels); fail(); }
        catch (DemoParseException expected) { }
        try { DemoTextureImage.of("ctx", "0.f", 3, 8, 0, 0, pixels); fail(); }
        catch (DemoParseException expected) { }
        try { DemoTextureImage.of("ctx", "/0.f", -1, 8, 0, 0, pixels); fail(); }
        catch (DemoParseException expected) { }
        try { DemoTextureDrawPlan.at(null, 0, 0); fail(); }
        catch (DemoParseException expected) { }
    }
}
