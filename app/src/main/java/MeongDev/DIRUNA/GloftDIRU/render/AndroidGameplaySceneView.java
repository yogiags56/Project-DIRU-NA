package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

/** Render-thread-confined Android scene host with immutable frame publication. */
public final class AndroidGameplaySceneView extends View {
    public interface InputListener { void onSceneTouch(Touch touch); }
    public static final class Touch {
        private final int action,pointerId;private final float logicalX,logicalY;private final boolean insideViewport;
        private Touch(int action,int pointerId,float x,float y,boolean inside){this.action=action;this.pointerId=pointerId;logicalX=x;logicalY=y;insideViewport=inside;}
        public int action(){return action;}public int pointerId(){return pointerId;}
        public float logicalX(){return logicalX;}public float logicalY(){return logicalY;}
        public boolean insideViewport(){return insideViewport;}
    }
    private final AndroidLogicalViewport logicalViewport;
    private final AndroidSpriteCanvasRenderer spriteRenderer;
    private final AndroidTextureCanvasRenderer textureRenderer;
    private final AndroidLegacyInputAdapter legacyInput = new AndroidLegacyInputAdapter();
    private volatile AndroidGameplaySceneFrame submittedFrame;
    private volatile InputListener inputListener;
    public AndroidGameplaySceneView(Context context){this(context,
            new AndroidLogicalViewport(LogicalViewport.INITIAL_PORTRAIT),
            new AndroidSpriteCanvasRenderer(),new AndroidTextureCanvasRenderer());}
    public AndroidGameplaySceneView(Context context,AndroidLogicalViewport viewport,AndroidSpriteCanvasRenderer sprites){
        this(context,viewport,sprites,new AndroidTextureCanvasRenderer());
    }
    public AndroidGameplaySceneView(Context context,AndroidLogicalViewport viewport,
            AndroidSpriteCanvasRenderer sprites,AndroidTextureCanvasRenderer textures){
        super(context);
        if(viewport==null||sprites==null||textures==null)throw new IllegalArgumentException("viewport and renderers are required");
        logicalViewport=viewport;spriteRenderer=sprites;textureRenderer=textures;
        setBackgroundColor(Color.BLACK);setWillNotDraw(false);setFocusable(true);setFocusableInTouchMode(true);
    }
    public void submitFrame(AndroidGameplaySceneFrame frame){
        if(frame==null)throw new IllegalArgumentException("scene frame is required");
        submittedFrame=frame;postInvalidateOnAnimation();
    }
    public void clearScene(){submittedFrame=null;spriteRenderer.clear();textureRenderer.clear();postInvalidate();}
    public AndroidGameplaySceneFrame submittedFrame(){return submittedFrame;}
    public int cachedBitmapCount(){return spriteRenderer.cachedBitmapCount()+textureRenderer.cachedBitmapCount();}
    public int cachedSpriteBitmapCount(){return spriteRenderer.cachedBitmapCount();}
    public int cachedTextureBitmapCount(){return textureRenderer.cachedBitmapCount();}
    public void setInputListener(InputListener listener){inputListener=listener;}
    /** Snapshot of currently held physical keys in the source game's mask space. */
    public int heldLegacyInputMask(){return legacyInput.snapshotMask();}
    /** Read-only-by-convention access for the source-compatible dispatcher. */
    public MeongDev.DIRUNA.GloftDIRU.core.input.HeldKeyState heldLegacyKeyState(){return legacyInput.heldKeyState();}
    @Override public boolean onKeyDown(int keyCode,KeyEvent event){
        if(legacyInput.keyDown(keyCode))return true;
        return super.onKeyDown(keyCode,event);
    }
    @Override public boolean onKeyUp(int keyCode,KeyEvent event){
        if(legacyInput.keyUp(keyCode))return true;
        return super.onKeyUp(keyCode,event);
    }
    @Override public void onWindowFocusChanged(boolean hasWindowFocus){
        super.onWindowFocusChanged(hasWindowFocus);
        if(!hasWindowFocus)legacyInput.clear();
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);AndroidGameplaySceneFrame frame=submittedFrame;if(frame==null)return;
        try(AndroidLogicalViewport.Frame ignored=logicalViewport.beginFrame(canvas,frame.cameraX(),frame.cameraY())){
            for(int i=0;i<frame.textureDrawPlanCount();i++)
                textureRenderer.drawTiled(canvas,frame.textureDrawPlan(i),frame.cameraX(),frame.cameraY(),
                        logicalViewport.logicalViewport().width(),logicalViewport.logicalViewport().height());
            for(int i=0;i<frame.renderFrame().drawPlanCount();i++)
                spriteRenderer.draw(canvas,frame.renderFrame().drawPlan(i));
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        InputListener listener=inputListener;if(listener==null||event==null)return false;
        AndroidGameplaySceneFrame frame=submittedFrame;
        float cameraX=frame==null?0f:frame.cameraX(),cameraY=frame==null?0f:frame.cameraY();
        int sw=getWidth(),sh=getHeight();if(sw<=0||sh<=0)return false;
        float scale=Math.min(sw/(float)logicalViewport.logicalViewport().width(),sh/(float)logicalViewport.logicalViewport().height());
        float cw=logicalViewport.logicalViewport().width()*scale,ch=logicalViewport.logicalViewport().height()*scale;
        float ox=(sw-cw)/2f,oy=(sh-ch)/2f;
        float viewportX=(event.getX()-ox)/scale,viewportY=(event.getY()-oy)/scale;
        // Input is first tested against the visible logical viewport. Camera
        // translation then converts that point into world coordinates; world
        // coordinates may legitimately be outside [0,width)x[0,height).
        float x=viewportX+cameraX,y=viewportY+cameraY;
        boolean inside=event.getX()>=ox&&event.getX()<ox+cw&&event.getY()>=oy&&event.getY()<oy+ch
                &&viewportX>=0f&&viewportX<logicalViewport.logicalViewport().width()
                &&viewportY>=0f&&viewportY<logicalViewport.logicalViewport().height();
        int pi=Math.max(0,event.getActionIndex());
        listener.onSceneTouch(new Touch(event.getActionMasked(),event.getPointerId(pi),x,y,inside));return true;
    }
    @Override protected void onDetachedFromWindow(){
        legacyInput.clear();submittedFrame=null;spriteRenderer.clear();textureRenderer.clear();super.onDetachedFromWindow();
    }
}
