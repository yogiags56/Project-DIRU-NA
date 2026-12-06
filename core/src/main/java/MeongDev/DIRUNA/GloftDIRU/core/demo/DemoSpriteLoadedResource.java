package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable decoded sprite resource owned by the native resource registry.
 * The object contains no Android Bitmap and does not retain archive payload bytes.
 */
public final class DemoSpriteLoadedResource {
    private final DemoSpriteResourceBinding binding;
    private final DemoSpriteMetadataReader metadata;
    private final DemoSpritePaletteReader palette;
    private final int selectedPaletteIndex;
    private final DemoSpriteModuleImage[] moduleImages;

    private DemoSpriteLoadedResource(DemoSpriteResourceBinding binding,
            DemoSpriteMetadataReader metadata, DemoSpritePaletteReader palette,
            int selectedPaletteIndex, DemoSpriteModuleImage[] moduleImages) {
        this.binding = binding;
        this.metadata = metadata;
        this.palette = palette;
        this.selectedPaletteIndex = selectedPaletteIndex;
        this.moduleImages = moduleImages.clone();
    }

    /** Compatibility factory: selects palette zero when a palette is available. */
    public static DemoSpriteLoadedResource of(DemoSpriteResourceBinding binding,
            DemoSpriteMetadataReader metadata, DemoSpritePaletteReader palette,
            DemoSpriteModuleImage[] moduleImages) {
        return of(binding, metadata, palette, 0, moduleImages);
    }

    public static DemoSpriteLoadedResource of(DemoSpriteResourceBinding binding,
            DemoSpriteMetadataReader metadata, DemoSpritePaletteReader palette,
            int selectedPaletteIndex, DemoSpriteModuleImage[] moduleImages) {
        if (binding == null || metadata == null || palette == null || moduleImages == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "binding, metadata, palette and module images are required");
        if (selectedPaletteIndex < 0 || selectedPaletteIndex >= palette.paletteCount())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    selectedPaletteIndex, "selected palette is outside the parsed palette table");
        if (moduleImages.length != metadata.moduleCount())
            throw new DemoParseException(DemoParseException.Code.INVALID_COUNT, 0,
                    "decoded module image count must match sprite metadata");
        for (int i = 0; i < moduleImages.length; i++) {
            DemoSpriteModuleImage image = moduleImages[i];
            if (image == null)
                throw new DemoParseException(DemoParseException.Code.MISSING_ID, i,
                        "decoded module image is missing");
            if (image.width() != metadata.moduleWidth(i)
                    || image.height() != metadata.moduleHeight(i))
                throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, i,
                        "decoded module dimensions differ from metadata");
        }
        return new DemoSpriteLoadedResource(binding, metadata, palette,
                selectedPaletteIndex, moduleImages);
    }

    public DemoSpriteResourceBinding binding() { return binding; }
    public DemoSpriteMetadataReader metadata() { return metadata; }
    public DemoSpritePaletteReader palette() { return palette; }
    public int selectedPaletteIndex() { return selectedPaletteIndex; }
    public int moduleCount() { return moduleImages.length; }

    public DemoSpriteModuleImage moduleImage(int index) {
        if (index < 0 || index >= moduleImages.length)
            throw new IndexOutOfBoundsException("module " + index);
        return moduleImages[index];
    }

    /** Returns a detached array; individual module images are immutable. */
    public DemoSpriteModuleImage[] copyModuleImages() {
        return moduleImages.clone();
    }
}
