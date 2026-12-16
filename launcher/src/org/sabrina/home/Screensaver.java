// SPDX-License-Identifier: Apache-2.0
package org.sabrina.home;

import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The screensaver: the home screen's rotating photos with the clock and weather. The clock moves to another
 * corner with every photo, so nothing stays lit in one place. Any button ends it.
 */
public class Screensaver extends DreamService {
    private static final int[] CORNERS = {Gravity.TOP | Gravity.START, Gravity.BOTTOM | Gravity.END,
            Gravity.TOP | Gravity.END, Gravity.BOTTOM | Gravity.START};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = this::tick;
    private Backdrop backdrop;
    private LinearLayout corner; // clock and weather
    private int ticks;

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setFullscreen(true);
        corner = HomeActivity.clockAndWeather(this);
        FrameLayout.LayoutParams spot = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        float dp = getResources().getDisplayMetrics().density;
        spot.setMargins(Math.round(48 * dp), Math.round(27 * dp), Math.round(48 * dp), Math.round(27 * dp));
        FrameLayout root = new FrameLayout(this);
        root.addView(corner, spot);
        setContentView(root);
        backdrop = new Backdrop(getWindow(), handler);
    }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        tick();
    }

    @Override
    public void onDreamingStopped() {
        super.onDreamingStopped();
        handler.removeCallbacks(tick);
    }

    private void tick() {
        handler.postDelayed(tick, HomeActivity.PHOTO_INTERVAL_MS);
        FrameLayout.LayoutParams spot = (FrameLayout.LayoutParams) corner.getLayoutParams();
        spot.gravity = CORNERS[ticks % CORNERS.length];
        corner.setLayoutParams(spot);
        TextView weather = (TextView) corner.getChildAt(1);
        // A new report every half hour, and every minute for as long as there is none to show.
        boolean report = ticks++ % 30 == 0 || weather.length() == 0;
        new Thread(() -> {
            backdrop.next();
            String text = report ? HomeActivity.weatherReport() : null;
            if (text != null) handler.post(() -> weather.setText(text));
        }).start();
    }
}
