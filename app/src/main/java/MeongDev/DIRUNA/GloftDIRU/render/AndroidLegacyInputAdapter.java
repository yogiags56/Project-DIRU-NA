package MeongDev.DIRUNA.GloftDIRU.render;

import android.view.KeyEvent;

import MeongDev.DIRUNA.GloftDIRU.core.input.HeldKeyState;
import MeongDev.DIRUNA.GloftDIRU.core.input.LegacyInputMasks;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps physical Android keys to source-game input masks.
 *
 * Held state is rebuilt from the currently-held Android key codes instead of
 * clearing a mask directly on key-up. This preserves overlapping legacy query
 * bits when multiple physical keys are held at the same time.
 *
 * This adapter intentionally does not invent an on-screen directional layout.
 */
public final class AndroidLegacyInputAdapter {
    private final HeldKeyState heldKeys = new HeldKeyState();
    private final Map<Integer, Integer> heldAndroidKeys = new HashMap<>();

    /** Returns true only for a key code mapped to a legacy game input. */
    public boolean keyDown(int keyCode) {
        Integer mask = maskForKeyCode(keyCode);
        if (mask == null) return false;
        heldAndroidKeys.put(keyCode, mask);
        rebuildHeldMask();
        return true;
    }

    /** Returns true only for a key code mapped to a legacy game input. */
    public boolean keyUp(int keyCode) {
        if (!heldAndroidKeys.containsKey(keyCode)) {
            return maskForKeyCode(keyCode) != null;
        }
        heldAndroidKeys.remove(keyCode);
        rebuildHeldMask();
        return true;
    }

    /** Clear all held keys on focus loss, pause, or input-surface teardown. */
    public void clear() {
        heldAndroidKeys.clear();
        heldKeys.clear();
    }

    public int snapshotMask() {
        return heldKeys.snapshotMask();
    }

    public HeldKeyState heldKeyState() {
        return heldKeys;
    }

    private void rebuildHeldMask() {
        int combined = 0;
        for (Integer mask : heldAndroidKeys.values()) combined |= mask;
        heldKeys.clear();
        heldKeys.press(combined);
    }

    private static Integer maskForKeyCode(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
                return LegacyInputMasks.UP;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return LegacyInputMasks.RIGHT;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                return LegacyInputMasks.DOWN;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                return LegacyInputMasks.LEFT;
            case KeyEvent.KEYCODE_DPAD_CENTER:
                return LegacyInputMasks.CENTER;
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                return LegacyInputMasks.CONFIRM;
            case KeyEvent.KEYCODE_STAR:
                return LegacyInputMasks.STAR;
            default:
                return null;
        }
    }
}
