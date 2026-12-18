package MeongDev.DIRUNA.GloftDIRU;

import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Guards the current launcher boundary: the Activity remains an informational
 * shell until a source-backed production frame provider can be constructed.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class MainActivityTest {
    @Test public void launcherRemainsAnInformationalPlaceholder() {
        ActivityController<MainActivity> controller =
                Robolectric.buildActivity(MainActivity.class).setup();
        try {
            MainActivity activity = controller.get();
            assertNotNull(activity);
            assertTrue(activity.getWindow().getDecorView() instanceof android.view.View);
            android.view.ViewGroup content =
                    (android.view.ViewGroup) activity.findViewById(android.R.id.content);
            assertTrue(content.getChildAt(0) instanceof TextView);
            TextView status = (TextView) content.getChildAt(0);
            assertTrue(status.getText().toString().contains("Native Android foundation"));
            assertTrue(status.getText().toString().contains("240 × 320"));
        } finally {
            controller.pause().stop().destroy();
        }
    }
}
