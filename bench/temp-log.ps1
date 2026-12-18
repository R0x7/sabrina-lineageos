# Temperature log for long playback. Start the video, then: temp-log.ps1 -Label 4k-balanced [-Minutes 120] [-EverySec 30]
# Reads the thermal HAL through dumpsys (shell may not read /sys/class/thermal under enforcing SELinux).
# Writes bench\temp-<Label>.csv and prints the peaks at the end, also after Ctrl+C.
param([string]$Label = 'run', [int]$Minutes = 120, [int]$EverySec = 30)
$sp = $PSScriptRoot
$file = "$sp\temp-$Label.csv"
$names = 'soc_pll_thermal', 'soc_ddr_thermal', 'board_soc_thermal', 'board_ddr_thermal'
$cmd = 'shell:dumpsys thermalservice; cd /sys/devices/system/cpu/cpufreq/policy0; echo FREQ $(cat scaling_cur_freq scaling_max_freq scaling_governor); dumpsys activity activities 2>/dev/null | grep -m1 topResumedActivity'
"time,$($names -join ','),status,cur_khz,max_khz,governor,app" | Set-Content $file -Encoding ascii
$end = (Get-Date).AddMinutes($Minutes)
try {
  while ((Get-Date) -lt $end) {
    $row = @(Get-Date -Format 'HH:mm:ss')
    try {
      $r = & "$sp\adbtcp.ps1" -Service $cmd -TimeoutSec 20
      # "Cached temperatures" in the same dump can be minutes old; only the HAL section is current.
      $hal = ($r -split 'Current temperatures from HAL:')[1]
      foreach ($n in $names) { $row += if ($hal -match "mValue=([\d.]+), mType=\d+, mName=$n") { [math]::Round([double]$Matches[1], 1) } }
      $row += if ($r -match 'Thermal Status: (\d+)') { $Matches[1] }
      $row += if ($r -match 'FREQ (\d+) (\d+) (\S+)') { $Matches[1], $Matches[2], $Matches[3] } else { '', '', '' }
      $row += if ($r -match 'topResumedActivity=\S+ \S+ ([^/\s]+)/') { $Matches[1] }
    } catch { Write-Warning "no reading: $_" }
    $line = $row -join ','; $line; Add-Content $file $line -Encoding ascii
    Start-Sleep $EverySec
  }
} finally {
  $d = @(Import-Csv $file | Where-Object { $_.soc_pll_thermal })
  if ($d) {
    "$($d.Count) readings -> $file"
    foreach ($n in $names) { '{0,-18} peak {1} C' -f $n, ($d | ForEach-Object { [double]$_.$n } | Measure-Object -Maximum).Maximum }
    # Status above 0 or a cap below the top frequency means the device throttled itself.
    'thermal status peak {0} (0 = none); lowest CPU frequency cap {1} kHz' -f ($d | ForEach-Object { [int]$_.status } | Measure-Object -Maximum).Maximum, ($d | ForEach-Object { [int]$_.max_khz } | Measure-Object -Minimum).Minimum
  }
}
