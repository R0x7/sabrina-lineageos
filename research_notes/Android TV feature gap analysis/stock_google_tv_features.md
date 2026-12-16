# Stock Google TV / Android TV OS feature inventory (Chromecast with Google TV 4K "sabrina", Google TV Streamer) as of December 2026

Reading notes for the report writer:

- "Cited Findings" are sourced facts. "Inferences" hold (a) the component attribution for each feature and (b) the reproducibility verdict on an AOSP/LineageOS build without the Google TV launcher. Those two columns are the researcher's engineering judgement from general Android TV knowledge. They were NOT verified against sources in this pass (no APK teardown, no AOSP source read) and should be presented as assessment, not fact.
- Reproducibility key: EASY = AOSP/Lineage already has it or a setting exposes it; APP = installable from Play Store or sideload, works without the Google launcher; BUILD = needs work in the home-made launcher or ROM; PROPRIETARY = needs Google's privileged launcher/services or Google certification, not realistically reproducible; HW = depends on vendor blobs/hardware.
- Google TV features ship mostly through server-side flags and app updates (launcher, Google app, Play services), not firmware, so "as of December 2026" state varies per account, region and device. 9to5Google says explicitly that new features are not tied to system updates and that Gemini and interface changes arrive via app updates — [9to5Google](https://9to5google.com/2026/06/09/google-tv-streamer-2026-update/)

## 1. Google TV home experience (Continue Watching, recommendations, watchlist, search, Live tab, profiles, kids, apps-only mode, Freeplay)

### Takeaway
The stock home is a server-driven recommendation surface (tabs Home / Live / Apps since the late-2025 redesign, with Watchlist, Library, Your services and Content preferences moved under the profile menu), plus per-account profiles, supervised kids profiles, an apps-only fallback mode and a US-only free channel/on-demand service (Freeplay). Almost all of it lives in Google's proprietary launcher and backend; only the app grid, a local "continue watching" row and local search are practical to rebuild.

### Cited Findings
- 2025 redesign: "For You" was renamed "Home"; "Live" and "Apps" remain; the "Library" tab was removed from the top bar. Navigation is two pill groups: Home/Live/Apps plus search, and a second group with quick settings and screensaver buttons — [AFTVnews](https://www.aftvnews.com/google-tv-redesign-reorganizes-the-home-navigation-menu/), [9to5Google](https://9to5google.com/2025/11/13/google-tv-homescreen-redesign-2025/)
- Watchlist, Library, Your services and Content preferences now sit under the profile menu; Watchlist and Library are separate screens with a large header and horizontally scrolling list — [9to5Google](https://9to5google.com/2025/11/13/google-tv-homescreen-redesign-2025/)
- The redesign is delivered by server-side changes, no app install needed; as of November 2025 it was still "rolling out to more users" and was independent of the Gemini update — [9to5Google](https://9to5google.com/2025/11/13/google-tv-homescreen-redesign-2025/), [Android Authority](https://www.androidauthority.com/google-tv-revamp-expanded-rollout-3600868/)
- Older (pre-redesign) layout had four tabs: For you, Live, Apps, Library — [Tom's Guide](https://www.tomsguide.com/news/chromecast-with-google-tvs-cluttered-home-screen-is-finally-getting-cleaned-up)
- Apps only mode: removes personalised recommendations; home lists installed apps, but sponsored content and teasers for popular titles can still appear. Search and Google Assistant are unavailable in this mode. Toggle: Settings > Accounts & Sign In > profile > Apps only mode — [Google TV Help](https://support.google.com/googletv/answer/10070784)
- In Apps only mode the Library is not on the home screen; purchases are reached through the YouTube app (Library > Purchases) — [Google TV Help](https://support.google.com/googletv/answer/10070784)
- A third "basic mode" exists besides standard and apps-only (the home panel requires standard mode, "not apps-only or basic mode") — [Google TV Help](https://support.google.com/googletv/answer/15158065?hl=en)
- Kids profiles: parents choose which apps a child can use, set bedtime reminders and screen-time limits; may be unavailable in some regions/devices — [Google parental controls help](https://support.google.com/chromecast/answer/10070481)
- Parents can add titles to a kid's watchlist from the parent profile (long-press Select > Add to Watchlist > choose kids profile); the title appears in the kids profile's Watchlist row — [Google blog](https://blog.google/products/google-tv/kidsprofile-features/)
- Live tab: lists free channels from Freeplay with no app install, sign-up or subscription, plus channels from third-party apps (Haystack News, Plex, Pluto TV, Tubi) that require the app to be installed — [Google TV Help](https://support.google.com/googletv/answer/11167990)
- Google TV Freeplay: US-only, ad-supported, requires a Google Account. August 2026 announcement: more than 300 free live channels and a new "Free movies & shows" on-demand tab with more than 10,000 titles — [Google blog](https://blog.google/products-and-platforms/platforms/google-tv/google-freeplay-free-on-demand-tv-shows-movies/), [9to5Google](https://9to5google.com/2026/08/11/google-tv-free-movies-on-demand/)
- Freeplay had "over 250" channels including local news in December 2025 before the 2026 expansion — [9to5Google](https://9to5google.com/2025/12/16/google-tv-freeplay-250-free-channels-local-news/)
- Gemini-written content descriptions on the home screen were announced alongside Android 14 for TV (a Google TV service feature, not part of the OS) — [Android Authority](https://www.androidauthority.com/android-14-for-tv-3442689/)

### Inferences
Component and reproducibility (researcher judgement, unverified):

| Feature | Likely component | Reproducible without GTV launcher? |
|---|---|---|
| Home/Live/Apps tabs, featured carousel, "Top picks for you", sponsored tiles | Google TV launcher (LauncherX) + Google backend | PROPRIETARY (content graph is server-side). Not wanted on a minimal ROM anyway |
| Continue Watching / Watch Next row | AOSP TvProvider database (`TvContractCompat.WatchNextPrograms`) written by apps; rendered by launcher | BUILD. The provider is AOSP; a third-party launcher needs the privileged `READ_TV_LISTINGS`/`ACCESS_ALL_EPG_DATA`-class permission to read other apps' rows, which a ROM builder can grant via privapp-permissions since the launcher is in the system image. Many big apps (Netflix, Disney+) only publish to Google's launcher via the newer Engage SDK / Play services, so coverage will be partial |
| Recommendation channels (per-app rows) | AOSP TvProvider preview channels; rendered by launcher | BUILD, same permission caveat as above |
| Watchlist, Library, Your services, Content preferences | Google TV launcher + Google account backend | PROPRIETARY |
| Universal search across apps | Google app for TV (Katniss) + Google backend | PROPRIETARY. A local-only search over installed app names is BUILD; legacy `SearchManager` global search providers are AOSP but poorly supported by apps |
| Live tab / Freeplay | Google TV launcher + Freeplay app (US) | PROPRIETARY for the tab. Individual FAST apps (Pluto, Tubi, Plex) are APP |
| Profiles (per Google account) | Google TV launcher/Play services account layer on top of a single Android user | PROPRIETARY as shipped. AOSP multi-user exists (see section 8) but is a different mechanism |
| Kids profiles | Google TV launcher + Family Link (Play services) | PROPRIETARY. AOSP restricted profiles are the nearest equivalent |
| Apps only mode | Google TV launcher | Already the baseline: the home-made launcher is effectively a stricter apps-only mode (no sponsored teasers) |
| App grid reorder / "Your apps" row | Launcher | EASY/BUILD (baseline already sorts by recency) |

- The baseline launcher's "one row of apps sorted by most recently opened" covers the apps-only-mode equivalent. The meaningful functional gaps on the home surface are: a Watch Next/Continue Watching row, any search entry point, and notifications/inputs surfacing (section 2).

### Gaps
- No source in this pass documents exactly which rows the December 2026 Home tab shows (featured carousel, "Top picks for you", "Your apps", "Continue watching") — the 9to5Google redesign article did not enumerate them.
- No source confirms whether the redesign reached 100% of Chromecast with Google TV (4K) units by December 2026.
- Profile limits (number of profiles), per-profile app login behaviour and "basic mode" details were not retrieved.
- Component/package attribution was not verified against an APK list from a stock sabrina image.

## 2. Quick settings / dashboard side panel

### Takeaway
Stock Google TV has a right-hand dashboard opened from the top-bar settings icon or a long-press of Home, containing quick tiles, notifications, and (opt-in) the Google Home smart-home panel. It is drawn by Google's proprietary TV system UI/launcher, but each function behind it is an ordinary AOSP setting, so a gear menu of shortcuts can match most of it.

### Cited Findings
- The quick settings dashboard is opened from the settings icon at the top of the screen or by long-pressing the Home button on the remote — [Google TV Help](https://support.google.com/googletv/answer/15158065?hl=en)
- On Chromecast with Google TV the 2023 redesign presents a 2x2 grid of Quick Settings tiles: Screensaver, Wi-Fi, Accessibility, Bluetooth — [9to5Google](https://9to5google.com/2023/03/09/google-tv-quick-settings-redesign/)
- OEM Google TV dashboards (Sony) add Display, Sound, Inputs (opens input source list), a clock, a screensaver-now button, system notifications with "Clear all", and a timers entry; opened by a Dashboard key or long-press Home — [Sony help guide](https://helpguide.sony.net/tv/nga4/v1/en-142/contents/TP1002508734.html)
- OEM Google TV settings (TCL) include Sleep Timer (turn off after a selected time), Energy Saver (display-off after inactivity) and Ambient Mode — [TCL support](https://support.tcl.com/us-googletv-common-questions/tcl-google-tv-walkthrough-settings)
- Home panel tile: shows Google Home favourites and "spaces" (Cameras, Lighting etc.); device types are lights, thermostats, locks, cameras, plugs, vacuums, TVs and speakers. Requires opt-in, standard mode, same account as Google Home, and at least one other smart device; not available on kids profiles; doorbell visitor notifications can be enabled — [Google TV Help](https://support.google.com/googletv/answer/15158065?hl=en)
- The home panel was launched on Google TV Streamer first, with other Google TV devices to follow "later this year" (2024) — [Google Home](https://home.google.com/get-inspired/google-tv-puts-your-smart-home-in-the-spotlight/)
- Android 16 for TV preview left the homescreen and Quick Settings menu visually unchanged; only Settings got Material 3 Expressive touches — [9to5Google](https://9to5google.com/2025/05/20/google-tv-android-16-update-preview/)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| Side-panel dashboard shell | Google TV system UI / launcher overlay (proprietary); AOSP TvSettings has its own two-panel side settings | BUILD: baseline gear menu already fills this role. Long-press Home binding needs a ROM key handler change |
| Wi-Fi, Bluetooth, Accessibility tiles | Deep links into AOSP TvSettings | EASY (intents to settings fragments) |
| Screensaver-now tile | Starts the configured dream (`DreamManager`) | EASY/BUILD (system-signature call or `am` equivalent) |
| Notifications list | AOSP `NotificationListenerService`; stock uses a Google TV notifications panel | BUILD. AOSP TV has no notification shade by default, so without this, system/app notifications (low storage, update prompts, Play errors) are invisible |
| Inputs tile | AOSP TV Input Framework (`TvInputManager`) / HDMI-CEC | Mostly irrelevant on a dongle with no HDMI inputs; the remote's Input button is IR/CEC to the TV (section 6) |
| Picture / sound shortcuts | Deep links to Display & Sound | EASY |
| Sleep timer | TV-OEM feature; not confirmed on Chromecast/Streamer | BUILD (trivial timer + `goToSleep`) if wanted |
| Google Home panel, camera/doorbell popups | Google TV launcher + Google Home/Play services | PROPRIETARY. Alternative: Home Assistant or camera apps (APP) |

- Sony/TCL dashboards are TV-panel OEM variants; do not assume the Chromecast panel has Inputs, Sleep Timer or picture tiles. The cited Chromecast tile set is only Screensaver, Wi-Fi, Accessibility, Bluetooth, plus notifications and the home panel.

### Gaps
- No primary source gives the exact December 2026 tile list on Chromecast with Google TV (4K) or Google TV Streamer; the 2x2 grid description is from March 2023.
- Whether the home panel actually reached the Chromecast with Google TV (4K) (versus Streamer only) was not confirmed by a source in this pass.
- Sleep timer presence on Google's own dongles was not confirmed.

## 3. Ambient mode / screensaver

### Takeaway
Ambient mode is a Google-proprietary screensaver app with Google Photos albums, a curated art gallery, generative "Custom AI art", clock and weather, configured on-device or from the Google Home app. The baseline's rotating background photo, clock and weather already approximate the non-account-bound parts; AOSP's Dream framework makes a custom screensaver straightforward.

### Cited Findings
- Ambient mode can show Google Photos albums or highlights; set under Settings > System > Ambient mode or through the Google Home app — [Google TV Help](https://support.google.com/googletv/answer/10070821?hl=en)
- "More settings" allows weather in C, F or both and a clock toggle; with no home address set, weather location is derived from IP address — [Google TV Help](https://support.google.com/googletv/answer/10070821?hl=en)
- "Custom AI art": describe an image or use a suggested template and Google TV generates screensaver art (Ambient mode > Custom AI art > Create new) — [Google TV Help](https://support.google.com/googletv/answer/13427263)
- AI screensavers started on Google TV Streamer and were reported widely available on Chromecast and other Google TV devices in October 2024 — [Android Authority](https://androidauthority.com/google-tv-ai-screensaver-rollout-3489067), [9to5Google](https://9to5google.com/2024/10/09/google-tvs-ai-screensavers-widely-available/)
- Google Photos on TV has an experimental "Remix" generative feature limited to Gemini-enabled devices, the US and English — [Google Photos Help](https://support.google.com/photos/answer/16996534)
- CES 2026: Gemini can search the user's Google Photos library by person or moment, apply Photos Remix styles, and build "cinematic immersive slideshows"; Nano Banana and Veo can re-imagine photos or generate media on the TV — [Google blog](https://blog.google/products-and-platforms/platforms/google-tv/ces-2026/), [Engadget](https://www.engadget.com/home/home-theater/google-tvs-new-gemini-features-range-from-useful-to-unnecessary-222900001.html)
- The home panel troubleshooting steps name a separate system app called "Ambient mode" alongside the "Google TV" app (clear data / force stop both) — [Google TV Help](https://support.google.com/googletv/answer/15158065?hl=en)
- A Chromecast HD user reported the device enters standby after about four hours and that shortening the Power and Energy timeout loses the ambient screensaver — [Google Nest Community](https://www.googlenestcommunity.com/t5/Streaming/Chromcast-Shutting-Off-While-Inactive/m-p/419082) (single-user anecdote)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| Screensaver host / idle timeout | AOSP Dream framework (`DreamService`, `Settings.Secure.SCREENSAVER_*`) | EASY: any `DreamService` APK can be set as the system dream; Lineage ships the AOSP backdrop/basic dreams |
| Google Photos albums | Google Ambient mode app ("Backdrop"/dreamx) + Google account | PROPRIETARY as shipped. BUILD alternative: local/NAS/Immich photos in a custom dream |
| Art gallery, curated imagery | Google backend | BUILD with any image source (baseline already rotates a background photo) |
| Custom AI art, Photos Remix, Veo/Nano Banana | Google backend + Gemini | PROPRIETARY |
| Clock + weather overlay | Ambient mode app | BUILD (baseline launcher already has both; reuse in a dream) |
| "At a glance" / proactive personal results cards | Google Assistant/Gemini personal results | PROPRIETARY |
| Configure from Google Home app | Google Home + Cast | PROPRIETARY |

- The most direct gap-closer is packaging the baseline launcher's existing photo/clock/weather view as a `DreamService` so the device has a real screensaver and burn-in protection when idle.

### Gaps
- No source found describing "at a glance" cards or proactive personal results in Google TV ambient mode as of 2026; treat as unconfirmed.
- Not confirmed whether Gemini photo features (Remix, slideshows) reached the Chromecast with Google TV (4K).

## 4. Voice: Google Assistant, Gemini for Google TV, voice search and typing

### Takeaway
Gemini for TV replaced/upgraded Google Assistant on the Google TV Streamer from November 2025 and was observed on the Chromecast with Google TV (4K) by May 2026, though Google made no formal commitment for the Chromecast. It is invoked by the remote's mic button, is 18+ and region/language-limited, and is entirely proprietary.

### Cited Findings
- Gemini for TV began rolling out to Google TV Streamer on 10 November 2025 "over the next few weeks", described as an upgrade from Google Assistant; invoked by pressing the microphone button on the remote; select countries/languages; users 18 and older — [Google blog](https://blog.google/products-and-platforms/devices/google-nest/google-tv-streamer-gemini-tv-now-available/)
- Example capabilities: group-taste movie recommendations, recaps of earlier episodes, questions about popular shows, explaining school topics, DIY/recipe guidance with YouTube videos — [Google blog](https://blog.google/products-and-platforms/devices/google-nest/google-tv-streamer-gemini-tv-now-available/)
- May 2026: Chromecast with Google TV (4K) units started getting Gemini (seen on Android Authority's own 4K units and on a user unit with firmware UTTC.250917.004 / October 2025 patch). Not confirmed on the HD model — [Android Authority](https://www.androidauthority.com/gemini-chromecast-with-google-tv-3670323/)
- As of late May 2026 Google had made no confirmed public commitment to Gemini on the 4K or HD Chromecast dongles — [Gadget Hacks](https://android.gadgethacks.com/news/gemini-on-chromecast-with-google-tv-features-devices-and-rollout/)
- CES 2026 Gemini additions: narrated "Deep Dives" on topics, voice control of picture and sound settings, Google Photos search, Photos Remix, Nano Banana/Veo generation. First on select TCL TVs, then Google TV Streamer and other devices "in the coming months" — [Google blog](https://blog.google/products-and-platforms/platforms/google-tv/ces-2026/), [TechRadar](https://www.techradar.com/ai-platforms-assistants/google-tv-gets-a-gemini-glow-up-with-a-ton-of-new-upgrades)
- The new Gemini features require Android TV OS 14 or higher and an internet connection — [TechCrunch](https://www.techcrunch.com/2026/01/05/google-previews-new-gemini-features-for-tv-at-ces-2026/)
- Search and Google Assistant are disabled in Apps only mode — [Google TV Help](https://support.google.com/googletv/answer/10070784)
- Android 13 for TV added updated user controls for Assistant microphone access on the remote, and reflects hardware mute switch state in system privacy controls — [Android Developers](https://developer.android.com/tv/release/13)
- "Hey Google, find my remote" can be spoken to any connected Assistant device (speaker, Pixel phone) to make the Streamer remote chime — [Google blog](https://blog.google/products/google-nest/google-tv-streamer-top-features/)
- The virtual remote in the Google TV phone app can activate Assistant and enter text from the phone keyboard — [Google Help](https://support.google.com/chromecast/answer/11221499)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| Assistant / Gemini overlay, voice search | Google app for TV ("Katniss", `com.google.android.katniss`) + Google backend | PROPRIETARY. The package can sometimes be installed alongside Play services on uncertified builds, but behaviour is unreliable and it expects the Google launcher for results display |
| Remote mic button | Remote sends `KEYCODE_ASSIST`/search key over Bluetooth; audio is streamed over BLE (ATVV voice-over-BLE GATT service) and decoded by a Google remote service | HW + PROPRIETARY. On Lineage the key event arrives, but mic audio needs an ATVV host implementation; without it the button can only be remapped to launch an app |
| Voice typing | Gboard for TV (voice input uses Google speech services) | APP: Gboard TV is on Play Store. Baseline has no Gboard, so the AOSP/LeanbackIME keyboard is the only text entry and has no voice |
| On-screen keyboard | Gboard TV (stock) vs AOSP LeanbackIME | EASY/APP |
| Hands-free "Hey Google" | Not a Chromecast/Streamer feature (no far-field mics); hands-free is via other Assistant speakers targeting the TV | n/a on this hardware |
| Voice control of TV via other Assistant devices | Cast + Google Home | PROPRIETARY (depends on Cast receiver, section 5) |

- Voice is the least reproducible area. Realistic baseline-side options are limited to: install Gboard TV for typing, remap the Assistant key to a search app, or leave the mic button inert.

### Gaps
- Countries/languages list for Gemini for TV not retrieved.
- Whether Gemini fully replaced Assistant on sabrina for all users by December 2026 is unconfirmed; the last dated evidence is May 2026.
- No source retrieved on how the Chromecast Voice Remote's mic audio is transported (the ATVV statement above is unsourced background knowledge).

## 5. Casting, Fast Pair, Google Home, Matter/Thread, doorbell popups, Find my remote

### Takeaway
Cast receiver, Fast Pair, the Home panel and virtual remote are Google-proprietary on both devices; Matter hub + Thread border router and Find-my-remote hardware are Google TV Streamer only (the Streamer Voice Remote works with the Chromecast, which gained Find My Remote and customisable-button support in its Android 14 update). A custom ROM without Google's certified Cast stack should be assumed to have no Cast receiver.

### Cited Findings
- Google TV Streamer is a hub for Google Home and Matter devices with a built-in Thread border router; Google lists it among border routers alongside Nest Hub (2nd gen), Nest Hub Max and Nest Wifi Pro — [Google blog](https://blog.google/products/google-nest/google-tv-streamer/), [Google Help](https://support.google.com/googletv/answer/15178609)
- Even with Android 14, the older Chromecast cannot act as a Thread border router — [What Hi-Fi](https://www.whathifi.com/au/news/the-google-chromecast-with-google-tv-is-reportedly-getting-a-posthumous-update-but-some-features-will-be-missing)
- Specs: Chromecast with Google TV (4K) has Wi-Fi 802.11ac and Bluetooth 4.2, Ethernet only via the optional power adapter; Google TV Streamer has Bluetooth 5.1, gigabit Ethernet, Matter and Thread border router, 4 GB RAM, 32 GB storage — [Google specifications](https://support.google.com/chromecast/answer/3046409)
- Streamer firmware UTTK.260317.003 (April 2026 patch, rolled out from 9 June 2026) adds audio output support for Google Home Speaker and sharing of Thread credentials — [Google firmware notes](https://support.google.com/chromecast/answer/7124014), [9to5Google](https://9to5google.com/2026/06/09/google-tv-streamer-2026-update/)
- The same update brought Thread 1.4 support, not listed in Google's changelog — [Android Authority](https://www.androidauthority.com/google-tv-streamer-update-thread-1-4-3676252/)
- At launch (2024) the Streamer could only use Nest speakers for audio via speaker groups — [9to5Google](https://9to5google.com/2024/08/06/google-tv-streamer-nest-speaker-audio/)
- Find My Remote (Streamer Voice Remote): triggered from the Google Home app, the button on the back of the Streamer, or a voice command; the remote chimes — [Google blog](https://blog.google/products/google-nest/google-tv-streamer-top-features/)
- Chromecast with Google TV's Android 14 update (UTTC.241218.004, March 2025) added Find My Remote and Customizable Button support for the Google TV Streamer Voice Remote — [9to5Google](https://9to5google.com/2025/03/13/chromecast-google-tv-android-14-update/)
- Fast Pair: compatible headphones/speakers appear as a prompt, connect with the remote, are linked to the Google Account and can switch between devices; several Bluetooth devices can be paired but only one audio device connected at a time; the Streamer's back button held 5 to 10 seconds starts pairing — [Google Help](https://support.google.com/chromecast/answer/14632555)
- Fast Pair requires location enabled and compatible headphones — [Google Home](https://home.google.com/get-inspired/google-tv-puts-your-smart-home-in-the-spotlight/)
- Doorbell/camera: the home panel shows cameras, and doorbell visitor notifications can be turned on — [Google TV Help](https://support.google.com/googletv/answer/15158065?hl=en), [Google Home](https://home.google.com/get-inspired/google-tv-puts-your-smart-home-in-the-spotlight/)
- Virtual remote: the Google TV app (Android) and Google Home app (Android/iOS) can navigate, control media, power, volume, trigger Assistant and enter text; pairing uses a code shown on the TV and the same Wi-Fi network; Android has a "TV Remote" Quick Settings tile — [Google Help](https://support.google.com/chromecast/answer/11221499), [Google TV Help](https://support.google.com/googletv/answer/11136134)
- Android 14 energy modes can disable casting, Assistant and smart-home functions in standby — [AFTVnews](https://www.aftvnews.com/?p=42918)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| Google Cast receiver ("Chromecast built-in") | Proprietary privileged app (`com.google.android.apps.mediashell`) with device-specific Cast certificates/keys; needs Play services and a certified device | PROPRIETARY. Assume absent on the custom ROM. Even if the APK is extracted from stock, device authentication typically fails on non-stock keys. Untested on baseline |
| App-level alternatives | YouTube "link with TV code"/DIAL, Spotify Connect, Netflix DIAL, Plex/Jellyfin remote play, AirPlay/Miracast receiver apps | APP. These do not depend on the system Cast receiver and cover the common "send from phone" cases |
| Fast Pair | Google Play services (Nearby) + launcher prompt | Play services part may work since Play Store is present; the TV half-sheet UI is uncertain. Plain Bluetooth pairing via TvSettings is EASY |
| Home panel, doorbell popups | Google TV launcher + Google Home backend | PROPRIETARY |
| Matter hub / Thread border router | Streamer-only hardware (Thread radio) + Play services | n/a on sabrina (no Thread radio) |
| Find my remote | Streamer Voice Remote hardware (speaker) + Google remote service | PROPRIETARY/HW; needs the newer remote plus Google's remote service |
| Virtual remote from phone | Android TV Remote Service (`com.google.android.tv.remote.service`), part of GMS for TV | APP if the remote service is installed and Play services pairing works; otherwise use `adb`-based or third-party remote apps |
| Audio output to Google Home speaker / speaker groups | Cast + Play services, Streamer only as of 2026 | PROPRIETARY |

- Cast is listed as "untested" in the baseline; it should be reported as a probable hard gap rather than an unknown.

### Gaps
- No source in this pass confirms the Cast receiver's package name, certificate dependence, or behaviour on uncertified builds; the verdict above is background knowledge.
- Whether camera live view with audio and doorbell popups reached the Chromecast with Google TV (4K) is unconfirmed.
- Whether local (non-cloud) Thread control shipped on the Streamer after the launch-era limitation was not verified.

## 6. Remote features

### Takeaway
The stock remote setup app programs the remote's IR emitter for TV/soundbar volume, power and input, with an alternative "streaming device volume" mode; the Streamer Voice Remote adds a customisable star button and Find My Remote, both of which the Chromecast gained support for in Android 14. The setup app is proprietary and is absent from the baseline, so those remote buttons keep whatever was last programmed or do nothing.

### Cited Findings
- Setup path: All settings > Remotes & Accessories > Set up remote buttons > Add a device > device type > brand; then separate Volume, Power and Input test flows (play music and adjust; power off and wait 8 seconds; cycle inputs) — [Google Help](https://support.google.com/chromecast/answer/10094150?hl=en)
- The remote must be pointed at the TV/soundbar for the volume buttons to work, and some device models are not supported — [Google Help](https://support.google.com/chromecast/answer/10094150?hl=en)
- "Volume control" can instead be set to the streaming device itself, enabling volume changes by voice, the Google Home app, smart displays, and the remote; mixing with the TV's own volume/mute gives unexpected results — [Google Help](https://support.google.com/chromecast/answer/10110321?hl=en)
- The Google TV Streamer Voice Remote lists Bluetooth and IR connectivity and 2 AAA batteries; it also works with Chromecast with Google TV — [Google specifications](https://support.google.com/chromecast/answer/3046409)
- Customisable (star) button: settings at Remotes & Accessories > Set up remote buttons > Customizable button; can open an app, the Home panel, or switch input; long-press opens the customisation menu — [Google Help](https://support.google.com/chromecast/answer/15157668), [9to5Google](https://9to5google.com/2024/09/26/google-tv-streamer-remote-shortcut-button/)
- Android 14 for Chromecast with Google TV added Find My Remote and Customizable Button support for the Streamer remote — [9to5Google](https://9to5google.com/2025/03/13/chromecast-google-tv-android-14-update/)
- Reported unresolved Streamer issues as of the June 2026 update include remote stability problems — [Android Authority](https://www.androidauthority.com/google-tv-streamer-update-thread-1-4-3676252/)
- Android 12 for TV added HDMI-CEC 2.0 support; Android 16 for TV lists HDMI-CEC reliability improvements — [Android Developers 12](https://developer.android.com/tv/release/12), [Android Developers 16](https://developer.android.com/tv/release/16)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| IR volume/power/input programming | Proprietary remote setup app + IR code database; codes are written into the remote's firmware over BLE | PROPRIETARY. Practical workaround: program the remote once on stock firmware before flashing; the codes live in the remote and should persist (unverified) |
| HDMI-CEC volume/power (one-touch play, standby, system audio control) | AOSP `HdmiControlService` + vendor HDMI-CEC HAL | HW/EASY: works if the sabrina CEC HAL is functional in the Lineage tree; AOSP TvSettings exposes the CEC toggles. Untested on baseline |
| "Streaming device volume" mode | AOSP audio volume on HDMI output | EASY (media volume on the device), but lossy passthrough audio ignores it |
| Customisable/star button, YouTube/Netflix buttons | Key events from the remote; stock maps via the Google remote service/launcher | BUILD: remap in a key layout file or a `GlobalKeyInterceptor`-style handler in the ROM; trivial for a source build |
| Remote firmware updates | Proprietary remote DFU service | PROPRIETARY; no path on Lineage |
| Find my remote | See section 5 | PROPRIETARY |
| Remote battery level | Standard BLE Battery Service, surfaced in TvSettings | EASY (baseline already shows Bluetooth accessory battery) |

### Gaps
- Google's help page does not state IR vs HDMI-CEC explicitly; "point the remote at the device" implies IR. No source retrieved for CEC settings on the Chromecast.
- No source retrieved on remote firmware update delivery.
- Whether IR programming persists in the remote across a host OS reflash is unverified.

## 7. Video and audio

### Takeaway
Stock exposes a small set of Display & Sound controls: resolution, text scaling, dynamic range and colour format, match content frame rate, game mode, HDR format selection, surround format selection, and (Streamer only) output format. The settings UI is AOSP TvSettings and reproducible; what actually matters on a custom ROM is whether the Amlogic vendor HALs and DRM/Dolby licences deliver HDR, Dolby Vision, Atmos passthrough and Widevine L1.

### Cited Findings
- Display & Sound settings on Chromecast with Google TV (HD/4K) and Google TV Streamer: Resolution; Text scaling; Dynamic range and color format (choose preferred formats); Match content frame rate; Allow game mode (reduces latency); Format selection (pick HDR formats manually or let apps choose automatically) — [Google Help](https://support.google.com/chromecast/answer/10117046?hl=en)
- Google's fix for oversaturated SDR video is to turn on "Match content" (dynamic range matching) — [Google Help](https://support.google.com/chromecast/answer/10117046?hl=en)
- Match content frame rate arrived on the Chromecast with Google TV (4K) with the Android 12 update in 2022; seamless switching depends on HDMI 2.1 QMS which the Chromecast lacks, so switching is non-seamless, and apps must opt in — [What Hi-Fi](https://www.whathifi.com/news/the-chromecast-with-google-tv-finally-has-frame-rate-matching-for-smoother-video-but-theres-a-catch), [9to5Google](https://9to5google.com/2022/10/20/chromecast-google-tv-frame-rate-switching/)
- HDR formats: Chromecast with Google TV (4K) supports Dolby Vision, HDR10, HDR10+, HLG at up to 4K60; the HD model supports HDR10, HDR10+, HLG at 1080p60; Google TV Streamer supports HDR10, HDR10+, HLG, Dolby Vision at 4K60 with HDMI 2.1 — [Google specifications](https://support.google.com/chromecast/answer/3046409)
- Audio: Chromecast 4K lists Dolby audio pass-through; HD model and Streamer list Dolby Digital, Dolby Digital Plus and Dolby Atmos — [Google specifications](https://support.google.com/chromecast/answer/3046409)
- Surround sound: Display & Sound > Advanced sound settings > Surround sound format selection > Manual > Supported formats (all three devices) — [Google Help](https://support.google.com/chromecast/answer/10110321?hl=en)
- Streamer only: Display & Sound > Audio options > Output format with Automatic (Recommended), Dolby Digital Plus, Dolby Digital, PCM stereo — [Google Help](https://support.google.com/chromecast/answer/10110321?hl=en)
- Spatial audio on the Streamer requires Pixel Buds Pro and compatible apps/content (store listings vary between Pixel Buds Pro and Pro 2) — [Google Store](https://store.google.com/product/google_tv_streamer?hl=en-US)
- Android 12 for TV: refresh rate switching API, certified accuracy for reported display modes/HDR formats/surround formats, 4K UI, background blur — [Android Developers](https://developer.android.com/tv/release/12)
- Android 13 for TV: anticipatory audio route API, user controls for preferred resolution and refresh rate on HDMI source devices — [Android Developers](https://developer.android.com/tv/release/13)
- Android 14 for TV: picture-in-picture only on devices meeting hardware criteria, checked through the PackageManager feature flag — [Android Developers](https://developer.android.com/tv/release/14)
- PiP in Android 14 for TV is described as for non-media apps (camera feeds, video calls), not movies/TV — [AFTVnews](https://www.aftvnews.com/?p=42918)
- Android 14 dynamic soundbar mode supports CEC ARC and system audio control for playback devices, gated by `persist.sys.hdmi.property_arc_support` — [AOSP docs](https://source.android.com/docs/core/audio/soundbar)
- Android 16 for TV: `MediaQualityManager` (picture profile selection), platform Eclipsa Audio (IAMF) codec, playback speed/consistency/efficiency improvements — [Android Developers](https://developer.android.com/tv/release/16)
- An HLG handshake bug giving incorrect display gamma and unwanted screen flickering remained on the Streamer after the June 2026 update — [Android Authority](https://www.androidauthority.com/google-tv-streamer-update-thread-1-4-3676252/)
- Gemini can adjust picture and sound settings by voice (CES 2026 rollout) — [Engadget](https://www.engadget.com/home/home-theater/google-tvs-new-gemini-features-range-from-useful-to-unnecessary-222900001.html)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| Resolution / refresh selection | AOSP `DisplayManager` user-preferred mode (Android 13+) + TvSettings | EASY in UI; HW for mode enumeration (Amlogic HWC/droidlogic) |
| Match content frame rate (Seamless / Non-seamless / Never) | AOSP `Settings.Secure.MATCH_CONTENT_FRAME_RATE` + `Surface.setFrameRate` + HWC | EASY in UI; HW for actual mode switch. Option names here are from AOSP knowledge, not the cited Google page |
| Match dynamic range / HDR format selection | AOSP HDR conversion API (`HdrConversionMode`, Android 13/14) + vendor HWC | HW. On Amlogic the stock behaviour relies on vendor display policy; a Lineage tree may force always-HDR or always-SDR |
| HDR10 / HLG | Vendor decoder + HWC | HW; untested on baseline |
| HDR10+ | Vendor + licensed metadata path | HW; uncertain |
| Dolby Vision | Dolby-licensed vendor blobs (dovi kernel module/libraries) | HW/PROPRIETARY; frequently broken on custom ROMs unless blobs are carried over |
| Widevine L1 / PlayReady (4K, HDR in Netflix etc.) | TEE keybox + vendor DRM HALs; device certification status affects apps (Netflix ESN allow-list) | HW/PROPRIETARY. With an unlocked bootloader expect L3 or app-level blocks; a major practical gap |
| Dolby Digital / DD+ / Atmos (DD+ JOC) passthrough | AOSP audio policy + vendor audio HAL; EDID-driven | HW; TvSettings surround UI is AOSP (Auto / Manual / None) |
| Dolby decode to PCM (when sink lacks DD) | Dolby-licensed vendor decoder (ms12) | PROPRIETARY blobs |
| Eclipsa Audio / IAMF | Android 16 platform codec; ExoPlayer module for older versions | EASY on Android 16 (AOSP software decoder) |
| Spatial audio with Pixel Buds | AOSP Spatializer + Google head-tracking integration; Streamer only | Not applicable to sabrina |
| A/V sync adjustment | Not found as a stock Chromecast setting | n/a |
| HDMI-CEC | AOSP + vendor HAL | HW/EASY |
| Picture-in-picture | AOSP feature flag `FEATURE_PICTURE_IN_PICTURE`; stock sabrina eligibility unknown | BUILD: a ROM can declare the feature, but 2 GB RAM is the reason Google gates it |
| Game mode / ALLM | AOSP `Display.setAutoLowLatencyMode` + HWC | HW |
| MediaQuality framework | Android 16 framework + SoC HAL | Not applicable in practice: needs a vendor HAL and targets TV panels, not dongles |
| Text scaling | AOSP font scale (Android 12+ TV setting) | EASY |

- The settings menus are essentially free on Lineage. The comparison should focus on verifying the hardware paths the baseline lists as untested (HDR, DRM, audio formats), because those, not the UI, decide parity.

### Gaps
- No source found for "36-bit HDR" or eARC as Android TV OS 14/16 platform features; the Android 16 for TV release notes and 9to5Google/FlatpanelsHD previews do not mention either. The only ARC-related AOSP item found is Android 14 dynamic soundbar mode. Treat the "eARC / 36-bit HDR" premise as unconfirmed.
- Exact option names for match frame rate and surround selection on the Chromecast were not in the fetched Google pages.
- No source for an A/V sync (audio delay) setting on Chromecast/Streamer.
- Whether stock sabrina on Android 14 exposes PiP is unconfirmed.
- Bluetooth LE Audio support: no source found; sabrina's Bluetooth 4.2 radio predates LE Audio (5.2), so it is presumably unsupported there, and the Streamer is listed as Bluetooth 5.1.

## 8. System: updates, energy modes, storage, users, parental controls, accessibility, networking

### Takeaway
Stock gets Google-signed OTAs (Chromecast 4K is on Android 14-based firmware; latest listed build has an August 2026 patch), Play Protect/Play system updates through GMS, Android 14 energy modes that trade standby network features for power, and USB-C hub storage support that Google documents but calls unofficial. Most system features are AOSP and present on LineageOS; the real gaps are an OTA channel, certification-dependent services, and the Google-only supervised profiles.

### Cited Findings
- Latest firmware per Google's release notes page (fetched December 2026): Chromecast with Google TV (4K) build UTTA.260813.002, August 2026 security patch; Chromecast with Google TV (HD) build UTTC.250917.004, October 2025 patch; Google TV Streamer build UTTK.260317.003, April 2026 patch — [Google firmware notes](https://support.google.com/chromecast/answer/7124014). Conflict: Android Authority in May 2026 attributed UTTC.250917.004 / October 2025 to a 4K unit — [Android Authority](https://www.androidauthority.com/gemini-chromecast-with-google-tv-3670323/); and a March 2025 report said 4K security updates were slated to end September 2025 — [Android Authority](https://www.androidauthority.com/chromecast-google-tv-android-14-3534925). The per-model build mapping should be re-checked on the Google page before being quoted.
- Chromecast with Google TV moved from Android 12 to Android 14 in March 2025 (UTTC.241218.004, 809 MB; reissued as UTTC.241218.008.H1 after the first rollout was halted) — [9to5Google](https://9to5google.com/2025/03/13/chromecast-google-tv-android-14-update/), [Android Authority](https://www.androidauthority.com/chromecast-with-google-tv-android-14-2-3570485)
- Update path on device: Settings > System > About > System update — [9to5Google](https://9to5google.com/2026/06/09/google-tv-streamer-2026-update/)
- Streamer update cadence: three updates in 2025, first 2026 update on 9 June 2026 (219 MB) — [9to5Google](https://9to5google.com/2026/06/09/google-tv-streamer-2026-update/)
- Android 14 for TV energy modes: Low, Optimized, Increased; aimed at standby power; in standby they may disable software updates, casting, Google Assistant and smart-home features — [AFTVnews](https://www.aftvnews.com/?p=42918), [Android Developers Blog](https://android-developers.googleblog.com/2024/05/android-14-and-compose-on-tv.html). Naming differs in one source ("energy boost mode") — [Gigazine](https://www.gigazine.net/gsc_news/en/20240516-android-tv-14)
- Android 14 for TV performance claims: faster boot, smoother scrolling, cold start more than 4 seconds quicker, about 20% more free storage, focus on low-RAM devices — [AFTVnews](https://www.aftvnews.com/?p=42918)
- Android 14 for TV accessibility: colour correction with four presets, Switch Access, on-screen virtual D-pad, bold text, toggles via remote shortcuts — [AFTVnews](https://www.aftvnews.com/?p=42918)
- Android 13 for TV: low-power standby improvements, global audio description preference, keyboard layout API for external keyboards, better HDMI state handling — [Android Developers](https://developer.android.com/tv/release/13)
- Android 12 for TV: font-size accessibility setting, mic/camera indicators and toggles, device attestation through KeyStore — [Android Developers](https://developer.android.com/tv/release/12)
- OEM Google TV accessibility menus list Captions, High Contrast Text, Text to Speech, Accessibility Shortcut, TalkBack, Switch Access — [TCL support](https://support.tcl.com/us-googletv-common-questions/tcl-google-tv-walkthrough-settings)
- Setup of Chromecast/Streamer and remote can be completed with TalkBack — [Google Help](https://support.google.com/chromecast/answer/10092687?hl=en)
- USB storage: Google documents formatting a USB drive on a powered USB-C hub to expand storage, requiring a hub with power delivery and a charger above 1.5 A / 7.5 W, and says the steps are not intended for general use and not guaranteed — [Google Help](https://support.google.com/chromecast/answer/13988807)
- USB-C hubs on the Chromecast add Ethernet, storage and webcams (community/press reports since 2020); Google TV Streamer also supports external storage over USB-C — [9to5Google 2020](https://9to5google.com/2020/09/30/chromecast-usb-hub-ethernet-google/), [9to5Google 2024](https://9to5google.com/2024/08/07/google-tv-streamer-external-storage/)
- Google publishes a "Free up storage" guide for the Chromecast with Google TV, and a later Google TV update added app hibernation to save storage — [Google Help](https://support.google.com/chromecast/answer/11276506?hl=en-IN), [Chrome Unboxed](https://chromeunboxed.com/google-tv-update-hibernates-your-apps-to-save-storage-space-implements-performance-tricks/)
- Parental controls: kids profiles with app allow-lists, bedtime and screen-time limits — [Google Help](https://support.google.com/chromecast/answer/10070481)
- A "Low power" screen appears when the Chromecast is under-powered (for example from a TV USB port) — [Google Help](https://support.google.com/chromecast/answer/10087405?hl=en)

### Inferences
| Feature | Likely component | Reproducible? |
|---|---|---|
| OTA system updates | Google OTA (GMS update client, A/B `update_engine`) | BUILD: Lineage has its own Updater app + `update_engine`, but needs a hosted update server for a private build; otherwise manual sideload. Baseline has none |
| Play Protect, Play system (Mainline) updates | Play Store/Play services; Mainline modules are Google-signed | Play Protect works with Play Store installed (and may flag the device as uncertified); Google-signed Mainline updates do NOT apply to a self-signed Lineage build, so module patches arrive only by rebuilding |
| Play certification / device registration | Google backend, keyed to stock fingerprint | PROPRIETARY; uncertified devices need manual GSF ID registration and some apps (Netflix, banking, some streaming) refuse or degrade |
| Energy modes (Low/Optimized/Increased) | AOSP TvSettings energy modes + low-power standby policy (Android 13/14) | EASY/HW: the AOSP TV settings code carries the energy-mode UI; effectiveness depends on kernel suspend and Wi-Fi wake support in the device tree. Distinct from the baseline's CPU power-mode switch, which is a performance governor control, not a standby policy |
| Sleep / standby, screen-off timer | AOSP PowerManager + CEC standby | EASY |
| Storage management, app hibernation | AOSP Settings/PermissionController | EASY |
| USB storage, adoptable storage, hubs, Ethernet, keyboards, webcams | AOSP vold + kernel USB host/drivers | HW/EASY: depends on kernel config (USB Ethernet drivers, UVC, exFAT/NTFS) and OTG mode on the single USB-C port |
| Multi-user | AOSP multi-user (disabled by default on low-RAM TV builds) | BUILD: enable in ROM config; costly on 2 GB RAM |
| Restricted profiles | AOSP TV restricted profile (PIN-protected app allow-list) | EASY: AOSP TvSettings feature, nearest substitute for kids profiles |
| Kids profiles, Family Link limits | Google launcher + Play services | PROPRIETARY |
| TalkBack, Switch Access | Android Accessibility Suite (Play Store app, proprietary but installable) | APP. A custom launcher must set content descriptions and focus handling to be TalkBack-usable |
| Text scaling, bold text, high-contrast text, colour correction, captions, audio description preference, accessibility shortcut | AOSP framework + TvSettings | EASY |
| Text-to-speech | Google Speech Services (Play Store) or any TTS engine | APP |
| Bluetooth LE Audio | Needs BT 5.2 controller | Not applicable on sabrina hardware |
| Private DNS | AOSP ConnectivityService (`private_dns_mode`); not exposed in stock TV settings UI as far as known | EASY via `settings put global` or a ROM settings entry |
| VPN | AOSP `VpnService`; VPN apps from Play Store | APP/EASY (Lineage may also offer always-on/lockdown UI) |
| Mic/camera privacy toggles and indicators | AOSP (Android 12+) | EASY |
| Settings visual refresh (Material 3 Expressive, Android 16) | Google's TV settings overlay | Cosmetic; Lineage TvSettings differs |

- The Chromecast with Google TV (4K) on stock is still Android 14-based in December 2026 (build prefix "U"), so the LineageOS 23.2 / Android 16 baseline is two platform versions ahead of stock on the same hardware and already has the Android 16 TV framework items (IAMF codec, CEC reliability work) that stock sabrina lacks. This reading of the build prefix is an inference.
- Security patch currency is a point where a self-built ROM can exceed stock if rebuilt regularly, but only if an update mechanism exists.

### Gaps
- No Google source describes exactly what each energy mode enables/disables, nor confirms the energy-mode menu on the Chromecast with Google TV (4K) specifically.
- No sources retrieved for Play Protect / Play system update behaviour on Google TV, private DNS, VPN, multi-user or restricted profile availability on stock Chromecast firmware; those rows rest on general AOSP knowledge.
- Support end date for sabrina is contradictory across sources (September 2025 end reported in early 2025 versus an August 2026 patch build on Google's page).
- Bluetooth LE Audio on Google TV: no source found.

## 9. New platform features in Android TV OS 12, 13, 14 and 16

### Takeaway
The TV platform releases are thin: 12 brought refresh-rate switching, 4K UI, text scaling and CEC 2.0; 13 (developer-only, never shipped to consumers) brought resolution/refresh user controls, anticipatory audio routing and low-power standby work; 14 brought energy modes, accessibility additions, performance work and gated PiP; 16 brought MediaQualityManager, Eclipsa Audio, CEC reliability and 64-bit kernel optimisation. There was no Android 15 for TV, and no source confirms the "eARC" or "36-bit HDR" items.

### Cited Findings
- Android 12 for TV: refresh rate switching; certified accuracy for display mode/HDR/surround reporting; background blur (`RenderEffect`, WindowManager); 4K UI; font-size accessibility settings; mic/camera indicators and toggles; KeyStore device attestation; HDMI-CEC 2.0; Tuner HAL 1.1 with DTMB; Tuner Service protection model — [Android Developers](https://developer.android.com/tv/release/12)
- Android 13 for TV was a developer release only and was not delivered to consumer devices — [Android Developers](https://developer.android.com/tv/release/13)
- Android 13 for TV: anticipatory audio route; user controls for preferred resolution and refresh rate on HDMI source devices; low-power standby power management; hardware mute switch reflected in privacy controls; updated Assistant mic access controls on the remote; global audio description preference; Keyboard Layouts API; better HDMI state change handling and language selection for HDMI source devices; Tuner HAL 2.0 (twin tuner, ISDB-T multi-layer); interactive TV framework extension to TIF — [Android Developers](https://developer.android.com/tv/release/13)
- Android 14 for TV (official page) highlights only: brings Android 13 improvements to consumer devices, and PiP on select devices meeting hardware criteria — [Android Developers](https://developer.android.com/tv/release/14)
- Android 14 for TV (announcement coverage): three energy modes; colour correction, enhanced text options, improved navigation; snappier performance; developers can stop playback when input is switched or the TV is turned off; in-app ratings prompt on TV; Compose for TV 1.0 beta — [Android Developers Blog](https://android-developers.googleblog.com/2024/05/android-14-and-compose-on-tv.html), [Android Authority](https://www.androidauthority.com/android-14-for-tv-3442689/), [AFTVnews](https://www.aftvnews.com/?p=42918)
- No Android 15 for TV: Google moved Android TV to a two-year platform cadence, so 16 follows 14 — [TechRadar](https://www.techradar.com/televisions/your-google-tv-or-android-tv-may-not-get-an-update-until-android-16-in-2026)
- Android 16 for TV: `MediaQualityManager` for picture profile selection; platform Eclipsa Audio (IAMF) codec; media playback speed/consistency/efficiency improvements; HDMI-CEC reliability; performance optimisations for 64-bit kernels. These are flagged as Android TV hardware only — [Android Developers](https://developer.android.com/tv/release/16)
- Media Quality framework: standardised API for picture-quality and audio-quality adjustments with different parameter sets for states such as HDR; SoC vendors must implement a hardware interface — [Android Developers](https://developer.android.com/training/tv/mqf)
- FlatpanelsHD summarises Android TV 16 as adding Eclipsa Audio and automatic picture mode switching — [FlatpanelsHD](https://www.flatpanelshd.com/news.php?subaction=showfull&id=1747825771)
- Android 16 on Google TV preview: Settings gets Material 3 Expressive touches (rounded section headers, icons in dark circles, new toggles); homescreen and Quick Settings unchanged — [9to5Google](https://9to5google.com/2025/05/20/google-tv-android-16-update-preview/)
- As of mid-2026 Google had not confirmed when Android 16 would reach the Google TV Streamer; the June 2026 Streamer update was still a UTTK (Android 14-series) build, with fixes for HLG gamma, remote stability and flicker expected in an Android TV 16 update "later this year" — [Android Authority](https://www.androidauthority.com/google-tv-streamer-update-thread-1-4-3676252/), [9to5Google](https://9to5google.com/2026/06/09/google-tv-streamer-2026-update/)

### Inferences
- On the baseline (LineageOS 23.2 / Android 16), the AOSP-side items from 12 to 16 are inherited automatically: refresh-rate switching API, 4K UI, text scaling, privacy indicators, CEC 2.0 stack, resolution/refresh preference, anticipatory audio route, audio description preference, keyboard layouts, energy-mode settings, colour correction/bold text, IAMF decoder, CEC reliability changes. Whether each works end-to-end depends on the Amlogic HALs in the device tree.
- `MediaQualityManager` needs an SoC HAL and is aimed at TV panels; it is not a meaningful gap for an HDMI dongle on either stock or custom firmware.
- Tuner HAL and interactive-TV framework items are irrelevant to a tuner-less dongle.
- PiP is the one Android 14 item that is policy-gated rather than code-gated; the ROM builder controls the feature flag.
- Because stock sabrina remained on Android 14 through 2026, "Android 16 for TV" features are relevant to the comparison only as things the custom ROM has that stock does not.

### Gaps
- "eARC" and "36-bit HDR" could not be tied to any Android TV OS release in the sources found. They may originate from device spec sheets or third-party coverage not surfaced here.
- No confirmation found of Android 16 shipping on the Google TV Streamer by December 2026; the latest dated evidence (June 2026) shows it had not.
- The official Android 14 for TV page omits energy modes and accessibility items; those rest on Google's developer blog and press coverage rather than platform documentation.
- The Android 16 QPR-level changes (LineageOS 23.2 corresponds to a later Android 16 QPR) for TV were not researched.
