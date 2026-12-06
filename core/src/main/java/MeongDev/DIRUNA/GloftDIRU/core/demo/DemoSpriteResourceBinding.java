package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Source-provenance binding between a gameplay context/legacy slot and one
 * sprite archive chunk. This is an identity descriptor, not a visual label.
 */
public final class DemoSpriteResourceBinding {
    public enum PalettePolicy {
        NONE,
        FIXED,
        HERO_SAVE_BYTE_MINUS_FOUR
    }

    private final String contextId;
    private final String resourcePath;
    private final int chunkIndex;
    private final int legacySlot;
    private final PalettePolicy palettePolicy;
    private final int fixedPaletteIndex;
    private final int initialAnimationIndex;

    private DemoSpriteResourceBinding(String contextId, String resourcePath,
            int chunkIndex, int legacySlot, PalettePolicy palettePolicy,
            int fixedPaletteIndex, int initialAnimationIndex) {
        this.contextId = contextId;
        this.resourcePath = resourcePath;
        this.chunkIndex = chunkIndex;
        this.legacySlot = legacySlot;
        this.palettePolicy = palettePolicy;
        this.fixedPaletteIndex = fixedPaletteIndex;
        this.initialAnimationIndex = initialAnimationIndex;
    }

    public static DemoSpriteResourceBinding of(String contextId, String resourcePath,
            int chunkIndex, int legacySlot, PalettePolicy palettePolicy,
            int fixedPaletteIndex, int initialAnimationIndex) {
        if (contextId == null || contextId.trim().isEmpty()
                || resourcePath == null || resourcePath.trim().isEmpty()
                || !resourcePath.startsWith("/")
                || chunkIndex < 0 || legacySlot < 0
                || palettePolicy == null || initialAnimationIndex < -1) {
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "valid context, absolute resource path, chunk, slot and policies are required");
        }
        if (palettePolicy == PalettePolicy.FIXED && fixedPaletteIndex < 0)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "fixed palette index must be non-negative");
        if (palettePolicy != PalettePolicy.FIXED && fixedPaletteIndex != -1)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "fixed palette index must be -1 unless policy is FIXED");
        return new DemoSpriteResourceBinding(contextId, resourcePath, chunkIndex,
                legacySlot, palettePolicy, fixedPaletteIndex, initialAnimationIndex);
    }

    public String contextId() { return contextId; }
    public String resourcePath() { return resourcePath; }
    public int chunkIndex() { return chunkIndex; }
    public int legacySlot() { return legacySlot; }
    public PalettePolicy palettePolicy() { return palettePolicy; }
    /** Returns -1 when this resource has no palette selection policy. */
    public int paletteIndexFor(int saveByte8) {
        switch (palettePolicy) {
            case NONE: return -1;
            case FIXED: return fixedPaletteIndex;
            case HERO_SAVE_BYTE_MINUS_FOUR:
                int index = saveByte8 - 4;
                if (index < 0)
                    throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                            "hero palette selector resolves below zero");
                return index;
            default: throw new IllegalStateException("unsupported palette policy");
        }
    }
    /** Returns -1 when the source audit did not establish an initial animation. */
    public int initialAnimationIndex() { return initialAnimationIndex; }

    String key() { return contextId + "#" + legacySlot; }
}
