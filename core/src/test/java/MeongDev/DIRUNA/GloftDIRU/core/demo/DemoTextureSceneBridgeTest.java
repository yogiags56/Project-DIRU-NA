package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import static org.junit.Assert.*;

public final class DemoTextureSceneBridgeTest {
    private static DemoTextureImage image(String context, int slot, int color) {
        return DemoTextureImage.of(context, "/0.f", 3, slot, 0, 0,
                DemoSpriteModuleImage.of(2, 2,
                        new int[]{color, color, color, color}));
    }

    private static final class Source
            implements DemoTextureArchiveResourceProvider.ResourceFileSource {
        @Override public byte[] readResourceFile(String path) {
            throw new AssertionError("preloaded registry path must not read archive");
        }
    }

    @Test public void createsScenePlanFromContextScopedLoadedTexture() {
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        DemoTextureImage expected = image("world:angkor", 8, 0xFF123456);
        registry.install(expected);
        DemoTextureSceneBridge bridge = new DemoTextureSceneBridge(registry, new Source());

        DemoTextureDrawPlan plan = bridge.plan("world:angkor", 8, -24, 48);

        assertSame(expected, plan.image());
        assertEquals(-24, plan.x());
        assertEquals(48, plan.y());
    }

    @Test public void loadsAngkorBaseWaterThroughAuditedManifest() {
        final byte[] payload = new byte[0];
        final class MissingSource implements DemoTextureArchiveResourceProvider.ResourceFileSource {
            String requested;
            @Override public byte[] readResourceFile(String path) {
                requested = path;
                return null;
            }
        }
        MissingSource source = new MissingSource();
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        DemoTextureSceneBridge bridge = new DemoTextureSceneBridge(registry, source);
        try {
            bridge.loadAngkorBaseWaterPlan("world:angkor", 0, 0);
            fail("missing retail archive must not produce a scene plan");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID, expected.code());
        }
        assertEquals("/0.f", source.requested);
        assertEquals(0, registry.size());
    }

    @Test public void sameTextureSlotRemainsIsolatedBetweenStageContexts() {
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        DemoTextureImage angkor = image("world:angkor", 8, 0xFF111111);
        DemoTextureImage other = image("world:other", 8, 0xFF222222);
        registry.install(angkor);
        registry.install(other);
        DemoTextureSceneBridge bridge = new DemoTextureSceneBridge(registry, new Source());

        assertSame(angkor, bridge.plan("world:angkor", 8, 0, 0).image());
        assertSame(other, bridge.plan("world:other", 8, 0, 0).image());
    }

    @Test public void missingTextureFailsClosedWithoutProducingPlan() {
        DemoTextureSceneBridge bridge = new DemoTextureSceneBridge(
                new DemoTextureResourceRegistry(), new Source());
        try {
            bridge.plan("world:angkor", 8, 0, 0);
            fail("missing texture must not create a draw plan");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID, expected.code());
        }
    }

    @Test public void stageSwitchReleasesOnlyPreviousContext() {
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        DemoTextureImage previous = image("world:angkor", 8, 0xFF111111);
        DemoTextureImage next = image("world:ruins", 8, 0xFF222222);
        registry.install(previous);
        registry.install(next);
        DemoTextureSceneBridge bridge = new DemoTextureSceneBridge(registry, new Source());

        assertEquals(1, bridge.releaseContext("world:angkor"));
        assertEquals(1, registry.size());
        assertSame(next, bridge.plan("world:ruins", 8, 0, 0).image());
        try {
            bridge.plan("world:angkor", 8, 0, 0);
            fail("released stage texture must no longer be available");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID, expected.code());
        }
    }

    @Test public void rejectsMissingBridgeDependencies() {
        try {
            new DemoTextureSceneBridge(null, new Source());
            fail("registry is required");
        } catch (DemoParseException expected) { }
        try {
            new DemoTextureSceneBridge(new DemoTextureResourceRegistry(), null);
            fail("source is required");
        } catch (DemoParseException expected) { }
    }
}
