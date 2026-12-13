package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import android.graphics.Bitmap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Render-thread-confined identity-keyed LRU cache owning retained texture bitmaps. */
public final class AndroidTextureBitmapCache {
    public static final long DEFAULT_MAX_BYTES=8L*1024L*1024L;
    private static final class Key {
        final DemoTextureImage image;
        Key(DemoTextureImage image){this.image=image;}
        @Override public int hashCode(){return System.identityHashCode(image);}
        @Override public boolean equals(Object o){return o instanceof Key&&((Key)o).image==image;}
    }
    private final long maxBytes;
    private final LinkedHashMap<Key,Bitmap> entries=new LinkedHashMap<>(8,0.75f,true);
    private long cachedBytes;
    public AndroidTextureBitmapCache(){this(DEFAULT_MAX_BYTES);}
    public AndroidTextureBitmapCache(long maxBytes){
        if(maxBytes<0)throw new IllegalArgumentException("maxBytes must not be negative");
        this.maxBytes=maxBytes;
    }
    public Bitmap get(DemoTextureImage image){
        if(image==null)throw new IllegalArgumentException("texture image is required");
        Key key=new Key(image);Bitmap bitmap=entries.get(key);
        if(bitmap!=null&&bitmap.isRecycled()){entries.remove(key);cachedBytes-=bitmap.getAllocationByteCount();normalize();return null;}
        return bitmap;
    }
    /** Returns false without taking ownership when the bitmap exceeds the budget. */
    public boolean put(DemoTextureImage image,Bitmap bitmap){
        if(image==null||bitmap==null||bitmap.isRecycled())throw new IllegalArgumentException("live image and bitmap are required");
        long bytes=bitmap.getAllocationByteCount();if(bytes>maxBytes)return false;
        Key key=new Key(image);
        if(entries.get(key)==bitmap)return true;
        removeKey(key);
        while(cachedBytes>maxBytes-bytes)evictLeastRecentlyUsed();
        entries.put(key,bitmap);cachedBytes+=bytes;return true;
    }
    public void remove(DemoTextureImage image){if(image!=null)removeKey(new Key(image));}
    public int trimToBytes(long target){
        if(target<0||target>maxBytes)throw new IllegalArgumentException("target outside cache budget");
        int removed=0;while(cachedBytes>target&&!entries.isEmpty()){evictLeastRecentlyUsed();removed++;}return removed;
    }
    public void clear(){for(Bitmap b:entries.values())recycle(b);entries.clear();cachedBytes=0;}
    public void releaseTransient(Bitmap bitmap){recycle(bitmap);}
    public int entryCount(){return entries.size();}
    public long cachedBytes(){return cachedBytes;}
    public long maxBytes(){return maxBytes;}
    private void removeKey(Key key){Bitmap b=entries.remove(key);if(b!=null){cachedBytes-=b.getAllocationByteCount();recycle(b);normalize();}}
    private void evictLeastRecentlyUsed(){
        Iterator<Map.Entry<Key,Bitmap>> it=entries.entrySet().iterator();if(!it.hasNext())return;
        Bitmap b=it.next().getValue();it.remove();cachedBytes-=b.getAllocationByteCount();recycle(b);normalize();
    }
    private void normalize(){if(cachedBytes<0)cachedBytes=0;}
    private static void recycle(Bitmap b){if(b!=null&&!b.isRecycled())b.recycle();}
}
