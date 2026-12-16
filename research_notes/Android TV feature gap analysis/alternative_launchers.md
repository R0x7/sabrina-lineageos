# Alternative Android TV launchers and companion utilities: feature inventory (state as of December 2026)

Reading notes for the report writer:

- "Cited Findings" are things read in a source during this session. Where only a search-result snippet was seen (page not opened, or it returned HTTP 403), the bullet says "(snippet only)". Treat those as weaker.
- API/permission mappings that come from general Android platform knowledge and were NOT checked against a source in this session are kept in "Inferences" and marked "(platform knowledge, unverified here)". Protection levels in particular should be re-checked against `frameworks/base/core/res/AndroidManifest.xml` for the Android 16 tag before being stated as fact.
- XDA, APKMirror and two Android Authority URLs returned HTTP 403; the Play Store listing came back truncated. Projectivy's own changelog for 2026 was therefore not read.

## Home screen organisation: categories/sections, multiple rows, favourites, manual reorder, hide apps, folders, non-leanback apps, custom banners/icons/names, per-category layouts, app shortcuts

### Takeaway
Every launcher surveyed, including the smallest open-source one, has user-defined categories, manual reorder, hide, and listing of sideloaded non-leanback apps, plus a long-press/Menu context menu with App info and Uninstall; the baseline has none of these. The 2026 leaders (Projectivy, ATV Launcher Pro) add per-row layout styles, custom icons/icon packs, renaming, folders (incl. password-protected) and shortcut tiles.

### Cited Findings

Launcher roster and status
- Projectivy Launcher (developer "Spocky", package `com.spocky.projengmenu`): actively developed; APKMirror lists version 4.74; README claims "regular updates"; GitHub repo `spocky/miproja1` is the issue tracker and config host — [APKMirror listing title](https://www.apkmirror.com/apk/spocky/projectivy-launcher-android-tv) (snippet only); [GitHub README](https://github.com/spocky/miproja1)
- Projectivy is the most-recommended general pick in 2026 roundups; ATV Launcher Pro is the pick for heavy customisation/widgets; Dispatch is the pick for Plex libraries — [firesticktvstream 2026 guide](https://www.firesticktvstream.com/?p=990049) (snippet only, affiliate-style site); [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Projectivy licensing conflict: AlternativeTo lists it as proprietary freemium with a one-time payment; SourceForge describes it as free and open source. The developer's site confirms free core + one-time Premium, so the "open source" label looks wrong — [AlternativeTo](https://alternativeto.net/software/projectivy-launcher/about) (snippet only); contradicted by [SourceForge](https://sourceforge.net/app/projectivy-launcher/android/) (snippet only); [projectivylauncher.com](https://projectivylauncher.com/)
- ATV Launcher Pro (DStudio Canada, `ca.dstudio.atvlauncher.pro`): active; v0.1.40 covered on 26 Aug 2026 with Android 16 support; Play price listed as USD 2.99 — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/); [search summary of Play/Similarweb listing](https://similarweb.com/app/google/ca.dstudio.atvlauncher.pro/vs/com.actionlauncher.playstore) (snippet only)
- Dispatch Launcher: active but slow cadence; latest changelog entry is Beta Track v1.0.19 on 19 May 2026; last stable catch-up release was v1.0.173 on 15 Sep 2025; trial-based (14-day trial mentioned) — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- Sideload Launcher (Chainfire): revived. Version 2.0 released after an eight-year hiatus, covered 29 Sep 2026 — [Android Authority, 29 Sep 2026](https://www.androidauthority.com/android-tv-sideload-launcher-3716555/)
- FLauncher (original, Étienne Fesser, GitLab, Flutter, GPL-3): README still describes it as early-stage and "only tested on Chromecast with Google TV"; "Force stop app" is still an unticked to-do — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)
- FLauncher forks found: `cyanonoob/flauncher` (365 commits, no published releases, custom wallpaper management) and `bt4ibwem8/flauncher` ("modern Flutter, improved UI/UX", README says private use only, no support). Neither could be confirmed as maintained in 2026 — [cyanonoob fork mirror](https://gh.r-mj.com/cyanonoob/flauncher) (snippet only); [bt4ibwem8 fork mirror](https://gh.r-mj.com/bt4ibwem8/flauncher) (snippet only)
- Leanback on Fire / LeanbackLauncher: the `tsynik/LeanbackLauncher` fork ("Google Leanback Launcher on steroids") has 583 commits, ~690 stars, no published releases and no archive notice; activity date not visible — [tsynik/LeanbackLauncher](https://github.com/tsynik/LeanbackLauncher)
- Wolf Launcher: third-party guides say development has stopped and newer Fire TV devices block it; the newest AFTVnews install method is from July 2023 — [firesticktricks guide](https://www.firesticktricks.com/wolf-launcher.html) (snippet only); [AFTVnews July 2023 method](https://www.aftvnews.com/how-to-install-a-custom-launcher-like-wolf-launcher-on-fire-tv-firestick-or-cube-new-july-2023-forever-loop-method/) (snippet only)
- Open-source launchers that read TvProvider content: `AfzalivE/BestTvLauncher` (Jetpack Compose; goals are next-episode, resume, "movies you were waiting for"; 108 commits; search summary says last pushed April 2025) and `nielsvanvelzen/tv-launcher` (GPL-3, experimental, channels and watch-next listed as planned) — [BestTvLauncher](https://github.com/AfzalivE/BestTvLauncher); [tv-launcher index entry](https://awesome.ecosyste.ms/projects/github.com%2Fnielsvanvelzen%2Ftv-launcher) (snippet only)
- An F-Droid package named "TV Launcher" (`com.tvlauncher`) exists; its feature set was not read — [F-Droid](https://f-droid.org/packages/com.tvlauncher) (title only)

Organisation features
- FLauncher's complete feature list: no ads; customizable categories; manual reorder within categories; wallpaper; open Android Settings; open App info; uninstall app; clock; switch between row and grid per category; support for non-TV (sideloaded) apps; navigation sound feedback — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)
- Projectivy: "flexible layouts that group apps into categories and channels, with adjustable spacing and styles"; custom app icons from own images or icon packs; shortcuts; app renaming; "integration of mobile apps into the TV experience" (non-leanback apps) — [GitHub README](https://github.com/spocky/miproja1)
- Projectivy in practice: reviewer grouped streaming apps, hid preinstalled apps, widened the grid to fit more apps and changed icon styles; praised that Projectivy settings and the TV's system settings are reachable from the same home screen — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Projectivy can install third-party apps from chosen sources/custom URL from inside the launcher — [Make Tech Easier](https://maketecheasier.com/?p=813115) (snippet only)
- ATV Launcher Pro 0.1.40: live layout editor (press Menu on any row to move, hide, delete, style or adjust it); insert new sections between rows; section types are app collections, folders, device inputs, widgets, Watch Next and Recommended; 12 row styles (named: macOS-Dock-like, movie posters, hero banners, carousels, vertical grids); 7 tile layouts; 7 focus effects; per-row backgrounds, borders, spacing, corner radius, tile sizes and titles; "screen breaks" that split a long layout into separate screens; system-wide icon pack support — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- ATV Launcher (free and Pro): folders, hidden applications, hidden folders, password-protected folders, application widgets, custom tiles with colour/image/transparent background for any app or widget — [AlternativeTo](https://alternativeto.net/software/atv-launcher-pro/about) (snippet only)
- Sideload Launcher 2.0: sort/organise options; dedicated rows for recently opened and favourite apps; filters by install source (sideloaded/unofficial) and by target device (TV vs phone/tablet); customisable icon shapes; adjustable column count; can be set as default launcher where the device allows; no ads, no tracking, works with no internet — [Android Authority, 29 Sep 2026](https://www.androidauthority.com/android-tv-sideload-launcher-3716555/)
- Wolf Launcher: tile icon, size, visibility, name, colour, shadow and corner roundness adjustable; apps movable between sections; sections can be shown/hidden; rows and columns adjustable; hidden-apps list; password-protected folder — [firesticktricks guide](https://www.firesticktricks.com/wolf-launcher.html) (snippet only)
- Dispatch: favourite apps (profile-specific since v1.0.18), hide and block apps (experimental, v1.0.18), adaptive icons — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- tvQuickActions adds a macOS/iPadOS-style app dock overlay and custom menus usable from any app, and can publish custom Android TV home channels built from its menus — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/); [Lon.TV, 7 Jul 2026](https://blog.lon.tv/2026/07/07/take-back-your-android-google-tv-buttons/)
- Stock Google TV restricts apps that are not preinstalled or from the Play Store from its main carousel, which is the stated reason Sideload Launcher exists — [Android Authority, 29 Sep 2026](https://www.androidauthority.com/android-tv-sideload-launcher-3716555/)

### Inferences
- Minimum organisation parity for the baseline, in order of how universally it appears: (1) list `CATEGORY_LAUNCHER` apps as well as `CATEGORY_LEANBACK_LAUNCHER`; (2) hide apps; (3) favourites row + "all apps" row or grid; (4) manual reorder; (5) user-named categories with row/grid switch; (6) long-press/Menu context menu (open, move, hide, app info, uninstall); (7) rename and custom icon/banner; (8) folders. FLauncher ships 1-6 in a very small codebase, so this is the practical floor.
- Mechanisms (platform knowledge, unverified here): app list via `PackageManager.queryIntentActivities` for both categories (needs `QUERY_ALL_PACKAGES` or matching `<queries>`); banner via `ActivityInfo.loadBanner()` with fallback to icon for phone apps; App info via `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`; uninstall via `Intent.ACTION_UNINSTALL_PACKAGE` (`REQUEST_DELETE_PACKAGES`), or silently with `DELETE_PACKAGES` for a privileged app; force stop needs `FORCE_STOP_PACKAGES` (signature-class), which explains why it is the one unticked item in FLauncher and is available to a ROM-built launcher; app shortcuts via `LauncherApps.getShortcuts()` which is only allowed for the current default home app; package add/remove via `LauncherApps.Callback`.
- The baseline's "most recently opened" sort only counts launches from the launcher. `UsageStatsManager` (permission `PACKAGE_USAGE_STATS`, grantable to a privileged app) would make the order correct for apps opened by voice, Cast, remote app buttons or deep links (platform knowledge, unverified here).

### Gaps
- Emotn UI, TvHome, and the current state of Leanback on Fire: no reliable 2026 source found. Not reported.
- Whether any FLauncher fork is maintained in 2026 could not be confirmed (commit dates not visible).
- Free vs Pro split for ATV Launcher 0.1.40 features is not stated by the source.
- The remaining seven of ATV Launcher Pro's 12 row styles are not named by the source.

## Content surfaces: Watch Next / Continue Watching and preview channels from the TvProvider; which launchers read them, what permission is needed, how they render them; Plex/Jellyfin/Kodi integration

### Takeaway
A non-system launcher can read other apps' channels, preview programs and Watch Next rows with only the runtime `android.permission.READ_TV_LISTINGS` (limited to rows marked searchable, and with no selection clause allowed); full unfiltered read/write, which the home app needs to manage "browsable" state and removals, requires `com.android.providers.tv.permission.ACCESS_ALL_EPG_DATA`, which is `signature|privileged` and therefore available to a ROM-built launcher. The larger risk is upstream: Google now requires new Continue Watching integrations to use the Engage SDK (Play services) and says the legacy Watch Next API loses support in the second half of 2027.

### Cited Findings

Permissions (AOSP main)
- TvProvider manifest defines: `android.permission.READ_TV_LISTINGS` = `dangerous`; `com.android.providers.tv.permission.READ_EPG_DATA` = `normal` (deprecated, "no longer enforced"); `com.android.providers.tv.permission.WRITE_EPG_DATA` = `normal`; `com.android.providers.tv.permission.ACCESS_ALL_EPG_DATA` = `signature|privileged`; `com.android.providers.tv.permission.ACCESS_WATCHED_PROGRAMS` = `signature|privileged`. The provider (authority `android.media.tv`) sets `writePermission` to `WRITE_EPG_DATA` and sets no `readPermission` — [AOSP TvProvider AndroidManifest.xml](https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/AndroidManifest.xml)
- In `TvProvider.createSqlParams`, a caller without `ACCESS_ALL_EPG_DATA` (and not on a watched-program URI) gets `SecurityException("Selection not allowed for " + uri)` if it passes any selection; its rows are limited to `package_name = caller`; and for queries by a caller holding `READ_TV_LISTINGS` the filter becomes `package_name = caller OR searchable = 1` — [AOSP TvProvider.java](https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/src/com/android/providers/tv/TvProvider.java)
- That package/searchable gate is applied before the per-URI switch, and the switch has cases for channels, programs, recorded programs, preview programs and watch-next programs; the watch-next case only sets the table and adds no further filter. Sort-order validation also only applies to callers without `ACCESS_ALL_EPG_DATA` — [AOSP TvProvider.java](https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/src/com/android/providers/tv/TvProvider.java)
- Channel queries accept URI parameters for browsable-only (`browsable = 1`), preview vs non-preview type (`Channels.TYPE_PREVIEW`), input id and package — [AOSP TvProvider.java](https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/src/com/android/providers/tv/TvProvider.java)
- All `call()` methods on the provider return null unless the caller has `ACCESS_ALL_EPG_DATA`: get columns, add column, get blocked packages, block package (which also deletes that package's preview channels, preview programs and watch-next programs) and unblock package — [AOSP TvProvider.java](https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/src/com/android/providers/tv/TvProvider.java)
- AOSP TV Input Framework docs: only signatureOrSystem apps can acquire `ACCESS_ALL_EPG_DATA` for the entire database; third-party inputs have package-locked access — [source.android.com TV Input Framework](https://source.android.com/docs/devices/tv) (snippet only)
- Android developer docs: the system creates and maintains the Watch Next channel; apps publish programs to their own channels and to Watch Next — [Channels on the home screen](https://developer.android.com/training/tv/discovery/recommendations-channel) (snippet only)

Google's direction (affects how much data will be in TvProvider)
- Engage SDK FAQ: "All new Continue Watching integrations must use Engage. The older 'Cross Device Play Next' system is being phased out." — [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq) (snippet only)
- A May 2026 Android Developers Blog post says the legacy Watch Next API will lose support in the second half of 2027 — [Android Developers Blog, May 2026](https://android-developers.googleblog.com/2026/05/increase-google-tv-app-discovery.html?hl=es) (snippet only; exact meaning of "lose support" not read)
- Engage has an on-device SDK route and a REST route (the REST route requires the on-device integration first and an allowlist process); the SDK rejects publish requests with more than 5 entities — [Engage Continue Watching client guide](https://developer.android.com/guide/playcore/engage/tv/continue-watching/client) (snippet only); [Engage REST guide](https://developer.android.com/guide/playcore/engage/tv/continue-watching/rest) (snippet only)
- Google's tv-samples notes Google TV apps must be certified before their content appears in the (stock) Watch Next row — [android/tv-samples](https://github.com/android/tv-samples) (snippet only)

Which launchers surface this content and how
- Projectivy: website screenshots show Watch Next, channels, programs and HDMI inputs on the home screen; layouts "group apps into categories and channels". Neither the site nor the README states the permission used — [projectivylauncher.com](https://projectivylauncher.com/); [GitHub README](https://github.com/spocky/miproja1)
- Projectivy's wallpaper plugin API exposes a `PROGRAM_CARD_FOCUSED` event (fires when a program card is focused), so focused channel/Watch Next content can drive the background — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- ATV Launcher Pro 0.1.40: Watch Next and Recommended rows are insertable sections; each can be added multiple times and configured to pull from specific apps or channels — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- Dispatch: builds its own Watch Next row from the Plex library (unfinished episodes, next episode, Plex watchlist) — [Dispatch developer post](https://medium.com/@dispatchtvdev/dispatch-launcher-a-new-interface-for-android-and-google-tv-a7681946b372) (snippet only)
- Dispatch v1.0.0 (Aug 2024): "Media from Android TV's Play Next row will now sync to Dispatch's Watch Next row"; the developer notes those items are less visually rich than Plex-sourced items — [Dispatch changelog 2024-08-15](https://dispatch.featurebase.app/changelog/v100-2024-08-15-android-tv-play-next-support-and) (snippet only)
- Dispatch v1.0.19 beta (19 May 2026): multiple Plex servers at once; add any Android TV media to Watch Next; alternate Android TV row UI; Plex items arriving via Android TV recommendations are enriched with metadata from the connected server; Android TV sync rewritten. Earlier: watched/status/trending indicators (Jan 2025), full movie/TV/collection and cast/crew browsing, codec info, YouTube trailers (Jul 2025), duplicate Watch Next fix for non-Plex media (Feb 2025) — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- Dispatch and Jellyfin: not released; the May 2026 post says work is under way. Emby and Trakt are not mentioned — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- Jellyfin artwork as launcher background exists as a third-party Projectivy wallpaper plugin — [jfchenier/projectivy-plugin-wallpaper-provider-jellyfin](https://github.com/jfchenier/projectivy-plugin-wallpaper-provider-jellyfin) (snippet only)
- BestTvLauncher (open source) combines channel, program, watch-next and app info loading and added watch-next retrieval to its "Android TV provider library" — [BestTvLauncher StreamHistory.md](https://www.github.com/AfzalivE/BestTvLauncher/blob/main/StreamHistory.md) (snippet only)
- The legacy Leanback-era model is still alive in forks: `tsynik/LeanbackLauncher` is a fork of the Google Leanback Launcher — [tsynik/LeanbackLauncher](https://github.com/tsynik/LeanbackLauncher)

### Inferences
- How Play-Store launchers do it: because `READ_TV_LISTINGS` is a `dangerous` (runtime) permission and the provider widens a holder's query to `searchable = 1` rows, Projectivy, ATV Launcher Pro, Dispatch and BestTvLauncher almost certainly read Watch Next and preview channels with that one runtime grant, then filter and sort client-side (the provider rejects any selection from them). I did not see any of their manifests, so this is inferred from the provider code, not confirmed per app.
- What a ROM-built launcher gains from `ACCESS_ALL_EPG_DATA`: selection and arbitrary sort order in queries; rows that apps mark non-searchable; write access to other packages' rows (needed to flip a channel's `browsable` flag or remove a Watch Next item); and the block/unblock-package calls. It must be granted either by signing the launcher with the platform key or by installing it as a priv-app with a `privapp-permissions` allowlist entry (platform knowledge, unverified here).
- Being the "system" home for channels also carries duties that third-party launchers cannot fully perform (platform knowledge, unverified here; check `TvContract` / `TvContractCompat` docs): handle the `android.media.tv.action.REQUEST_CHANNEL_BROWSABLE` intent that apps fire to ask the user to add a channel; send `ACTION_INITIALIZE_PROGRAMS` to apps so they populate channels; send `ACTION_PREVIEW_PROGRAM_BROWSABLE_DISABLED`, `ACTION_WATCH_NEXT_PROGRAM_BROWSABLE_DISABLED` and `ACTION_PREVIEW_PROGRAM_ADDED_TO_WATCH_NEXT` when the user removes or promotes a card; register a `ContentObserver` on the watch-next and preview-program URIs for live updates.
- Rendering conventions seen across launchers: a Watch Next row sorted by last-engagement time showing poster art, title and progress bar; one row per preview channel with channel logo; ATV Launcher lets the user filter each row to chosen source apps; Projectivy uses the focused program's art as wallpaper. `WatchNextPrograms` rows carry an intent URI to launch playback, poster art URI, watch-next type (continue/next/new/watchlist), last playback position and duration (platform knowledge, unverified here).
- Coverage will be partial and is likely to shrink. Engage-SDK Continue Watching data goes to Google Play services, not to TvProvider, so a custom launcher cannot read it; with the legacy Watch Next API scheduled to lose support in 2H 2027, big streaming apps may stop writing TvProvider rows. Self-hosted clients (Plex, Jellyfin, Kodi) that still publish TvProvider rows are the most dependable sources, and a direct server integration (as Dispatch does for Plex) is the only way to guarantee a continue-watching row.
- If the private ROM ships without Google Play services, apps using only Engage publish nothing readable; TvProvider itself is an AOSP component and still works.

### Gaps
- Exact permission declared by Projectivy / ATV Launcher Pro / Dispatch for reading channels: not verified (manifests not inspected; Play listing truncated; XDA 403).
- Kodi integration in any launcher: no source found. Kodi/Jellyfin/Plex publishing their own TvProvider channels was not verified in this session.
- Whether `READ_TV_LISTINGS` holders see rows from packages the stock launcher has "blocked": the blocked-package check was not visible in the fetched portion of the source.
- The precise 2027 behaviour change for the legacy Watch Next API (API removed, or only ignored by the Google TV launcher) was not read; the blog post was seen as a snippet only.

## Wallpaper and theming: dynamic wallpaper from focused content, video/animated backgrounds, user-chosen images, blur/dim controls, colour extraction, accent themes, font/size scaling, card size/shape, animation settings, OLED black mode

### Takeaway
Projectivy sets the bar: image/GIF/video/RTSP-camera wallpapers, per-wallpaper brightness/contrast/saturation/hue/blur controls, accent colours extracted from the wallpaper, and an event-driven wallpaper plugin API that can swap the background when a card or program is focused or now-playing changes. ATV Launcher Pro added video wallpapers and per-row styling in 2026. Custom wallpaper is the feature most often placed behind a paywall.

### Cited Findings
- Projectivy wallpaper features: animated backgrounds from GIFs or videos; adjustments for brightness, contrast, saturation, hue and blur; adaptive colours matched to the wallpaper; plugin support for additional wallpaper sources including user-written plugins — [GitHub README](https://github.com/spocky/miproja1)
- Projectivy Premium (one-time purchase, not subscription) unlocks: custom wallpapers ("pictures, GIFs, videos, RTSP cameras, and more"), card icon customisation (custom images or icon packs), advanced font customisation, and parental controls. Free tier has all core features and no ads — [projectivylauncher.com](https://projectivylauncher.com/)
- Reviewer quotes Premium at USD 7 and hit a payment-flow bug on four Android TVs — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Projectivy wallpaper plugin API (version 1, Apache-2.0 sample): the plugin is a service reached over AIDL (`/api` module) plus an optional settings activity; manifest metadata declares `apiVersion`, `uuid` (UUID v4), `name`, `settingsActivity`, `itemsCacheDurationMillis` and `updateMode` — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- Plugin update events (constants in `WallpaperUpdateEventType`), each of which triggers `getWallpapers()`: `TIME_ELAPSED` (launcher caches the returned set and picks random items at the user-set interval), `CARD_FOCUSED`, `PROGRAM_CARD_FOCUSED`, `NOW_PLAYING_CHANGED`, `LAUNCHER_IDLE_MODE_CHANGED`. Event-driven results are not cached. The README warns `CARD_FOCUSED` can fire about once per second during navigation, advises small batches because wallpapers are cached in memory, and advises an HTTP cache — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- Plugin wallpapers can carry an author and a source URI for attribution — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- Existing plugins: Overflight (video wallpapers from a JSON list, by the Projectivy developer), an Unsplash fork of the sample, and a Jellyfin provider — [Overflight repo](https://github.com/spocky/projectivy-plugin-wallpaper-overflight) (snippet only); [Jellyfin plugin](https://github.com/jfchenier/projectivy-plugin-wallpaper-provider-jellyfin) (snippet only)
- ATV Launcher Pro 0.1.40: video wallpapers; 7 focus effects; per-row backgrounds, borders, spacing, corner radius and tile sizes; system-wide icon packs — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- Dispatch: wallpaper themes (Dec 2024 / Jan 2025), wallpaper placement options including behind Favorite Apps, image transition options (May 2026) — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- FLauncher: implements its own wallpaper handling because `WallpaperManager` is unavailable on some Android TV devices; picking a wallpaper requires a file-explorer app to be installed — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)
- Wolf Launcher: tile colour, shadow and corner-roundness controls; wallpaper set in launcher settings — [firesticktricks guide](https://www.firesticktricks.com/wolf-launcher.html) (snippet only)
- Sideload Launcher 2.0: icon shape and column-count options — [Android Authority, 29 Sep 2026](https://www.androidauthority.com/android-tv-sideload-launcher-3716555/)
- Projectivy supports multiple display profiles — [AlternativeTo](https://alternativeto.net/software/projectivy-launcher/about) (snippet only)

### Inferences
- The baseline already rotates a random internet photo. The cheapest upgrades toward parity are: user-chosen local image/folder; dim and blur sliders; accent/outline colour derived from the current wallpaper; a "plain black" option. Mechanisms (platform knowledge, unverified here): `androidx.palette` for colour extraction; `RenderEffect.createBlurEffect` (API 31+) for blur; ExoPlayer/Media3 on a `SurfaceView` behind the UI for video; a Storage Access Framework picker needs a DocumentsUI-capable app on TV, which matches FLauncher's "needs a file explorer" caveat.
- Focus-driven backgrounds (app banner or program art of the focused card, cross-faded) are what makes Projectivy and stock Google TV feel "dynamic"; Projectivy's own warning about once-per-second events implies a debounce is needed.
- An attribution line for internet photos is something the Projectivy API explicitly models (author + source URI) and the baseline lacks.

### Gaps
- OLED/pure-black mode, font scaling ranges, animation on/off switches and card-shape options in Projectivy: likely present ("advanced font customization" is confirmed) but the detailed settings list (XDA first post, Play listing) could not be read.
- The fields of the plugin `Event` object (e.g. title, package, artwork URI) and the wallpaper types enum are not documented in the README.

## Status/info: clock formats, weather with configurable location and forecast, network status, storage/RAM, notifications, now-playing media card, connected Bluetooth devices, USB drive indicator and file-browser shortcut

### Takeaway
Status chrome is thinner in third-party launchers than expected: confirmed items are a clock everywhere, a VPN indicator and clock/other widgets in ATV Launcher Pro, a now-playing signal inside Projectivy, and per-input resolution/dynamic-range info under development in Projectivy. Weather, notifications, storage and Bluetooth battery are mostly delivered through widgets, screensaver overlays or utility apps rather than the launcher itself, so the baseline's weather and Bluetooth-battery readouts are already ahead of most.

### Cited Findings
- Clock: FLauncher lists a clock as a feature; ATV Launcher Pro 0.1.40 adds a Digital Clock widget and scalable ATV Launcher widgets — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md); [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- VPN indicator in the status bar: new in ATV Launcher Pro 0.1.40 — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- App widgets: ATV Launcher supports standard Android application widgets, with the listing caveat "Widgets work on 90% devices" — [search summary of the Play listing](https://alternativeto.net/software/atv-launcher-pro/about) (snippet only)
- Now playing: Projectivy tracks "now playing" metadata internally; its plugin API fires `NOW_PLAYING_CHANGED` when that metadata changes — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- Notifications: as of May 2025 the Projectivy developer stated the launcher's manifest does not request notification-access permission, so it cannot be granted by adb (users confuse `POST_NOTIFICATIONS` with listener access) — [r/Projectivy_Launcher thread](https://redlib.ssps.io/r/Projectivy_Launcher/comments/1knerxm/exact_adb_commant_to_grant_notification_access) (snippet only)
- Input/source info: the Projectivy XDA thread shows ongoing work on per-source information such as resolution and dynamic range — [XDA Projectivy thread](https://xdaforums.com/t/app-android-tv-projectivy-launcher.4436549/) (snippet only; page returned 403)
- Dispatch: connection alerts for the media server (Aug/Sep 2025) — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- tvQuickActions supplies the missing status/controls as overlays: Bluetooth manager, media control panel, recent apps with "close all" — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- Aerial Views (screensaver) overlays: clock, date, now-playing music, video/photo metadata (location, date taken), countdown timer, a message overlay API, and alternating overlay positions to reduce burn-in — [Aerial Views README](https://github.com/theothernt/AerialViews)

### Inferences
- Mechanisms for a privileged launcher (platform knowledge, unverified here):
  - Now-playing card: `MediaSessionManager.getActiveSessions()` + `MediaController` metadata/transport controls. Requires either an enabled `NotificationListenerService` component or `MEDIA_CONTENT_CONTROL` (signature/privileged), so a ROM launcher can skip the listener.
  - Notifications row/badge: `NotificationListenerService` (`BIND_NOTIFICATION_LISTENER_SERVICE`). Android TV has no settings screen for listener access, so normal apps need `adb shell cmd notification allow_listener <component>`; a ROM can pre-enable its own listener. The original Leanback launcher's recommendations row was built on notifications, which is why Leanback forks want to be system apps.
  - Network: `ConnectivityManager.registerDefaultNetworkCallback` and `NetworkCapabilities` (`TRANSPORT_WIFI` / `TRANSPORT_ETHERNET` / `TRANSPORT_VPN`, signal strength, validated/captive-portal flags).
  - Storage/RAM: `StorageStatsManager` / `StatFs`, `ActivityManager.MemoryInfo`.
  - USB drive: `StorageManager.registerStorageVolumeCallback` or `ACTION_MEDIA_MOUNTED`, then a tile that opens the file manager at that volume.
  - Widgets: `AppWidgetHost` / `AppWidgetManager`; binding without a user prompt needs `BIND_APPWIDGET` (signature/privileged) and the device must declare `android.software.app_widgets`, which many TV builds omit (consistent with ATV Launcher's "90% of devices" caveat). A ROM owner can declare the feature.
  - Bluetooth battery: already in the baseline.
- Weather with a user-set location and a multi-day forecast was not confirmed as a built-in feature of any launcher read here; it is a baseline strength. The obvious improvement is a manual location override instead of IP geolocation only.

### Gaps
- Clock format options, weather, storage/RAM and Wi-Fi-strength indicators in Projectivy: not confirmed (settings list unreadable).
- Whether Projectivy added a notification listener or notification row after May 2025: unknown; no 2026 changelog could be read.
- "Background Apps & Process List" (the utility that opens the hidden running-apps screen) and TV Bro (browser): no source found in this session; not reported.

## Controls: HDMI/TV input tiles, power menu, sleep timer, quick settings panel, volume/brightness, long-press menus, remote button remapping, launch-app-on-boot, auto-start on wake, "replace stock launcher" tricks

### Takeaway
Input-source tiles, boot-to-app/boot-to-input and remote-shortcut actions are standard in Projectivy and ATV Launcher Pro. On locked devices every "replace the stock launcher" and "remap a button" trick is an AccessibilityService that watches key events or the foreground app, with adb used for the harder parts; these tricks are fragile (a Google TV update reportedly broke Projectivy's override) and are unnecessary for a launcher built into the ROM.

### Cited Findings

Inputs, boot and power
- Projectivy: direct shortcuts to HDMI, AV and other input sources; direct launch of a chosen app or input source at boot — [GitHub README](https://github.com/spocky/miproja1)
- Projectivy HDMI tiles praised as single-click access to a set-top box or console — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Projectivy CEC switch: enables one-touch play and system audio control for connected devices from the launcher — [Make Tech Easier](https://maketecheasier.com/?p=813115) (snippet only)
- Projectivy changelog (per search summary): accessibility is used to detect remote button presses, which also powers a power-control feature that detects user inactivity — [APKMirror release notes](https://www.apkmirror.com/apk/spocky/projectivy-launcher-android-tv) (snippet only)
- ATV Launcher Pro: "device inputs" is a section type that can be placed between rows — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- Dispatch: "Advanced Auto-Start mode (ADB)" added Jan 2025; default play action settings and a close-during-playback option (Feb 2025) — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- tvQuickActions: quick TV input switching; sleep timer; power dialog; actions on power-on and on entering/leaving sleep; night mode (screen dimming); screenshot (Android 9+); screen recording; Wi-Fi and Bluetooth toggles; open URL; open settings; dial pad; auto frame rate on Amlogic devices running Android 9-11 — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)

Replacing the stock launcher
- Google TV has no default-home chooser; the Home button always returns to Google's launcher unless intercepted — [mustafa.net guide, 1 Nov 2026](https://mustafa.net/2026/11/01/replace-google-tv-launcher-without-root/) (snippet only)
- Projectivy "Effortless Launcher Override": set in the app's settings after install; the accessibility service is described as optional and "used solely to improve navigation via remote-control shortcuts" — [projectivylauncher.com](https://projectivylauncher.com/)
- Users report the override needs both the accessibility service on and "override current launcher" enabled in Projectivy — [r/Projectivy_Launcher](https://redlib.ssps.io/r/Projectivy_Launcher/comments/1lp48rk/projectivy_on_a_onn_4k_plus_issue) (snippet only)
- A Google TV update reportedly broke Projectivy's override toggle so the stock home screen loads instead — [Android Authority](https://www.androidauthority.com/google-tv-update-blocks-projectivy-override-3649445) (snippet only; page returned 403, date not read)
- Other reported override problems: the accessibility service gets switched off by the system (Hisense U7N, Shield 9.2 threads); two launchers both holding accessibility fight each other; Projectivy 4.63 (Mar 2025) fixed mistakenly overriding other launchers when its accessibility service was on — [r/Projectivy_Launcher Hisense thread](https://red.127.pp.ua/r/Projectivy_Launcher/comments/1hdmryw/hisense_u7n_wont_keep_projectivy_as_default) (snippet only); [r/Projectivy_Launcher 4.63 thread](https://redlib.ssps.io/r/Projectivy_Launcher/comments/1jj3wlk/463_released/mjwnif0/?context=3) (snippet only)
- ATV Launcher Pro 0.1.40 added an optional "Home Button Redirect" for TVs that do not let third-party launchers take the Home button — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- Launcher Manager / "Launch Manager": pick a launcher, enable its accessibility service so it sees the Home press; it does not remove the stock launcher, and the Google TV screen may flash before the chosen launcher opens — [mustafa.net guide, 1 Nov 2026](https://mustafa.net/2026/11/01/replace-google-tv-launcher-without-root/) (snippet only)
- adb method documented by FLauncher for Chromecast with Google TV: `pm disable-user --user 0 com.google.android.apps.tv.launcherx` and `pm disable-user --user 0 com.google.android.tungsten.setupwraith` (the second package otherwise re-enables the stock launcher as a fallback); afterwards Home prompts for a default launcher. Side effect: the remote's YouTube button may stop working — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)
- FLauncher's recommended alternative is to remap the Home button to FLauncher with Button Mapper — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)
- Fire TV: Amazon blacklisted Launcher Manager and blocks custom launchers on newer Fire OS; a later "Launcher Manager Mini" restored home replacement; new 2026 Vega OS sticks block sideloading entirely — [AFTVnews](https://www.aftvnews.com/?p=42631) (snippet only); [9to5Google, 31 Jan 2026](https://9to5google.com/2026/01/31/amazon-fire-tv-is-now-blocking-the-installation-of-some-sideloaded-apps/) (snippet only)

Remote button remapping
- tvQuickActions mechanism: "AccessibilityService API: used to remap buttons by listening to and blocking key events"; a second accessibility use reads on-screen views and emulates presses to pick display modes for auto frame rate — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- tvQuickActions mapping model: up to 5 actions per button; distinct actions for single, double and long press; an on-screen D-pad action menu with a different app per direction; dock; custom menus; user adb commands as actions (after enabling USB debugging and granting the app adb access), e.g. long-press to force-stop the foreground app; virtual mouse cursor driven by the D-pad; webhooks (e.g. toggle room lights); app locking — [Lon.TV, 7 Jul 2026](https://blog.lon.tv/2026/07/07/take-back-your-android-google-tv-buttons/); [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- tvQuickActions action catalogue: open app or activity, shortcuts and intents, keycodes, power dialog, home, recent apps, previous app, voice assistant, Wi-Fi/Bluetooth toggles, play/pause, fast-forward/rewind, next/previous track, media control panel, screenshot, open URL, open settings — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- tvQuickActions explicitly lists Netflix-button remapping on Xiaomi and TiVo Stream 4K and app-button remapping on Xiaomi Mi Stick 4K "and other devices"; other sources say branded buttons are not detectable on some hardware — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- tvQuickActions price: about USD 5 (Lon.TV) or USD 3-4 (AlternativeTo); Button Mapper described as the more expensive alternative — [Lon.TV, 7 Jul 2026](https://blog.lon.tv/2026/07/07/take-back-your-android-google-tv-buttons/); [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- Button Mapper (flar2): enable its accessibility service in TV settings; three slots per button (single, double, long press); setting all three to "No Action" disables a Netflix button; used on Chromecast with Google TV for the YouTube and Netflix buttons — [Android Central](https://www.androidcentral.com/how-remap-youtube-and-netflix-buttons-chromecast-google-tv) (snippet only)
- Button Mapper advanced route: grant `WRITE_SECURE_SETTINGS` over adb from a computer, as shown in the app's menu; keycode simulation needs an adb command or root; adb-granted capability is reset on reboot unless rooted; v3.22 improved volume handling on TVs and added Shizuku support — [GitHub gist, 2021](https://gist.github.com/Haaroon/8055be5d300d06196b2d15c0c6dfd095) (snippet only); [APKMirror Button Mapper notes](https://www.apkmirror.com/?p=5786794) (snippet only)
- Known cost of accessibility-based remappers: they listen to every remote interaction and can make the remote feel sluggish; remapping branded buttons does not work on every box — [Android Authority](https://androidauthority.com/remote-button-mapper-android-tv-3076063) (snippet only)

### Inferences
- A ROM-built launcher needs none of the override tricks: being the only (or highest-priority) `CATEGORY_HOME` activity in the image makes Home go to it natively, with no accessibility service, no flash of the stock launcher and nothing for an OTA to break.
- Likewise button remapping on an owned ROM is better done below the app layer (platform knowledge, unverified here): edit the remote's key layout (`.kl`) so the Netflix/YouTube scancodes emit a neutral keycode, then handle that keycode in the launcher or in a small privileged service; no AccessibilityService latency. What is still worth copying from tvQuickActions/Button Mapper is the model: single/double/long-press per button, and an action catalogue (app, activity, intent, URL, keycode, settings page, power dialog, screenshot, sleep timer, force-stop foreground app).
- Power menu mechanisms for a privileged app (platform knowledge, unverified here): `PowerManager.goToSleep` (`DEVICE_POWER`), `PowerManager.reboot(null | "recovery" | "bootloader")` (`REBOOT`, plus `RECOVERY` for recovery), screen-off/"start screensaver now". Sleep timer is an alarm that calls sleep. Launch-on-boot is `BOOT_COMPLETED`; "on wake" is `ACTION_SCREEN_ON`; launching an activity from the background is allowed for the current home app and for privileged apps.
- HDMI input tiles: `TvInputManager.getTvInputList()` filtered by `TvInputInfo.isPassthroughInput()`, launched with a view intent on `TvContract.buildChannelUriForPassthroughInput(inputId)`, with `TvInputCallback` for connect/disconnect state (platform knowledge, unverified here). A Chromecast-class dongle has no HDMI inputs of its own, so on the baseline device this feature only makes sense as HDMI-CEC control of the TV (`HdmiControlManager`, `HDMI_CEC` signature/privileged): TV power, one-touch play, volume passthrough.
- The baseline's gear drop-down of settings shortcuts is functionally a quick-settings panel already; the gaps are power actions, sleep timer, and making the same panel reachable from inside apps (tvQuickActions does that with an overlay, which needs `SYSTEM_ALERT_WINDOW` or an accessibility overlay).

### Gaps
- Internal detail of Projectivy's override (does it watch `TYPE_WINDOW_STATE_CHANGED` for the stock launcher package, or intercept `KEYCODE_HOME` via key-event filtering?): not documented in any source read.
- Date and affected devices for the Google TV update that broke the override: article returned 403.
- Button Mapper's current version and full TV action list: not confirmed (latest version history seen only to about 4.08 in a search summary).
- Volume/brightness sliders inside any launcher: no source found.

## Safety and household: PIN-locked apps, parental controls, kids mode, guest mode, settings lock

### Takeaway
Parental features exist in the commercial launchers and are consistently treated as premium: Projectivy has time-window blocking of apps and HDMI inputs plus a guest-safe settings lock; Dispatch has multi-profile with PIN and content restrictions; ATV Launcher and Wolf have password-protected folders and hidden apps. None of the open-source launchers read has any of this.

### Cited Findings
- Projectivy parental control can block HDMI or app usage during set periods of the day, and applies to more than one app — [AlternativeTo](https://alternativeto.net/software/projectivy-launcher/about) (snippet only)
- Projectivy site describes: content control, a family schedule for bedtime or homework, and a guest-friendly setup that keeps settings safe when hosting; parental controls are a Premium feature — [projectivylauncher.com](https://projectivylauncher.com/)
- Dispatch v1.0.18 beta (12 Dec 2025): multi-profile support, content restrictions, hide and block apps (experimental), media access control, PIN and profile locking, sign-out behaviour, avatar customisation; v1.0.19 lets profiles mix users across Plex servers — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- ATV Launcher / Pro: hidden applications, hidden folders, password-protected folders — [AlternativeTo](https://alternativeto.net/software/atv-launcher-pro/about) (snippet only)
- Wolf Launcher: hidden apps list and a password-protected folder — [firesticktricks guide](https://www.firesticktricks.com/wolf-launcher.html) (snippet only)
- tvQuickActions includes app locking — [AlternativeTo](https://alternativeto.net/software/tvquickactions/about/)
- FLauncher's feature list contains no lock, PIN or profile feature — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)

### Inferences
- Launcher-level locks (PIN before launching a tile, PIN before opening launcher settings, hidden apps) are cosmetic on a normal device because the app can still be started by voice, a remote app button, or Settings. A privileged launcher can enforce for real (platform knowledge, unverified here): `PackageManager.setPackagesSuspended` (`SUSPEND_APPS`) for schedule-based blocking, which greys the app system-wide and shows a dialog; hiding/disabling packages; or Android multi-user/restricted profiles via `UserManager`. tvQuickActions-style app locking on stock devices is done by an accessibility service watching the foreground app.
- A sensible minimum for a household device: hidden apps, PIN on launcher settings and on the uninstall action, and optional time-window suspension for chosen apps. Projectivy's "guest-friendly" mode maps to the settings PIN.

### Gaps
- How Projectivy and Dispatch enforce blocking technically (overlay, accessibility, or just hiding tiles): not documented in sources read.
- A dedicated "kids mode" UI (simplified home with whitelisted apps) was not found in any launcher read.

## Maintenance: backup/restore/export of launcher config, auto-update, multi-language, accessibility (TalkBack, high-contrast focus), performance on low-RAM devices

### Takeaway
Automatic backup of settings is a Projectivy feature and a still-unshipped roadmap item for Dispatch; self-update outside the Play Store is handled by Projectivy via a hosted config file. Performance on old hardware and "no overhead for unused features" are explicit selling points. Accessibility in the TalkBack sense is barely mentioned by any launcher.

### Cited Findings
- Projectivy: "automatic backup of settings and preferences" / "auto-saved backups" — [GitHub README](https://github.com/spocky/miproja1); [projectivylauncher.com](https://projectivylauncher.com/)
- Projectivy self-update: the config files in the `miproja1` repo (including the "generic" one) reference the latest launcher version so that users who did not install from Google Play can update — [GitHub README](https://github.com/spocky/miproja1)
- Projectivy performance claims: fast startup and smooth navigation including on older devices; no overhead for features you do not use — [GitHub README](https://github.com/spocky/miproja1); [projectivylauncher.com](https://projectivylauncher.com/)
- Projectivy privacy: no personal data collected or shared; anonymous stability/usage data is opt-in; Premium follows the Google account, external licence keys cover up to 5 installations — [projectivylauncher.com](https://projectivylauncher.com/)
- Projectivy lists "customizable accessibility options" without detail — [GitHub README](https://github.com/spocky/miproja1)
- Dispatch: settings backup and restore appears only as a planned item on the v1.0.18 roadmap; v1.0.18 reduced APK size and RAM use; v1.0.19 did performance and memory work and added "global state restoration" — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- ATV Launcher Pro: no backup feature found in any listing; 0.1.40 advertises faster settings and Android 16 support — [Android Authority, 26 Aug 2026](https://www.androidauthority.com/p-3703254/)
- Sideload Launcher 2.0 works fully offline with no ads or tracking — [Android Authority, 29 Sep 2026](https://www.androidauthority.com/android-tv-sideload-launcher-3716555/)
- FLauncher: navigation sound feedback is a listed feature — [FLauncher README](https://gitlab.com/flauncher/flauncher/-/raw/master/README.md)
- Ecosystem risk for sideloaded utilities: BGR reports Google plans to require developer registration before apps can be sideloaded — [BGR](https://bgr.com/2028233/android-tv-apps-install-before-google-removes-sideloading) (snippet only)

### Inferences
- For a launcher baked into a private ROM, config backup matters more than usual: a data wipe or reflash loses the layout. An export/import of one JSON file (categories, order, hidden list, custom names/icons, theme, key mappings) to shared storage or USB covers it; that is the same shape as Projectivy's auto-backup.
- Auto-update and multi-language are low value for a single-household private build; the ROM build is the update channel.
- Accessibility basics that cost little (platform knowledge, unverified here): content descriptions on cards so TalkBack reads app names, a focus indicator that is not colour-only (scale + outline; the baseline already has outline colour/width options), respect for system font scale, and optional navigation sounds via `View.playSoundEffect`.
- The baseline's one-row design is already the lightest possible; the main performance traps when adding features are per-focus wallpaper work (Projectivy warns about once-per-second focus events) and unbounded bitmap caches for banners and program art.

### Gaps
- Backup format/location and whether Projectivy backups are portable between devices: not documented in sources read.
- TalkBack support quality in any of the launchers: no source found.
- RAM footprint figures for any launcher: none found.

## Projectivy-specific extras: calibration patterns, engineering/service-menu shortcuts, picture-mode shortcuts, wallpaper plugins API, performance on low-end devices

### Takeaway
Projectivy's distinctive extras come from its origin as a projector toolkit: built-in calibration test patterns, auto-detected shortcuts into vendor engineering menus, and device-specific config files. Its wallpaper plugin API is the only third-party extension interface found in any TV launcher.

### Cited Findings
- Calibration patterns built in: 4K, Dolby Vision, judder "and others" — [GitHub README](https://github.com/spocky/miproja1)
- Automatic detection of, and direct access to, engineering menus on MediaTek, Amlogic, Xiaomi and FengOS devices — [GitHub README](https://github.com/spocky/miproja1)
- Origin: formerly "Projectivy Tools", which offered rooting, custom recovery installation, Play Services installation, disabling stock apps, replacing the launcher and installing third-party apps; the README says these remain available in Projectivy Launcher 4.x. The repo holds configuration files for Xiaomi-ecosystem TVs and projectors — [GitHub README](https://github.com/spocky/miproja1)
- Some Projectivy features are marked as requiring root, and availability varies by model and firmware — [AlternativeTo](https://alternativeto.net/software/projectivy-launcher/about) (snippet only)
- It was built for projectors rather than TVs, which a Niagara feedback thread cites as the reason its use cases differ — [Niagara feedback board](https://niagaralauncher.featurebase.app/p/niagara-on-google-tv-android-tv-os) (snippet only)
- Wallpaper plugin API details (AIDL service, manifest metadata, five update events, caching rules): see the wallpaper section above — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- "Launcher idle mode" is a first-class state in Projectivy (plugins are notified on entering/leaving it) — [projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)
- First-run experience: animated red curtains opening onto the setup page — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Community hubs: r/Projectivy_Launcher, XDA thread, GitHub issues; support via Ko-fi — [GitHub README](https://github.com/spocky/miproja1)

### Inferences
- Engineering-menu shortcuts are just explicit activity launches for vendor packages detected by package name; the equivalent for a custom ROM is a set of tiles that open hidden-but-useful system screens (developer options, display modes/HDR format settings, running services, device info) and the baseline's own CPU power-mode switch.
- Calibration patterns are full-screen static/animated test images and need no special API; for a streaming dongle whose display settings (resolution, HDR mode, match-content frame rate) are often wrong, a few patterns plus a shortcut to display settings would be a cheap, distinctive tool.
- "Idle mode" (hide the UI after N seconds to show the wallpaper, with a clock) is a launcher-internal near-screensaver and pairs naturally with the baseline's rotating photo background.

### Gaps
- Picture-mode shortcuts: no source found confirming Projectivy offers them; likely device-specific (TV/projector firmware) and not applicable to a dongle.
- Full list of calibration patterns and of root-only features: XDA first post unreadable (403).

## What users in r/AndroidTV, XDA and AFTVnews most often request or praise, and the companion utilities they pair with launchers

### Takeaway
The dominant praise is for absence: no ads, no forced recommendation rows, a home screen that "gets out of the way", plus hide/group apps and one-click input tiles. Recurring complaints are fragility of home-button override on locked devices, paywalled wallpaper/icon customisation, accessibility-service side effects, and Amazon blocking launchers on Fire TV. Direct Reddit/XDA wish-list threads could not be read, so request frequency is not quantified.

### Cited Findings

Praise and complaints
- Reviewer's main benefit: a minimal, ad-free home that "gets out of the way", with no loud ads or recommendation rows; the stock home's interruptions were harder to live with than Projectivy's rough edges; free tier covered everything used daily — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Specifically praised: grouping streaming apps, hiding preinstalled apps, bigger grid, icon styles, HDMI tiles, launcher and system settings together — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Complaints: Premium purchase flow bug; Plex Play Store install failing on some devices (sideload workaround) — [Android Authority, 8 Jul 2026](https://www.androidauthority.com/projectivy-launcher-android-tv-3684205/)
- Stock Google TV launcher criticised for full-screen ads, paid content links, Gemini integration, and hiding sideloaded apps from the main carousel — [Android Authority, 29 Sep 2026](https://www.androidauthority.com/android-tv-sideload-launcher-3716555/)
- Notebookcheck headline frames the same motive: the Google TV launcher is a "mess of adverts" and the replacement is clean and ad-free — [Notebookcheck](https://www.notebookcheck.net/The-Google-TV-launcher-is-mess-of-adverts-but-this-replacement-is-a-clean-beautiful-ad-free-alternative.1018849.0.html) (title only)
- Roundup caveat repeated across guides: no launcher guarantees automatic default-Home replacement on every Android TV / Google TV device — [firesticktvstream 2026 guide](https://www.firesticktvstream.com/?p=990049) (snippet only)
- Frequent support topic on r/Projectivy_Launcher: device keeps reverting to the stock launcher (Hisense, Shield, onn 4K Plus threads) — [r/Projectivy_Launcher](https://red.127.pp.ua/r/Projectivy_Launcher/comments/1ilzdur/shield_92_keeps_going_to_default_launcher) (snippet only)
- Users ask for notification access for Projectivy; not supported as of May 2025 — [r/Projectivy_Launcher thread](https://redlib.ssps.io/r/Projectivy_Launcher/comments/1knerxm/exact_adb_commant_to_grant_notification_access) (snippet only)
- Dispatch users reported duplicate entries in the continue-watching row (fixed Feb 2025) — [Dispatch changelog](https://dispatch.featurebase.app/changelog)
- Fire TV community (AFTVnews) focus is on whether custom launchers can run at all, given Amazon's blacklist — [AFTVnews](https://www.aftvnews.com/new-method-to-use-custom-launchers-on-fire-tvs-can-disable-amazons-app-blacklist/) (snippet only)

Companion utilities
- Aerial Views (screensaver): 250+ videos from Apple, Amazon, Jetson Creative and Robin Fourcade; 4K HDR/Dolby Vision where supported; sources include USB storage, Immich, Nextcloud Memories, Samba, WebDAV, custom JSON/CSV feeds and HLS/RTSP streams; playlist limits/looping; refresh-rate switching for 24/30/50/60 fps content; D-pad/swipe controls — [Aerial Views README](https://github.com/theothernt/AerialViews)
- Aerial Views is a `DreamService`; the README notes the dream intent cannot be called by third-party apps (they can only launch its test activity). On Google TV it is selected with `settings put secure screensaver_components com.neilturner.aerialviews/.ui.screensaver.DreamActivity`; timeout via `settings put system screen_off_timeout <ms>` with a 360000 ms minimum on Android TV 12+; Chromecast with Google TV on Android 14 needs wireless-debugging `adb pair` — [Aerial Views README](https://github.com/theothernt/AerialViews)
- tvQuickActions (Pro) and Button Mapper: see the Controls section — [Lon.TV, 7 Jul 2026](https://blog.lon.tv/2026/07/07/take-back-your-android-google-tv-buttons/)
- SmartTube: community YouTube client for Android TV, ad-free with SponsorBlock, installed from GitHub releases — [Best For Android](https://bestforandroid.com/android-tv-apps/) (snippet only)
- Send Files to TV: phone-to-TV file transfer used with a file manager for sideloading APKs — [Android Authority](https://www.androidauthority.com/sideloading-apps-on-android-tv-1189896) (snippet only)
- Launcher Manager: see the Controls section — [mustafa.net guide, 1 Nov 2026](https://mustafa.net/2026/11/01/replace-google-tv-launcher-without-root/) (snippet only)

### Inferences
- Ranked by how often it shows up in praise and in feature lists, the checklist for the baseline is: (1) hide apps, favourites, manual order, categories; (2) show sideloaded non-leanback apps; (3) context menu with app info/uninstall; (4) an opt-in Watch Next row (users want continue-watching but reject promotional rows, so make every content row removable); (5) user-chosen wallpaper with dim/blur; (6) power/sleep actions and screensaver start; (7) settings PIN and hidden apps; (8) config backup; (9) now-playing card; (10) notifications.
- The utilities people install alongside launchers show what the launcher or ROM could absorb: a screensaver with clock/now-playing overlay (a ROM can ship one and set `screensaver_components` at build time, or let the launcher's own idle mode do it); button remapping; a recent-apps / kill-app overlay; a sleep timer; a file-receive path for APKs; a visible "all apps including phone apps" list.
- The baseline is already ahead of most third-party launchers on built-in weather, Bluetooth battery levels and the CPU power-mode switch; none of the launchers read ships those natively.
- Things users dislike that a ROM-built launcher avoids by construction: accessibility-service latency, override breakage after updates, flashes of the stock launcher, and paywalls.

### Gaps
- No r/AndroidTV or XDA wish-list thread could be opened (Reddit mirrors only surfaced as snippets; XDA returned 403), so "most often requested" is inferred from reviews, changelogs and support-thread titles rather than counted.
- TV Bro, Background Apps & Process List, KDE Connect and Zank Remote: no sources found in this session; nothing reported about their features or about phone-remote integration (e.g. whether launchers expose text-entry or app-launch endpoints for phone remotes).
- SmartTube's 2026 maintenance status was not checked.
