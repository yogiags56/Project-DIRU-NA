package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Context-scoped registry for decoded legacy texture-table images. */
public final class DemoTextureResourceRegistry {
    private final Map<String, DemoTextureImage> images =
            new LinkedHashMap<String, DemoTextureImage>();
    private long generation;

    public synchronized long generation() { return generation; }
    public synchronized int size() { return images.size(); }

    public synchronized void install(DemoTextureImage image) {
        if (image == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "decoded texture image is required");
        images.put(key(image.contextId(), image.legacyTextureSlot()), image);
        generation++;
    }

    public synchronized DemoTextureImage require(String contextId, int textureSlot) {
        validate(contextId, textureSlot);
        DemoTextureImage image = images.get(key(contextId, textureSlot));
        if (image == null)
            throw new DemoParseException(DemoParseException.Code.MISSING_ID, textureSlot,
                    "texture image is not installed for context");
        return image;
    }

    public synchronized boolean release(String contextId, int textureSlot) {
        validate(contextId, textureSlot);
        if (images.remove(key(contextId, textureSlot)) == null) return false;
        generation++;
        return true;
    }

    public synchronized int releaseContext(String contextId) {
        if (contextId == null || contextId.trim().isEmpty())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "context ID is required");
        int removed = 0;
        java.util.Iterator<Map.Entry<String, DemoTextureImage>> iterator =
                images.entrySet().iterator();
        while (iterator.hasNext()) {
            if (contextId.equals(iterator.next().getValue().contextId())) {
                iterator.remove();
                removed++;
            }
        }
        if (removed > 0) generation++;
        return removed;
    }

    public synchronized int clear() {
        int removed = images.size();
        if (removed > 0) {
            images.clear();
            generation++;
        }
        return removed;
    }

    public synchronized Map<String, DemoTextureImage> snapshot() {
        return Collections.unmodifiableMap(
                new LinkedHashMap<String, DemoTextureImage>(images));
    }

    private static void validate(String contextId, int textureSlot) {
        if (contextId == null || contextId.trim().isEmpty() || textureSlot < 0)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "valid context ID and non-negative texture slot are required");
    }

    private static String key(String contextId, int textureSlot) {
        return contextId + "#" + textureSlot;
    }
}
