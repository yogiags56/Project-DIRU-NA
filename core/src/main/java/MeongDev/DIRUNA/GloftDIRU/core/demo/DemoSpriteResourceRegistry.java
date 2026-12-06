package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thread-safe owner of decoded sprite resources.
 *
 * Keys are context + legacy slot, never a bare legacy slot. Release operations
 * remove references atomically; callers may retain immutable snapshots safely.
 */
public final class DemoSpriteResourceRegistry {
    private final Map<String, DemoSpriteLoadedResource> resources =
            new LinkedHashMap<String, DemoSpriteLoadedResource>();
    private long generation;

    /** One atomic view of registry membership and its generation. */
    public static final class Snapshot {
        private final long generation;
        private final Map<String, DemoSpriteLoadedResource> resources;

        private Snapshot(long generation, Map<String, DemoSpriteLoadedResource> resources) {
            this.generation = generation;
            this.resources = Collections.unmodifiableMap(
                    new LinkedHashMap<String, DemoSpriteLoadedResource>(resources));
        }

        public long generation() { return generation; }
        public Map<String, DemoSpriteLoadedResource> resources() { return resources; }
    }

    public synchronized long generation() { return generation; }

    public synchronized int size() { return resources.size(); }

    public synchronized boolean contains(String contextId, int legacySlot) {
        return validLookup(contextId, legacySlot)
                && resources.containsKey(key(contextId, legacySlot));
    }

    public synchronized void install(DemoSpriteLoadedResource resource) {
        if (resource == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "loaded resource is required");
        DemoSpriteResourceBinding binding = resource.binding();
        resources.put(key(binding.contextId(), binding.legacySlot()), resource);
        generation++;
    }

    public synchronized DemoSpriteLoadedResource require(String contextId, int legacySlot) {
        validateLookup(contextId, legacySlot);
        DemoSpriteLoadedResource resource = resources.get(key(contextId, legacySlot));
        if (resource == null)
            throw new DemoParseException(DemoParseException.Code.MISSING_ID, legacySlot,
                    "loaded sprite resource is not installed");
        return resource;
    }

    /** Removes exactly one context-scoped slot. Returns whether it existed. */
    public synchronized boolean release(String contextId, int legacySlot) {
        validateLookup(contextId, legacySlot);
        if (resources.remove(key(contextId, legacySlot)) == null) return false;
        generation++;
        return true;
    }

    /** Removes every resource owned by one gameplay/encounter context. */
    public synchronized int releaseContext(String contextId) {
        if (contextId == null || contextId.trim().isEmpty())
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "context ID is required");
        int removed = 0;
        java.util.Iterator<Map.Entry<String, DemoSpriteLoadedResource>> iterator =
                resources.entrySet().iterator();
        while (iterator.hasNext()) {
            if (contextId.equals(iterator.next().getValue().binding().contextId())) {
                iterator.remove();
                removed++;
            }
        }
        if (removed > 0) generation++;
        return removed;
    }

    /** Clears all resource references, for app shutdown or full reload. */
    public synchronized int clear() {
        int removed = resources.size();
        if (removed > 0) {
            resources.clear();
            generation++;
        }
        return removed;
    }

    /** Stable immutable view; values are themselves immutable. */
    public synchronized Map<String, DemoSpriteLoadedResource> snapshot() {
        return Collections.unmodifiableMap(
                new LinkedHashMap<String, DemoSpriteLoadedResource>(resources));
    }

    /**
     * Atomically captures registry membership and generation for lifecycle
     * observers. A consumer can detect whether a newer snapshot is required.
     */
    public synchronized Snapshot snapshotState() {
        return new Snapshot(generation, resources);
    }

    private static boolean validLookup(String contextId, int legacySlot) {
        return contextId != null && !contextId.trim().isEmpty() && legacySlot >= 0;
    }

    private static void validateLookup(String contextId, int legacySlot) {
        if (!validLookup(contextId, legacySlot))
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "valid context ID and non-negative slot are required");
    }

    private static String key(String contextId, int legacySlot) {
        return contextId + "#" + legacySlot;
    }
}
