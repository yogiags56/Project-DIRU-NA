package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Connects source-backed texture loading and the scene's immutable draw plans.
 *
 * A stage host owns one bridge for its texture registry and resource source.
 * The bridge keeps texture lookup context-scoped and exposes explicit context
 * release for stage transitions and stopped worlds.
 */
public final class DemoTextureSceneBridge {
    private final DemoTextureResourceRegistry registry;
    private final DemoTextureArchiveResourceProvider.ResourceFileSource source;

    public DemoTextureSceneBridge(DemoTextureResourceRegistry registry,
            DemoTextureArchiveResourceProvider.ResourceFileSource source) {
        if (registry == null || source == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "texture registry and resource source are required");
        this.registry = registry;
        this.source = source;
    }

    /** Loads and validates the requested texture before creating its scene layer. */
    public DemoTextureDrawPlan loadPlan(DemoTextureResourceBinding binding, int x, int y) {
        DemoTextureImage image = DemoTextureArchiveResourceProvider.load(binding, source, registry);
        return DemoTextureDrawPlan.at(image, x, y);
    }

    /**
     * Loads the source-audited Angkor base-water texture and creates its scene
     * layer. Coordinates are supplied by the stage layout caller; this method
     * deliberately does not guess world placement.
     */
    public DemoTextureDrawPlan loadAngkorBaseWaterPlan(String contextId, int x, int y) {
        return loadPlan(DemoStageTextureResourceManifest.angkorBaseWater(contextId), x, y);
    }

    /** Builds a plan from an already-loaded texture in the requested stage context. */
    public DemoTextureDrawPlan plan(String contextId, int textureSlot, int x, int y) {
        return DemoTextureDrawPlan.at(registry.require(contextId, textureSlot), x, y);
    }

    /** Releases all texture resources owned by a stage/world context. */
    public int releaseContext(String contextId) {
        return registry.releaseContext(contextId);
    }

    public DemoTextureResourceRegistry registry() { return registry; }
}
