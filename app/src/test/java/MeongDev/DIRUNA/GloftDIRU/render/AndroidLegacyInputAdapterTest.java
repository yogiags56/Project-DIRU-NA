package MeongDev.DIRUNA.GloftDIRU.render;

import android.view.KeyEvent;

import org.junit.Test;

import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks;

import static org.junit.Assert.*;

public final class AndroidLegacyInputAdapterTest {
    @Test public void mapsDirectionalAndActionKeysToLegacyMasks() {
        AndroidLegacyInputAdapter input = new AndroidLegacyInputAdapter();
        assertTrue(input.keyDown(KeyEvent.KEYCODE_DPAD_UP));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_DPAD_RIGHT));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_DPAD_DOWN));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_DPAD_LEFT));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_DPAD_CENTER));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_ENTER));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_STAR));
        int expected = LegacyInputMasks.UP | LegacyInputMasks.RIGHT
                | LegacyInputMasks.DOWN | LegacyInputMasks.LEFT
                | LegacyInputMasks.CENTER | LegacyInputMasks.CONFIRM
                | LegacyInputMasks.STAR;
        assertEquals(expected, input.snapshotMask());
    }

    @Test public void unknownKeysAreNotConsumedOrAdded() {
        AndroidLegacyInputAdapter input = new AndroidLegacyInputAdapter();
        assertFalse(input.keyDown(KeyEvent.KEYCODE_A));
        assertFalse(input.keyUp(KeyEvent.KEYCODE_A));
        assertEquals(0, input.snapshotMask());
    }

    @Test public void repeatedKeyDownIsIdempotentAndKeyUpReleasesOnlyThatKey() {
        AndroidLegacyInputAdapter input = new AndroidLegacyInputAdapter();
        input.keyDown(KeyEvent.KEYCODE_DPAD_UP);
        input.keyDown(KeyEvent.KEYCODE_DPAD_UP);
        input.keyDown(KeyEvent.KEYCODE_DPAD_RIGHT);
        assertEquals(LegacyInputMasks.UP | LegacyInputMasks.RIGHT, input.snapshotMask());
        assertTrue(input.keyUp(KeyEvent.KEYCODE_DPAD_UP));
        assertEquals(LegacyInputMasks.RIGHT, input.snapshotMask());
        assertTrue(input.keyUp(KeyEvent.KEYCODE_DPAD_RIGHT));
        assertEquals(0, input.snapshotMask());
    }

    @Test public void overlappingLegacyBitsRemainHeldUntilEveryPhysicalKeyIsReleased() {
        AndroidLegacyInputAdapter input = new AndroidLegacyInputAdapter();
        input.keyDown(KeyEvent.KEYCODE_DPAD_UP);
        input.keyDown(KeyEvent.KEYCODE_DPAD_RIGHT);
        input.keyUp(KeyEvent.KEYCODE_DPAD_UP);
        assertEquals(LegacyInputMasks.RIGHT, input.snapshotMask());
        input.keyDown(KeyEvent.KEYCODE_ENTER);
        input.keyDown(KeyEvent.KEYCODE_DPAD_CENTER);
        input.keyUp(KeyEvent.KEYCODE_ENTER);
        assertEquals(LegacyInputMasks.RIGHT | LegacyInputMasks.CENTER, input.snapshotMask());
        input.keyUp(KeyEvent.KEYCODE_DPAD_CENTER);
        assertEquals(LegacyInputMasks.RIGHT, input.snapshotMask());
    }

    @Test public void clearDropsAllHeldKeysAndAllowsFreshInput() {
        AndroidLegacyInputAdapter input = new AndroidLegacyInputAdapter();
        input.keyDown(KeyEvent.KEYCODE_DPAD_LEFT);
        input.keyDown(KeyEvent.KEYCODE_ENTER);
        input.clear();
        assertEquals(0, input.snapshotMask());
        assertTrue(input.keyUp(KeyEvent.KEYCODE_DPAD_LEFT));
        assertTrue(input.keyDown(KeyEvent.KEYCODE_DPAD_DOWN));
        assertEquals(LegacyInputMasks.DOWN, input.snapshotMask());
    }
}
