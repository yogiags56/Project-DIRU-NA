package MeongDev.DIRUNA.GloftDIRU.render;

import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;

/**
 * Registers a gameplay scene with Android application memory-pressure callbacks.
 *
 * Construct and close on the same (normally main) thread. The callback is
 * application-scoped so it remains valid across Activity pause/resume cycles;
 * close it when the scene host is permanently released.
 */
public final class AndroidGameplayMemoryPressureCallback implements ComponentCallbacks2, AutoCloseable {
    private final Context applicationContext;
    private final AndroidGameplaySceneView sceneView;
    private final Thread ownerThread;
    private boolean registered = true;

    public AndroidGameplayMemoryPressureCallback(Context context, AndroidGameplaySceneView sceneView) {
        if (context == null || sceneView == null)
            throw new IllegalArgumentException("context and gameplay scene view are required");
        Context appContext = context.getApplicationContext();
        this.applicationContext = appContext != null ? appContext : context;
        this.sceneView = sceneView;
        this.ownerThread = Thread.currentThread();
        this.applicationContext.registerComponentCallbacks(this);
    }

    /** Forward Android's memory-pressure level to both renderer bitmap caches. */
    @Override public void onTrimMemory(int level) {
        assertOwnerThread();
        if (registered) sceneView.trimRenderCaches(level);
    }

    /** Legacy low-memory callback is equivalent to the strongest trim request. */
    @Override public void onLowMemory() {
        onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE);
    }

    /** Configuration changes do not invalidate immutable source image data. */
    @Override public void onConfigurationChanged(Configuration newConfig) {
        assertOwnerThread();
    }

    public boolean isRegistered() {
        assertOwnerThread();
        return registered;
    }

    /** Unregister exactly once; safe to call repeatedly. */
    @Override public void close() {
        assertOwnerThread();
        if (!registered) return;
        registered = false;
        applicationContext.unregisterComponentCallbacks(this);
    }

    private void assertOwnerThread() {
        if (Thread.currentThread() != ownerThread)
            throw new IllegalStateException("memory callback must be used on its registration thread");
    }
}
