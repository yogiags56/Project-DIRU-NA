package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Deterministic subset of the source's conditional generated-sprite loader.
 * Only source-audited optional destinations are emitted; unknown chunks are
 * deliberately not guessed or scheduled here.
 */
public final class DemoConditionalSpriteLoadPlanner {
    public enum Kind { SPRITE_SLOT, TEXTURE_SLOT }

    public static final class Request {
        private final int generatedChunkIndex;
        private final String resourcePath;
        private final int localChunkIndex;
        private final Kind kind;
        private final int destinationSlot;
        private final int paletteIndex;

        private Request(int generatedChunkIndex, String resourcePath, int localChunkIndex,
                Kind kind, int destinationSlot, int paletteIndex) {
            this.generatedChunkIndex = generatedChunkIndex;
            this.resourcePath = resourcePath;
            this.localChunkIndex = localChunkIndex;
            this.kind = kind;
            this.destinationSlot = destinationSlot;
            this.paletteIndex = paletteIndex;
        }

        public int generatedChunkIndex() { return generatedChunkIndex; }
        public String resourcePath() { return resourcePath; }
        public int localChunkIndex() { return localChunkIndex; }
        public Kind kind() { return kind; }
        public int destinationSlot() { return destinationSlot; }
        /** -1 means the source path does not select a palette here. */
        public int paletteIndex() { return paletteIndex; }
    }

    private DemoConditionalSpriteLoadPlanner() { }

    public static List<Request> plan(DemoStageResourceFeatures features,
            int worldIndex, int waterTexturePalette, int waterEnvironmentPalette) {
        if (features == null || worldIndex < 0
                || waterTexturePalette < -1 || waterEnvironmentPalette < -1)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "valid features, world and palette selectors are required");

        List<Request> out = new ArrayList<Request>();

        // AUDIT-016: gen0.f chunk 2 conditionally creates texture arrays.
        if (features.requiresWaterBreathingPotion()) {
            out.add(request(2, Kind.TEXTURE_SLOT, 24, waterTexturePalette));
        }
        if (features.hasWaterEnvironment()) {
            out.add(request(2, Kind.TEXTURE_SLOT, 25, waterEnvironmentPalette));
        }

        // AUDIT-016: generated chunk 24 is created only for fan-pot stages.
        if (features.requiresFanPot()) {
            out.add(request(24, Kind.SPRITE_SLOT, 57, -1));
        }

        // AUDIT-016: generated chunk 28 -> sprite slot 45 only for potion stages.
        if (features.requiresWaterBreathingPotion()) {
            out.add(request(28, Kind.SPRITE_SLOT, 45, -1));
        }

        return Collections.unmodifiableList(out);
    }

    private static Request request(int generatedChunk, Kind kind,
            int destinationSlot, int palette) {
        int fileIndex = generatedChunk / 10;
        int localIndex = generatedChunk % 10;
        return new Request(generatedChunk, "/gen" + fileIndex + ".f",
                localIndex, kind, destinationSlot, palette);
    }
}
