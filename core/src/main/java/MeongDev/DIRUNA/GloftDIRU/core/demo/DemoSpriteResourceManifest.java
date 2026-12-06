package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable context-scoped sprite resource manifest.
 *
 * Legacy slot numbers are intentionally scoped by context because the source
 * reuses the same slot for different world/encounter resources.
 */
public final class DemoSpriteResourceManifest {
    private final Map<String, DemoSpriteResourceBinding> bindings;

    private DemoSpriteResourceManifest(Map<String, DemoSpriteResourceBinding> source) {
        bindings = Collections.unmodifiableMap(
                new LinkedHashMap<String, DemoSpriteResourceBinding>(source));
    }

    public static DemoSpriteResourceManifest of(DemoSpriteResourceBinding... entries) {
        if (entries == null)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "resource bindings are required");
        Map<String, DemoSpriteResourceBinding> map =
                new LinkedHashMap<String, DemoSpriteResourceBinding>();
        for (DemoSpriteResourceBinding entry : entries) {
            if (entry == null)
                throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                        "resource binding cannot be null");
            if (map.put(entry.key(), entry) != null)
                throw new DemoParseException(DemoParseException.Code.DUPLICATE_ID,
                        entry.legacySlot(), "duplicate resource binding for context/slot");
        }
        return new DemoSpriteResourceManifest(map);
    }

    public int size() { return bindings.size(); }

    public boolean contains(String contextId, int legacySlot) {
        if (contextId == null || legacySlot < 0) return false;
        return bindings.containsKey(contextId + "#" + legacySlot);
    }

    public DemoSpriteResourceBinding require(String contextId, int legacySlot) {
        if (contextId == null || contextId.trim().isEmpty() || legacySlot < 0)
            throw new DemoParseException(DemoParseException.Code.INVALID_ARGUMENT, 0,
                    "valid context and non-negative legacy slot are required");
        DemoSpriteResourceBinding binding = bindings.get(contextId + "#" + legacySlot);
        if (binding == null)
            throw new DemoParseException(DemoParseException.Code.MISSING_ID, legacySlot,
                    "no sprite resource binding for context " + contextId
                            + " and slot " + legacySlot);
        return binding;
    }
}
