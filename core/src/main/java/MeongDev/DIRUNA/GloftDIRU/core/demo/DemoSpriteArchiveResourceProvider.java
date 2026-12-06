package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Platform-neutral provider that turns one resolved archive chunk into a
 * fully decoded immutable sprite resource, then publishes it atomically.
 *
 * The archive container is deliberately behind SpriteChunkSource: .f chunk
 * archives and demoSpr.bin sprite-ID catalogs are not assumed to share a
 * binary layout or identifier namespace.
 */
public final class DemoSpriteArchiveResourceProvider {
    public interface SpriteChunkSource {
        /** Returns one detached sprite payload for the given resource path/local chunk. */
        byte[] readSpritePayload(String resourcePath, int chunkIndex);
    }

    private DemoSpriteArchiveResourceProvider() { }

    /**
     * Loads exactly one sprite binding. The registry is mutated only after
     * metadata, palette, every module and the final immutable resource validate.
     */
    public static DemoSpriteLoadedResource load(DemoSpriteResourceBinding binding,
            SpriteChunkSource source, DemoSpriteResourceRegistry registry,
            int paletteIndex) {
        if (binding == null || source == null || registry == null || paletteIndex < 0)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "binding, chunk source, registry and non-negative palette are required");

        byte[] payload = source.readSpritePayload(binding.resourcePath(), binding.chunkIndex());
        if (payload == null)
            throw new DemoParseException(DemoParseException.Code.MISSING_ID,
                    binding.chunkIndex(), "archive source returned no sprite payload");
        byte[] detachedPayload = payload.clone();

        DemoSpriteMetadataReader metadata = DemoSpriteMetadataReader.parse(detachedPayload);
        if (metadata.moduleCount() == 0)
            throw new DemoParseException(DemoParseException.Code.INVALID_COUNT, 0,
                    "sprite payload contains no decodable modules");

        DemoSpritePaletteReader palette =
                DemoSpritePaletteReader.parse(detachedPayload, metadata);
        if (paletteIndex >= palette.paletteCount())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    paletteIndex, "requested palette is not present in sprite payload");

        DemoSpriteModuleDataReader moduleData =
                DemoSpriteModuleDataReader.parse(detachedPayload, metadata, palette);
        DemoSpriteModuleImage[] images =
                new DemoSpriteModuleImage[metadata.moduleCount()];
        for (int i = 0; i < images.length; i++) {
            int[] argb = DemoSpritePixelDecoder.decodeArgb(
                    moduleData, metadata, i, palette, paletteIndex);
            images[i] = DemoSpriteModuleImage.of(
                    metadata.moduleWidth(i), metadata.moduleHeight(i), argb);
        }

        DemoSpriteLoadedResource loaded = DemoSpriteLoadedResource.of(
                binding, metadata, palette, paletteIndex, images);
        registry.install(loaded);
        return loaded;
    }

    /** Resolves a sprite-slot request against a context-scoped manifest. */
    public static DemoSpriteLoadedResource load(
            String contextId, DemoConditionalSpriteLoadPlanner.Request request,
            DemoSpriteResourceManifest manifest, SpriteChunkSource source,
            DemoSpriteResourceRegistry registry, int paletteIndex) {
        if (request == null || manifest == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "load request and resource manifest are required");
        if (request.kind() != DemoConditionalSpriteLoadPlanner.Kind.SPRITE_SLOT)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    request.generatedChunkIndex(), "texture-slot request cannot load a sprite");
        DemoSpriteResourceBinding binding =
                manifest.require(contextId, request.destinationSlot());
        if (!binding.resourcePath().equals(request.resourcePath())
                || binding.chunkIndex() != request.localChunkIndex())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    request.generatedChunkIndex(),
                    "manifest binding does not match planned archive path/chunk");
        return load(binding, source, registry, paletteIndex);
    }
}
