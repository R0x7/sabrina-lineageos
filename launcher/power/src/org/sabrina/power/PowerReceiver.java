// SPDX-License-Identifier: Apache-2.0
package org.sabrina.power;

import android.app.AlarmManager;
import android.app.DreamManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.SystemProperties;

/**
 * Sets debug.sabrina.power for the home screen's "Power mode" row (images/sabrina-perf.rc acts on it), runs its
 * sleep timer and starts the screensaver for its button. A separate app because no ordinary or privileged app
 * may do any of the three; this one runs as system.
 */
public class PowerReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String mode = intent.getStringExtra("mode");
        if (mode != null && mode.matches("high|balanced|low")) SystemProperties.set("debug.sabrina.power", mode);

        if (intent.hasExtra("dream")) context.getSystemService(DreamManager.class).startDream();

        // Sleep timer: "sleepIn" minutes sets an alarm (0 cancels it) that comes back here as action "sleep".
        if ("sleep".equals(intent.getAction())) {
            context.getSystemService(PowerManager.class).goToSleep(SystemClock.uptimeMillis());
        } else if (intent.hasExtra("sleepIn")) {
            PendingIntent sleep = PendingIntent.getBroadcast(context, 0,
                    new Intent(context, PowerReceiver.class).setAction("sleep"), PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarms = context.getSystemService(AlarmManager.class);
            int minutes = intent.getIntExtra("sleepIn", 0);
            // Wakes the processor and is never put off: an alarm that waited for the next wake-up would send
            // the device straight back to sleep. If the device is already asleep when it fires, nothing happens.
            if (minutes > 0) alarms.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + minutes * 60_000L, sleep);
            else alarms.cancel(sleep);
        }
    }
}
