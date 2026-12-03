package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable decoded view of one sprite payload for renderer consumption.
 *
 * Parsing follows the audited payload order: structural metadata, palette,
 * module-data table, then decoded ARGB module images. The caller chooses the
 * palette explicitly because source resource loading can be world/mode dependent.
 */
public final class DemoSpriteResource {
    private final DemoSpriteMetadataReader metadata;
    private final DemoSpritePaletteReader palette;
    private final DemoSpriteModuleDataReader moduleData;
    private final DemoSpriteModuleImage[] moduleImages;
    private final int paletteIndex;

    private DemoSpriteResource(DemoSpriteMetadataReader metadata,
            DemoSpritePaletteReader palette, DemoSpriteModuleDataReader moduleData,
            DemoSpriteModuleImage[] moduleImages, int paletteIndex) {
        this.metadata = metadata;
        this.palette = palette;
        this.moduleData = moduleData;
        this.moduleImages = moduleImages.clone();
        this.paletteIndex = paletteIndex;
    }

    /** Decode every module using the explicitly selected palette. */
    public static DemoSpriteResource decode(byte[] payload, int paletteIndex) {
        if (payload == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "sprite payload is required");
        DemoSpriteMetadataReader metadata = DemoSpriteMetadataReader.parse(payload);
        DemoSpritePaletteReader palette = DemoSpritePaletteReader.parse(payload, metadata);
        if (paletteIndex < 0 || paletteIndex >= palette.paletteCount())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    metadata.imageDataOffset(), "selected palette index is unavailable");
        DemoSpriteModuleDataReader moduleData =
                DemoSpriteModuleDataReader.parse(payload, metadata, palette);
        DemoSpriteModuleImage[] images = new DemoSpriteModuleImage[metadata.moduleCount()];
        for (int i = 0; i < images.length; i++) {
            images[i] = DemoSpriteModuleImage.decode(
                    moduleData, metadata, i, palette, paletteIndex);
        }
        return new DemoSpriteResource(metadata, palette, moduleData, images, paletteIndex);
    }

    public DemoSpriteMetadataReader metadata() { return metadata; }
    public DemoSpritePaletteReader palette() { return palette; }
    public DemoSpriteModuleDataReader moduleData() { return moduleData; }
    public int paletteIndex() { return paletteIndex; }
    public int moduleCount() { return moduleImages.length; }

    public DemoSpriteModuleImage moduleImage(int index) {
        if (index < 0 || index >= moduleImages.length)
            throw new IndexOutOfBoundsException("module " + index);
        return moduleImages[index];
    }

    /** Returns a detached array; contained module images are immutable. */
    public DemoSpriteModuleImage[] copyModuleImages() {
        return moduleImages.clone();
    }
}
