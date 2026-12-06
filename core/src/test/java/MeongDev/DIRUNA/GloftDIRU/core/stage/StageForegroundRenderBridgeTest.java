package MeongDev.DIRUNA.GloftDIRU.core.stage;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoParseException;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawCommand;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteLoadedResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteMetadataReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpritePaletteReader;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceBinding;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceRegistry;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import static org.junit.Assert.*;

public final class StageForegroundRenderBridgeTest {
    private static final String CONTEXT = "stage:fixture";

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

    /** Seven 1x1 frames plus three three-frame animations, all using module zero. */
    private static byte[] spritePayload() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < 6; i++) u8(out, 0);

        u16(out, 1); // module count
        u8(out, 1); u8(out, 1); // module 0: 1x1

        u16(out, 7); // frame-module records
        for (int i = 0; i < 7; i++) {
            u8(out, 0); u8(out, 0); u8(out, 0); u8(out, 0);
        }

        u16(out, 7); // frame count
        for (int i = 0; i < 7; i++) {
            u8(out, 1); u8(out, 0); u16(out, i);
        }
        for (int i = 0; i < 7; i++) {
            u8(out, 0); u8(out, 0); u8(out, 1); u8(out, 1);
        }

        u16(out, 9); // three animation-frame records for each of three animations
        for (int animation = 0; animation < 3; animation++) {
            for (int frame = 0; frame < 3; frame++) {
                u8(out, frame); u8(out, 1); u8(out, 0); u8(out, 0); u8(out, 0);
            }
        }

        u16(out, 3); // animation count
        for (int i = 0; i < 3; i++) {
            u8(out, 3); u8(out, 0); u16(out, i * 3);
        }

        u16(out, DemoSpritePaletteReader.PIXEL_FORMAT_8888);
        u8(out, 2); u8(out, 1);
        u32(out, 0xFFFFFFFFL);
        u32(out, 0xFFFFFFFFL);
        u16(out, 0x5602); // I256
        u16(out, 1); u8(out, 0);
        return out.toByteArray();
    }

    private static DemoSpriteLoadedResource resource(int slot) {
        return resource(CONTEXT, slot, 0);
    }

    private static DemoSpriteLoadedResource resource(String context, int slot, int paletteIndex) {
        byte[] payload = spritePayload();
        DemoSpriteMetadataReader metadata = DemoSpriteMetadataReader.parse(payload);
        DemoSpritePaletteReader palette = DemoSpritePaletteReader.parse(payload, metadata);
        DemoSpriteResourceBinding binding = DemoSpriteResourceBinding.of(
                context, "/gen2.f", 8, slot,
                DemoSpriteResourceBinding.PalettePolicy.FIXED, 0, -1);
        return DemoSpriteLoadedResource.of(binding, metadata, palette, paletteIndex,
                new DemoSpriteModuleImage[]{
                        DemoSpriteModuleImage.of(1, 1, new int[]{0xFFFFFFFF})
                });
    }

    private static DemoSpriteResourceRegistry paletteRegistry() {
        DemoSpriteResourceRegistry registry = new DemoSpriteResourceRegistry();
        registry.install(resource(CONTEXT + ":palette:0", 45, 0));
        registry.install(resource(CONTEXT + ":palette:1", 45, 1));
        return registry;
    }

    private static DemoSpriteResourceRegistry registry(int... slots) {
        DemoSpriteResourceRegistry registry = new DemoSpriteResourceRegistry();
        for (int slot : slots) registry.install(resource(slot));
        return registry;
    }

    private static LegacyStagePreprocessingResult stage(int width, int height,
            int[] foreground) {
        int cells = width * height;
        return new LegacyStagePreprocessingResult(
                new StageGrid(width, height, new int[cells], new int[cells], foreground),
                new int[cells], new byte[cells], new byte[cells]);
    }

    @Test public void resolverUsesOnlyAuditedForegroundBindingsInPainterOrder() {
        // Rows: code 34, code 14, code 33, code 7 with metadata frame 1, code 5.
        int[] fg = {34, 14 | 0x0100, 33 | 0x0200, 7 | 0x2000, 5};
        StageForegroundRenderResolver.Result result =
                StageForegroundRenderResolver.resolve(stage(1, 5, fg), 0, 4);

        assertEquals(5, result.drawCount());
        assertEquals(0, result.unsupportedForegroundCells());
        assertEquals(0, result.suppressedDoorCells());
        assertEquals(0, result.emptyCells());

        StageForegroundRenderResolver.CellDraw c0 = result.draws().get(0);
        assertEquals(27, c0.spriteSlot());
        assertEquals(StageForegroundRenderResolver.DrawKind.ANIMATION_FRAME, c0.kind());
        assertEquals(2, c0.animationIndex());
        assertEquals(0, c0.frameIndex());

        StageForegroundRenderResolver.CellDraw c1 = result.draws().get(1);
        assertEquals(8, c1.spriteSlot());
        assertEquals(0, c1.animationIndex());
        assertEquals(1, c1.frameIndex());

        StageForegroundRenderResolver.CellDraw c2 = result.draws().get(2);
        assertEquals(22, c2.spriteSlot());
        assertEquals(2, c2.frameIndex());

        StageForegroundRenderResolver.CellDraw c3 = result.draws().get(3);
        assertEquals(56, c3.spriteSlot());
        assertEquals(StageForegroundRenderResolver.DrawKind.FRAME, c3.kind());
        assertEquals(1, c3.frameIndex());

        StageForegroundRenderResolver.CellDraw c4 = result.draws().get(4);
        assertEquals(11, c4.spriteSlot());
        assertEquals(1, c4.frameIndex()); // Angkor stage index 4.
        assertEquals(0, c4.pixelX());
        assertEquals(96, c4.pixelY());
    }

    @Test public void transitionFrameUsesWorldAndZeroBasedStageContext() {
        assertEquals(1, StageForegroundRenderResolver.resolve(
                stage(1,1,new int[]{5}),0,7).draws().get(0).frameIndex());
        assertEquals(1, StageForegroundRenderResolver.resolve(
                stage(1,1,new int[]{28}),1,8).draws().get(0).frameIndex());
        assertEquals(1, StageForegroundRenderResolver.resolve(
                stage(1,1,new int[]{5}),2,6).draws().get(0).frameIndex());
        assertEquals(0, StageForegroundRenderResolver.resolve(
                stage(1,1,new int[]{5}),2,5).draws().get(0).frameIndex());
    }

    @Test public void doorIsSuppressedOnTopRowAndAboveWaterCodes() {
        StageForegroundRenderResolver.Result top = StageForegroundRenderResolver.resolve(
                stage(1,1,new int[]{7}),0,0);
        assertEquals(0,top.drawCount());
        assertEquals(1,top.suppressedDoorCells());

        StageForegroundRenderResolver.Result aboveWater = StageForegroundRenderResolver.resolve(
                stage(1,2,new int[]{8,7}),0,0);
        assertEquals(0,aboveWater.drawCount());
        assertEquals(1,aboveWater.unsupportedForegroundCells());
        assertEquals(1,aboveWater.suppressedDoorCells());
    }

    @Test public void code8And9UseAuditedSprite45PaletteFallbackAndTickFrames() {
        StageForegroundRenderResolver.Result result = StageForegroundRenderResolver.resolve(
                stage(3,1,new int[]{8, 9 | 0x100, 8 | 0x200}), 0, 0, 20);
        assertEquals(3, result.drawCount());
        assertEquals(0, result.unsupportedForegroundCells());

        assertEquals(45, result.draws().get(0).spriteSlot());
        assertEquals(1, result.draws().get(0).paletteIndex());
        assertEquals(0, result.draws().get(0).frameIndex());

        assertEquals(45, result.draws().get(1).spriteSlot());
        assertEquals(0, result.draws().get(1).paletteIndex());
        assertEquals(1, result.draws().get(1).frameIndex());

        assertEquals(1, result.draws().get(2).paletteIndex());
        assertEquals(6, result.draws().get(2).frameIndex());

        StageForegroundRenderResolver.Result dynamic = StageForegroundRenderResolver.resolve(
                stage(1, 1, new int[]{9 | 0x200}), 0, 0, 24);
        assertEquals(1, dynamic.draws().get(0).frameIndex());
    }

    @Test public void unknownForegroundCodesRemainExplicitlyUnsupported() {
        StageForegroundRenderResolver.Result result = StageForegroundRenderResolver.resolve(
                stage(3,1,new int[]{0,8,222}),0,0);
        assertEquals(1,result.unsupportedForegroundCells());
        assertEquals(1,result.emptyCells());
        assertEquals(1,result.drawCount());
        assertEquals(45,result.draws().get(0).spriteSlot());
    }

    @Test public void buildsImmutableRenderFrameFromRegistrySnapshot() {
        DemoSpriteResourceRegistry registry = registry(8,11,22,27,56);
        int[] fg = {34,14 | 0x0100,33 | 0x0200,7 | 0x2000,5};
        StageForegroundRenderBridge.BuiltFrame built =
                StageForegroundRenderBridge.build(stage(1,5,fg),0,4,
                        CONTEXT,registry,77);

        assertEquals(5,built.drawPlanCount());
        assertEquals(77,built.frame().simulationTick());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,
                built.frame().drawPlan(0).kind());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,
                built.frame().drawPlan(1).kind());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME,
                built.frame().drawPlan(2).kind());
        assertEquals(1, built.frame().drawPlan(1).animationFrame().animationFrameIndex());
        assertEquals(2, built.frame().drawPlan(2).animationFrame().animationFrameIndex());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,
                built.frame().drawPlan(3).kind());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,
                built.frame().drawPlan(4).kind());
        assertEquals(96,built.frame().drawPlan(4).y());
    }

    @Test public void code8And9BuildPaletteSeparatedDrawPlans() {
        DemoSpriteResourceRegistry registry = paletteRegistry();
        int[] fg = {8, 9 | 0x100, 8 | 0x200};
        StageForegroundRenderBridge.BuiltFrame built =
                StageForegroundRenderBridge.build(stage(3, 1, fg), 0, 0,
                        CONTEXT, registry, 20);
        assertEquals(3, built.drawPlanCount());
        assertEquals(0, built.unsupportedForegroundCells());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,
                built.frame().drawPlan(0).kind());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,
                built.frame().drawPlan(1).kind());
        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.COMPOSITE_FRAME,
                built.frame().drawPlan(2).kind());
        assertEquals(24, built.frame().drawPlan(1).x());
        assertEquals(48, built.frame().drawPlan(2).x());
        assertEquals(6, built.frame().drawPlan(2).composition().frameIndex());
    }

    @Test public void missingSpriteSlotFailsBeforePublishingFrame() {
        try {
            StageForegroundRenderBridge.build(stage(1,1,new int[]{34}),0,0,
                    CONTEXT,new DemoSpriteResourceRegistry(),0);
            fail("missing sprite slot must fail closed");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.MISSING_ID,expected.code());
        }
    }

    @Test public void rejectsInvalidStageContextAndSimulationTick() {
        DemoSpriteResourceRegistry registry = registry(11,27);
        try {
            StageForegroundRenderBridge.build(null,0,0,CONTEXT,registry,0);
            fail("missing stage");
        } catch (IllegalArgumentException expected) { }
        try {
            StageForegroundRenderBridge.build(stage(1,1,new int[]{34}),3,0,
                    CONTEXT,registry,0);
            fail("invalid world");
        } catch (IllegalArgumentException expected) { }
        try {
            StageForegroundRenderBridge.build(stage(1,1,new int[]{34}),0,0,
                    CONTEXT,registry,-1);
            fail("negative tick");
        } catch (IllegalArgumentException expected) { }
    }

    @Test public void preprocessingInputIsNotMutated() {
        int[] fg = {34,14,33,7 | 0x2000,5};
        int[] original = fg.clone();
        LegacyStagePreprocessingResult preprocessing = stage(1,5,fg);
        DemoSpriteResourceRegistry registry = registry(8,11,22,27,56);
        StageForegroundRenderBridge.build(preprocessing,0,4,CONTEXT,registry,3);
        assertArrayEquals(original,fg);
        assertArrayEquals(original,preprocessing.transformedStage().copyForegroundLayer());
    }
}
