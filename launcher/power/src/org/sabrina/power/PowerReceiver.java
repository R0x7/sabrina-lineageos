// SPDX-License-Identifier: Apache-2.0
package org.sabrina.power;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemProperties;

/**
 * Sets debug.sabrina.power for the home screen's "Power mode" row. images/sabrina-perf.rc acts on it.
 * A separate app because SELinux lets no ordinary or privileged app set a property; this one runs as system.
 */
public class PowerReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String mode = intent.getStringExtra("mode");
        // Any app can send this broadcast, so only the three known values get through.
        if (mode != null && mode.matches("high|balanced|low")) SystemProperties.set("debug.sabrina.power", mode);
    }
}
