# Before/after speed benchmark for the Chromecast. Usage: bench.ps1 -Label baseline [-Runs 3]
# Measures cold app start (am start -W -S TotalTime), warm return to home, and frame jank while moving the selection.
param([string]$Label = 'run', [int]$Runs = 3, [switch]$WarmOnly)
$sp = $PSScriptRoot
function Adb([string]$cmd, [int]$t = 90) { & "$sp\adbtcp.ps1" -Service "shell:$cmd" -TimeoutSec $t }
function Median($a) { $s = @($a | Sort-Object); if (-not $s.Count) { return $null }; $s[[int][math]::Floor(($s.Count - 1) / 2)] }

$apps = [ordered]@{
  settings  = 'com.android.tv.settings/.MainSettings'
  youtube   = 'com.google.android.youtube.tv/com.google.android.apps.youtube.tv.activity.ShellActivity'
  playstore = 'com.android.vending/com.google.android.finsky.tvmainactivity.TvMainActivity'
  netflix   = 'com.netflix.ninja/.MainActivity'
}
$out = [ordered]@{ label = $Label; uptime = (Adb 'cat /proc/uptime').Trim() }
Adb 'input keyevent KEYCODE_WAKEUP; input keyevent KEYCODE_HOME' | Out-Null; Start-Sleep 3

# Warm return: app left in the background for 25 s (long enough to be frozen and compacted), then reopened.
foreach ($k in 'youtube', 'netflix') {
  $warm = @()
  Adb "am start -W -n $($apps[$k])" | Out-Null; Start-Sleep 6
  for ($i = 0; $i -lt $Runs; $i++) {
    Adb 'input keyevent KEYCODE_HOME' | Out-Null; Start-Sleep 25
    $r = Adb "am start -W -n $($apps[$k])"
    if ($r -match 'TotalTime:\s*(\d+)') { $warm += [int]$Matches[1] }
    Start-Sleep 4
  }
  Adb 'input keyevent KEYCODE_HOME' | Out-Null
  $out["warm_$k"] = "$(Median $warm) ms  ($($warm -join ','))"
}
if ($WarmOnly) { $apps = [ordered]@{ settings = $apps.settings } }

foreach ($k in $apps.Keys) {
  if ($WarmOnly) { break }
  $cold = @(); $home_ = @()
  for ($i = 0; $i -lt $Runs; $i++) {
    $r = Adb "am start -W -S -n $($apps[$k])"
    if ($r -match 'TotalTime:\s*(\d+)') { $cold += [int]$Matches[1] }
    Start-Sleep 4
    $h = Adb 'am start -W -a android.intent.action.MAIN -c android.intent.category.HOME'
    if ($h -match 'TotalTime:\s*(\d+)') { $home_ += [int]$Matches[1] }
    Start-Sleep 2
  }
  $out["cold_$k"] = "$(Median $cold) ms  ($($cold -join ','))"
  $out["home_after_$k"] = "$(Median $home_) ms  ($($home_ -join ','))"
  Adb "am force-stop $($apps[$k].Split('/')[0])" | Out-Null
}

function Jank([string]$pkg, [string]$keys) {
  Adb "dumpsys gfxinfo $pkg reset" | Out-Null
  for ($i = 0; $i -lt 4; $i++) { Adb "input keyevent $keys" | Out-Null }
  Start-Sleep 1
  $g = Adb "dumpsys gfxinfo $pkg"
  $pick = { param($re) if ($g -match $re) { $Matches[1] } }
  "frames=$(& $pick 'Total frames rendered: (\d+)') janky=$(& $pick 'Janky frames: (\d+ \([\d.]+%\))') p50=$(& $pick '50th percentile: (\d+)ms') p90=$(& $pick '90th percentile: (\d+)ms') p95=$(& $pick '95th percentile: (\d+)ms') p99=$(& $pick '99th percentile: (\d+)ms')"
}
Adb 'input keyevent KEYCODE_HOME' | Out-Null; Start-Sleep 2
$out.jank_home = Jank 'org.sabrina.home' '22 22 22 22 21 21 21 21'      # right x4, left x4, four times
Adb "am start -W -n $($apps.settings)" | Out-Null; Start-Sleep 2
$out.jank_settings = Jank 'com.android.tv.settings' '20 20 20 20 19 19 19 19'   # down x4, up x4
Adb 'input keyevent KEYCODE_HOME' | Out-Null
$out.mem = ((Adb 'grep -E "MemAvailable|SwapFree|SwapTotal" /proc/meminfo') -replace '\s+', ' ').Trim()

$file = "$sp\bench-$Label.txt"
$out.GetEnumerator() | ForEach-Object { '{0,-22} {1}' -f $_.Key, $_.Value } | Tee-Object -FilePath $file
