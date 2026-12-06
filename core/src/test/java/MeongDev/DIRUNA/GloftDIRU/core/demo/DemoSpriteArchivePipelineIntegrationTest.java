package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

/**
 * End-to-end synthetic fixture: archive -> sprite metadata -> palette ->
 * module bytes -> decoded pixels -> frame compositor and draw plan.
 *
 * The fixture is generated from source-audited structural fields and contains
 * no retail game asset bytes.
 */
public final class DemoSpriteArchivePipelineIntegrationTest {
    private static final int SPRITE_ID = 0x1234;
    private static final int[] PALETTE = {
            0xFFFF0000, 0xFF00FF00, 0xFF0000FF, 0xFFFFFFFF
    };

    private static void u8(ByteArrayOutputStream out, int value) {
        out.write(value & 0xFF);
    }

    private static void u16(ByteArrayOutputStream out, int value) {
        u8(out, value);
        u8(out, value >>> 8);
    }

    private static void u32(ByteArrayOutputStream out, long value) {
        u16(out, (int) value);
        u16(out, (int) (value >>> 16));
    }

    private static byte[] spritePayload(int encoding, byte[] moduleBytes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Six-byte sprite header/signature area.
        for (int i = 0; i < 6; i++) u8(out, 0);

        // One 2x2 module.
        u16(out, 1);
        u8(out, 2);
        u8(out, 2);

        // One frame-module placement: module 0 at (-1,+2), no local flags.
        u16(out, 1);
        u8(out, 0);
        u8(out, -1);
        u8(out, 2);
        u8(out, 0);

        // One frame with one module placement and a 2x2 bounding box.
        u16(out, 1);
        u8(out, 1);
        u8(out, 0);
        u16(out, 0);
        u8(out, 0);
        u8(out, 0);
        u8(out, 2);
        u8(out, 2);

        // One animation-frame record: frame 0, duration 2, no offset flags.
        u16(out, 1);
        u8(out, 0);
        u8(out, 2);
        u8(out, 0);
        u8(out, 0);
        u8(out, 0);

        // One animation containing the animation-frame record above.
        u16(out, 1);
        u8(out, 1);
        u8(out, 0);
        u16(out, 0);

        // One 0x8888 palette with four opaque ARGB colors.
        u16(out, DemoSpritePaletteReader.PIXEL_FORMAT_8888);
        u8(out, 1);
        u8(out, PALETTE.length);
        for (int color : PALETTE) u32(out, color & 0xFFFFFFFFL);

        // Module encoding, then one u16 length and the encoded module bytes.
        u16(out, encoding);
        u16(out, moduleBytes.length);
        for (byte value : moduleBytes) u8(out, value);

        return out.toByteArray();
    }

    private static byte[] archive(int encoding, byte[] moduleBytes) {
        byte[] payload = spritePayload(encoding, moduleBytes);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        u16(out, 1);
        u16(out, SPRITE_ID);
        u32(out, payload.length);
        for (byte value : payload) u8(out, value);
        return out.toByteArray();
    }

    private static int[] runPipeline(int encoding, byte[] encoded,
            int[] expectedPixels) {
        DemoSpriteArchiveReader archive = DemoSpriteArchiveReader.parse(
                archive(encoding, encoded));
        assertEquals(1, archive.spriteCount());
        assertTrue(archive.contains(SPRITE_ID));

        byte[] payload = archive.copyPayload(SPRITE_ID);
        DemoSpriteMetadataReader metadata = DemoSpriteMetadataReader.parse(payload);
        assertEquals(1, metadata.moduleCount());
        assertEquals(2, metadata.moduleWidth(0));
        assertEquals(2, metadata.moduleHeight(0));
        assertEquals(1, metadata.frameCount());
        assertEquals(1, metadata.animationCount());

        DemoSpritePaletteReader palette = DemoSpritePaletteReader.parse(payload, metadata);
        assertEquals(DemoSpritePaletteReader.PIXEL_FORMAT_8888, palette.pixelFormat());
        assertEquals(1, palette.paletteCount());
        assertEquals(4, palette.colorsPerPalette());

        DemoSpriteModuleDataReader moduleData =
                DemoSpriteModuleDataReader.parse(payload, metadata, palette);
        assertEquals(encoding, moduleData.encodingFormat());
        assertEquals(1, moduleData.moduleCount());
        assertEquals(encoded.length, moduleData.moduleLength(0));

        int[] decoded = DemoSpritePixelDecoder.decodeArgb(
                moduleData, metadata, 0, palette, 0);
        assertArrayEquals(expectedPixels, decoded);

        DemoSpriteModuleImage[] images = {
                DemoSpriteModuleImage.of(
                        metadata.moduleWidth(0), metadata.moduleHeight(0), decoded)
        };

        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial();
        DemoSpriteAnimatorDrawCommand command = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, timeline, DemoSpriteAnimatorTransform.initial(50, 60),
                new int[]{5}, new int[]{7}, 0);
        DemoSpriteAnimatorDrawPlan plan =
                DemoSpriteAnimatorDrawPlan.resolve(command, metadata, images);

        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME, plan.kind());
        assertNotNull(plan.animationFrame());
        assertEquals(2, plan.animationFrame().duration());
        assertNotNull(plan.composition());
        assertEquals(1, plan.composition().layerCount());

        DemoSpriteFrameCompositor.Layer layer = plan.composition().layer(0);
        assertEquals(0, layer.moduleId());
        assertEquals(54, layer.x()); // (50 + parent 5) + frame-module offset -1
        assertEquals(69, layer.y()); // (60 + parent 7) + frame-module offset +2
        assertArrayEquals(expectedPixels, layer.image().copyArgb());

        return layer.image().copyArgb();
    }

    @Test public void completeArchiveToRenderPlanPipelineWorksForEverySourceEncoding() {
        runPipeline(DemoSpriteModuleDataReader.ENCODE_FORMAT_I256,
                new byte[]{0, 1, 2, 3},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[2], PALETTE[3]});

        runPipeline(DemoSpriteModuleDataReader.ENCODE_FORMAT_I16,
                new byte[]{0x01, 0x23},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[2], PALETTE[3]});

        runPipeline(DemoSpriteModuleDataReader.ENCODE_FORMAT_I4,
                new byte[]{0x1B},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[2], PALETTE[3]});

        runPipeline(DemoSpriteModuleDataReader.ENCODE_FORMAT_I2,
                new byte[]{0x50},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[0], PALETTE[1]});

        runPipeline(DemoSpriteModuleDataReader.ENCODE_FORMAT_I256RLE,
                new byte[]{(byte) 0x84, 0, 1, 2, 3},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[2], PALETTE[3]});

        runPipeline(DemoSpriteModuleDataReader.ENCODE_FORMAT_I127RLE,
                new byte[]{(byte) 0x82, 2, 3, 3},
                new int[]{PALETTE[2], PALETTE[2], PALETTE[3], PALETTE[3]});
    }

    @Test public void malformedArchiveIsRejectedBeforeAnySpritePipelineStage() {
        byte[] valid = archive(
                DemoSpriteModuleDataReader.ENCODE_FORMAT_I256,
                new byte[]{0, 1, 2, 3});
        byte[] truncated = java.util.Arrays.copyOf(valid, valid.length - 1);
        try {
            DemoSpriteArchiveReader.parse(truncated);
            fail("truncated archive payload must be rejected");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.TRUNCATED_PAYLOAD, expected.code());
        }
    }

    @Test public void fixturePayloadAndDecodedPixelsAreDetached() {
        byte[] archiveBytes = archive(
                DemoSpriteModuleDataReader.ENCODE_FORMAT_I256,
                new byte[]{0, 1, 2, 3});
        DemoSpriteArchiveReader parsed = DemoSpriteArchiveReader.parse(archiveBytes);
        byte[] first = parsed.copyPayload(SPRITE_ID);
        first[0] = 99;
        byte[] second = parsed.copyPayload(SPRITE_ID);
        assertEquals(0, second[0]);

        int[] decoded = runPipeline(
                DemoSpriteModuleDataReader.ENCODE_FORMAT_I256,
                new byte[]{0, 1, 2, 3},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[2], PALETTE[3]});
        decoded[0] = 0;
        assertEquals(PALETTE[0], runPipeline(
                DemoSpriteModuleDataReader.ENCODE_FORMAT_I256,
                new byte[]{0, 1, 2, 3},
                new int[]{PALETTE[0], PALETTE[1], PALETTE[2], PALETTE[3]})[0]);
    }
}
