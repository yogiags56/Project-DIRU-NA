package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoTextureImage;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

/** Canvas backend for native-size, world-aligned repeated legacy texture layers. */
public final class AndroidTextureCanvasRenderer {
    private final AndroidTextureBitmapCache cache;
    private final Paint paint=new Paint();
    public AndroidTextureCanvasRenderer(){this(new AndroidTextureBitmapCache());}
    public AndroidTextureCanvasRenderer(AndroidTextureBitmapCache cache){
        if(cache==null)throw new IllegalArgumentException("texture bitmap cache is required");
        this.cache=cache;paint.setFilterBitmap(false);paint.setDither(false);paint.setAntiAlias(false);
    }
    /**
     * Caller has already applied the logical viewport transform and clip.
     * Camera and plan origin are world-space logical pixels; tile phase remains
     * anchored to the plan origin as the camera moves.
     */
    public void drawTiled(Canvas canvas,DemoTextureDrawPlan plan,float cameraX,float cameraY,
            int viewportWidth,int viewportHeight){
        if(canvas==null||plan==null)throw new IllegalArgumentException("canvas and plan are required");
        if(!Float.isFinite(cameraX)||!Float.isFinite(cameraY)||viewportWidth<=0||viewportHeight<=0)
            throw new IllegalArgumentException("finite camera and positive viewport are required");
        DemoTextureImage image=plan.image();int tw=image.width(),th=image.height();
        if(tw<=0||th<=0)return;
        Bitmap bitmap=cache.get(image);boolean transientBitmap=false;
        if(bitmap==null){bitmap=createBitmap(image);transientBitmap=!cache.put(image,bitmap);}
        try{
            double x0=plan.x()+Math.floor((cameraX-plan.x())/tw)*tw;
            double y0=plan.y()+Math.floor((cameraY-plan.y())/th)*th;
            double right=(double)cameraX+viewportWidth,bottom=(double)cameraY+viewportHeight;
            for(double y=y0;y<bottom;y+=th)for(double x=x0;x<right;x+=tw)
                canvas.drawBitmap(bitmap,(float)x,(float)y,paint);
        }finally{if(transientBitmap)cache.releaseTransient(bitmap);}
    }
    public void clear(){cache.clear();}
    /** Evict texture bitmaps to a temporary memory target on the render thread. */
    public int trimToBytes(long targetBytes){return cache.trimToBytes(targetBytes);}
    public int cachedBitmapCount(){return cache.entryCount();}
    public long cachedBitmapBytes(){return cache.cachedBytes();}
    public long bitmapCacheBudgetBytes(){return cache.maxBytes();}
    private static Bitmap createBitmap(DemoTextureImage image){
        Bitmap b=Bitmap.createBitmap(image.width(),image.height(),Bitmap.Config.ARGB_8888);
        b.setHasAlpha(true);b.setPixels(image.copyArgb(),0,image.width(),0,0,image.width(),image.height());return b;
    }
}
