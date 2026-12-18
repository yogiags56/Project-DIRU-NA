package MeongDev.DIRUNA.GloftDIRU.render;

import android.view.Choreographer;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Queue;

import static org.junit.Assert.*;

public final class AndroidGameplayLifecycleOwnerTest {
    private static final class Scheduler implements AndroidGameLoop.Scheduler {
        final Queue<Choreographer.FrameCallback> queue = new ArrayDeque<>();
        int posts;
        int removals;
        @Override public void postFrameCallback(Choreographer.FrameCallback callback) {
            posts++;
            queue.add(callback);
        }
        @Override public void removeFrameCallback(Choreographer.FrameCallback callback) {
            removals++;
            queue.remove(callback);
        }
    }

    private static final class Runtime implements AndroidGameplayLifecycleOwner.RuntimeLifecycle {
        int pauses;
        int resumes;
        int closes;
        @Override public void pause() { pauses++; }
        @Override public void resume() { resumes++; }
        @Override public void close() { closes++; }
    }

    @Test public void resumePauseResumeAndDestroyFollowHostLifecycleExactlyOnce() {
        Scheduler scheduler = new Scheduler();
        Runtime runtime = new Runtime();
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> { });
        AndroidGameplayLifecycleOwner owner = new AndroidGameplayLifecycleOwner(loop, runtime);

        owner.onResume();
        owner.onResume();
        assertTrue(owner.isResumed());
        assertEquals(1, runtime.resumes);
        assertEquals(1, scheduler.posts);
        assertEquals(1, scheduler.queue.size());

        owner.onPause();
        owner.onPause();
        assertFalse(owner.isResumed());
        assertEquals(1, runtime.pauses);
        assertEquals(1, scheduler.removals);
        assertTrue(scheduler.queue.isEmpty());

        owner.onResume();
        assertTrue(owner.isResumed());
        assertEquals(2, runtime.resumes);
        assertEquals(2, scheduler.posts);
        assertEquals(1, scheduler.queue.size());

        owner.onDestroy();
        owner.onDestroy();
        assertTrue(owner.isDestroyed());
        assertFalse(loop.isRunning());
        assertTrue(loop.isStopped());
        assertEquals(1, runtime.closes);
        assertEquals(2, scheduler.removals);
        assertTrue(scheduler.queue.isEmpty());
    }

    @Test public void destroyBeforeFirstResumeIsSafeAndTerminal() {
        Scheduler scheduler = new Scheduler();
        Runtime runtime = new Runtime();
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> { });
        AndroidGameplayLifecycleOwner owner = new AndroidGameplayLifecycleOwner(loop, runtime);
        owner.onDestroy();
        owner.onPause();
        assertTrue(owner.isDestroyed());
        assertEquals(0, runtime.pauses);
        assertEquals(0, runtime.resumes);
        assertEquals(1, runtime.closes);
        try {
            owner.onResume();
            fail("destroyed owner must reject resume");
        } catch (IllegalStateException expected) { }
    }

    @Test public void lifecycleOwnerEnforcesOwnerThread() throws Exception {
        Scheduler scheduler = new Scheduler();
        Runtime runtime = new Runtime();
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> { });
        AndroidGameplayLifecycleOwner owner = new AndroidGameplayLifecycleOwner(loop, runtime);
        final Throwable[] failure = {null};
        Thread other = new Thread(() -> {
            try { owner.onResume(); } catch (Throwable error) { failure[0] = error; }
        });
        other.start();
        other.join();
        assertTrue(failure[0] instanceof IllegalStateException);
        assertEquals(0, runtime.resumes);
        assertEquals(0, scheduler.posts);
    }
}
