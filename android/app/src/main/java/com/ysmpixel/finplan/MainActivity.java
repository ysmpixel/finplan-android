package com.ysmpixel.finplan;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import com.getcapacitor.BridgeActivity;
import com.ysmpixel.finplan.updater.AppUpdaterPlugin;
import com.ysmpixel.finplan.updater.UpdateCheckWorker;
import com.ysmpixel.finplan.updater.UpdateNotifier;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // TEMPORARY diagnostic: AppUpdaterPlugin isn't reaching Capacitor's
        // native plugin map (confirmed via window.Capacitor.PluginHeaders on
        // the web side), and Capacitor's own Bridge.registerPlugin() swallows
        // the real reason into a log line we have no logcat access to see.
        // Mimic what Capacitor does internally (reflective no-arg
        // construction) ourselves, surface any failure as a Toast, and
        // remove this block once the real cause is known.
        try {
            AppUpdaterPlugin probe = AppUpdaterPlugin.class.getDeclaredConstructor().newInstance();
            Toast.makeText(this, "AppUpdaterPlugin instantiated OK: " + probe, Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Log.e("PluginProbe", "AppUpdaterPlugin failed to instantiate", t);
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Toast.makeText(this, "AppUpdaterPlugin FAILED: " + t.getClass().getSimpleName() + ": " + cause, Toast.LENGTH_LONG).show();
        }

        registerPlugin(SmsReaderPlugin.class);
        registerPlugin(AppUpdaterPlugin.class);
        super.onCreate(savedInstanceState);
        UpdateCheckWorker.schedulePeriodic(this);
        handleUpdateIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleUpdateIntent(intent);
    }

    private void handleUpdateIntent(Intent intent) {
        if (intent != null && intent.getBooleanExtra(UpdateNotifier.EXTRA_OPEN_UPDATE, false)) {
            intent.removeExtra(UpdateNotifier.EXTRA_OPEN_UPDATE);
            AppUpdaterPlugin.markNotificationTapped();
        }
    }
}
