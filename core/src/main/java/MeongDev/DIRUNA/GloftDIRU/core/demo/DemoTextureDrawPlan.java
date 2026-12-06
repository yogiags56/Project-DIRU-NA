package MeongDev.DIRUNA.GloftDIRU.core.demo;

/** Immutable image-layer draw request for a decoded legacy texture image. */
public final class DemoTextureDrawPlan {
    private final DemoTextureImage image;
    private final int x;
    private final int y;

    private DemoTextureDrawPlan(DemoTextureImage image, int x, int y) {
        this.image = image;
        this.x = x;
        this.y = y;
    }

    public static DemoTextureDrawPlan at(DemoTextureImage image, int x, int y) {
        if (image == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT,
                    0, "decoded texture image is required");
        return new DemoTextureDrawPlan(image, x, y);
    }

    public DemoTextureImage image() { return image; }
    public int x() { return x; }
    public int y() { return y; }
}
