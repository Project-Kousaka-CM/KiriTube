package sis.kousaka.kiritube;

import android.app.Application;
import android.content.Context;

import sis.kousaka.kiritube.api.Manager;
import sis.kousaka.kiritube.auth.AuthManager;
import sis.kousaka.kiritube.config.ConfigManager;

/**
 * Created by Gleb on 25.01.2026.
 * here we can also store some useful values that may be reused in the app frequently
 */

public class KiriTube extends Application {
    private static Context appContext;

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = this;
        // Let's initialize our one-time stuffs here :3
        // Initialize ConfigManager first (Manager depends on it)
        ConfigManager.init(this);
        ConfigManager.getInstance().ensureInstancesConfigured();
        AuthManager.init(this);
        Manager.init();
    }

    public static Context getAppContext() {
        return appContext;
    }
}
