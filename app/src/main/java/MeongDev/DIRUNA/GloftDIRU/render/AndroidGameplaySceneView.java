package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;

/**
 * Render-thread-confined Android scene host.
 *
 * Simulation and sprite resolution remain outside the View. Producers publish
 * immutable scene frames; this View applies the logical viewport/camera and
 * draws the plans in their supplied painter order. No placeholder tile or
 * guessed sprite mapping is created here.
 */
public final class AndroidGameplaySceneView extends View {
    public interface InputListener {
        void onSceneTouch(Touch touch);
    }

    /** Logical-space pointer observation, with viewport-bar rejection. */
    public static final class Touch {
        private final int action;
        private final int pointerId;
        private final float logicalX;
        private final float logicalY;
        private final boolean insideViewport;

        private Touch(int action, int pointerId, float logicalX,
                float logicalY, boolean insideViewport) {
            this.action = action;
            this.pointerId = pointerId;
            this.logicalX = logicalX;
            this.logicalY = logicalY;
            this.insideViewport = insideViewport;
        }

        public int action() { return action; }
        public int pointerId() { return pointerId; }
        public float logicalX() { return logicalX; }
        public float logicalY() { return logicalY; }
        public boolean insideViewport() { return insideViewport; }
    }

    private final AndroidLogicalViewport logicalViewport;
    private final AndroidSpriteCanvasRenderer spriteRenderer;
    private volatile AndroidGameplaySceneFrame submittedFrame;
    private volatile InputListener inputListener;

    public AndroidGameplaySceneView(Context context) {
        this(context, new AndroidLogicalViewport(LogicalViewport.INITIAL_PORTRAIT),
                new AndroidSpriteCanvasRenderer());
    }

    public AndroidGameplaySceneView(Context context,
            AndroidLogicalViewport logicalViewport,
            AndroidSpriteCanvasRenderer spriteRenderer) {
        super(context);
        if (logicalViewport == null || spriteRenderer == null)
            throw new IllegalArgumentException("viewport and sprite renderer are required");
        this.logicalViewport = logicalViewport;
        this.spriteRenderer = spriteRenderer;
        setBackgroundColor(Color.BLACK);
        setWillNotDraw(false);
    }

    /** Publish one immutable frame; safe for a producer thread to call. */
    public void submitFrame(AndroidGameplaySceneFrame frame) {
        if (frame == null) throw new IllegalArgumentException("scene frame is required");
        submittedFrame = frame;
        postInvalidateOnAnimation();
    }

    /** Drop the current scene frame and all cached Android bitmap variants. */
    public void clearScene() {
        submittedFrame = null;
        spriteRenderer.clear();
        postInvalidate();
    }

    public AndroidGameplaySceneFrame submittedFrame() { return submittedFrame; }

    /** Current number of retained Android bitmap orientations. */
    public int cachedBitmapCount() { return spriteRenderer.cachedBitmapCount(); }

    public void setInputListener(InputListener listener) {
        inputListener = listener;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        AndroidGameplaySceneFrame frame = submittedFrame;
        if (frame == null) return;

        try (AndroidLogicalViewport.Frame ignored = logicalViewport.beginFrame(
                canvas, frame.cameraX(), frame.cameraY())) {
            for (int i = 0; i < frame.renderFrame().drawPlanCount(); i++) {
                spriteRenderer.draw(canvas, frame.renderFrame().drawPlan(i));
            }
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        InputListener listener = inputListener;
        if (listener == null || event == null) return false;

        AndroidGameplaySceneFrame frame = submittedFrame;
        float cameraX = frame == null ? 0f : frame.cameraX();
        float cameraY = frame == null ? 0f : frame.cameraY();

        int surfaceWidth = getWidth();
        int surfaceHeight = getHeight();
        if (surfaceWidth <= 0 || surfaceHeight <= 0) return false;

        float scale = Math.min(
                surfaceWidth / (float) logicalViewport.logicalViewport().width(),
                surfaceHeight / (float) logicalViewport.logicalViewport().height());
        float contentWidth = logicalViewport.logicalViewport().width() * scale;
        float contentHeight = logicalViewport.logicalViewport().height() * scale;
        float offsetX = (surfaceWidth - contentWidth) / 2f;
        float offsetY = (surfaceHeight - contentHeight) / 2f;

        float logicalX = (event.getX() - offsetX) / scale + cameraX;
        float logicalY = (event.getY() - offsetY) / scale + cameraY;
        boolean inside = event.getX() >= offsetX
                && event.getX() < offsetX + contentWidth
                && event.getY() >= offsetY
                && event.getY() < offsetY + contentHeight
                && logicalX >= 0f
                && logicalX < logicalViewport.logicalViewport().width()
                && logicalY >= 0f
                && logicalY < logicalViewport.logicalViewport().height();

        int pointerIndex = Math.max(0, event.getActionIndex());
        listener.onSceneTouch(new Touch(event.getActionMasked(),
                event.getPointerId(pointerIndex), logicalX, logicalY, inside));
        return true;
    }

    @Override protected void onDetachedFromWindow() {
        // Android Bitmap ownership belongs to this renderer instance. The
        // immutable Core frame is also dropped to avoid retaining old scenes.
        submittedFrame = null;
        spriteRenderer.clear();
        super.onDetachedFromWindow();
    }
}
