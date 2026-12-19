package MeongDev.DIRUNA.GloftDIRU.render;

/**
 * Bridges host Activity lifecycle events to the single-owner game loop and
 * gameplay runtime. Construct and call only on the Android main thread.
 *
 * This class is deliberately independent of Activity so lifecycle ordering can
 * be tested without constructing an Android window or pretending the current
 * placeholder launcher already owns a playable runtime.
 */
public final class AndroidGameplayLifecycleOwner {
    public interface RuntimeLifecycle {
        void pause();
        void resume();
        void close();
    }

    private final AndroidGameLoop loop;
    private final RuntimeLifecycle runtime;
    private final Thread ownerThread;
    private boolean resumed;
    private boolean destroyed;

    public AndroidGameplayLifecycleOwner(AndroidGameLoop loop, RuntimeLifecycle runtime) {
        if (loop == null || runtime == null) {
            throw new IllegalArgumentException("game loop and runtime lifecycle are required");
        }
        this.loop = loop;
        this.runtime = runtime;
        this.ownerThread = Thread.currentThread();
    }

    /** Corresponds to Activity.onResume(); starts the loop once. */
    public void onResume() {
        assertOwnerThread();
        if (destroyed) throw new IllegalStateException("destroyed lifecycle owner cannot resume");
        if (resumed) return;
        runtime.resume();
        loop.resume();
        resumed = true;
    }

    /** Corresponds to Activity.onPause(); stop scheduling before freezing runtime. */
    public void onPause() {
        assertOwnerThread();
        if (destroyed || !resumed) return;
        loop.pause();
        runtime.pause();
        resumed = false;
    }

    /** Corresponds to Activity.onDestroy(); terminally stop and release runtime resources. */
    public void onDestroy() {
        assertOwnerThread();
        if (destroyed) return;
        loop.stop();
        runtime.close();
        resumed = false;
        destroyed = true;
    }

    public boolean isResumed() {
        assertOwnerThread();
        return resumed;
    }

    public boolean isDestroyed() {
        assertOwnerThread();
        return destroyed;
    }

    private void assertOwnerThread() {
        if (Thread.currentThread() != ownerThread) {
            throw new IllegalStateException("lifecycle owner may only be used on its owner thread");
        }
    }
}
