package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable decoded sprite resource owned by the native resource registry.
 * The object contains no Android Bitmap and does not retain archive payload bytes.
 */
public final class DemoSpriteLoadedResource {
    private final DemoSpriteResourceBinding binding;
    private final DemoSpriteMetadataReader metadata;
    private final DemoSpritePaletteReader palette;
    private final DemoSpriteModuleImage[] moduleImages;

    private DemoSpriteLoadedResource(DemoSpriteResourceBinding binding,
            DemoSpriteMetadataReader metadata, DemoSpritePaletteReader palette,
            DemoSpriteModuleImage[] moduleImages) {
        this.binding = binding;
        this.metadata = metadata;
        this.palette = palette;
        this.moduleImages = moduleImages.clone();
    }

    public static DemoSpriteLoadedResource of(DemoSpriteResourceBinding binding,
            DemoSpriteMetadataReader metadata, DemoSpritePaletteReader palette,
            DemoSpriteModuleImage[] moduleImages) {
        if (binding == null || metadata == null || palette == null || moduleImages == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "binding, metadata, palette and module images are required");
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
        return new DemoSpriteLoadedResource(binding, metadata, palette, moduleImages);
    }

    public DemoSpriteResourceBinding binding() { return binding; }
    public DemoSpriteMetadataReader metadata() { return metadata; }
    public DemoSpritePaletteReader palette() { return palette; }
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
