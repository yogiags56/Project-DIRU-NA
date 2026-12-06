package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable, source-bound decoded image from the legacy game's texture table.
 *
 * Texture images are intentionally distinct from foreground sprite-slot
 * selection: a legacy texture slot can be populated from a sprite archive
 * chunk and then drawn as an image layer. The decoded pixels are immutable
 * and platform-neutral; Android Bitmap ownership belongs to the app renderer.
 */
public final class DemoTextureImage {
    private final String contextId;
    private final String resourcePath;
    private final int chunkIndex;
    private final int legacyTextureSlot;
    private final int paletteIndex;
    private final int imageIndex;
    private final DemoSpriteModuleImage pixels;

    private DemoTextureImage(String contextId, String resourcePath,
            int chunkIndex, int legacyTextureSlot, int paletteIndex,
            int imageIndex, DemoSpriteModuleImage pixels) {
        this.contextId = contextId;
        this.resourcePath = resourcePath;
        this.chunkIndex = chunkIndex;
        this.legacyTextureSlot = legacyTextureSlot;
        this.paletteIndex = paletteIndex;
        this.imageIndex = imageIndex;
        this.pixels = pixels;
    }

    public static DemoTextureImage of(String contextId, String resourcePath,
            int chunkIndex, int legacyTextureSlot, int paletteIndex,
            int imageIndex, DemoSpriteModuleImage pixels) {
        if (contextId == null || contextId.trim().isEmpty()
                || resourcePath == null || !resourcePath.startsWith("/")
                || chunkIndex < 0 || legacyTextureSlot < 0
                || paletteIndex < 0 || imageIndex < 0 || pixels == null) {
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "texture provenance, non-negative indexes and decoded pixels are required");
        }
        return new DemoTextureImage(contextId, resourcePath, chunkIndex,
                legacyTextureSlot, paletteIndex, imageIndex, pixels);
    }

    public String contextId() { return contextId; }
    public String resourcePath() { return resourcePath; }
    public int chunkIndex() { return chunkIndex; }
    public int legacyTextureSlot() { return legacyTextureSlot; }
    public int paletteIndex() { return paletteIndex; }
    public int imageIndex() { return imageIndex; }
    public int width() { return pixels.width(); }
    public int height() { return pixels.height(); }
    public int argbAt(int x, int y) { return pixels.argbAt(x, y); }
    public int[] copyArgb() { return pixels.copyArgb(); }

    /** Stable resource identity; decoded image object identity remains cache identity. */
    public String resourceKey() {
        return contextId + "|" + resourcePath + "|" + chunkIndex + "|"
                + legacyTextureSlot + "|" + paletteIndex + "|" + imageIndex;
    }
}
