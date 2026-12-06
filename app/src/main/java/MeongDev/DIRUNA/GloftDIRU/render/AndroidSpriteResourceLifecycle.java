package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceRegistry;

/**
 * Coordinates CPU-side resource registry changes with Android Bitmap cache
 * ownership. All methods must be called on the render thread, between frames.
 *
 * Registry mutations remain thread-safe. The coordinator takes one atomic
 * registry snapshot after each mutation and prunes bitmap variants that are
 * no longer referenced by any installed resource.
 */
public final class AndroidSpriteResourceLifecycle {
    private final DemoSpriteResourceRegistry registry;
    private final AndroidSpriteCanvasRenderer renderer;
    private long lastReconciledGeneration = -1;

    public AndroidSpriteResourceLifecycle(DemoSpriteResourceRegistry registry,
            AndroidSpriteCanvasRenderer renderer) {
        if (registry == null || renderer == null)
            throw new IllegalArgumentException("registry and renderer are required");
        this.registry = registry;
        this.renderer = renderer;
    }

    /** Synchronize cache membership with the latest atomic registry snapshot. */
    public int synchronize() {
        DemoSpriteResourceRegistry.Snapshot snapshot = registry.snapshotState();
        if (snapshot.generation() == lastReconciledGeneration) return 0;
        int removed = renderer.reconcileResources(snapshot);
        lastReconciledGeneration = snapshot.generation();
        return removed;
    }

    /** Release one context-scoped legacy slot and prune now-unreferenced bitmaps. */
    public boolean release(String contextId, int legacySlot) {
        boolean released = registry.release(contextId, legacySlot);
        if (released) synchronize();
        return released;
    }

    /** Release all resources belonging to a stage or encounter context. */
    public int releaseContext(String contextId) {
        int released = registry.releaseContext(contextId);
        if (released > 0) synchronize();
        return released;
    }

    /** Install is expected to have completed in the provider; reconcile after it. */
    public void onResourceInstalled() {
        synchronize();
    }

    /** Call when Android reports memory pressure; evicts LRU bitmaps only. */
    public int onMemoryPressure(long targetCacheBytes) {
        return renderer.trimToBytes(targetCacheBytes);
    }

    /** Full app shutdown or complete resource reload. */
    public int clearAll() {
        int released = registry.clear();
        renderer.clear();
        lastReconciledGeneration = registry.generation();
        return released;
    }

    public long lastReconciledGeneration() { return lastReconciledGeneration; }
}
