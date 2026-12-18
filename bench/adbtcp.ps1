# Minimal adb client: talks to the adb server already running on 127.0.0.1:5037 (no adb.exe needed).
#   adbtcp.ps1 -Host 'host:devices-l'              query the server
#   adbtcp.ps1 -Service 'exec:dmesg' -OutFile x    run a device service, save raw output
#   adbtcp.ps1 -Service 'exec:cmd package install -r -S <bytes>' -InFile x.apk    feed a file to the service
param([string]$HostQuery, [string]$Service, [string]$OutFile, [string]$InFile, [string]$Serial, [int]$TimeoutSec = 60)
$ErrorActionPreference = 'Stop'
$c = New-Object Net.Sockets.TcpClient('127.0.0.1', 5037)
$s = $c.GetStream(); $s.ReadTimeout = $TimeoutSec * 1000
function Send([string]$m) { $b = [Text.Encoding]::ASCII.GetBytes(('{0:x4}' -f $m.Length) + $m); $s.Write($b, 0, $b.Length) }
function ReadN([int]$n) { $b = New-Object byte[] $n; $o = 0; while ($o -lt $n) { $r = $s.Read($b, $o, $n - $o); if ($r -le 0) { break }; $o += $r }; [Text.Encoding]::ASCII.GetString($b, 0, $o) }
function Status { $st = ReadN 4; if ($st -ne 'OKAY') { $l = [Convert]::ToInt32((ReadN 4), 16); throw "adb: $st $(ReadN $l)" } }
if ($HostQuery) { Send $HostQuery; Status; $l = [Convert]::ToInt32((ReadN 4), 16); ReadN $l; $c.Close(); return }
if ($Serial) { Send "host:transport:$Serial" } else { Send 'host:transport-any' }
Status; Send $Service; Status
if ($InFile) { $b = [IO.File]::ReadAllBytes($InFile); $s.Write($b, 0, $b.Length) }
$buf = New-Object byte[] 65536
$out = if ($OutFile) { [IO.File]::Create($OutFile) } else { New-Object IO.MemoryStream }
try { while (($r = $s.Read($buf, 0, $buf.Length)) -gt 0) { $out.Write($buf, 0, $r) } } catch [IO.IOException] { Write-Warning "read stopped: $($_.Exception.InnerException.Message)" }
if ($OutFile) { $n = $out.Length; $out.Close(); "$OutFile : $n bytes" } else { [Text.Encoding]::UTF8.GetString($out.ToArray()) }
$c.Close()
