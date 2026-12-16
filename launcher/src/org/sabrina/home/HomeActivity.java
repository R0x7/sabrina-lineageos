package org.sabrina.home;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The home screen. Middle: one row of app cards, most recently opened first, with the focused app's name
 * underneath. Top right: a gear that drops down the settings menu, with a battery icon for each connected
 * Bluetooth device beside it. Top left: the clock and weather. Behind: a rotating photo.
 */
public class HomeActivity extends Activity {
    // Each request returns a different random photo. The device contacts this outside site while home is showing.
    private static final String PHOTO_URL = "https://picsum.photos/1920/1080";
    private static final long PHOTO_INTERVAL_MS = 60_000;
    // Answers with one line, "place|temperature|conditions", for wherever the request comes from: the site
    // locates the device by its internet address. To fix the place, name it before the "?": .../Pasadena?format=...
    private static final String WEATHER_URL = "https://wttr.in/?format=%25l%7C%25t%7C%25C";
    private static final long WEATHER_INTERVAL_MS = 30 * 60_000;
    private static final String LAUNCH_COUNT = "#count";
    private static final int WHITE_70 = 0xB3FFFFFF;
    private static final int GLOW = 8; // dp of glow around the focused card
    // Card outline, chosen in the gear menu. The first entry of each list is the default.
    private static final String OUTLINE_COLOR = "#outlineColor";
    private static final String[] COLOR_NAMES = {"White", "Blue", "Purple", "Red", "Green", "Gold"};
    private static final int[] COLORS = {0xFFFFFF, 0x4FA3FF, 0xB388FF, 0xFF5252, 0x69F0AE, 0xFFD740};
    private static final String OUTLINE_WIDTH = "#outlineWidth";
    private static final String[] WIDTH_NAMES = {"Thin", "Medium", "Thick", "Off"};
    private static final int[] WIDTHS = {2, 3, 5, 0}; // dp, of the focused card's ring
    // CPU behaviour, chosen in the gear menu; lower-cased these are the values images/sabrina-perf.rc acts on.
    private static final String POWER_MODE = "#powerMode";
    private static final String[] POWER_NAMES = {"Balanced", "High", "Low"};
    // Whether each battery icon beside the gear is followed by the device's name and percentage.
    private static final String BATTERY_TEXT = "#batteryText";
    private static final String[] ON_OFF = {"Off", "On"};
    private static final Typeface LIGHT =Typeface.create("sans-serif-light", Typeface.NORMAL);
    // The gear menu: label, then a Settings action or a "package/class" page of this ROM's TV Settings.
    // All checked to open on this build. Deliberately no shortcut to Storage: that page holds factory reset.
    private static final String[][] MENU = {
        {"Network & Internet", "android.settings.WIFI_SETTINGS"},
        {"Display & Sound", "android.settings.SOUND_SETTINGS"},
        {"Apps", "android.settings.MANAGE_APPLICATIONS_SETTINGS"},
        {"Pair remote or accessory", "com.google.android.intent.action.CONNECT_INPUT"},
        {"Screensaver & sleep", "com.android.tv.settings/.device.display.daydream.DaydreamActivity"},
        {"Date & Time", "android.settings.DATE_SETTINGS"},
        {"Accessibility", "android.settings.ACCESSIBILITY_SETTINGS"},
        {"All settings", "android.settings.SETTINGS"},
    };

    private LinearLayout row;   // the app cards
    private Map<String, View> cards = new HashMap<>(); // built cards by outline choice + app, reused on every return home
    private TextView title;     // name of the focused card
    private ImageView gear;     // opens the settings menu
    private LinearLayout menu;  // the drop-down under the gear
    private LinearLayout batteries; // left of the gear: one icon per connected Bluetooth device
    // The remote sleeps and reconnects on a key press: redraw the moment a level arrives or a device leaves.
    private final BroadcastReceiver batteryChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showBatteries();
        }
    };
    // Card key -> number of the launch that last opened it (higher = more recent).
    // shortcut: only launches from this screen count; use UsageStatsManager (privileged) to also see apps opened by voice or cast
    // The outline choices made in the gear menu are kept here too, under the OUTLINE_* keys.
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable nextPhoto = this::loadPhoto;
    private long lastPhoto = -PHOTO_INTERVAL_MS;
    private TextView weather;   // under the clock
    private long weatherAt = -WEATHER_INTERVAL_MS; // when the report on screen was fetched
    private Drawable backdrop = new ColorDrawable(Color.BLACK);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("opened", MODE_PRIVATE);
        FrameLayout root = new FrameLayout(this);

        // --- middle: card row + title ---
        row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        // Sides: TV overscan margin. Top and bottom: room for the focused card to grow.
        row.setPadding(dp(48), dp(24), dp(48), dp(24));
        row.setClipChildren(false);
        row.setClipToPadding(false);
        HorizontalScrollView scroller = new HorizontalScrollView(this);
        scroller.setFillViewport(true); // centres the row while it is narrower than the screen
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.addView(row);
        title = new TextView(this);
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(LIGHT);
        title.setGravity(Gravity.CENTER);
        LinearLayout middle = new LinearLayout(this);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.addView(scroller, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        middle.addView(title, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(middle, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL));

        // --- top right: the gear ---
        gear = new ImageView(this);
        gear.setId(View.generateViewId());
        gear.setImageResource(R.drawable.ic_settings);
        gear.setPadding(dp(8), dp(8), dp(8), dp(8));
        gear.setFocusable(true);
        GradientDrawable disc = new GradientDrawable();
        disc.setShape(GradientDrawable.OVAL);
        disc.setColor(Color.WHITE);
        gear.setOnFocusChangeListener((v, focused) -> { // focused: dark gear on a white disc
            gear.setBackground(focused ? disc : null);
            gear.setColorFilter(focused ? Color.BLACK : Color.WHITE);
        });
        gear.setOnClickListener(v -> setMenuOpen(menu.getVisibility() != View.VISIBLE));
        FrameLayout.LayoutParams gearSpot = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.END);
        gearSpot.setMargins(0, dp(27), dp(48), 0);
        root.addView(gear, gearSpot);

        // --- left of the gear: a battery icon for each connected Bluetooth device ---
        batteries = new LinearLayout(this);
        FrameLayout.LayoutParams batterySpot = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40), Gravity.TOP | Gravity.END);
        batterySpot.setMargins(0, dp(27), dp(48 + 40 + 12), 0);
        root.addView(batteries, batterySpot);
        // Reading the levels needs "Nearby devices". Android asks once, the first time home starts.
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[] {Manifest.permission.BLUETOOTH_CONNECT}, 0);

        // --- top left: clock with the weather under it ---
        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("H:mm");
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(40);
        clock.setTypeface(LIGHT);
        weather = new TextView(this);
        weather.setTextColor(WHITE_70);
        weather.setTextSize(16);
        LinearLayout corner = new LinearLayout(this);
        corner.setOrientation(LinearLayout.VERTICAL);
        corner.addView(clock);
        corner.addView(weather);
        FrameLayout.LayoutParams cornerSpot = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        cornerSpot.setMargins(dp(48), dp(18), 0, 0);
        root.addView(corner, cornerSpot);

        // --- the drop-down, hidden until the gear is pressed ---
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(dp(8), dp(8), dp(8), dp(8));
        menu.setBackground(rounded(0xE6141418, 14));
        menu.setVisibility(View.GONE);
        FrameLayout.LayoutParams menuSpot = new FrameLayout.LayoutParams(
                dp(260), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        menuSpot.setMargins(0, dp(27 + 40 + 8), dp(48), 0);
        root.addView(menu, menuSpot);
        for (String[] entry : MENU) {
            if (entry == MENU[MENU.length - 1]) addMenuLine(); // sets "All settings" apart
            Intent intent = entry[1].contains("/")
                    ? new Intent().setComponent(ComponentName.unflattenFromString(entry[1])) : new Intent(entry[1]);
            TextView item = menuItem(entry[0]);
            item.setOnClickListener(v -> open(intent, entry[0]));
            menu.addView(item);
        }
        addMenuLine();
        menu.addView(choice("Outline colour", OUTLINE_COLOR, COLOR_NAMES));
        menu.addView(choice("Outline width", OUTLINE_WIDTH, WIDTH_NAMES));
        menu.addView(choice("Power mode", POWER_MODE, POWER_NAMES));
        menu.addView(choice("Battery text", BATTERY_TEXT, ON_OFF));
        sendPowerMode(); // the property does not survive a reboot; the choice kept in prefs does

        setContentView(root);
        getWindow().setBackgroundDrawable(backdrop);
        // Back closes the menu. Otherwise it has nowhere to go from home; without this callback it closes
        // the screen and Android recreates it.
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                () -> { if (menu.getVisibility() == View.VISIBLE) setMenuOpen(false); });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-read on every return home: picks up installed and removed apps without a package receiver.
        showApps();
        showBatteries();
        IntentFilter changes = new IntentFilter(BluetoothDevice.ACTION_BATTERY_LEVEL_CHANGED);
        changes.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        registerReceiver(batteryChanged, changes, RECEIVER_EXPORTED); // exported: the sender is the Bluetooth app
        setMenuOpen(false);
        (row.getChildCount() > 0 ? row.getChildAt(0) : gear).requestFocus();
        // Photos change only while home is showing, and no more often than the interval. Never in the first
        // seconds: a download, decode and fade would compete with the return-to-home animation.
        handler.postDelayed(nextPhoto, Math.max(3_000, lastPhoto + PHOTO_INTERVAL_MS - SystemClock.uptimeMillis()));
    }

    private void showApps() {
        PackageManager pm = getPackageManager();
        List<ResolveInfo> settings = query(pm, "android.intent.category.LEANBACK_SETTINGS");
        List<ResolveInfo> apps = query(pm, Intent.CATEGORY_LEANBACK_LAUNCHER);
        // Settings lives in the gear menu, not among the apps (this ROM's Settings is in both lists).
        apps.removeIf(a -> settings.stream().anyMatch(s -> s.activityInfo.name.equals(a.activityInfo.name)));
        apps.sort(Comparator.comparing(r -> r.loadLabel(pm).toString(), String.CASE_INSENSITIVE_ORDER));
        // Most recently opened first. The sort is stable, so never-opened apps stay alphabetical.
        apps.sort(Comparator.comparingLong(a -> -prefs.getLong(key(a), 0)));

        // shortcut: a card is rebuilt only when its app or the outline choice changes; an app update with a new
        // banner or label shows after the launcher restarts. Listen for package changes if that gets annoying.
        String style = chosen(OUTLINE_COLOR, COLORS.length) + ":" + chosen(OUTLINE_WIDTH, WIDTHS.length) + " ";
        Map<String, View> old = cards;
        cards = new HashMap<>();
        row.removeAllViews();
        for (ResolveInfo app : apps) {
            String k = style + key(app);
            View card = old.containsKey(k) ? old.get(k) : card(app, pm);
            cards.put(k, card);
            LinearLayout.LayoutParams spot = new LinearLayout.LayoutParams(dp(192 + 2 * GLOW), dp(108 + 2 * GLOW));
            spot.setMargins(dp(2), 0, dp(2), 0);
            row.addView(card, spot);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) { // Home pressed while already on home
        super.onNewIntent(intent);
        setMenuOpen(false);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(nextPhoto);
        unregisterReceiver(batteryChanged);
    }

    private static List<ResolveInfo> query(PackageManager pm, String category) {
        return pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category), 0);
    }

    private static String key(ResolveInfo app) {
        return app.activityInfo.packageName + "/" + app.activityInfo.name;
    }

    /**
     * A rounded 16:9 card with a faint outline. The focused one grows, brightens, gets a ring with a glow
     * around it, and names itself in the title. Outline colour and width come from the gear menu.
     */
    private View card(ResolveInfo app, PackageManager pm) {
        // shortcut: images load on the UI thread, fine for tens of apps; load in the background if home opens slowly
        Drawable banner = app.activityInfo.loadBanner(pm);
        ImageView image = new ImageView(this);
        image.forceHasOverlappingRendering(false); // dim by per-draw alpha, not an offscreen buffer per card
        image.setImageDrawable(banner != null ? banner : app.loadIcon(pm));
        image.setScaleType(banner != null ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER);
        if (banner == null) image.setPadding(dp(20), dp(20), dp(20), dp(20)); // a plain icon sits on the plate
        image.setBackground(rounded(0x33FFFFFF, 14));
        image.setClipToOutline(true); // rounds the banner's corners to the plate's
        image.setAlpha(0.6f);
        int color = COLORS[chosen(OUTLINE_COLOR, COLORS.length)]; // RGB; alpha is added per use
        int width = WIDTHS[chosen(OUTLINE_WIDTH, WIDTHS.length)];
        boolean outlined = width > 0; // "Off": no outline, ring or glow; the focused card still grows and brightens
        Drawable outline = outlined ? ring(1, 0x66000000 | color, 14) : null;
        Drawable focusRing = outlined ? ring(width, 0xFF000000 | color, 14) : null;
        image.setForeground(outline);
        // The glow: rings stepping outwards from the card, each fainter than the one inside it.
        int[] alphas = {0x90, 0x58, 0x30, 0x18};
        Drawable[] steps = new Drawable[alphas.length];
        for (int i = 0; i < steps.length; i++) steps[i] = ring(2, alphas[i] << 24 | color, 14 + 2 * (i + 1));
        LayerDrawable glow = outlined ? new LayerDrawable(steps) : null;
        for (int i = 0; outlined && i < steps.length; i++) {
            int inset = dp(GLOW - 2 * (i + 1));
            glow.setLayerInset(i, inset, inset, inset, inset);
        }

        FrameLayout card = new FrameLayout(this);
        card.setPadding(dp(GLOW), dp(GLOW), dp(GLOW), dp(GLOW));
        card.addView(image);
        card.setFocusable(true);
        card.setNextFocusUpId(gear.getId());
        CharSequence name = app.loadLabel(pm);
        card.setOnFocusChangeListener((v, focused) -> {
            card.setBackground(focused ? glow : null);
            image.setForeground(focused ? focusRing : outline);
            image.animate().alpha(focused ? 1 : 0.6f).setDuration(180);
            float scale = focused ? 1.15f : 1;
            card.animate().scaleX(scale).scaleY(scale).setDuration(180);
            if (focused) title.setText(name);
        });
        card.setOnClickListener(v -> {
            // A counter, not the clock: this device's clock is wrong until it syncs after each boot.
            long count = prefs.getLong(LAUNCH_COUNT, 0) + 1;
            prefs.edit().putLong(LAUNCH_COUNT, count).putLong(key(app), count).apply();
            open(new Intent(Intent.ACTION_MAIN).setClassName(app.activityInfo.packageName, app.activityInfo.name)
                    .addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED), name);
        });
        return card;
    }

    private TextView menuItem(String label) {
        TextView item = new TextView(this);
        item.setText(label);
        item.setTextSize(15);
        item.setTextColor(WHITE_70);
        // shortcut: at 6 dp the menu's 12 rows end 33 dp above the bottom of a 1080p screen (at 8 dp the last row
        // was cut off); put the menu in a ScrollView before adding more rows
        item.setPadding(dp(16), dp(6), dp(16), dp(6));
        item.setFocusable(true);
        Drawable highlight = rounded(0x33FFFFFF, 8);
        item.setOnFocusChangeListener((v, focused) -> {
            item.setBackground(focused ? highlight : null);
            item.setTextColor(focused ? Color.WHITE : WHITE_70);
        });
        return item;
    }

    /** A menu row that steps through a list of choices on each press and redraws the cards with it. */
    private View choice(String what, String key, String[] names) {
        TextView item = menuItem(what + "  \u00b7  " + names[chosen(key, names.length)]);
        item.setOnClickListener(v -> {
            int next = (chosen(key, names.length) + 1) % names.length;
            prefs.edit().putInt(key, next).apply();
            item.setText(what + "  \u00b7  " + names[next]);
            showApps(); // the cards behind the menu show the new outline straight away
            sendPowerMode();
            showBatteries();
        });
        return item;
    }

    /** Hands the chosen power mode to SabrinaPower: this app is not allowed to set the property itself. */
    private void sendPowerMode() {
        sendBroadcast(new Intent().setClassName("org.sabrina.power", "org.sabrina.power.PowerReceiver")
                .putExtra("mode", POWER_NAMES[chosen(POWER_MODE, POWER_NAMES.length)].toLowerCase()));
    }

    private int chosen(String key, int count) {
        return Math.min(prefs.getInt(key, 0), count - 1);
    }

    private void addMenuLine() {
        View line = new View(this);
        line.setBackgroundColor(0x26FFFFFF);
        LinearLayout.LayoutParams spot = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        spot.setMargins(dp(12), dp(6), dp(12), dp(6));
        menu.addView(line, spot);
    }

    private void setMenuOpen(boolean open) {
        // While the menu is open the cards can't take focus, so the D-pad stays inside the menu and the gear.
        row.setDescendantFocusability(open ? ViewGroup.FOCUS_BLOCK_DESCENDANTS : ViewGroup.FOCUS_AFTER_DESCENDANTS);
        if (open && menu.getChildCount() > 0) {
            menu.setAlpha(0);
            menu.setTranslationY(-dp(8));
            menu.setVisibility(View.VISIBLE);
            menu.animate().alpha(1).translationY(0).setDuration(150);
            menu.getChildAt(0).requestFocus();
        } else if (menu.getVisibility() == View.VISIBLE) {
            gear.requestFocus(); // before hiding, so focus doesn't jump to a card
            menu.setVisibility(View.GONE);
        }
    }

    private void open(Intent intent, CharSequence name) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) { // a crash here would be a home-screen crash loop
            Toast.makeText(this, "Can't open " + name, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPhoto() {
        lastPhoto = SystemClock.uptimeMillis();
        handler.postDelayed(nextPhoto, PHOTO_INTERVAL_MS);
        // The weather rides on this once-a-minute tick: a failed request is retried a minute later, a good
        // report is kept for half an hour.
        if (lastPhoto - weatherAt >= WEATHER_INTERVAL_MS) loadWeather();
        showBatteries();
        new Thread(() -> {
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
            Drawable next = photo != null ? new BitmapDrawable(getResources(), photo) : new ColorDrawable(Color.BLACK);
            runOnUiThread(() -> show(next));
        }).start();
    }

    /**
     * A battery icon for each paired Bluetooth device that is connected and reports a level. With "Battery text"
     * on in the gear menu, its name and percentage follow the icon: "Chromecast Remote 85%".
     */
    private void showBatteries() {
        batteries.removeAllViews();
        boolean named = chosen(BATTERY_TEXT, ON_OFF.length) == 1;
        try {
            BluetoothAdapter bluetooth = getSystemService(BluetoothManager.class).getAdapter();
            if (bluetooth != null) for (BluetoothDevice device : bluetooth.getBondedDevices()) {
                int level = device.getBatteryLevel(); // negative: not connected, or it reports none
                if (level < 0) continue;
                String label = device.getAlias() + " " + level + "%";
                TextView item = new TextView(this);
                item.setTextColor(WHITE_70);
                item.setTextSize(16);
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setCompoundDrawablesRelative(batteryIcon(level), null, null, null);
                item.setContentDescription(label); // the icon alone says nothing to a screen reader
                if (named) {
                    item.setCompoundDrawablePadding(dp(8));
                    item.setText(label);
                }
                LinearLayout.LayoutParams spot = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
                spot.setMarginStart(dp(16));
                batteries.addView(item, spot);
            }
        } catch (RuntimeException e) {
            // "Nearby devices" not allowed: show nothing. A crash here would be a home-screen crash loop.
        }
    }

    /** 30 x 14 dp: an outline with a nub on the right, filled from the left up to the level. Red at 15 % and under. */
    private Drawable batteryIcon(int level) {
        ClipDrawable fill = new ClipDrawable(rounded(level <= 15 ? 0xFFFF5252 : Color.WHITE, 1),
                Gravity.START, ClipDrawable.HORIZONTAL);
        fill.setLevel(level * 100); // ClipDrawable counts to 10,000
        LayerDrawable icon = new LayerDrawable(new Drawable[] {ring(2, WHITE_70, 4), fill, rounded(WHITE_70, 1)});
        icon.setLayerInset(0, 0, 0, dp(2), 0);              // outline: everything but the nub's 2 dp
        icon.setLayerInset(1, dp(3), dp(3), dp(5), dp(3));  // fill: 1 dp clear of the outline
        icon.setLayerInset(2, dp(28), dp(4), 0, dp(4));     // nub
        icon.setBounds(0, 0, dp(30), dp(14));
        return icon;
    }

    private void loadWeather() {
        new Thread(() -> {
            try (InputStream in = fetch(WEATHER_URL)) {
                String[] parts = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim().split("\\|");
                if (parts.length != 3) return; // an error page, not a report
                // "Pasadena, California, US|+55°F|Clear" -> "55°F  ·  Clear  ·  Pasadena"
                String text = parts[1].replace("+", "") + "  ·  " + parts[2] + "  ·  " + parts[0].split(",")[0];
                runOnUiThread(() -> {
                    weather.setText(text);
                    weatherAt = SystemClock.uptimeMillis();
                });
            } catch (IOException e) {
                // Offline or the site is down: keep the last report; the next tick tries again.
            }
        }).start();
    }

    private static InputStream fetch(String url) throws IOException {
        URLConnection connection = new URL(url).openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        return connection.getInputStream();
    }

    private void show(Drawable next) {
        Drawable old = backdrop;
        TransitionDrawable fade = new TransitionDrawable(new Drawable[] {old, next});
        getWindow().setBackgroundDrawable(fade);
        fade.startTransition(1500);
        backdrop = next;
        // A finished fade still draws and holds both photos (8 MB each): once it is over, keep only the new one.
        handler.postDelayed(() -> {
            if (backdrop == next) getWindow().setBackgroundDrawable(next);
            if (old instanceof BitmapDrawable) ((BitmapDrawable) old).getBitmap().recycle();
        }, 1600);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    private GradientDrawable ring(int widthDp, int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setStroke(dp(widthDp), color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
