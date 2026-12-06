package MeongDev.DIRUNA.GloftDIRU.core.demo;

import org.junit.Test;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

/** Integration of timeline -> animator command -> renderer-neutral draw plan. */
public final class DemoAnimatorRenderPlanIntegrationTest {
    private static void u8(ByteArrayOutputStream o, int v) { o.write(v & 255); }
    private static void u16(ByteArrayOutputStream o, int v) { u8(o, v); u8(o, v >>> 8); }

    private static DemoSpriteMetadataReader metadata() {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (int i = 0; i < 6; i++) u8(o, 0);
        u16(o, 1);                 // one module
        u8(o, 1); u8(o, 1);       // 1x1
        u16(o, 1);                 // one frame-module placement
        u8(o, 0); u8(o, 0); u8(o, 0); u8(o, 0);
        u16(o, 1);                 // one frame
        u8(o, 1); u8(o, 0); u16(o, 0);
        u8(o, 0); u8(o, 0); u8(o, 1); u8(o, 1); // frame bounds
        u16(o, 1);                 // one animation-frame record
        u8(o, 0); u8(o, 2); u8(o, 0); u8(o, 0); u8(o, 0);
        u16(o, 1);                 // one animation
        u8(o, 1); u8(o, 0); u16(o, 0);
        return DemoSpriteMetadataReader.parse(o.toByteArray());
    }

    @Test public void resolvesOneAnimationFrameIntoOneRenderableModuleLayer() {
        DemoSpriteMetadataReader metadata = metadata();
        DemoSpriteModuleImage[] images = {
                DemoSpriteModuleImage.of(1, 1, new int[]{0xFF123456})
        };

        DemoSpriteAnimatorTimeline timeline = DemoSpriteAnimatorTimeline.initial();
        DemoSpriteAnimatorTransform.Position local =
                DemoSpriteAnimatorTransform.initial(12, 34);
        DemoSpriteAnimatorDrawCommand command = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, timeline, local, new int[]{100}, new int[]{200}, 0);

        DemoSpriteAnimatorDrawPlan plan = DemoSpriteAnimatorDrawPlan.resolve(
                command, metadata, images);

        assertEquals(DemoSpriteAnimatorDrawCommand.Kind.ANIMATION_FRAME, plan.kind());
        assertEquals(112, plan.x());
        assertEquals(234, plan.y());
        assertNotNull(plan.animationFrame());
        assertEquals(0, plan.animationFrame().frameIndex());
        assertNotNull(plan.composition());
        assertEquals(1, plan.composition().layerCount());
        DemoSpriteFrameCompositor.Layer layer = plan.composition().layer(0);
        assertEquals(0, layer.moduleId());
        assertEquals(112, layer.x());
        assertEquals(234, layer.y());
        assertEquals(0xFF123456, layer.image().argbAt(0, 0));
    }

    @Test public void missingDecodedModuleFailsClosedDuringPlanResolution() {
        DemoSpriteMetadataReader metadata = metadata();
        DemoSpriteAnimatorDrawCommand command = DemoSpriteAnimatorDrawCommandBuilder.build(
                true, DemoSpriteAnimatorTimeline.initial(),
                DemoSpriteAnimatorTransform.initial(0, 0), new int[0], new int[0], 0);
        try {
            DemoSpriteAnimatorDrawPlan.resolve(command, metadata, new DemoSpriteModuleImage[0]);
            fail("missing module image must fail closed");
        } catch (DemoParseException expected) {
            assertEquals(DemoParseException.Code.INVALID_ARGUMENT, expected.code());
        }
    }
}
