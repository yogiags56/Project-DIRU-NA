package MeongDev.DIRUNA.GloftDIRU.render;

import android.view.Choreographer;

/**
 * Single-owner Choreographer loop with explicit start, pause, resume and stop.
 *
 * The loop schedules at most one outstanding frame callback. It does not own
 * gameplay state: its listener is responsible for one coordinator update and
 * frame publication. Lifecycle methods must be called on the construction
 * thread (normally the Android main thread).
 */
public final class AndroidGameLoop implements Choreographer.FrameCallback {
    public interface Scheduler {
        void postFrameCallback(Choreographer.FrameCallback callback);
        void removeFrameCallback(Choreographer.FrameCallback callback);
    }

    public interface FrameListener {
        void onFrame(long frameTimeNanos);
    }

    private final Scheduler scheduler;
    private final FrameListener listener;
    private final Thread ownerThread;
    private boolean running;
    private boolean stopped;
    private boolean callbackPosted;
    private boolean insideFrame;

    public AndroidGameLoop(Scheduler scheduler, FrameListener listener) {
        if (scheduler == null) throw new IllegalArgumentException("scheduler is required");
        if (listener == null) throw new IllegalArgumentException("frame listener is required");
        this.scheduler = scheduler;
        this.listener = listener;
        this.ownerThread = Thread.currentThread();
    }

    /** Create a loop backed by the current thread's Android Choreographer. */
    public static AndroidGameLoop createForCurrentThread(FrameListener listener) {
        final Choreographer choreographer = Choreographer.getInstance();
        return new AndroidGameLoop(new Scheduler() {
            @Override public void postFrameCallback(Choreographer.FrameCallback callback) {
                choreographer.postFrameCallback(callback);
            }
            @Override public void removeFrameCallback(Choreographer.FrameCallback callback) {
                choreographer.removeFrameCallback(callback);
            }
        }, listener);
    }

    /** Start or resume scheduling. Repeated calls do not enqueue duplicates. */
    public void start() {
        assertOwnerThread();
        if (stopped) throw new IllegalStateException("stopped game loop cannot be restarted");
        running = true;
        scheduleNextFrame();
    }

    /** Pause scheduling and remove any outstanding frame callback. */
    public void pause() {
        assertOwnerThread();
        if (stopped || !running) return;
        running = false;
        removePostedFrame();
    }

    /** Resume a paused loop. Equivalent to start() for an unstarted loop. */
    public void resume() {
        start();
    }

    /** Permanently stop this loop and remove its outstanding callback. */
    public void stop() {
        assertOwnerThread();
        if (stopped) return;
        running = false;
        stopped = true;
        removePostedFrame();
    }

    public boolean isRunning() {
        assertOwnerThread();
        return running;
    }

    public boolean isStopped() {
        assertOwnerThread();
        return stopped;
    }

    public boolean hasPostedFrame() {
        assertOwnerThread();
        return callbackPosted;
    }

    @Override public void doFrame(long frameTimeNanos) {
        assertOwnerThread();
        callbackPosted = false;
        if (!running || stopped || insideFrame) return;
        insideFrame = true;
        try {
            listener.onFrame(frameTimeNanos);
        } finally {
            insideFrame = false;
            if (running && !stopped) scheduleNextFrame();
        }
    }

    private void scheduleNextFrame() {
        if (!running || stopped || callbackPosted || insideFrame) return;
        callbackPosted = true;
        scheduler.postFrameCallback(this);
    }

    private void removePostedFrame() {
        if (!callbackPosted) return;
        callbackPosted = false;
        scheduler.removeFrameCallback(this);
    }

    private void assertOwnerThread() {
        if (Thread.currentThread() != ownerThread) {
            throw new IllegalStateException("game loop may only be controlled by its owner thread");
        }
    }
}
