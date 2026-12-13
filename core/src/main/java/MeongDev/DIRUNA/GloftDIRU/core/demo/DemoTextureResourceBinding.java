package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Provenance binding for one decoded legacy texture-table image.
 *
 * The image index is the zero-based decoded module-image index within the
 * selected .f chunk payload; it is not a foreground sprite slot.
 */
public final class DemoTextureResourceBinding {
    private final String contextId;
    private final String resourcePath;
    private final int chunkIndex;
    private final int textureSlot;
    private final int paletteIndex;
    private final int imageIndex;

    private DemoTextureResourceBinding(String contextId, String resourcePath,
            int chunkIndex, int textureSlot, int paletteIndex, int imageIndex) {
        this.contextId = contextId;
        this.resourcePath = resourcePath;
        this.chunkIndex = chunkIndex;
        this.textureSlot = textureSlot;
        this.paletteIndex = paletteIndex;
        this.imageIndex = imageIndex;
    }

    public static DemoTextureResourceBinding of(String contextId, String resourcePath,
            int chunkIndex, int textureSlot, int paletteIndex, int imageIndex) {
        if (contextId == null || contextId.trim().isEmpty()
                || resourcePath == null || resourcePath.trim().isEmpty()
                || !resourcePath.startsWith("/") || chunkIndex < 0
                || textureSlot < 0 || paletteIndex < 0 || imageIndex < 0) {
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "valid context, absolute resource path and non-negative texture indexes are required");
        }
        return new DemoTextureResourceBinding(contextId, resourcePath, chunkIndex,
                textureSlot, paletteIndex, imageIndex);
    }

    public String contextId() { return contextId; }
    public String resourcePath() { return resourcePath; }
    public int chunkIndex() { return chunkIndex; }
    public int textureSlot() { return textureSlot; }
    public int paletteIndex() { return paletteIndex; }
    public int imageIndex() { return imageIndex; }

    public String resourceKey() {
        return contextId + "|" + resourcePath + "|" + chunkIndex + "|"
                + textureSlot + "|" + paletteIndex + "|" + imageIndex;
    }
}
