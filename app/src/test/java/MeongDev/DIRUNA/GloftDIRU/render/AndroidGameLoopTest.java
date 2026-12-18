package MeongDev.DIRUNA.GloftDIRU.render;

import android.view.Choreographer;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Queue;

import static org.junit.Assert.*;

public final class AndroidGameLoopTest {
    private static final class FakeScheduler implements AndroidGameLoop.Scheduler {
        final Queue<Choreographer.FrameCallback> callbacks = new ArrayDeque<>();
        int posts;
        int removals;

        @Override public void postFrameCallback(Choreographer.FrameCallback callback) {
            posts++;
            callbacks.add(callback);
        }

        @Override public void removeFrameCallback(Choreographer.FrameCallback callback) {
            removals++;
            callbacks.remove(callback);
        }

        void dispatch(long frameTimeNanos) {
            Choreographer.FrameCallback callback = callbacks.poll();
            assertNotNull("a frame callback must be queued", callback);
            callback.doFrame(frameTimeNanos);
        }
    }

    @Test public void startAndRepeatedStartKeepExactlyOneOutstandingCallback() {
        FakeScheduler scheduler = new FakeScheduler();
        final int[] frames = {0};
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> frames[0]++);
        loop.start();
        loop.start();
        loop.resume();
        assertTrue(loop.isRunning());
        assertTrue(loop.hasPostedFrame());
        assertEquals(1, scheduler.posts);
        assertEquals(1, scheduler.callbacks.size());
    }

    @Test public void eachFrameSchedulesExactlyOneSuccessor() {
        FakeScheduler scheduler = new FakeScheduler();
        final long[] lastFrame = {-1};
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> lastFrame[0] = time);
        loop.start();
        scheduler.dispatch(16L);
        assertEquals(16L, lastFrame[0]);
        assertEquals(2, scheduler.posts);
        assertEquals(1, scheduler.callbacks.size());
        scheduler.dispatch(32L);
        assertEquals(32L, lastFrame[0]);
        assertEquals(3, scheduler.posts);
        assertEquals(1, scheduler.callbacks.size());
    }

    @Test public void pauseRemovesCallbackAndResumePostsOnlyOneNewCallback() {
        FakeScheduler scheduler = new FakeScheduler();
        final int[] frames = {0};
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> frames[0]++);
        loop.start();
        loop.pause();
        loop.pause();
        assertFalse(loop.isRunning());
        assertFalse(loop.hasPostedFrame());
        assertEquals(1, scheduler.removals);
        assertEquals(0, scheduler.callbacks.size());
        loop.resume();
        loop.resume();
        assertEquals(2, scheduler.posts);
        assertEquals(1, scheduler.callbacks.size());
        scheduler.dispatch(48L);
        assertEquals(1, frames[0]);
    }

    @Test public void stopIsTerminalAndRemovesOutstandingCallback() {
        FakeScheduler scheduler = new FakeScheduler();
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> fail("stopped loop must not tick"));
        loop.start();
        loop.stop();
        loop.stop();
        assertTrue(loop.isStopped());
        assertFalse(loop.isRunning());
        assertFalse(loop.hasPostedFrame());
        assertEquals(1, scheduler.removals);
        assertEquals(0, scheduler.callbacks.size());
        try {
            loop.start();
            fail("stopped loop cannot restart");
        } catch (IllegalStateException expected) { }
    }

    @Test public void callbackFailureDoesNotLeaveLoopWithoutFutureCallback() {
        FakeScheduler scheduler = new FakeScheduler();
        final int[] frames = {0};
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> {
            frames[0]++;
            if (frames[0] == 1) throw new IllegalStateException("test failure");
        });
        loop.start();
        try {
            scheduler.dispatch(16L);
            fail("listener failure should propagate");
        } catch (IllegalStateException expected) {
            assertEquals("test failure", expected.getMessage());
        }
        assertTrue(loop.isRunning());
        assertTrue(loop.hasPostedFrame());
        assertEquals(1, scheduler.callbacks.size());
    }

    @Test public void lifecycleMustBeControlledByOwnerThread() throws Exception {
        FakeScheduler scheduler = new FakeScheduler();
        AndroidGameLoop loop = new AndroidGameLoop(scheduler, time -> { });
        final Throwable[] failure = {null};
        Thread other = new Thread(() -> {
            try { loop.start(); } catch (Throwable error) { failure[0] = error; }
        });
        other.start();
        other.join();
        assertTrue(failure[0] instanceof IllegalStateException);
        assertEquals(0, scheduler.posts);
    }
}
