// SPDX-License-Identifier: Apache-2.0
package org.sabrina.home;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Handler;
import android.view.Window;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

/** The photo behind a window, the home screen's or the screensaver's: fetches a new one and fades to it. */
final class Backdrop {
    // Each request returns a different random photo. The device contacts this outside site while one is showing.
    private static final String PHOTO_URL = "https://picsum.photos/1920/1080";

    private final Window window;
    private final Handler handler; // of the UI thread
    private Drawable shown = new ColorDrawable(Color.BLACK);

    Backdrop(Window window, Handler handler) {
        this.window = window;
        this.handler = handler;
        window.setBackgroundDrawable(shown);
    }

    /** Fetches the next photo and fades to it. Waits on the network: call it from a thread of its own. */
    void next() {
        Bitmap photo = null;
        try (InputStream in = fetch(PHOTO_URL)) {
            BitmapFactory.Options mutable = new BitmapFactory.Options();
            mutable.inMutable = true;
            Bitmap soft = BitmapFactory.decodeStream(in, null, mutable);
            if (soft != null) {
                // Darker at the top and bottom than in the middle: keeps the bar and title readable over
                // any photo. Drawn into the photo once, not blended over the whole screen every frame.
                Drawable shade = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[] {0xB3000000, 0x40000000, 0x99000000});
                shade.setBounds(0, 0, soft.getWidth(), soft.getHeight());
                shade.draw(new Canvas(soft));
                // Pixels in GPU memory only, uploaded on this thread instead of during the first fade frame.
                Bitmap gpu = soft.copy(Bitmap.Config.HARDWARE, false);
                photo = gpu != null ? gpu : soft;
                if (gpu != null) soft.recycle();
            }
        } catch (IOException e) {
            // Offline or the site is down: photo stays null, try again next round.
        }
        // No photo: pure black, so an OLED screen stays fully dark.
        Drawable next = photo != null
                ? new BitmapDrawable(window.getContext().getResources(), photo) : new ColorDrawable(Color.BLACK);
        handler.post(() -> show(next));
    }

    private void show(Drawable next) {
        Drawable old = shown;
        TransitionDrawable fade = new TransitionDrawable(new Drawable[] {old, next});
        window.setBackgroundDrawable(fade);
        fade.startTransition(1500);
        shown = next;
        // A finished fade still draws and holds both photos (8 MB each): once it is over, keep only the new one.
        handler.postDelayed(() -> {
            if (shown == next) window.setBackgroundDrawable(next);
            if (old instanceof BitmapDrawable) ((BitmapDrawable) old).getBitmap().recycle();
        }, 1600);
    }

    static InputStream fetch(String url) throws IOException {
        URLConnection connection = new URL(url).openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        return connection.getInputStream();
    }
}
