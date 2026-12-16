// SPDX-License-Identifier: Apache-2.0
package org.sabrina.home;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.KeyEvent;

/**
 * The remote's YouTube and Netflix buttons. Android sends them here (overlay/res/xml/global_keys.xml) instead of to
 * the app on screen; each opens the app chosen for it in that app's menu on the home screen.
 */
public class KeyReceiver extends BroadcastReceiver {
    // Per stock's key layout for the remote, /odm/usr/keylayout/Vendor_18d1_Product_9450.kl.
    static final int[] KEYS = {KeyEvent.KEYCODE_BUTTON_3, KeyEvent.KEYCODE_BUTTON_4};
    static final String[] NAMES = {"YouTube", "Netflix"};
    private static final String[] DEFAULTS = {"com.google.android.youtube.tv", "com.netflix.ninja"};
    static final String PREF = "#button"; // + index into KEYS -> card key ("package/class") of the app it opens

    /** Whether button i opens the app with this card key: the one chosen for it, or else the app printed on it. */
    static boolean opens(SharedPreferences prefs, int i, String card) {
        String chosen = prefs.getString(PREF + i, null);
        return chosen != null ? chosen.equals(card) : card.startsWith(DEFAULTS[i] + "/");
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        KeyEvent event = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent.class);
        if (event == null || event.getAction() != KeyEvent.ACTION_UP) return; // once per press, not on down and repeats
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i] != event.getKeyCode()) continue;
            String chosen = context.getSharedPreferences("opened", Context.MODE_PRIVATE).getString(PREF + i, null);
            Intent app = chosen != null
                    ? new Intent(Intent.ACTION_MAIN).setComponent(ComponentName.unflattenFromString(chosen))
                    : context.getPackageManager().getLeanbackLaunchIntentForPackage(DEFAULTS[i]);
            try {
                // From the background: allowed by START_ACTIVITIES_FROM_BACKGROUND.
                if (app != null) context.startActivity(app.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            } catch (RuntimeException e) {
                // The chosen app was uninstalled: the button does nothing until another app is chosen.
            }
        }
    }
}
