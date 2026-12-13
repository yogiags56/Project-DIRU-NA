package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Loads one decoded image from a source-audited .f resource chunk into the
 * texture registry. Texture slots remain separate from sprite slots.
 */
public final class DemoTextureArchiveResourceProvider {
    private DemoTextureArchiveResourceProvider() { }

    public interface ResourceFileSource extends DemoFResourceSpriteChunkSource.ResourceFileSource { }

    public static DemoTextureImage load(DemoTextureResourceBinding binding,
            ResourceFileSource source, DemoTextureResourceRegistry registry) {
        if (binding == null || source == null || registry == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "texture binding, resource source and texture registry are required");

        byte[] file = source.readResourceFile(binding.resourcePath());
        if (file == null)
            throw new DemoParseException(DemoParseException.Code.MISSING_ID,
                    binding.chunkIndex(), "resource file not found: " + binding.resourcePath());

        byte[] payload = DemoFChunkFileReader.parse(file).copyChunk(binding.chunkIndex());
        DemoSpriteMetadataReader metadata = DemoSpriteMetadataReader.parse(payload);
        if (metadata.moduleCount() == 0)
            throw new DemoParseException(DemoParseException.Code.INVALID_COUNT, 0,
                    "texture chunk contains no decoded image modules");

        DemoSpritePaletteReader palette = DemoSpritePaletteReader.parse(payload, metadata);
        if (binding.paletteIndex() >= palette.paletteCount())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    binding.paletteIndex(), "requested texture palette is not present");

        DemoSpriteModuleDataReader moduleData =
                DemoSpriteModuleDataReader.parse(payload, metadata, palette);
        if (binding.imageIndex() >= metadata.moduleCount())
            throw new DemoParseException(DemoParseException.Code.MISSING_ID,
                    binding.imageIndex(), "requested texture image index is not present");

        DemoSpriteModuleImage decoded = DemoSpriteModuleImage.decode(
                moduleData, metadata, binding.imageIndex(), palette, binding.paletteIndex());
        DemoTextureImage image = DemoTextureImage.of(binding.contextId(),
                binding.resourcePath(), binding.chunkIndex(), binding.textureSlot(),
                binding.paletteIndex(), binding.imageIndex(), decoded);

        // Publish only after the complete immutable image has decoded and validated.
        registry.install(image);
        return image;
    }
}
