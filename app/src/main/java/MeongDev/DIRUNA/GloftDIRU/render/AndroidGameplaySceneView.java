package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import java.util.LinkedHashSet;
import java.util.Set;

/** Render-thread-confined Android scene host with immutable frame publication. */
public final class AndroidGameplaySceneView extends View {
    public interface InputListener { void onSceneTouch(Touch touch); }

    /** Immutable snapshot of one MotionEvent, including every pointer in that event. */
    public static final class Touch {
        private final int action, pointerId;
        private final int[] pointerIds;
        private final float[] logicalXs, logicalYs;
        private final boolean[] insideViewports;

        private Touch(int action, int pointerId, int[] pointerIds,
                float[] xs, float[] ys, boolean[] inside) {
            this.action=action; this.pointerId=pointerId;
            this.pointerIds=pointerIds.clone(); this.logicalXs=xs.clone();
            this.logicalYs=ys.clone(); this.insideViewports=inside.clone();
        }
        public int action() { return action; }
        /** Pointer associated with the action; for MOVE this is the first pointer. */
        public int pointerId() { return pointerId; }
        public int pointerCount() { return pointerIds.length; }
        public int pointerIdAt(int index) { return pointerIds[index]; }
        public float logicalXAt(int index) { return logicalXs[index]; }
        public float logicalYAt(int index) { return logicalYs[index]; }
        public boolean insideViewportAt(int index) { return insideViewports[index]; }
        private int actionPointerIndex() {
            for (int i=0;i<pointerIds.length;i++) if(pointerIds[i]==pointerId)return i;
            return pointerIds.length==0?-1:0;
        }
        public float logicalX() { int i=actionPointerIndex(); return i<0?0f:logicalXs[i]; }
        public float logicalY() { int i=actionPointerIndex(); return i<0?0f:logicalYs[i]; }
        public boolean insideViewport() { int i=actionPointerIndex(); return i>=0&&insideViewports[i]; }
    }

    private final Thread ownerThread=Thread.currentThread();
    private final AndroidLogicalViewport logicalViewport;
    private final AndroidSpriteCanvasRenderer spriteRenderer;
    private final AndroidTextureCanvasRenderer textureRenderer;
    private final AndroidLegacyInputAdapter legacyInput=new AndroidLegacyInputAdapter();
    private final Set<Integer> activeTouchPointerIds=new LinkedHashSet<>();
    private volatile AndroidGameplaySceneFrame submittedFrame;
    private volatile InputListener inputListener;

    public AndroidGameplaySceneView(Context context) {
        this(context,new AndroidLogicalViewport(LogicalViewport.INITIAL_PORTRAIT),
                new AndroidSpriteCanvasRenderer(),new AndroidTextureCanvasRenderer());
    }
    public AndroidGameplaySceneView(Context context,AndroidLogicalViewport viewport,AndroidSpriteCanvasRenderer sprites) {
        this(context,viewport,sprites,new AndroidTextureCanvasRenderer());
    }
    public AndroidGameplaySceneView(Context context,AndroidLogicalViewport viewport,
            AndroidSpriteCanvasRenderer sprites,AndroidTextureCanvasRenderer textures) {
        super(context);
        if(viewport==null||sprites==null||textures==null)
            throw new IllegalArgumentException("viewport and renderers are required");
        logicalViewport=viewport;spriteRenderer=sprites;textureRenderer=textures;
        setBackgroundColor(Color.BLACK);setWillNotDraw(false);
        setFocusable(true);setFocusableInTouchMode(true);
    }
    public void submitFrame(AndroidGameplaySceneFrame frame) {
        assertOwnerThread();
        if(frame==null)throw new IllegalArgumentException("scene frame is required");
        submittedFrame=frame;postInvalidateOnAnimation();
    }
    public void clearScene() {
        assertOwnerThread();
        submittedFrame=null;spriteRenderer.clear();textureRenderer.clear();postInvalidate();
    }
    public AndroidGameplaySceneFrame submittedFrame(){return submittedFrame;}
    /**
     * Respond to Android memory pressure by trimming renderer-owned bitmap caches.
     * Invoke from the host's ComponentCallbacks2.onTrimMemory callback on the
     * main/render thread. Returns the number of cache entries evicted.
     */
    public int trimRenderCaches(int trimLevel) {
        assertOwnerThread();
        long spriteBudget=spriteRenderer.bitmapCacheBudgetBytes();
        long textureBudget=textureRenderer.bitmapCacheBudgetBytes();
        float retainedFraction;
        if(trimLevel>=android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE) {
            retainedFraction=0f;
        } else if(trimLevel>=android.content.ComponentCallbacks2.TRIM_MEMORY_BACKGROUND
                || trimLevel>=android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
                || trimLevel>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL) {
            retainedFraction=0.25f;
        } else if(trimLevel>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            retainedFraction=0.5f;
        } else if(trimLevel>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE) {
            retainedFraction=0.75f;
        } else {
            return 0;
        }
        int removed=spriteRenderer.trimToBytes((long)(spriteBudget*retainedFraction));
        removed+=textureRenderer.trimToBytes((long)(textureBudget*retainedFraction));
        return removed;
    }
    public int cachedBitmapCount(){assertOwnerThread();return spriteRenderer.cachedBitmapCount()+textureRenderer.cachedBitmapCount();}
    public int cachedSpriteBitmapCount(){assertOwnerThread();return spriteRenderer.cachedBitmapCount();}
    public int cachedTextureBitmapCount(){assertOwnerThread();return textureRenderer.cachedBitmapCount();}
    /**
     * Replacing or detaching the listener ends the current observation stream.
     * Do not retain pointer IDs that the new listener never received on DOWN.
     */
    public void setInputListener(InputListener listener) {
        assertOwnerThread();
        if(inputListener!=listener) activeTouchPointerIds.clear();
        inputListener=listener;
    }
    /**
     * Clear all transient input when the host pauses or relinquishes input
     * ownership. Activity integration should call this before pausing runtime.
     */
    public void clearInputState() {
        assertOwnerThread();
        legacyInput.clear();
        activeTouchPointerIds.clear();
    }
    /** Number of pointers currently held by the view's touch stream. */
    public int activeTouchPointerCount(){assertOwnerThread();return activeTouchPointerIds.size();}
    /** Snapshot of currently held physical keys in the source game's mask space. */
    public int heldLegacyInputMask(){assertOwnerThread();return legacyInput.snapshotMask();}
    /** Read-only-by-convention access for the source-compatible dispatcher. */
    public MeongDev.DIRUNA.GloftDIRU.core.input.HeldKeyState heldLegacyKeyState(){assertOwnerThread();return legacyInput.heldKeyState();}
    @Override public boolean onKeyDown(int keyCode,KeyEvent event) {
        assertOwnerThread();
        if(legacyInput.keyDown(keyCode))return true;
        return super.onKeyDown(keyCode,event);
    }
    @Override public boolean onKeyUp(int keyCode,KeyEvent event) {
        assertOwnerThread();
        if(legacyInput.keyUp(keyCode))return true;
        return super.onKeyUp(keyCode,event);
    }
    @Override public void onWindowFocusChanged(boolean hasWindowFocus) {
        assertOwnerThread();
        super.onWindowFocusChanged(hasWindowFocus);
        if(!hasWindowFocus) clearInputState();
    }
    @Override protected void onDraw(Canvas canvas) {
        assertOwnerThread();
        super.onDraw(canvas);
        AndroidGameplaySceneFrame frame=submittedFrame;if(frame==null)return;
        try(AndroidLogicalViewport.Frame ignored=logicalViewport.beginFrame(canvas,frame.cameraX(),frame.cameraY())) {
            for(int i=0;i<frame.textureDrawPlanCount();i++)
                textureRenderer.drawTiled(canvas,frame.textureDrawPlan(i),frame.cameraX(),frame.cameraY(),
                        logicalViewport.logicalViewport().width(),logicalViewport.logicalViewport().height());
            for(int i=0;i<frame.renderFrame().drawPlanCount();i++)
                spriteRenderer.draw(canvas,frame.renderFrame().drawPlan(i));
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        assertOwnerThread();
        if(event==null)return false;
        InputListener listener=inputListener;
        if(listener==null) {
            // A stream may outlive its observer. Drop stale state rather than
            // retaining pointers after listener removal/replacement.
            activeTouchPointerIds.clear();
            return false;
        }
        int sw=getWidth(),sh=getHeight();if(sw<=0||sh<=0)return false;
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN)activeTouchPointerIds.clear();
        int count=event.getPointerCount();
        int[] ids=new int[count];
        float[] xs=new float[count],ys=new float[count];
        boolean[] inside=new boolean[count];
        AndroidGameplaySceneFrame frame=submittedFrame;
        float cameraX=frame==null?0f:frame.cameraX(),cameraY=frame==null?0f:frame.cameraY();
        float scale=Math.min(sw/(float)logicalViewport.logicalViewport().width(),
                sh/(float)logicalViewport.logicalViewport().height());
        float cw=logicalViewport.logicalViewport().width()*scale;
        float ch=logicalViewport.logicalViewport().height()*scale;
        float ox=(sw-cw)/2f,oy=(sh-ch)/2f;
        for(int i=0;i<count;i++) {
            ids[i]=event.getPointerId(i);
            float viewportX=(event.getX(i)-ox)/scale;
            float viewportY=(event.getY(i)-oy)/scale;
            xs[i]=viewportX+cameraX;ys[i]=viewportY+cameraY;
            inside[i]=event.getX(i)>=ox&&event.getX(i)<ox+cw
                    &&event.getY(i)>=oy&&event.getY(i)<oy+ch
                    &&viewportX>=0f&&viewportX<logicalViewport.logicalViewport().width()
                    &&viewportY>=0f&&viewportY<logicalViewport.logicalViewport().height();
            activeTouchPointerIds.add(ids[i]);
        }
        int actionIndex=count==0?0:Math.min(Math.max(0,event.getActionIndex()),count-1);
        int actionPointerId=count==0?-1:event.getPointerId(actionIndex);
        // Commit pointer bookkeeping before invoking client code so a listener
        // exception cannot strand a released/cancelled pointer in the view.
        if(action==MotionEvent.ACTION_POINTER_UP&&actionPointerId!=-1)
            activeTouchPointerIds.remove(actionPointerId);
        else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)
            activeTouchPointerIds.clear();
        listener.onSceneTouch(new Touch(action,actionPointerId,ids,xs,ys,inside));
        return true;
    }
    @Override protected void onDetachedFromWindow() {
        assertOwnerThread();
        clearInputState();submittedFrame=null;
        spriteRenderer.clear();textureRenderer.clear();super.onDetachedFromWindow();
    }

    private void assertOwnerThread() {
        if(Thread.currentThread()!=ownerThread)
            throw new IllegalStateException("gameplay scene view is confined to its creating thread");
    }
}
