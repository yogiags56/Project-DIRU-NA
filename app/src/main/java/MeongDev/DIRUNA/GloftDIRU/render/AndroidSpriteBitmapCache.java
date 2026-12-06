package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;

import android.graphics.Bitmap;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Bounded, access-ordered Android bitmap cache.
 *
 * Keys use module-image identity (not pixel equality) and the two J2ME flip
 * flags. The cache owns every bitmap it retains and recycles it on eviction.
 * Oversized entries are returned as transient bitmaps and must be released
 * with releaseTransient() after the caller has finished drawing.
 *
 * Confine this cache to the render thread.
 */
public final class AndroidSpriteBitmapCache {
    public static final long DEFAULT_MAX_BYTES = 8L * 1024L * 1024L;

    private static final class Key {
        final DemoSpriteModuleImage image;
        final int orientation;

        Key(DemoSpriteModuleImage image, int orientation) {
            this.image = image;
            this.orientation = orientation;
        }

        @Override public int hashCode() {
            return 31 * System.identityHashCode(image) + orientation;
        }

        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof Key)) return false;
            Key key = (Key) other;
            return image == key.image && orientation == key.orientation;
        }
    }

    private final long maxBytes;
    private final LinkedHashMap<Key, Bitmap> entries =
            new LinkedHashMap<Key, Bitmap>(16, 0.75f, true);
    private long cachedBytes;

    public AndroidSpriteBitmapCache() {
        this(DEFAULT_MAX_BYTES);
    }

    public AndroidSpriteBitmapCache(long maxBytes) {
        if (maxBytes < 0)
            throw new IllegalArgumentException("maxBytes must not be negative");
        this.maxBytes = maxBytes;
    }

    public Bitmap get(DemoSpriteModuleImage image, int orientation) {
        validate(image, orientation);
        Bitmap bitmap = entries.get(new Key(image, orientation));
        if (bitmap == null || bitmap.isRecycled()) {
            if (bitmap != null) removeKey(new Key(image, orientation));
            return null;
        }
        return bitmap;
    }

    /**
     * Stores a newly created bitmap when it fits the budget. If it does not
     * fit, returns false and leaves ownership with the caller.
     */
    public boolean put(DemoSpriteModuleImage image, int orientation, Bitmap bitmap) {
        validate(image, orientation);
        if (bitmap == null || bitmap.isRecycled())
            throw new IllegalArgumentException("a live bitmap is required");

        Key key = new Key(image, orientation);
        Bitmap current = entries.get(key);
        if (current == bitmap) return true;

        long bytes = allocationBytes(bitmap);
        // An oversized replacement must not evict a valid cached predecessor.
        if (bytes > maxBytes) return false;
        // Replacing an entry must update byte accounting before budget checks.
        removeKey(key);

        while (cachedBytes > maxBytes - bytes) evictLeastRecentlyUsed();

        entries.put(key, bitmap);
        cachedBytes += bytes;
        return true;
    }

    /** Remove and recycle every orientation belonging to this exact image. */
    public void remove(DemoSpriteModuleImage image) {
        if (image == null) return;
        Iterator<Map.Entry<Key, Bitmap>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key, Bitmap> entry = iterator.next();
            if (entry.getKey().image == image) {
                Bitmap bitmap = entry.getValue();
                cachedBytes -= allocationBytes(bitmap);
                iterator.remove();
                recycleOwned(bitmap);
            }
        }
        normalizeBytes();
    }

    /**
     * Removes entries whose module images are absent from the live resource set.
     * The supplied set should use identity semantics.
     *
     * @return number of bitmap entries removed
     */
    public int retainOnly(Set<DemoSpriteModuleImage> liveImages) {
        if (liveImages == null)
            throw new IllegalArgumentException("live image set is required");
        int removed = 0;
        Iterator<Map.Entry<Key, Bitmap>> iterator = entries.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key, Bitmap> entry = iterator.next();
            if (!liveImages.contains(entry.getKey().image)) {
                Bitmap bitmap = entry.getValue();
                cachedBytes -= allocationBytes(bitmap);
                iterator.remove();
                recycleOwned(bitmap);
                removed++;
            }
        }
        normalizeBytes();
        return removed;
    }

    /**
     * Evicts least-recently-used entries until the cache is at or below target.
     * A lower target may be used temporarily after Android memory pressure.
     *
     * @return number of bitmap entries evicted
     */
    public int trimToBytes(long targetBytes) {
        if (targetBytes < 0 || targetBytes > maxBytes)
            throw new IllegalArgumentException("target must be between zero and cache budget");
        int removed = 0;
        while (cachedBytes > targetBytes && !entries.isEmpty()) {
            evictLeastRecentlyUsed();
            removed++;
        }
        return removed;
    }

    /** Recycle all cached bitmaps and reset accounting. Safe to call repeatedly. */
    public void clear() {
        for (Bitmap bitmap : entries.values()) recycleOwned(bitmap);
        entries.clear();
        cachedBytes = 0;
    }

    /** Recycle a bitmap that was too large to enter this cache. */
    public void releaseTransient(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
    }

    public boolean owns(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) return false;
        for (Bitmap cached : entries.values()) if (cached == bitmap) return true;
        return false;
    }

    public int entryCount() { return entries.size(); }
    public long cachedBytes() { return cachedBytes; }
    public long maxBytes() { return maxBytes; }

    private void evictLeastRecentlyUsed() {
        Iterator<Map.Entry<Key, Bitmap>> iterator = entries.entrySet().iterator();
        if (!iterator.hasNext()) return;
        Map.Entry<Key, Bitmap> eldest = iterator.next();
        Bitmap bitmap = eldest.getValue();
        cachedBytes -= allocationBytes(bitmap);
        iterator.remove();
        recycleOwned(bitmap);
        normalizeBytes();
    }

    private void removeKey(Key key) {
        Bitmap bitmap = entries.remove(key);
        if (bitmap != null) {
            cachedBytes -= allocationBytes(bitmap);
            recycleOwned(bitmap);
            normalizeBytes();
        }
    }

    private static long allocationBytes(Bitmap bitmap) {
        return bitmap.getAllocationByteCount();
    }

    private static void recycleOwned(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
    }

    private void normalizeBytes() {
        if (cachedBytes < 0) cachedBytes = 0;
    }

    private static void validate(DemoSpriteModuleImage image, int orientation) {
        if (image == null)
            throw new IllegalArgumentException("module image is required");
        if (orientation < 0 || orientation > 3)
            throw new IllegalArgumentException("orientation must be in range 0..3");
    }
}
