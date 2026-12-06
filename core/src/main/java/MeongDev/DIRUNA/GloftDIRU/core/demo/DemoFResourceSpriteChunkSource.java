package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Concrete .f container adapter for the archive resource provider.
 * Resource-file access is supplied by the host (Android assets, test fixture,
 * or another approved source); this class owns no Android dependencies.
 */
public final class DemoFResourceSpriteChunkSource
        implements DemoSpriteArchiveResourceProvider.SpriteChunkSource {

    public interface ResourceFileSource {
        /** Returns the complete resource file bytes, or null when absent. */
        byte[] readResourceFile(String absoluteResourcePath);
    }

    private final ResourceFileSource fileSource;

    public DemoFResourceSpriteChunkSource(ResourceFileSource fileSource) {
        if (fileSource == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "resource file source is required");
        this.fileSource = fileSource;
    }

    @Override
    public byte[] readSpritePayload(String resourcePath, int chunkIndex) {
        if (resourcePath == null || resourcePath.trim().isEmpty()
                || !resourcePath.startsWith("/") || chunkIndex < 0) {
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "absolute resource path and non-negative chunk index are required");
        }
        byte[] file = fileSource.readResourceFile(resourcePath);
        if (file == null)
            throw new DemoParseException(DemoParseException.Code.MISSING_ID,
                    chunkIndex, "resource file not found: " + resourcePath);
        return DemoFChunkFileReader.parse(file).copyChunk(chunkIndex);
    }
}
