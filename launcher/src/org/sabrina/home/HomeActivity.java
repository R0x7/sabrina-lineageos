package org.sabrina.home;

import android.Manifest;
import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The home screen. Middle: one row of app cards, favourites first and then most recently used, with the focused
 * app's name underneath; holding OK on a card opens that app's menu. Top right: a gear that opens the quick
 * settings panel down the right edge, with a battery icon for each connected Bluetooth device beside it. Top left: the clock and weather. Behind: a rotating photo.
 */
public class HomeActivity extends Activity {
    static final long PHOTO_INTERVAL_MS = 60_000;
    // Answers with one line, "place|temperature|conditions", for wherever the request comes from: the site
    // locates the device by its internet address. To fix the place, name it before the "?": .../Pasadena?format=...
    private static final String WEATHER_URL = "https://wttr.in/?format=%25l%7C%25t%7C%25C";
    private static final long WEATHER_INTERVAL_MS = 30 * 60_000;
    // Kept in prefs as text, one card key per line: favourites in the order shown, and the hidden apps.
    private static final String FAVOURITES = "#favourites";
    private static final String HIDDEN = "#hidden";
    private static final String SHOW_HIDDEN = "#showHidden";
    private static final int[] SLEEP_MINUTES = {0, 30, 60, 90, 120};
    // shortcut: the timer's end is known only to this process; if Android kills it the row says Off while the
    // alarm in SabrinaPower still runs. Ask SabrinaPower for the time left if that ever shows up.
    private static long sleepAt;    // SystemClock.elapsedRealtime() the sleep timer set here goes off; 0 = none
    private static int sleepChoice; // index into SLEEP_MINUTES of the last choice
    private static final int WHITE_70 = 0xB3FFFFFF;
    private static final int INK = 0xFF202124; // text and icon of a focused tile
    // A tile is a disc this many dp across; focused, it grows by GROWN into a pill. Four to a row: three discs
    // and one pill, with 8 dp between, are exactly the panel's 376 dp.
    private static final int TILE = 52, GROWN = 136;
    private static final ArgbEvaluator BLEND = new ArgbEvaluator();
    private static final int GLOW = 8; // dp of glow around the focused card
    // Card outline, chosen in the gear menu. The first entry is the default.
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
    private interface Task { void run() throws Exception; }

    private LinearLayout row;   // the app cards
    private Map<String, View> cards = new HashMap<>(); // built cards by outline choice + app, reused on every return home
    private TextView title;     // name of the focused card
    private ImageView gear;     // opens the quick settings panel
    private ImageView dream;    // left of the gear: starts the screensaver
    private ScrollView panel;   // quick settings, down the right edge
    private LinearLayout menu;  // what it holds: a heading, tiles four to a row, then plain rows
    private LinearLayout tileRow; // the row of tiles being filled
    private TextView sleepItem, restartItem, wifiItem, bluetoothItem; // second lines of tiles, which change
    private LinearLayout appMenu; // one app's menu, opened by holding OK on its card
    private String appMenuKey;    // that card's key
    private LinearLayout batteries; // left of the gear: one icon per connected Bluetooth device
    // The remote sleeps and reconnects on a key press: redraw the moment a level arrives or a device leaves.
    private final BroadcastReceiver batteryChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            showBatteries();
        }
    };
    // Every choice made on this screen, under the "#..." keys. Only whole numbers and text, so that the backup
    // and restore() need no table of types. (Entries without "#" are launch counts from older versions, unused.)
    private SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable nextPhoto = this::loadPhoto;
    private long lastPhoto = -PHOTO_INTERVAL_MS;
    private TextView weather;   // under the clock
    private long weatherAt = -WEATHER_INTERVAL_MS; // when the report on screen was fetched
    private Backdrop backdrop;  // the photo behind everything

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
        gear = iconButton(root, R.drawable.ic_settings, "Settings", 48);
        gear.setOnClickListener(v -> setMenuOpen(true));
        // Starts whichever screensaver is chosen in Settings. Only the system may; SabrinaPower does it.
        dream = iconButton(root, R.drawable.ic_screensaver, "Start screensaver", 48 + 40 + 8);
        dream.setOnClickListener(v -> sendBroadcast(power().putExtra("dream", true)));

        // --- left of the buttons: a battery icon for each connected Bluetooth device ---
        batteries = new LinearLayout(this);
        FrameLayout.LayoutParams batterySpot = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40), Gravity.TOP | Gravity.END);
        batterySpot.setMargins(0, dp(27), dp(48 + 40 + 8 + 40 + 12), 0);
        root.addView(batteries, batterySpot);
        // Reading the levels needs "Nearby devices". Android asks once, the first time home starts.
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[] {Manifest.permission.BLUETOOTH_CONNECT}, 0);

        // --- top left: clock with the weather under it ---
        LinearLayout corner = clockAndWeather(this);
        weather = (TextView) corner.getChildAt(1);
        FrameLayout.LayoutParams cornerSpot = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        cornerSpot.setMargins(dp(48), dp(18), 0, 0);
        root.addView(corner, cornerSpot);

        // --- quick settings, hidden until the gear is pressed ---
        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(dp(12), dp(16), dp(12), dp(16));
        panel = new ScrollView(this); // taller than a 1080p screen
        panel.setBackground(rounded(0xFF202124, 24)); // opaque: the top bar is under it
        panel.setClipToOutline(true); // rows scroll out of sight under the rounded corners
        panel.setVisibility(View.GONE);
        panel.addView(menu);
        FrameLayout.LayoutParams panelSpot = new FrameLayout.LayoutParams(
                dp(400), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END);
        panelSpot.setMargins(0, dp(12), dp(12), dp(12));
        root.addView(panel, panelSpot);

        // Heading: the date (the clock stays in view on the left), and a gear for the whole of Settings.
        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEE, MMM d");
        date.setFormat24Hour("EEE, MMM d");
        date.setTextColor(Color.WHITE);
        date.setTextSize(20);
        date.setTypeface(LIGHT);
        ImageView all = iconButton(R.drawable.ic_settings, "All settings");
        all.setOnClickListener(guarded(page("All settings", "android.settings.SETTINGS")));
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(8), 0, dp(4), dp(12));
        head.addView(date, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(all, dp(40), dp(40));
        menu.addView(head);

        // Tiles. A page is a Settings action or a "package/class" page of this ROM's TV Settings; all checked
        // to open on this build. Deliberately no shortcut to Storage: that page holds factory reset.
        tile(R.drawable.ic_screensaver, "Screensaver", "Start now",
                () -> sendBroadcast(power().putExtra("dream", true)));
        wifiItem = tile(R.drawable.ic_wifi, "Wi-Fi", "", page("Wi-Fi", "android.settings.WIFI_SETTINGS"));
        tile(R.drawable.ic_accessibility, "Accessibility", null,
                page("Accessibility", "android.settings.ACCESSIBILITY_SETTINGS"));
        bluetoothItem = tile(R.drawable.ic_bluetooth, "Bluetooth", "",
                page("pairing", "com.google.android.intent.action.CONNECT_INPUT"));
        tile(R.drawable.ic_tv, "Display & Sound", null, page("Display & Sound", "android.settings.SOUND_SETTINGS"));
        tile(R.drawable.ic_apps, "Apps", null, page("Apps", "android.settings.MANAGE_APPLICATIONS_SETTINGS"));
        sleepItem = tile(R.drawable.ic_timer, "Sleep timer", "", () -> {
            sleepLabel(); // a timer that has run out counts as Off, so the next press is 30 minutes again
            sleepChoice = (sleepChoice + 1) % SLEEP_MINUTES.length;
            int minutes = SLEEP_MINUTES[sleepChoice];
            sleepAt = minutes == 0 ? 0 : SystemClock.elapsedRealtime() + minutes * 60_000L;
            sendBroadcast(power().putExtra("sleepIn", minutes));
            sleepItem.setText(sleepLabel());
        });
        // Two presses: it sits beside the sleep timer.
        restartItem = tile(R.drawable.ic_restart, "Restart", "", () -> {
            if (restartItem.getTag() != null) getSystemService(PowerManager.class).reboot(null);
            restartItem.setTag(true);
            restartItem.setText("Press again");
        });
        action(menu, "Screensaver & sleep", page("Screensaver & sleep",
                "com.android.tv.settings/.device.display.daydream.DaydreamActivity"));
        action(menu, "Date & Time", page("Date & Time", "android.settings.DATE_SETTINGS"));
        addMenuLine();
        menu.addView(choice("Outline width", OUTLINE_WIDTH, WIDTH_NAMES));
        menu.addView(choice("Power mode", POWER_MODE, POWER_NAMES));
        menu.addView(choice("Battery text", BATTERY_TEXT, ON_OFF));
        menu.addView(choice("Hidden apps", SHOW_HIDDEN, new String[] {"Hidden", "Shown"}));
        sendPowerMode(); // the property does not survive a reboot; the choice kept in prefs does
        addMenuLine();
        // The file is outside the app's private data so adb can pull it before a wipe and push it back after.
        action(menu, "Back up settings", () -> {
            Files.write(backupFile().toPath(), new JSONObject(prefs.getAll()).toString(2).getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Saved to " + backupFile(), Toast.LENGTH_LONG).show();
        });
        action(menu, "Restore settings", this::restore);

        // --- one app's menu, hidden until OK is held on a card ---
        appMenu = new LinearLayout(this);
        appMenu.setOrientation(LinearLayout.VERTICAL);
        appMenu.setPadding(dp(8), dp(8), dp(8), dp(8));
        appMenu.setBackground(rounded(0xF2141418, 14));
        appMenu.setVisibility(View.GONE);
        root.addView(appMenu, new FrameLayout.LayoutParams(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        setContentView(root);
        backdrop = new Backdrop(getWindow(), handler);
        // Back closes the menu. Otherwise it has nowhere to go from home; without this callback it closes
        // the screen and Android recreates it.
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> {
            if (appMenu.getVisibility() == View.VISIBLE) closeAppMenu();
            else if (panel.getVisibility() == View.VISIBLE) setMenuOpen(false);
        });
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
        closeAppMenu();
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
        // Apps the user installed that have no TV entry (made for phones) are listed by their ordinary one.
        // System apps without a TV entry are left out: they are parts of Android not meant to be opened on a TV.
        Set<String> listed = new HashSet<>();
        for (ResolveInfo a : apps) listed.add(a.activityInfo.packageName);
        for (ResolveInfo a : query(pm, Intent.CATEGORY_LAUNCHER))
            if ((a.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0
                    && listed.add(a.activityInfo.packageName)) apps.add(a);

        // Favourites of apps that are gone are forgotten, or "Move left" would swap places with nothing.
        List<String> favourites = list(FAVOURITES), hidden = list(HIDDEN);
        Set<String> present = new HashSet<>();
        for (ResolveInfo a : apps) present.add(key(a));
        if (favourites.retainAll(present)) prefs.edit().putString(FAVOURITES, String.join("\n", favourites)).apply();
        if (chosen(SHOW_HIDDEN, 2) == 0) apps.removeIf(a -> hidden.contains(key(a)));

        // Order: favourites as arranged, then most recently used, never-used ones alphabetical, shown hidden
        // ones last. Each sort is stable, so the later ones keep the earlier order among equals.
        // Android's own record of use (needs PACKAGE_USAGE_STATS), so apps opened by a remote button count too.
        Map<String, UsageStats> used = getSystemService(UsageStatsManager.class)
                .queryAndAggregateUsageStats(0, System.currentTimeMillis());
        apps.sort(Comparator.comparing(r -> r.loadLabel(pm).toString(), String.CASE_INSENSITIVE_ORDER));
        apps.sort(Comparator.comparingLong(a -> {
            UsageStats u = used.get(a.activityInfo.packageName);
            return u == null ? 0 : -u.getLastTimeUsed();
        }));
        apps.sort(Comparator.comparingInt(a -> {
            int place = favourites.indexOf(key(a));
            return place < 0 ? favourites.size() : place;
        }));
        apps.sort(Comparator.comparing(a -> hidden.contains(key(a))));

        // shortcut: a card is rebuilt only when its app or the outline choice changes; an app update with a new
        // banner or label shows after the launcher restarts. Listen for package changes if that gets annoying.
        String style = style();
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
        closeAppMenu();
        setMenuOpen(false);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(nextPhoto);
        unregisterReceiver(batteryChanged);
    }

    /** A round button in the top bar, this many dp from the right edge. */
    private ImageView iconButton(FrameLayout root, int icon, String says, int fromRight) {
        ImageView button = iconButton(icon, says);
        FrameLayout.LayoutParams spot = new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.TOP | Gravity.END);
        spot.setMargins(0, dp(27), dp(fromRight), 0);
        root.addView(button, spot);
        return button;
    }

    /** A round button. Focused: dark icon on a white disc. */
    private ImageView iconButton(int icon, String says) {
        ImageView button = new ImageView(this);
        button.setId(View.generateViewId());
        button.setImageResource(icon);
        button.setContentDescription(says); // the icon alone says nothing to a screen reader
        button.setPadding(dp(8), dp(8), dp(8), dp(8));
        button.setFocusable(true);
        GradientDrawable disc = new GradientDrawable();
        disc.setShape(GradientDrawable.OVAL);
        disc.setColor(Color.WHITE);
        button.setOnFocusChangeListener((v, focused) -> {
            button.setBackground(focused ? disc : null);
            button.setColorFilter(focused ? Color.BLACK : Color.WHITE);
        });
        return button;
    }

    /**
     * A tile of the panel, four to a row: a disc with an icon. Focused, it grows sideways into a light pill with
     * its name and a second line (null for none), and its neighbours slide over. Returns the second line, for
     * tiles where it changes.
     */
    private TextView tile(int icon, String title, String second, Task task) {
        ImageView image = new ImageView(this);
        image.setImageResource(icon);
        image.setScaleType(ImageView.ScaleType.CENTER);
        TextView name = new TextView(this), state = new TextView(this);
        name.setText(title);
        name.setTextSize(14);
        name.setTextColor(INK);
        name.setSingleLine();
        state.setText(second);
        state.setTextSize(12);
        state.setTextColor(0xB3202124);
        state.setSingleLine();
        state.setEllipsize(TextUtils.TruncateAt.END);
        if (second == null) state.setVisibility(View.GONE);
        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.addView(name);
        text.addView(state);
        text.setAlpha(0);
        GradientDrawable plate = rounded(0x1FFFFFFF, TILE / 2);
        LinearLayout tile = new LinearLayout(this);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setBackground(plate);
        tile.setClipToOutline(true); // the text is laid out at full width and uncovered as the pill grows
        tile.addView(image, dp(TILE), dp(TILE));
        tile.addView(text, dp(GROWN - 14), ViewGroup.LayoutParams.WRAP_CONTENT);
        tile.setFocusable(true);
        tile.setOnClickListener(guarded(task));
        if (tileRow == null || tileRow.getChildCount() == 4) {
            tileRow = new LinearLayout(this);
            tileRow.setGravity(Gravity.CENTER_HORIZONTAL);
            menu.addView(tileRow);
        }
        LinearLayout.LayoutParams spot = new LinearLayout.LayoutParams(dp(TILE), dp(TILE));
        spot.setMargins(dp(4), dp(4), dp(4), dp(4));
        tileRow.addView(tile, spot);

        // One number, 0 (disc) to 1 (pill), drives width, colours and the text fading in.
        ValueAnimator grow = new ValueAnimator();
        grow.setDuration(220);
        grow.setInterpolator(new DecelerateInterpolator(1.5f));
        grow.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            spot.width = dp(TILE) + Math.round(t * dp(GROWN));
            tile.setLayoutParams(spot);
            plate.setColor((int) BLEND.evaluate(t, 0x1FFFFFFF, 0xFFE8EAED));
            image.setColorFilter((int) BLEND.evaluate(t, Color.WHITE, INK));
            text.setAlpha(t);
        });
        tile.setOnFocusChangeListener((v, focused) -> {
            grow.setFloatValues(text.getAlpha(), focused ? 1 : 0); // from wherever a run in progress has got to
            grow.start();
        });
        return state;
    }

    /** Opens a Settings action, or a "package/class" page. */
    private Task page(String name, String target) {
        Intent intent = target.contains("/")
                ? new Intent().setComponent(ComponentName.unflattenFromString(target)) : new Intent(target);
        return () -> open(intent, name);
    }

    /** "Connected", "Ethernet" or "Not connected". Not the network's name: Android gives that only with location. */
    private String network() {
        ConnectivityManager net = getSystemService(ConnectivityManager.class);
        NetworkCapabilities caps = net.getNetworkCapabilities(net.getActiveNetwork());
        if (caps == null) return "Not connected";
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ? "Ethernet" : "Connected";
    }

    /** The clock with a line for the weather under it (child 1). Shared with the screensaver. */
    static LinearLayout clockAndWeather(Context context) {
        TextClock clock = new TextClock(context);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("H:mm");
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(40);
        clock.setTypeface(LIGHT);
        TextView weather = new TextView(context);
        weather.setTextColor(WHITE_70);
        weather.setTextSize(16);
        LinearLayout corner = new LinearLayout(context);
        corner.setOrientation(LinearLayout.VERTICAL);
        corner.addView(clock);
        corner.addView(weather);
        return corner;
    }

    /** The part of a card's cache key that changes with the outline choice. */
    private String style() {
        return chosen(OUTLINE_WIDTH, WIDTHS.length) + " ";
    }

    /** A list of card keys kept in prefs, one per line. */
    private List<String> list(String pref) {
        String lines = prefs.getString(pref, "");
        return lines.isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(lines.split("\n")));
    }

    /** Adds the card to the list, or takes it off if it is on it. */
    private void toggle(String pref, String card) {
        List<String> list = list(pref);
        if (!list.remove(card)) list.add(card);
        prefs.edit().putString(pref, String.join("\n", list)).apply();
    }

    private static List<ResolveInfo> query(PackageManager pm, String category) {
        return pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category), 0);
    }

    private static String key(ResolveInfo app) {
        return app.activityInfo.packageName + "/" + app.activityInfo.name;
    }

    /**
     * A rounded 16:9 card with a faint outline. The focused one grows, brightens, gets a ring with a glow
     * around it, and names itself in the title. The outline's width comes from the gear menu.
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
        int color = 0xFFFFFF; // RGB; alpha is added per use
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
            if (focused) title.setText(list(HIDDEN).contains(key(app)) ? name + "  \u00b7  hidden" : name);
        });
        card.setOnClickListener(v ->
            open(new Intent(Intent.ACTION_MAIN).setClassName(app.activityInfo.packageName, app.activityInfo.name)
                    .addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED), name));
        card.setOnLongClickListener(v -> {
            openAppMenu(app, name);
            return true;
        });
        return card;
    }

    private void openAppMenu(ResolveInfo app, CharSequence name) {
        String card = appMenuKey = key(app), pkg = app.activityInfo.packageName;
        Uri uri = Uri.parse("package:" + pkg);
        appMenu.removeAllViews();
        TextView head = menuItem(name.toString()); // says whose menu this is; not a row to press
        head.setFocusable(false);
        head.setTextColor(Color.WHITE);
        appMenu.addView(head);
        boolean favourite = list(FAVOURITES).contains(card);
        appItem(favourite ? "Remove from favourites" : "Add to favourites", false, () -> toggle(FAVOURITES, card));
        if (favourite) {
            appItem("Move left", true, () -> moveFavourite(card, -1));
            appItem("Move right", true, () -> moveFavourite(card, 1));
        }
        appItem(list(HIDDEN).contains(card) ? "Unhide" : "Hide", false, () -> toggle(HIDDEN, card));
        for (int i = 0; i < KeyReceiver.KEYS.length; i++) {
            String pref = KeyReceiver.PREF + i;
            appItem(KeyReceiver.opens(prefs, i, card) ? KeyReceiver.NAMES[i] + " button opens this"
                    : "Open with the " + KeyReceiver.NAMES[i] + " button", false,
                    () -> prefs.edit().putString(pref, card).apply());
        }
        appItem("App info", false, () -> open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri), "app info"));
        appItem("Force stop", false, () -> getSystemService(ActivityManager.class).forceStopPackage(pkg));
        if ((app.activityInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0)
            appItem("Uninstall", false, () -> open(new Intent(Intent.ACTION_DELETE, uri), "the uninstaller"));
        // While it is open neither the cards nor the gear can take focus, so the D-pad stays inside it.
        row.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        gear.setFocusable(false);
        dream.setFocusable(false);
        appMenu.setVisibility(View.VISIBLE);
        appMenu.getChildAt(1).requestFocus();
    }

    /** A row of the app menu. Afterwards the cards are redrawn; the menu closes unless the row is one to press repeatedly. */
    private void appItem(String label, boolean stay, Task task) {
        action(appMenu, label, () -> {
            task.run();
            showApps();
            if (!stay) closeAppMenu();
        });
    }

    private void closeAppMenu() {
        if (appMenu.getVisibility() != View.VISIBLE) return;
        appMenu.setVisibility(View.GONE);
        row.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        gear.setFocusable(true);
        dream.setFocusable(true);
        View card = cards.get(style() + appMenuKey); // null if it was just hidden
        (card != null ? card : row.getChildCount() > 0 ? row.getChildAt(0) : gear).requestFocus();
    }

    private void moveFavourite(String card, int by) {
        List<String> favourites = list(FAVOURITES);
        int from = favourites.indexOf(card), to = from + by;
        if (from < 0 || to < 0 || to >= favourites.size()) return;
        Collections.swap(favourites, from, to);
        prefs.edit().putString(FAVOURITES, String.join("\n", favourites)).apply();
    }

    /** A menu row that runs the task when pressed. */
    private TextView action(LinearLayout into, String label, Task task) {
        TextView item = menuItem(label);
        item.setOnClickListener(guarded(task));
        into.addView(item);
        return item;
    }

    /** Runs the task on a press. A failure is a message, never a home-screen crash loop. */
    private View.OnClickListener guarded(Task task) {
        return v -> {
            try {
                task.run();
            } catch (Exception e) {
                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
    }

    private String sleepLabel() {
        long left = sleepAt - SystemClock.elapsedRealtime();
        if (left <= 0) sleepChoice = 0;
        return left <= 0 ? "Off" : (left + 59_999) / 60_000 + " min";
    }

    private File backupFile() {
        return new File(getExternalFilesDir(null), "sabrina-home.json");
    }

    private void restore() throws Exception {
        JSONObject saved = new JSONObject(new String(Files.readAllBytes(backupFile().toPath()), StandardCharsets.UTF_8));
        SharedPreferences.Editor edit = prefs.edit().clear();
        for (String k : (Iterable<String>) saved::keys) {
            Object value = saved.get(k);
            if (value instanceof Integer) edit.putInt(k, (Integer) value);
            else edit.putString(k, value.toString());
        }
        edit.apply();
        recreate(); // every row of the menu shows its restored choice
    }

    private TextView menuItem(String label) {
        TextView item = new TextView(this);
        item.setText(label);
        item.setTextSize(15);
        item.setTextColor(WHITE_70);
        item.setPadding(dp(16), dp(8), dp(16), dp(8));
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
        sendBroadcast(power().putExtra("mode", POWER_NAMES[chosen(POWER_MODE, POWER_NAMES.length)].toLowerCase()));
    }

    /** A message for SabrinaPower, which does what only the system may: power mode, sleep, start the screensaver. */
    private static Intent power() {
        return new Intent().setClassName("org.sabrina.power", "org.sabrina.power.PowerReceiver");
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
        // While the panel is open nothing outside it can take focus, so the D-pad stays inside it.
        row.setDescendantFocusability(open ? ViewGroup.FOCUS_BLOCK_DESCENDANTS : ViewGroup.FOCUS_AFTER_DESCENDANTS);
        gear.setFocusable(!open);
        dream.setFocusable(!open);
        if (open) {
            wifiItem.setText(network());
            sleepItem.setText(sleepLabel());
            restartItem.setTag(null);
            restartItem.setText("Press twice");
            panel.scrollTo(0, 0);
            panel.setAlpha(0);
            panel.setTranslationX(dp(40));
            panel.setVisibility(View.VISIBLE);
            panel.animate().alpha(1).translationX(0).setDuration(200);
            menu.getChildAt(1).requestFocus(); // the first tile
        } else if (panel.getVisibility() == View.VISIBLE) {
            gear.requestFocus(); // before hiding, so focus doesn't jump to a card
            panel.setVisibility(View.GONE);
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
        new Thread(backdrop::next).start();
    }

    /**
     * A battery icon for each paired Bluetooth device that is connected and reports a level. With "Battery text"
     * on in the gear menu, its name and percentage follow the icon: "Chromecast Remote 85%".
     */
    private void showBatteries() {
        batteries.removeAllViews();
        boolean named = chosen(BATTERY_TEXT, ON_OFF.length) == 1;
        bluetoothItem.setText("Pair accessory"); // unless something is connected
        try {
            BluetoothAdapter bluetooth = getSystemService(BluetoothManager.class).getAdapter();
            if (bluetooth != null) for (BluetoothDevice device : bluetooth.getBondedDevices()) {
                int level = device.getBatteryLevel(); // negative: not connected, or it reports none
                if (level < 0) continue;
                String label = device.getAlias() + " " + level + "%";
                bluetoothItem.setText(level + "%  \u00b7  " + device.getAlias()); // the level survives a cut-off name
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
            String text = weatherReport();
            // No report: keep the last one; the next tick tries again.
            if (text != null) runOnUiThread(() -> {
                weather.setText(text);
                weatherAt = SystemClock.uptimeMillis();
            });
        }).start();
    }

    /** "55°F  ·  Clear  ·  Pasadena", or null when offline or the site is down. Waits on the network. */
    static String weatherReport() {
        try (InputStream in = Backdrop.fetch(WEATHER_URL)) {
            String[] parts = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim().split("\\|");
            if (parts.length != 3) return null; // an error page, not a report
            // "Pasadena, California, US|+55°F|Clear" -> "55°F  ·  Clear  ·  Pasadena"
            return parts[1].replace("+", "") + "  ·  " + parts[2] + "  ·  " + parts[0].split(",")[0];
        } catch (IOException e) {
            return null;
        }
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
