package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Source-audited stage texture bindings. These entries describe legacy
 * resource provenance only; they do not claim that stage placement or visual
 * parity has been validated.
 */
public final class DemoStageTextureResourceManifest {
    public static final int ANGKOR_WORLD_INDEX = 0;
    public static final int ANGKOR_BASE_WATER_TEXTURE_SLOT = 8;
    public static final String ANGKOR_STAGE_RESOURCE = "/0.f";
    public static final int ANGKOR_BASE_WATER_CHUNK = 3;
    public static final int ANGKOR_BASE_WATER_PALETTE = 0;
    public static final int ANGKOR_BASE_WATER_IMAGE = 0;

    private DemoStageTextureResourceManifest() { }

    /**
     * Returns the source-audited Angkor base-water resource binding.
     * The caller supplies a unique stage/world context for registry isolation.
     */
    public static DemoTextureResourceBinding angkorBaseWater(String contextId) {
        return DemoTextureResourceBinding.of(contextId, ANGKOR_STAGE_RESOURCE,
                ANGKOR_BASE_WATER_CHUNK, ANGKOR_BASE_WATER_TEXTURE_SLOT,
                ANGKOR_BASE_WATER_PALETTE, ANGKOR_BASE_WATER_IMAGE);
    }
}
