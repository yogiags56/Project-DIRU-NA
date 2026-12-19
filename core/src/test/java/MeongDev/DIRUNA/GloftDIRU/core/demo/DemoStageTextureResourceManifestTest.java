package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoStageTextureResourceManifestTest {
    @Test public void angkorBaseWaterBindingMatchesAuditedResourceCoordinates() {
        DemoTextureResourceBinding binding =
                DemoStageTextureResourceManifest.angkorBaseWater("world:angkor:stage");

        assertEquals("world:angkor:stage", binding.contextId());
        assertEquals("/0.f", binding.resourcePath());
        assertEquals(3, binding.chunkIndex());
        assertEquals(8, binding.textureSlot());
        assertEquals(0, binding.paletteIndex());
        assertEquals(0, binding.imageIndex());
        assertEquals(0, DemoStageTextureResourceManifest.ANGKOR_WORLD_INDEX);
    }

    @Test public void contextIsRequiredAndKeptDistinct() {
        DemoTextureResourceBinding first =
                DemoStageTextureResourceManifest.angkorBaseWater("world:angkor:stage-a");
        DemoTextureResourceBinding second =
                DemoStageTextureResourceManifest.angkorBaseWater("world:angkor:stage-b");

        assertNotEquals(first.contextId(), second.contextId());
        assertNotEquals(first.resourceKey(), second.resourceKey());
        try {
            DemoStageTextureResourceManifest.angkorBaseWater(" ");
            fail("blank context must be rejected");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.INVALID_ARGUMENT, expected.code());
        }
    }
}
