# Competing streaming devices: features beyond bare Android TV (state as of December 2026)

Reading notes for the report writer:

- "Fetched" means I read the page itself. "Snippet" means the fact comes from a search-result summary of that URL and the page was not opened (two Android Authority pages returned HTTP 403). Treat snippet facts as lower confidence.
- Reproducibility tags used in the Inferences lists are my own technical assessment, not sourced: **[APP]** = an ordinary or privileged app can do it; **[FW]** = framework / settings / SystemUI / audio-policy work in the ROM; **[KV]** = kernel or vendor HAL work on the Amlogic S905D3; **[HW]** = needs hardware the Chromecast with Google TV 4K does not have; **[LIC]** = tied to licensing, certification or a vendor-exclusive binary.
- Device status summary: Shield TV / Shield TV Pro (2019) still on Android 11, latest firmware 9.2.4, scarce at retail but not officially discontinued. Fire TV line is split between Fire OS (Android-based) and Vega OS (Linux, no sideloading). Onn 4K Pro has a 2nd generation (2026). Chromecast with Google TV 4K (the baseline hardware) is the oldest SoC in the comparison and is the only one listed without AV1 hardware decode.

## 1. Nvidia Shield TV / Shield TV Pro: what does Shield Experience add over stock Android TV, and what do owners value?

### Takeaway
Shield's advantage is a long list of small OS-level additions accumulated over many releases (AI upscaling, lossless audio passthrough, NAS mounting with write access, IR/CEC power and volume control, customisable remote button and quick settings, USB DAC resolution matching, night listening mode, auto game mode, beta frame-rate matching) plus two exclusives: the Tegra-based AI upscaler and the ability to host a Plex Media Server. As of 2026 it is still on Android 11 with security patches to January 2026 and no AV1 or HDR10+.

### Cited Findings

Status and platform
- Latest release is SHIELD Experience 9.2.4; "Security patches are updated to Jan 2026"; it adds no features, only fixes (Disney+ playback, Xbox remote connection after sleep). — [NVIDIA release notes, fetched](https://www.nvidia.com/en-us/shield/software-update/)
- Both 2019 models are listed as Android TV on Android 11; Shield TV (tube) is Tegra X1+, 2 GB RAM, 8 GB + microSD, gigabit Ethernet, no USB; Shield TV Pro is Tegra X1+, 3 GB RAM, 16 GB, gigabit Ethernet, USB-A 3.0. Both: Dolby Vision yes, HDR10+ no, AV1 no. — [AFTVnews comparison table, 19 May 2025, fetched](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- BGR (2026) says the Pro is out of stock at most retailers but has not been officially discontinued, is limited to HDMI 2.0b, lacks HDR10+, and is priced $200 or more. — [BGR, snippet](https://www.bgr.com/2260284/is-nvidia-shield-worth-buying-2026/)
- The 9.2 update (February 2025) removed the Shield from Google Home, requiring manual re-adding. — [9to5Google, snippet](https://9to5google.com/2025/02/05/nvidia-shield-tv-9-2-update-changelog/)

Video
- "AI-enhanced upscaling for up to 4K 60 FPS" (Pro product page); 60 FPS AI upscaling arrived on the 2019 Pro in 8.2. — [NVIDIA Shield TV Pro page, fetched](https://www.nvidia.com/en-us/shield/shield-tv-pro/); [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- "Dolby Vision HDR and HDR10". — [NVIDIA Shield TV Pro page](https://www.nvidia.com/en-us/shield/shield-tv-pro/)
- Match Frame Rate (beta) added/improved in 9.2; 720p refresh-rate switching added in 8.0; colour space matching option added in 8.0; HDR-to-SDR conversion for local video added in 8.2. — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Automatic Game Mode (switches TV to low-latency mode, needs ALLM) added in 9.1. — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- 9.2 added the "ability to clear the HDMI 1.4 flag via factory reset" and a "security enhancement for 4K DRM playback". — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)

Audio
- "Dolby TrueHD (pass-through)", "DTS-HD (pass-through)", "DTS-X surround sound (pass-through) over HDMI", plus Dolby Digital / Digital Plus / Atmos. — [NVIDIA Shield TV Pro page](https://www.nvidia.com/en-us/shield/shield-tv-pro/)
- AURO-3D immersive audio over HDMI added in 9.2. — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/); [Neowin](https://www.neowin.net/news/the-latest-nvidia-shield-experience-upgrade-92-brings-auro-3d-support-for-shield-tvs/)
- Night Listening Mode (evens out loud and quiet audio) and PCM level matching to Dolby reference levels added in 9.1. — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- USB DAC support: Sanskrit DAC (8.1.1), content audio resolution matching (9.0), "match audio content resolution with USB DAC" (9.2). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Bluetooth audio: aptX headset support (9.0), LDAC restored (8.2), option to auto-disconnect Bluetooth devices on sleep (9.0), "Disconnect Bluetooth accessories" quick setting (8.0), Bluetooth headset dynamic range improvement (8.0). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Option to disable volume lowering when "OK Google" is detected (8.2). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)

Storage, network, server
- SMBv3 for network mounts (7.2 / 8.2), "ability for apps to get write access to NAS" (8.2), Channels DVR can record to NAS (8.1.1), sleep idle USB drives (7.2), option to turn off USB power on sleep (8.0). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Storage is "Expandable using USB flash or hard drives"; Pro has two USB 3.0 Type-A ports per NVIDIA (AFTVnews table lists one). — [NVIDIA Shield TV Pro page](https://www.nvidia.com/en-us/shield/shield-tv-pro/); conflicting count in [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Plex Server support is listed for Shield TV Pro only in the AFTVnews chart; BGR calls the Pro the only streaming device that can natively host a Plex server. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/); [BGR, snippet](https://www.bgr.com/2260284/is-nvidia-shield-worth-buying-2026/)
- Network conveniences: restart Wi-Fi from Settings (7.2.3), Ethernet link speed display (7.2), choose 2.4 or 5 GHz when SSID is shared (8.0). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)

Remote, control, UI
- 2019 remote: "Motion-activated backlit buttons", "Remote locator for finding a lost remote", "IR blaster for control of volume and power on TVs, soundbars, or receivers". — [NVIDIA Shield TV Pro page](https://www.nvidia.com/en-us/shield/shield-tv-pro/)
- Customisable menu button with single, double-tap and long-press actions (8.0.2 / 8.2). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Remote finder is a physical button on the Shield TV tube but via the mobile app on the Pro. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Customisable Quick Settings (7.2), "Restart" and "Power off" in Quick Settings (7.1). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- IR power control options (8.0), soundbar power control via IR (7.2), improved HDMI-CEC power controls (7.2.3), improved IR volume with Denon receivers (8.2.2), Alexa control of TV/AVR volume over CEC (7.2), Control4 home-automation support (8.2.2). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Remote wake options (which buttons wake the device) and controller wake via logo button (9.1). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- SHIELD TV mobile app with virtual mouse and keyboard (7.1). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Auto-upgrade option (7.2), energy saver setting (9.0), microphone-in-use notification (9.1). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- Accessibility (9.2.2): pairing alert sound, Bounce Keys, Accessibility Key Repeat, accessibility timeout menu, TalkBack TTS in 23 European languages. — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)

Gaming
- GeForce NOW "4K HDR cloud gaming service"; RTX 3080 tier with 4K HDR and 7.1 (9.0); keyboard and mouse support (7.1); DualSense, Xbox Series X/S, Xbox Elite 2 controller pairing (8.1.1 / 8.2.2). — [NVIDIA Shield TV Pro page](https://www.nvidia.com/en-us/shield/shield-tv-pro/); [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)
- HDHomeRun premium/encrypted channel support (7.1). — [NVIDIA release notes](https://www.nvidia.com/en-us/shield/software-update/)

What owners/reviewers value
- BGR's 2026 verdict: still worth buying if hosting a local content archive (Plex server) is a top priority; AI-assisted 4K upscaling is the other headline. — [BGR, snippet](https://www.bgr.com/2260284/is-nvidia-shield-worth-buying-2026/)
- A 2026 home-theater roundup calls the Shield TV Pro the champion for enthusiasts, citing Plex server support, AI upscaling and DTS-X / Atmos pass-through. Affiliate-style source, low weight. — [theatercalc, snippet](https://theatercalc.com/guides/best-streaming-devices-home-theater)

### Inferences
Reproducibility on the S905D3 build (my assessment, unsourced):
- AI upscaling: **[HW]/[LIC]**. Shield's upscaler is a Tegra GPU neural network in Nvidia's proprietary stack. Amlogic has its own vendor "AI-SR" on newer SoCs (see Onn 4K Plus below) but that lives in closed vendor blobs; not realistic on a LineageOS S905D3 tree.
- Lossless passthrough (TrueHD, DTS-HD MA, Atmos, DTS:X): **[KV]** for the audio HAL to advertise and pass IEC 61937 HBR bitstreams over HDMI, **[APP]** for the player (Kodi, etc.) to use it. No licence is needed for passthrough itself (decode is in the AVR), so this is the most valuable "Shield feature" that is in principle reproducible; depends entirely on the sabrina audio HAL.
- Dolby Vision: **[LIC]/[KV]**. Requires Dolby's vendor blobs; the stock Chromecast has them, so it is a blob-extraction question, not something that can be written.
- Match frame rate: **[FW]**. AOSP has had a "Match content frame rate" TV setting since Android 12 and the app-side Surface.setFrameRate API; needs the HWC/display HAL to expose modes correctly **[KV]**.
- Night listening mode / dynamic range compression: **[FW]** as a global audio effect on decoded PCM; cannot affect passthrough bitstreams.
- NAS mounting: **[APP]** for per-app SMB (Kodi, file managers, DocumentsProvider); system-wide mount with app write access as on Shield is **[FW]+[KV]** (CIFS in kernel plus a mount service / storage volume integration).
- Adoptable/expandable USB storage: **[FW]** (AOSP feature and config), but the baseline's single USB-C port also carries power, so it needs a powered hub **[HW]** constraint.
- Plex Media Server: **[LIC]**. The Android PMS build is distributed for Shield only; the practical substitute on a 2 GB device is a client, or a different lightweight server app.
- Customisable remote button, quick-settings panel, restart/power-off shortcuts, restart Wi-Fi, link speed display, auto-disconnect Bluetooth on sleep, wake-button selection: **[FW]/[APP]**, all straightforward for a custom launcher plus a small privileged app. The baseline launcher already has a settings shortcut menu and power mode switch, so this is the cheapest gap to close.
- Backlit remote, remote locator buzzer: **[HW]** (remote hardware). IR blaster on remote: **[HW]**; the Chromecast voice remote has its own IR for TV volume/power, configured over Bluetooth by the stock Google TV setup, so preserving that configuration UI is a **[FW]/[LIC]** question (Google's remote service is proprietary).
- HDMI-CEC power/volume control options: **[FW]** (AOSP HdmiControlService settings) on top of a working CEC HAL **[KV]**.
- USB DAC sample-rate matching: **[FW]/[KV]** (USB audio HAL configuration).
- Auto game mode (ALLM): **[KV]** HDMI driver support plus **[FW]** (Android game-mode APIs exist since Android 11).
- GeForce NOW: **[APP]** from the Play Store on certified devices; on an uncertified build it may refuse or be limited, and the S905D3 decoder limits (no AV1) cap stream quality **[HW]**.
- Accessibility items (Bounce Keys, key repeat): **[FW]**; recent AOSP has bounce keys natively.

### Gaps
- No r/ShieldAndroidTV or AVS Forum thread was retrieved, so "what owners value most" rests on two review-site snippets rather than forum evidence.
- I did not verify whether any Shield firmware after 9.2.4 shipped between February and December 2026, nor any 2026 statement from Nvidia about new hardware or end of support.
- NVIDIA's pages do not use the term "adoptable storage"; whether current firmware still offers "use as device storage" vs removable only was not confirmed.
- GameStream / Moonlight status on current firmware was not checked.
- The release-notes fetch was truncated before version 7.0 and earlier.

## 2. Amazon Fire TV (Fire OS and Vega OS)

### Takeaway
Fire TV's distinguishing features are mostly services and audio/accessibility software: Alexa (now Alexa+, free on Fire TV in the US), Ambient Experience, smart-home camera picture-in-picture, Dialogue Boost, Dual Audio for hearing aids, AV sync tuning and frame-rate matching. The 2025-2026 sticks have moved to Linux-based Vega OS, which blocks sideloading and shipped missing several of these features, so "Fire TV" no longer describes one feature set.

### Cited Findings

Platform split (as of October 2026)
- Vega OS models: Fire TV Stick 4K Select (2025), 2nd-gen Fire TV Stick HD (2026), 3rd-gen Fire TV Stick 4K (2026). Fire OS models: 1st-gen Stick HD (2024), Stick 4K Plus, Stick 4K Max, Cube, and smart TVs with Fire TV built in. — [AFTVnews, 5 Oct 2026, fetched](https://www.aftvnews.com/these-are-the-fire-tvs-that-dont-support-sideloading-or-downloader-due-to-vega-os/)
- Vega OS debuted in 2025, is Linux-based, does not use Android, and does not support sideloading or the Downloader app; Amazon has not migrated any existing Fire TV to Vega. — [AFTVnews](https://www.aftvnews.com/these-are-the-fire-tvs-that-dont-support-sideloading-or-downloader-due-to-vega-os/)
- Amazon's developer site: "Starting with Fire TV Stick 4K Select, all future Fire TV Sticks will run on Vega." A developer mode allowing sideloading from a computer exists; Heise reports regular users are not meant to sideload on Vega. — [Digital Trends, snippet](https://www.digitaltrends.com/home/amazons-new-fire-sticks-are-turning-sideloading-into-a-thing-of-the-past/); [Heise, snippet](https://heise.de/-11263192)
- AFTVnews comparison chart: remote-button remapping and custom home screens are "Blocked" on Fire TV devices and "Supported" on all Google TV / Android TV devices. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Hardware (May 2025 chart): Fire TV Stick 4K 2nd-gen MT8696D, 2 GB / 8 GB, Wi-Fi 6, Fire OS 8 (Android 11); Stick 4K Max 2nd-gen MT8696T, 2 GB / 16 GB, Wi-Fi 6E; Cube 3rd-gen Amlogic POP1-G, 2 GB / 16 GB, Wi-Fi 6E, 10/100 Ethernet, USB-A 2.0, Fire OS 7 (Android 9), hands-free voice, "Super" upscaling. All three: Dolby Vision, HDR10+, AV1. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)

Features removed or missing on Vega (Fire TV Stick 4K Select at launch)
- No Dolby Vision (HDR10 and HDR10+ only); USB drives not supported correctly; no cache-clearing button or auto-offload settings; Dialogue Boost and volume leveling options missing; some live-channel sources (Plex, Fire TV News) and guide category filters missing; about 30% of top featured apps missing versus Android-based Fire TVs. — [AFTVnews "20 missing or worse features", snippet](https://www.aftvnews.com/20-missing-or-worse-features-on-the-fire-tv-stick-4k-select/)
- The Vega Plex app lacks advanced options for audio passthrough, refresh-rate switching and resolution switching. — [AFTVnews, snippet](https://www.aftvnews.com/tag/amazon-fire-tv-stick-4k-select/)
- VPNs were missing at launch; NordVPN and IPVanish were later added as the only two. — [Android Authority, snippet](https://www.androidauthority.com/fire-tv-stick-4k-select-vpn-support-3620982/)
- Luna cloud gaming was later added to the Vega-based 4K Select. — [AFTVnews tag page, snippet](https://www.aftvnews.com/tag/amazon-fire-tv-stick-4k-select/)

Voice and assistant
- Alexa+ became free on eligible US Fire TV devices in August 2026 with no Prime requirement, covering current-generation sticks, the Cube and Amazon Ember smart TVs; Routines, Ring-moment search and advanced home automation remain paywalled. — [TechCrunch, 19 Aug 2026, snippet](https://techcrunch.com/2026/08/19/amazon-makes-its-ai-powered-alexa-free-on-fire-tv-no-prime-required/); [About Amazon, snippet](https://www.aboutamazon.com/news/devices/alexa-plus-fire-tv-free-ai)
- Alexa+ can jump to a specific movie scene by description; further hub and mobile-app updates (sharing an article link from the phone to the Fire TV) were announced for November 2026 on the 4K Max 2nd-gen, Cube, Ember TVs and partner TVs, expanding to the new Stick 4K later. — [Tom's Guide, snippet](https://www.tomsguide.com/entertainment/streaming-devices/fire-tv-devices-just-got-a-major-alexa-upgrade-that-lets-you-jump-to-your-favorite-movie-scene-heres-how-it-works); [About Amazon, 30 Sep 2026, snippet](https://www.aboutamazon.com/news/devices/alexa-plus-fire-tv-hub-mobile-app-updates?pubDate=20260930)
- Hands-free (far-field) voice is listed only for the Fire TV Cube among Fire TV streamers. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- A redesigned Fire TV UI began rolling out in February 2026 to current sticks and Ember TVs. — [About Amazon, snippet](https://aboutamazon.com/news/devices/new-fire-tv-upgrades-features-2026)

Picture and audio settings
- "Match Original Frame Rate" under Settings > Display & Sounds > Display; requires resolution set to Auto; shows "Adjusting Video Frame Rate…" briefly on switch. — [AFTVnews](https://www.aftvnews.com/?p=30046)
- AV Sync Tuning slider under Settings > Display & Sounds > Audio (not on all Fire TV smart TVs). — [Amazon help mirror, snippet](https://digprjsurvey.amazon.com/csad/help/node/GRZKUFGWX49Z6SWC)
- Dialogue Boost: on-device, real-time ML speech enhancement that lifts dialogue and lowers music/effects, with levels reported as Low / Medium / High (and Enhanced / Heightened on some builds); found under Display & Audio or Accessibility depending on version. — [BGR, snippet](https://bgr.com/2083405/amazon-fire-tv-stick-dialogue-boost); [Engadget, snippet](https://engadget.com/2299191/amazon-fire-tv-stick-setting-better-audio)
- Dual Audio: streams to paired hearing aids while the TV speakers keep playing; Fire TV supports the ASHA (Audio Streaming for Hearing Aids) protocol with Starkey, Widex and Cochlear devices; introduced on Fire TV Omni Mini-LED TVs. — [HearingTracker, snippet](https://www.hearingtracker.com/news/new-accessibility-features-for-fire-tv)
- An Audio and Video Diagnostics tool reports the TV's maximum resolution, refresh rate, HDR and Dolby Vision support. — [Amazon help mirror, snippet](https://digprjsurvey.amazon.co.uk/csad/help/node/G8GNX2B27JG726AH)

Ambient and smart home
- Ambient Experience now includes Interactive Art that responds to movement in front of the set (TV models with presence sensing); enabled in the Ambient Experience menu or by Alexa. — [TechRadar, snippet](https://www.techradar.com/televisions/amazons-best-tv-just-got-some-nice-free-upgrades); [T3, snippet](https://www.t3.com/tech/tvs/new-features-come-to-fire-tv-and-they-wont-cost-you-a-penny)
- Camera picture-in-picture: "Alexa, show the front door" opens a small live-feed window over current content; a Ring doorbell press can pop it up automatically. Available on select models only (Cube, Stick 4K Max, Omni and 4-Series TVs). — [Amazon help mirror, snippet](https://digprjsurvey.amazon.com/csad/help/node/GGYQT3KDXDRY6ZYL); [AFTVnews](https://www.aftvnews.com/?p=35532); [SlashGear, snippet](https://www.slashgear.com/1519559/how-to-set-up-picture-in-picture-on-amazon-fire-tv-devices)
- Smart Home Dashboard is available on Fire TV (except 1st-gen Fire Stick) and can be opened by voice; Ring Live View from the dashboard is US/Canada only. — [Ring support, snippet](https://ring.com/support/articles/k9l04/Viewing-Your-Cameras-on-Fire-TV-with-Alexa)

### Inferences
Reproducibility (my assessment, unsourced):
- Alexa / Alexa+ and Fire TV Channels, Luna on Fire OS, Smart Home Dashboard as built: **[LIC]** Amazon services. A Home Assistant or Google Home dashboard tile in the custom launcher is **[APP]**.
- Hands-free voice: **[HW]** (far-field mic array in the box). The baseline has a mic only in the remote.
- Ambient Experience (art, widgets, clock/weather on idle): **[APP]** via an Android DreamService screensaver; the baseline launcher already has rotating wallpaper, clock and weather, so a "dream" version is a small step. Motion-reactive art is **[HW]**.
- Match Original Frame Rate: **[FW]/[KV]** as for Shield.
- "Adaptive" dynamic range (output SDR for SDR content, HDR only for HDR content): **[FW]/[KV]**; depends on the Amlogic HWC/display HAL honouring per-content HDR mode rather than forcing always-HDR or always-DV.
- AV sync tuning (global and Bluetooth-specific audio delay): **[FW]** (audio HAL / AudioFlinger output delay) or per-player **[APP]** (Kodi and similar already have an offset).
- Dialogue Boost: **[FW]** as a system audio effect (speech-band EQ/compression is easy; ML source separation on a 2 GB S905D3 is questionable) and only for PCM, not passthrough.
- Volume leveling: **[FW]** via an AOSP DynamicsProcessing/loudness effect on the output mix.
- Dual Audio / ASHA hearing-aid streaming: ASHA exists in the AOSP Bluetooth stack; simultaneous HDMI + Bluetooth output is **[FW]** audio-policy work (multi-device routing) and needs the Wi-Fi/BT combo chip to support LE connection-oriented channels **[HW]** check.
- Camera picture-in-picture overlay: **[APP]** (a privileged overlay app showing an RTSP/WebRTC stream, triggered by a webhook), independent of Amazon.
- Profiles: **[FW]/[APP]**; Android multi-user exists but is heavy on 2 GB / 8 GB; launcher-level profiles (per-profile app rows) are cheaper.
- Data monitoring (per-app usage, cap alerts, video-quality limit): **[APP]** with privileged access to NetworkStatsManager; quality limiting is not controllable from outside the streaming apps.
- Find my remote: **[HW]** on the remote. An **[APP]** alternative is a phone remote app / Bluetooth RSSI proximity hint.
- Useful contrast for the report: Vega shows what is lost without Android (sideloading, USB storage, cache controls, player options); a custom AOSP build retains all of those by default.

### Gaps
- Not confirmed from a source in this session: a Fire TV "Dynamic Range: Adaptive" setting, a Bluetooth-specific sync slider distinct from AV Sync Tuning, user-profile behaviour, the "Data Monitoring" settings page, Xbox cloud gaming app availability per model, and "Fire TV Channels" details. These exist to my knowledge on Fire OS devices but I found no retrievable page; treat as unverified.
- "Find my remote" on Fire TV: no source found for a remote-finder feature on stick remotes; the May 2025 AFTVnews chart lists none for the Stick 4K, 4K Max or Cube. The 3rd-gen Stick 4K (2026) is described as having "an all-new remote" but I did not retrieve its feature list.
- Which of the "20 missing features" on Vega have since been restored (beyond VPN and Luna) is unknown; the full list was not retrieved.
- RAM/storage of the Vega sticks was not retrieved. The Android Authority Vega explainer returned HTTP 403.
- The Amazon help links are served from a mirror host (digprjsurvey.amazon.com); content matched Amazon help titles but I did not open them.

## 3. Walmart Onn 4K / 4K Plus / 4K Pro (and Google TV Streamer as the Google TV reference)

### Takeaway
The Onn boxes are essentially stock Google TV; their differentiators are hardware (far-field mics and speaker, remote-finder button, backlit remote, Ethernet, USB 3.0 on the 1st-gen Pro, Wi-Fi 6, newer S905X5M SoC with AV1) plus one notable software extra, an unofficial Amlogic "AI" upscaling toggle on the 4K Plus. Software features on Google TV now arrive through app updates (Gemini, home panel) rather than OS releases, which a non-certified ROM without the Google TV launcher will not get.

### Cited Findings
- Onn 4K Pro 1st-gen (May 2024, $49.88): Amlogic S905X4, 3 GB / 32 GB, Wi-Fi 6, 10/100 Ethernet built in, one USB-A 3.0, Dolby Vision, HDR10+, AV1, Google TV on Android 12 (as charted May 2025), backlit remote, physical remote-finder button, Star and Free TV buttons, hands-free voice. — [AFTVnews table, fetched](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Onn 4K Plus (May 2025, $29.88): Amlogic S905X5M, 2 GB / 16 GB, Wi-Fi 6, external Ethernet optional, one USB-C 2.0, Dolby Vision, HDR10+, AV1, Google TV on Android 14, remote not backlit, no finder, no hands-free; Star and Free TV buttons. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Onn 4K (2023, $19.88): Amlogic S905Y4, 2 GB / 8 GB, Wi-Fi 5, no Dolby Vision, HDR10+ and AV1 yes, Android 12. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- The baseline hardware in the same chart: Chromecast 4K (2020) Amlogic S905X3-class, 2 GB / 8 GB, Wi-Fi 5, one USB-C 2.0, external Ethernet optional, Dolby Vision yes, HDR10+ yes, **AV1 no**, no backlight / finder / hands-free. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- The Onn 4K Plus has an "unofficial" AI upscaling feature with three intensity levels; the 1st-gen Pro is listed as "Standard" upscaling. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Remote remapping and custom home screens (launchers) are "Supported" on every Google TV / Android TV device in the chart, including all Onn models. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Onn 4K Pro 2nd-gen ("Onn 4K Pro 2", reaching stores April 2026): same S905X5M SoC as the 4K Plus, about 50% faster than the 1st-gen Pro, about 25% faster than the Google TV Streamer and about 12% faster than the Fire TV Stick 4K Max in CPU tests; "just below" the Shield models. — [AFTVnews, 15 Apr 2026, fetched](https://www.aftvnews.com/?p=46338)
- Android Authority's 2026 review of the 2nd-gen Pro lists Dolby Vision/Atmos, Wi-Fi 6, 32 GB storage, a lost-remote finder and hands-free Gemini as positives, and limited Ethernet port speed as a negative; another roundup lists it at $59.98. — [Android Authority, snippet (page returned 403)](https://androidauthority.com/onn-4k-pro-2026-review-3677202); [theatercalc, snippet](https://theatercalc.com/guides/best-streaming-devices-home-theater)
- Reader comments (unverified) say the 2nd-gen Pro dropped to USB 2.0 with 100 Mbps LAN. — [AFTVnews comments](https://www.aftvnews.com/?p=46338)
- The 1st-gen Pro's remote finder: press the button on the box and the remote chimes (for 30 seconds or until a button is pressed); the box has a mic and speaker for hands-free use. — [Android Authority 1st-gen review, snippet](https://www.androidauthority.com/onn-4k-pro-review-3445267/)
- Google TV Streamer (2024, $99.99): MediaTek MT8696, 4 GB / 32 GB, Wi-Fi 5, gigabit Ethernet, USB-C 2.0, Dolby Vision, HDR10+, AV1, Android 14, physical remote-finder button, no hands-free, non-backlit remote. — [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Gemini replaced Google Assistant on the Google TV Streamer from November 2025 (mic button; 18+, select countries); devices generally need Android TV OS 14 or later for Gemini. — [Google blog, snippet](https://blog.google/products/google-nest/google-tv-streamer-gemini-tv-now-available/); [Android Central, snippet](https://www.androidcentral.com/apps-software/android-os/gemini-set-to-transform-your-google-tv)
- Google TV has a home panel acting as a control centre for lights, thermostats and cameras. — [TechCrunch, snippet](https://techcrunch.com/2025/11/10/google-brings-gemini-to-the-google-tv-streamer)
- The first Streamer system update of 2026 (June) contained only bug fixes; new Google TV features are not tied to system releases and arrive via app updates. — [9to5Google, 9 Jun 2026, snippet](https://9to5google.com/2026/06/09/google-tv-streamer-2026-update/)

### Inferences
Reproducibility (my assessment, unsourced):
- Hands-free Assistant/Gemini: **[HW]** (far-field mics + speaker) and **[LIC]** (Google's assistant stack on certified builds).
- Find-my-remote: **[HW]** (button on box, buzzer in remote). Backlit remote: **[HW]**.
- Ethernet: available on the baseline only through a USB-C hub or the powered Ethernet adapter, so **[HW]** accessory plus **[KV]** USB-Ethernet drivers in the kernel. USB 3.0 and Wi-Fi 6: **[HW]**.
- 3 GB RAM / 32 GB storage: **[HW]**; the mitigation is software frugality (zram, low-RAM flags, lean launcher), which the minimal launcher already helps.
- AV1 hardware decode: **[HW]**. The baseline SoC is the only one in the chart without it, which matters increasingly for YouTube/Netflix efficiency; software AV1 decode at 4K is not viable on this CPU.
- AI upscaling on the 4K Plus: **[KV]/[LIC]**, an Amlogic vendor feature on a newer SoC.
- Customisable Star button / remapping: **[FW]** (key layout + a remap setting); already "supported" platform-wide.
- Gemini, home panel, Google TV recommendations, Free TV channels: **[LIC]**, delivered by Google's proprietary launcher and services, absent by design on the baseline.
- Net: almost everything that distinguishes the Onn line from the baseline is hardware or Google-proprietary; the Onn boxes do not add much reproducible software.

### Gaps
- The Android / Google TV version and exact port specs of the 2nd-gen Onn 4K Pro were not confirmed (review page blocked; AFTVnews article gives benchmarks only). Whether the 1st-gen Pro was ever updated from Android 12 to 14 was not confirmed.
- No source retrieved for Onn-specific software settings on Google TV 14 (e.g. picture-in-picture, text scaling, energy modes, frame-rate matching behaviour); the "what software features does it ship with" question is answered only as "stock Google TV plus unofficial AI upscaling".
- Xiaomi TV Box S: only the manufacturer page for the 3rd Gen was retrieved. Xiaomi claims 4K, Dolby Vision, HDR10+, Dolby Atmos and DTS:X, 2 GB / 32 GB, quad-core up to 2.5 GHz on a 6 nm platform, Wi-Fi 6, Bluetooth 5.2, HDMI 2.1, USB 2.0, Google TV, and CPU +25% / GPU +130% over the 2nd Gen (internal lab figures). — [mi.com](https://www.mi.com/global/product/xiaomi-tv-box-s-3rd-gen/). No independent review, no 2nd-gen data and no information on passthrough or frame-rate switching behaviour was retrieved. All its listed advantages over the baseline are **[HW]** (SoC, Wi-Fi 6, storage) or **[LIC]** (DTS:X decode).

## 4. Enthusiast boxes: Homatics Box R 4K Plus / Dune HD, Ugoos AM6B+, CoreELEC

### Takeaway
The enthusiast niche is defined by local-file playback fidelity: Dolby Vision profile 7 with the full enhancement layer (FEL), lossless HD audio passthrough and correct automatic frame-rate switching, delivered mainly by CoreELEC on Dolby-licensed Amlogic SoCs rather than by the vendors' Android firmware. Forum consensus: Ugoos AM6B+ is the best CoreELEC-only box; Homatics Box R 4K Plus is the compromise that also runs certified streaming apps.

### Cited Findings
- CoreELEC forum, November 2024: "any DV-licensed Amlogic device running CE-NG can play FEL", including S922X/Z, S905X2, S905Y2, **S905X3** and S905X4; S905X4 boxes add AV1 hardware decode. — [CoreELEC forum, page 18, fetched](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025-and-2026/52405?page=18)
- The Homatics Box R 4K Plus is described as a popular Dolby-Vision-licensed S905X4 device that must run the 4.9 (NG) kernel; a separate comment says FEL works with CE-NG but not CE-NE. — [CoreELEC forum, fetched](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025-and-2026/52405?page=18); [CoreELEC forum, snippet](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025/52405)
- FEL on newer chips (Ugoos AM8 / S928X-J) is blocked; a CoreELEC developer says the decision rests with Dolby Laboratories, not Amlogic. Minix's Android firmware for S928X-J plays FEL content "as HDR". — [CoreELEC forum, fetched](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025-and-2026/52405?page=18)
- Proper FEL passthrough in CoreELEC depends on a recent proprietary dovi.ko kernel module. — [CoreELEC forum, fetched](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025-and-2026/52405?page=18)
- Forum users on FEL value: it matters visibly for some titles and not others; some want it regardless. — [CoreELEC forum, fetched](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025-and-2026/52405?page=18)
- Ugoos AM6B+ (S922X-J): described by users as probably the only currently sold device that plays FEL, the best box to run only CoreELEC; lacks certified streaming apps (e.g. Netflix) and runs an older Android. CoreELEC decodes FEL correctly where the stock Ugoos firmware did not. — [CoreELEC forum, snippet](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025/52405); [Bilibili review, snippet, machine-translated](https://www.bilibili.com/read/cv39172245)
- Homatics Box R 4K Plus: called "the only box that can be used with CoreELEC for DV, HD audio passthrough and correct AFR" in an earlier thread, and the best overall device if you want both premium Android apps and CoreELEC. FEL status is disputed across posts (some say P7 FEL plays without the enhancement layer on some builds). — [CoreELEC Homatics thread, snippet](https://discourse.coreelec.org/t/homatics-box-r-4k-plus/19596?page=23); [CoreELEC forum, snippet](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025/52405)
- Homatics hardware: Amlogic S905X4-K, Mali-G31 MP2, 4 GB / 32 GB, AV1 and H.265; manufacturer states 4K60 over HDMI 2.1 with HDCP 2.2; Android settings include "Match Content Dynamic Range". — [Heise price listing, snippet](https://preisvergleich.heise.de/homatics-box-r-4k-plus-box-r-4k-plus-big-b-a3394205.html?va=b); [Homatics blog, snippet](https://www.homatics.com/blogs/smart-home-guides/box-r-4k-plus-by-homatics-the-ultimate-entertainment-hub-for-your-home); [CoreELEC Homatics thread, snippet](https://discourse.coreelec.org/t/homatics-box-r-4k-plus/19596?page=164)
- Dune HD's version: Netflix-certified; updates come as frequent Dune HD media-center app updates (switchable between versions) plus infrequent firmware updates that must pass Google/Netflix certification; firmware cannot be downgraded; an Android 14 firmware update page exists. — [Dune HD firmware page, fetched](https://dune-hd.com/firmware/homatics)
- Firmware reliability is the main complaint about Homatics: reports of upgrades breaking 4K/HDR playback and dropped frames in 4K Dolby Vision. — [CoreELEC Homatics thread, snippet](https://discourse.coreelec.org/t/homatics-box-r-4k-plus/19596?page=137); [Plex forum, snippet](https://forums.plex.tv/t/anyone-have-the-dune-hd-homatics-box-r/885387)
- Stiftung Warentest rated the Homatics Box R 4K Plus "sehr gut (1,5)". — [test.de, snippet](https://www.test.de/tv-box-streaming-stick-vergleich-5114866-detail/IT24969-2!IT24969-0017-00/)
- Minix U22X-J (S922X-J) has an unencrypted bootloader, which lets users control USB port power at shutdown; Minix firmware notes list auto refresh-rate switching and Kodi native passthrough as done. — [CoreELEC forum, fetched](https://discourse.coreelec.org/t/best-device-for-coreelec-in-2025-and-2026/52405?page=18)

### Inferences
Reproducibility (my assessment, unsourced):
- The baseline's SoC family (S905X3/S905D3, Dolby-licensed in the Chromecast) is on the forum's list of chips that can play FEL under CoreELEC-NG. That makes DV profile 7 FEL, HD-audio passthrough and AFR technically plausible on this hardware **under CoreELEC's 4.9 vendor kernel with Dolby's dovi.ko**, i.e. **[KV]+[LIC]**; it is not something an Android 16 LineageOS tree gets from AOSP. Whether CoreELEC boots on this specific locked-bootloader dongle was not established.
- Within Android, the reproducible parts are: auto frame-rate switching **[FW]/[KV]**, auto resolution switching **[KV]** (HWC mode list) with a player that requests it **[APP]**, HD audio passthrough **[KV]** (audio HAL), HDR10/HLG signalling **[KV]**, HDR10+ **[KV]/[LIC]** (vendor metadata path), deinterlacing **[KV]** (Amlogic DI driver) or software in Kodi/mpv **[APP]** at SD/HD resolutions.
- "DV VS10"-style processing (mapping all content into DV, or DV to HDR10/SDR for non-DV displays): **[LIC]** Dolby vendor engine. Player-led tone-mapping of HDR to SDR in software **[APP]** is too heavy for 4K on this GPU.
- AV1: **[HW]** absent on the baseline. VVC (H.266): no evidence any device in this class decodes it in hardware.
- For a 2 GB local-playback device, the cheapest route to "enthusiast" behaviour is shipping/recommending Kodi (or similar) and making sure the HALs expose passthrough formats and display modes correctly, rather than building features into the ROM.

### Gaps
- No source retrieved for: VVC support, DV VS10 on Dune/Homatics firmware, the specific lossless formats passed by the Homatics Android firmware, deinterlacing quality, or Dune HD media-center features (Blu-ray menus, ISO, NFS). These are commonly discussed but unverified here.
- Forum posts read in full were from November 2024; later (2025-2026) posts in the same thread were only seen as snippets. FEL support changes between CoreELEC builds.
- Whether CoreELEC or its DV module supports the Chromecast with Google TV 4K hardware was not researched.

## 5. Apple TV 4K and Roku (reference only): praised features Android TV builds lack

### Takeaway
Apple TV's praised extras are audio comfort features (Enhance Dialogue, Reduce Loud Sounds), phone-assisted calibration (colour balance, wireless audio sync), reliable match-content settings, aerial screen savers and profile handling; Roku's are private listening through the phone app, Bluetooth Headphone Mode, a remote finder, a sleep timer shortcut and Backdrops. Most of the audio and convenience items are software and reproducible; the phone-assisted calibrations need a companion app.

### Cited Findings
Apple TV 4K (tvOS 26)
- Enhance Dialogue has Off / Enhance / Enhance More levels (Enhance More can alter the original mix); added in tvOS 18 under Settings > Video and Audio. — [Apple support](https://support.apple.com/guide/tv/atvba773c3c9/tvos); [9to5Mac](https://9to5mac.com/2024/11/15/tvos-18-added-a-new-apple-tv-4k-setting-thats-been-a-no-brainer-upgrade/)
- Reduce Loud Sounds narrows the gap between loud effects and other audio and can be toggled from playback controls. — [Apple support, snippet](https://support.apple.com/en-lk/guide/tv/atvbab8af9b3/17.0/tvos)
- Wireless Audio Sync: iPhone-based calibration of audio delay under Settings > Video and Audio > Calibration. — [CNN Underscored, snippet](https://amp.cnn.com/cnn/cnn-underscored/electronics/improve-apple-tv-sound-quality)
- Colour calibration using the iPhone camera pointed at the TV to adjust colour balance. — [Android Central 2021 comparison, snippet](https://www.androidcentral.com/chromecast-google-tv-vs-apple-tv-4k-2021)
- Match Dynamic Range and Match Frame Rate settings make output follow the content's original format. — [Apple support](https://support.apple.com/en-sa/102277)
- tvOS 26: Liquid Glass redesign (2nd/3rd-gen 4K only); profile picker on wake; any AirPlay speaker can be set as the permanent audio output; Apple Music Sing with iPhone as microphone (3rd-gen only); FaceTime contact posters and expanded Live Captions; new Aerial screen savers that can be individually enabled/disabled. — [MacRumors](https://www.macrumors.com/2025/06/10/tvos-26-new-features/); [MacStories](https://www.macstories.net/news/tvos-26-the-macstories-overview/); [9to5Mac, snippet](https://9to5mac.com/2025/10/23/here-are-tvos-26s-new-apple-tv-4k-features-ive-been-loving-most/); [Apple support](https://support.apple.com/guide/tv/atvb457e13ae/tvos)
- A 2026 roundup calls Apple TV 4K the gold standard for home-theater streaming, citing Dolby Vision, HDR10, HDR10+, HLG and automatic frame-rate and dynamic-range matching. — [theatercalc, snippet](https://theatercalc.com/guides/best-streaming-devices-home-theater)

Roku
- Private listening: up to four mobile devices can listen through the free Roku app; Bluetooth headphones are supported directly on some models, and Bluetooth Headphone Mode was extended to the Roku Streaming Stick and Streaming Stick Plus in November 2025. — [Roku blog (OS 10.5), snippet](https://www.roku.com/blog/roku-os-10-5); [Roku support, fetched](https://support.roku.com/article/31434180637975)
- Lost-remote finder: button on the box (since Roku 4) or voice, "Hey Roku, where's my remote?"; a "Find My Remote" app also appeared in Roku Labs in October 2026. — [TechCrunch 2021, snippet](https://techcrunch.com/2021/04/13/roku-launches-a-rechargeable-hands-free-voice-remote-and-other-devices-rolls-out-roku-os-10); [Roku support, fetched](https://support.roku.com/article/31434180637975)
- 2026 home screen (US, May 2026): side menu, adaptive app row that moves most-used apps to the top, reorderable apps, and quick shortcuts for sleep timer, Headphone Mode and Save List. — [Roku support, fetched](https://support.roku.com/article/31434180637975)
- Backdrops (art/photo gallery when idle), Roku Voice weather, Roku Labs Weather and Stocks apps, mobile-app sports reminders. — [Roku support, fetched](https://support.roku.com/article/31434180637975)
- Roku OS 15 improved HDR10+ and Dolby Vision passthrough for compatible TVs. — [BGR, snippet](https://bgr.com/2029230/roku-tv-os-15-update-november-2025)
- Reviewers pick the Roku Ultra for AVR setups for Atmos passthrough and wired Ethernet; the Roku interface still carries ads. — [theatercalc, snippet](https://theatercalc.com/guides/best-streaming-devices-home-theater)

### Inferences
Reproducibility (my assessment, unsourced):
- Enhance Dialogue / Reduce Loud Sounds: **[FW]** global audio effects on PCM (same caveat as Fire TV Dialogue Boost).
- Wireless audio sync with a phone: **[APP]** pair (TV plays a chirp, phone app measures delay) writing a global audio offset **[FW]**. Colour balance with a phone camera: **[APP]** pair plus a display colour-matrix hook **[FW]/[KV]**; substantial effort for modest gain.
- Private listening through a phone: **[APP]** (capture the output mix with a privileged audio-capture permission and stream over the LAN to a phone client); latency handling is the hard part. Plain Bluetooth headphone mode already exists in Android **[FW]**; a one-press launcher shortcut is trivial.
- Sleep timer, adaptive/recency app row, reorderable apps, aerial-style screen savers with per-video toggles, weather: **[APP]**; the baseline launcher already has recency ordering, weather and wallpaper rotation.
- Permanent default audio output selection: **[FW]** audio-policy preference.
- AirPlay receive, SharePlay, FaceTime, HomeKit hub, Apple Music Sing, universal "Up Next": **[LIC]** Apple ecosystem. A universal watch-next row on Android relies on apps publishing to the TV provider's Watch Next channel, which a custom launcher can read **[APP]** but many apps only populate for Google's launcher.
- Profile picker on wake: **[APP]/[FW]**.

### Gaps
- Not verified in this session: Apple TV conference-room display mode, HomeKit hub role, SharePlay details, and Apple's own page for Color Balance (only a 2021 third-party mention found).
- Not verified: Roku volume modes (automatic volume leveling, night mode) and speech clarity; Roku's current feature page lists only Bluetooth Headphone Mode among audio features. These exist to my knowledge but are uncited.
- An Apple Community user on tvOS 26 reported Enhance Dialogue missing with only Reduce Loud Sounds shown; Apple says availability depends on content, speakers and model. — [Apple Community, snippet](https://discussions.apple.com/thread/256190004)

## 6. Across all devices: which features matter most to users?

### Takeaway
The evidence retrieved points to a consistent enthusiast priority list: correct frame-rate matching, Dolby Vision/HDR handled without forced conversion, lossless or at least Atmos audio passthrough to an AVR, wired Ethernet, freedom to sideload and replace the launcher, and (for a minority) local-media extras such as Plex serving and DV FEL. Mainstream reviews instead emphasise speed, storage, remote finder, hands-free voice and price.

### Cited Findings
- Frame-rate matching is explained as the key home-theater feature (24 fps film on 60 Hz output causes pulldown judder); cheaper devices sometimes require manual changes or lack it. — [theatercalc, snippet](https://theatercalc.com/guides/best-streaming-devices-home-theater); [powersof10, snippet](https://powersof10.com/best-streaming-devices-for-4k-home-theaters/)
- Wired Ethernet is a recurring recommendation for home-theater installs. — [theatercalc, snippet](https://theatercalc.com/guides/best-streaming-devices-home-theater)
- CoreELEC users rank devices by three things together: Dolby Vision (ideally P7 FEL), HD audio passthrough, and correct automatic frame-rate switching. — [CoreELEC Homatics thread, snippet](https://discourse.coreelec.org/t/homatics-box-r-4k-plus/19596?page=23)
- Sideloading and launcher freedom are treated as headline differentiators: AFTVnews maintains a buyer's list of which Fire TVs still allow sideloading, and its comparison chart has dedicated rows for "remap buttons" and "custom home screen". — [AFTVnews Vega list](https://www.aftvnews.com/these-are-the-fire-tvs-that-dont-support-sideloading-or-downloader-due-to-vega-os/); [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Features that reviewers single out as losses on Vega OS indicate what Fire TV users relied on: Dolby Vision, USB drive support, clear-cache button, Dialogue Boost, volume leveling, VPN apps, and player options for passthrough and refresh-rate switching. — [AFTVnews, snippet](https://www.aftvnews.com/20-missing-or-worse-features-on-the-fire-tv-stick-4k-select/)
- Shield's lasting appeal in 2026 is attributed to Plex server hosting and AI upscaling, despite Android 11, HDMI 2.0b, no HDR10+ and no AV1. — [BGR, snippet](https://www.bgr.com/2260284/is-nvidia-shield-worth-buying-2026/); [AFTVnews table](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)
- Mainstream review pros for the 2026 Onn 4K Pro: Dolby Vision/Atmos, Wi-Fi 6, 32 GB storage, lost-remote finder, hands-free Gemini; con: Ethernet speed. — [Android Authority, snippet](https://androidauthority.com/onn-4k-pro-2026-review-3677202)
- AFTVnews commenters on the comparison chart asked for Bluetooth version and HDMI port specs to be added, i.e. connectivity detail matters to that audience. — [AFTVnews table comments](https://www.aftvnews.com/comparison-of-all-walmart-onn-streamers-against-google-tv-fire-tv-and-shield-tv-hd-stick-4k-box-4k-plus-4k-pro-and-more/)

### Inferences
Suggested gap-analysis ordering for the S905D3 / 2 GB build (my assessment, unsourced), highest value first:
1. Verify the untested basics, since every competitor has them: HDR10 / HLG / Dolby Vision output, Widevine L1 for 4K streaming (**[LIC]**: depends on the device keybox and whether apps accept an uncertified build), Cast receive (**[LIC]** Google), Dolby Digital Plus / Atmos (DD+ JOC) passthrough.
2. Match content frame rate and non-forced dynamic range (**[FW]/[KV]**).
3. HD audio passthrough (TrueHD, DTS-HD MA) if the audio HAL allows (**[KV]**).
4. An OTA updater (**[FW]**; LineageOS has an updater app that needs a hosted update feed). Every competitor auto-updates; Shield and Dune both stress this.
5. Cheap launcher/system conveniences that competitors advertise: quick-settings panel with restart / power off / sleep timer / Bluetooth disconnect / headphone mode, remappable remote button, screensaver "ambient" mode, network info (link speed, restart Wi-Fi), storage tools (clear cache, USB eject), data-usage view (**[APP]/[FW]**).
6. Audio comfort effects: night mode / volume leveling / dialogue enhancement for PCM, AV sync offset (**[FW]**).
7. CEC and IR control options (**[FW]** on a working HAL).
8. Accept as out of reach: AV1 hardware decode, Wi-Fi 6, more RAM/storage, hands-free mics, remote finder/backlight, AI upscaling, Plex Media Server, Alexa/Gemini/Google TV services, DV FEL inside Android.

### Gaps
- No r/AndroidTV, r/ShieldAndroidTV, r/fireTV or AVS Forum threads were retrieved; the user-priority picture is assembled from AFTVnews, CoreELEC forum posts and review roundups (some affiliate-driven). A forum-based ranking remains unanswered.
- No rtings.com, FlatpanelsHD or The Verge material was retrieved; FlatpanelsHD in particular is the usual source for per-device frame-rate / HDR-matching test results and should be consulted before making claims about which devices do AFR correctly.
- Ad load on home screens (Fire TV, Google TV, Roku) as a user complaint, and an ad-free launcher as a differentiator for the custom build, is widely discussed but only one weak citation (Roku "still carries ads") was found.
