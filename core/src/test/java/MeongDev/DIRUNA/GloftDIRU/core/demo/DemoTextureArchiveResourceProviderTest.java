package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public final class DemoTextureArchiveResourceProviderTest {
    private static void u8(ByteArrayOutputStream o, int v) { o.write(v & 255); }
    private static void u16(ByteArrayOutputStream o, int v) {
        u8(o, v); u8(o, v >>> 8);
    }
    private static void u32(ByteArrayOutputStream o, long v) {
        u8(o, (int)v); u8(o, (int)(v >>> 8));
        u8(o, (int)(v >>> 16)); u8(o, (int)(v >>> 24));
    }

    private static byte[] texturePayload() {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < 6; i++) u8(o, 0);
        u16(o, 1); u8(o, 2); u8(o, 2); // one 2x2 image module
        u16(o, 0); // frame modules
        u16(o, 1); u8(o, 0); u8(o, 0); u16(o, 0);
        u8(o, 0); u8(o, 0); u8(o, 2); u8(o, 2);
        u16(o, 0); // animation frames
        u16(o, 0); // animations
        u16(o, DemoSpritePaletteReader.PIXEL_FORMAT_8888);
        u8(o, 2); u8(o, 4);
        int[] p0 = {0xFFFF0000, 0xFF00FF00, 0xFF0000FF, 0xFFFFFFFF};
        int[] p1 = {0xFF101010, 0xFF202020, 0xFF303030, 0xFF404040};
        for (int v : p0) u32(o, v);
        for (int v : p1) u32(o, v);
        u16(o, DemoSpriteModuleDataReader.ENCODE_FORMAT_I256);
        u16(o, 4);
        u8(o, 0); u8(o, 1); u8(o, 2); u8(o, 3);
        return o.toByteArray();
    }

    private static byte[] fFile(byte[] chunk3) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        u8(o, 4); // four directory entries
        int offset = 0;
        for (int i = 0; i < 4; i++) {
            u32(o, offset);
            u32(o, i == 3 ? chunk3.length : 0);
            if (i == 3) offset += chunk3.length;
        }
        o.write(chunk3, 0, chunk3.length);
        return o.toByteArray();
    }

    private static final class Source implements DemoTextureArchiveResourceProvider.ResourceFileSource {
        byte[] bytes;
        String requestedPath;
        int calls;
        Source(byte[] bytes) { this.bytes = bytes; }
        @Override public byte[] readResourceFile(String path) {
            requestedPath = path; calls++; return bytes == null ? null : bytes.clone();
        }
    }

    private static DemoTextureResourceBinding binding(int slot, int palette, int image) {
        return DemoTextureResourceBinding.of("world:angkor", "/0.f", 3, slot, palette, image);
    }

    @Test public void loadsDecodedImageFromExactFChunkAndPublishesTextureOnly() {
        Source source = new Source(fFile(texturePayload()));
        DemoTextureResourceRegistry textures = new DemoTextureResourceRegistry();
        DemoSpriteResourceRegistry sprites = new DemoSpriteResourceRegistry();

        DemoTextureImage image = DemoTextureArchiveResourceProvider.load(
                binding(8, 1, 0), source, textures);

        assertEquals("/0.f", source.requestedPath);
        assertEquals(1, source.calls);
        assertEquals("world:angkor", image.contextId());
        assertEquals("/0.f", image.resourcePath());
        assertEquals(3, image.chunkIndex());
        assertEquals(8, image.legacyTextureSlot());
        assertEquals(1, image.paletteIndex());
        assertEquals(0, image.imageIndex());
        assertEquals(2, image.width());
        assertEquals(2, image.height());
        assertArrayEquals(new int[]{0xFF101010, 0xFF202020, 0xFF303030, 0xFF404040},
                image.copyArgb());
        assertSame(image, textures.require("world:angkor", 8));
        assertEquals(1, textures.size());
        assertEquals(0, sprites.size());
    }

    @Test public void failedLoadDoesNotReplaceExistingTexture() {
        Source source = new Source(fFile(texturePayload()));
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        DemoTextureImage original = DemoTextureArchiveResourceProvider.load(
                binding(8, 0, 0), source, registry);
        long generation = registry.generation();

        try {
            DemoTextureArchiveResourceProvider.load(binding(8, 9, 0), source, registry);
            fail("missing palette must fail");
        } catch (DemoParseException expected) { }

        assertSame(original, registry.require("world:angkor", 8));
        assertEquals(generation, registry.generation());
    }

    @Test public void rejectsMissingResourceAndOutOfRangeChunkOrImage() {
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        try {
            DemoTextureArchiveResourceProvider.load(binding(8, 0, 0),
                    new Source(null), registry);
            fail("missing resource must fail");
        } catch (DemoParseException expected) { }
        try {
            DemoTextureArchiveResourceProvider.load(
                    DemoTextureResourceBinding.of("world:angkor", "/0.f", 4, 8, 0, 0),
                    new Source(fFile(texturePayload())), registry);
            fail("missing chunk must fail");
        } catch (DemoParseException expected) { }
        try {
            DemoTextureArchiveResourceProvider.load(binding(8, 0, 1),
                    new Source(fFile(texturePayload())), registry);
            fail("missing image must fail");
        } catch (DemoParseException expected) { }
        assertEquals(0, registry.size());
        assertEquals(0, registry.generation());
    }

    @Test public void textureRegistryIsContextScopedAndReleasable() {
        DemoTextureResourceRegistry registry = new DemoTextureResourceRegistry();
        DemoTextureImage a = DemoTextureImage.of("world:a", "/0.f", 3, 8, 0, 0,
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF010203}));
        DemoTextureImage b = DemoTextureImage.of("world:b", "/0.f", 3, 8, 0, 0,
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF040506}));
        registry.install(a); registry.install(b);
        assertSame(a, registry.require("world:a", 8));
        assertSame(b, registry.require("world:b", 8));
        assertEquals(2, registry.releaseContext("world:a"));
        assertEquals(1, registry.size());
        assertSame(b, registry.require("world:b", 8));
    }
}
