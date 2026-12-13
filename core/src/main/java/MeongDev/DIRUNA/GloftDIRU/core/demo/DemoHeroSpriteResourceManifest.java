package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Audited hero sprite resource binding. The optional auxiliary animator is
 * intentionally not included until its palette and lifecycle are separately
 * proven from source.
 */
public final class DemoHeroSpriteResourceManifest {
    public static final String HERO_RESOURCE_PATH = "/o.f";
    public static final int HERO_CHUNK_INDEX = 0;
    public static final int HERO_ANIMATOR_SLOT = 0;
    public static final int HERO_PALETTE_SAVE_BYTE_OFFSET = 8;
    public static final int HERO_PALETTE_BIAS = 4;

    private DemoHeroSpriteResourceManifest() { }

    public static DemoSpriteResourceBinding hero(String contextId) {
        return DemoSpriteResourceBinding.of(contextId, HERO_RESOURCE_PATH,
                HERO_CHUNK_INDEX, HERO_ANIMATOR_SLOT,
                DemoSpriteResourceBinding.PalettePolicy.HERO_SAVE_BYTE_MINUS_FOUR,
                -1, -1);
    }

    /** Resolve the source-observed palette expression: save byte 8 minus four. */
    public static int heroPaletteIndex(int saveByte8) {
        return hero("manifest-validation").paletteIndexFor(saveByte8);
    }

    /**
     * Load and atomically publish the hero sprite in its context-scoped slot.
     * The provider installs only after all archive data and modules decode.
     */
    public static DemoSpriteLoadedResource loadHero(String contextId, int saveByte8,
            DemoSpriteArchiveResourceProvider.SpriteChunkSource source,
            DemoSpriteResourceRegistry registry) {
        DemoSpriteResourceBinding binding = hero(contextId);
        int paletteIndex = binding.paletteIndexFor(saveByte8);
        return DemoSpriteArchiveResourceProvider.load(binding, source, registry, paletteIndex);
    }
}
