package sis.kousaka.kiritube;

import android.app.Instrumentation;
import android.content.Intent;
import android.os.SystemClock;
import android.test.InstrumentationTestCase;
import android.widget.AbsListView;
import android.widget.AutoCompleteTextView;
import android.widget.TabHost;
import android.widget.TextView;
import android.widget.VideoView;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import sis.kousaka.kiritube.api.Manager;
import sis.kousaka.kiritube.config.Config;
import sis.kousaka.kiritube.config.ConfigManager;
import sis.kousaka.kiritube.data.VideoInfo;

/**
 * Exercises registry discovery, search and native media playback against tests/fixture.py.
 */
public class PlaybackSmokeTest extends InstrumentationTestCase {
    private Instrumentation instrumentation;
    private MainActivity main;
    private VideoActivity player;
    private Config original;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        instrumentation = getInstrumentation();
        instrumentation.waitForIdleSync();
        ConfigManager manager = ConfigManager.getInstance();
        original = manager.getConfig();
        Config config = manager.getConfig();
        config.setUpdateInstancesFromUrl(true);
        config.setLastUpdate(0);
        config.setUpdateFrequency(1);
        config.setPreferredQuality("360");
        config.setUseExternalPlayer(false);
        config.setConvertVideos(false);
        config.setStreamPlayback(true);
        config.setInstancesUpdateUrl("http://10.0.2.2:18414/registry");
        config.setHideShortsRecommendations(false);
        config.setAsyncSetVideoUri(true);
        manager.saveConfig(config);
        Manager.getInstance().reloadInstances();
        Intent intent = new Intent(instrumentation.getTargetContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        main = (MainActivity) instrumentation.startActivitySync(intent);
    }

    @Override
    protected void tearDown() throws Exception {
        instrumentation.runOnMainSync(new Runnable() {
            public void run() {
                if (player != null) player.finish();
                if (main != null) main.finish();
            }
        });
        ConfigManager.getInstance().saveConfig(original);
        Manager.getInstance().reloadInstances();
        super.tearDown();
    }

    public void testDiscoverySearchAndPlayback() throws Exception {
        waitForRow("Popular clip");
        assertEquals("http://10.0.2.2:18414", ConfigManager.getInstance().getConfig().getInvidiousInstances().get(0));
        assertEquals(android.R.style.Theme_DeviceDefault, main.getApplicationInfo().theme);
        instrumentation.runOnMainSync(new Runnable() {
            public void run() {
                TabHost tabs = (TabHost) main.findViewById(R.id.tabHost);
                tabs.setCurrentTabByTag("subscriptions");
                tabs.setCurrentTabByTag("you");
                tabs.setCurrentTabByTag("home");
                ((AutoCompleteTextView) main.findViewById(R.id.search_query)).setText("test clip");
                main.findViewById(R.id.search_btn).performClick();
            }
        });
        waitForRow("Fixture clip");
        Instrumentation.ActivityMonitor monitor = instrumentation.addMonitor(VideoActivity.class.getName(), null, false);
        try {
            instrumentation.runOnMainSync(new Runnable() {
                public void run() {
                    AbsListView list = (AbsListView) main.findViewById(R.id.videos);
                    int row = list.getCount() - 1;
                    list.performItemClick(list.getChildAt(row - list.getFirstVisiblePosition()), row,
                            list.getItemIdAtPosition(row));
                }
            });
            player = (VideoActivity) instrumentation.waitForMonitorWithTimeout(monitor, 15000);
        } finally {
            instrumentation.removeMonitor(monitor);
        }
        assertNotNull("Opening the search result", player);
        await("Video metadata", new Callable<Boolean>() {
            public Boolean call() {
                TextView title = (TextView) player.findViewById(R.id.title);
                return title != null && "Fixture clip".contentEquals(title.getText());
            }
        });
        instrumentation.runOnMainSync(new Runnable() {
            public void run() {
                player.findViewById(R.id.play).performClick();
            }
        });
        await("Playing decoded media", new Callable<Boolean>() {
            public Boolean call() {
                VideoView video = (VideoView) player.findViewById(R.id.video);
                return video.isPlaying() && video.getCurrentPosition() > 500 && video.getDuration() > 1000;
            }
        });
    }

    private void waitForRow(final String title) throws Exception {
        await(title, new Callable<Boolean>() {
            public Boolean call() {
                AbsListView list = (AbsListView) main.findViewById(R.id.videos);
                if (list.getCount() == 0) return false;
                Object last = list.getItemAtPosition(list.getCount() - 1);
                return last instanceof VideoInfo && title.equals(((VideoInfo) last).title);
            }
        });
    }

    private void await(String message, Callable<Boolean> check) throws Exception {
        long deadline = SystemClock.elapsedRealtime() + 30000;
        do {
            FutureTask<Boolean> task = new FutureTask<Boolean>(check);
            instrumentation.runOnMainSync(task);
            if (task.get()) return;
            SystemClock.sleep(150);
        } while (SystemClock.elapsedRealtime() < deadline);
        fail(message);
    }
}
