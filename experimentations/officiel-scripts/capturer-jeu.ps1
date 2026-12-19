# Lance le jeu (gradlew runJvm) dans un dossier, capture la fenetre "Candy Crush" a plusieurs instants, puis la ferme.
# Usage : capturer-jeu.ps1 -Dossier <clone> -Sortie <dossier des captures> -Prefixe <nom> [-Instants 0,10,30]
param(
  [Parameter(Mandatory)] [string]$Dossier,
  [Parameter(Mandatory)] [string]$Sortie,
  [Parameter(Mandatory)] [string]$Prefixe,
  [string]$Instants = "0,10,30"
)
Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms
Add-Type @"
using System; using System.Runtime.InteropServices;
public class Fen {
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool PrintWindow(IntPtr h, IntPtr hdc, uint f);
  [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("user32.dll")] public static extern bool SetWindowPos(IntPtr h, IntPtr a, int x, int y, int cx, int cy, uint f);
}
"@
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
New-Item -ItemType Directory -Force $Sortie | Out-Null
$avant = @(Get-Process java -ErrorAction SilentlyContinue | ForEach-Object Id)
$gradle = Start-Process -FilePath "$Dossier\gradlew.bat" -ArgumentList "runJvm" -WorkingDirectory $Dossier -WindowStyle Hidden -PassThru
$fen = $null; $limite = (Get-Date).AddMinutes(4)
while (-not $fen -and (Get-Date) -lt $limite) {
  Start-Sleep -Milliseconds 500
  $fen = Get-Process java -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowTitle -eq "Candy Crush" -and $avant -notcontains $_.Id } | Select-Object -First 1
}
if (-not $fen) { "Fenetre introuvable"; exit 1 }
[Fen]::SetProcessDPIAware() | Out-Null
[Fen]::SetWindowPos($fen.MainWindowHandle, [IntPtr]::Zero, 0, 0, 0, 0, 0x0005) | Out-Null
$t0 = Get-Date
"Fenetre ouverte : $($t0.ToString('HH:mm:ss'))"
foreach ($s in ($Instants -split "," | ForEach-Object { [int]$_ })) {
  $attente = $t0.AddSeconds($s) - (Get-Date)
  if ($attente.TotalMilliseconds -gt 0) { Start-Sleep -Milliseconds ([int]$attente.TotalMilliseconds) }
  $h = $fen.MainWindowHandle; $r = New-Object Fen+RECT; [Fen]::GetWindowRect($h, [ref]$r) | Out-Null
  $bmp = New-Object Drawing.Bitmap ($r.R - $r.L), ($r.B - $r.T)
  [Fen]::SetForegroundWindow($h) | Out-Null; Start-Sleep -Milliseconds 150
  $g = [Drawing.Graphics]::FromImage($bmp); $g.CopyFromScreen($r.L, $r.T, 0, 0, $bmp.Size); $g.Dispose()
  $f = Join-Path $Sortie ("{0}-{1:00}s.png" -f $Prefixe, $s); $bmp.Save($f); $bmp.Dispose()
  $souris = [System.Windows.Forms.Cursor]::Position
  "Capture $s s : $f (souris en $($souris.X),$($souris.Y), boutons $([System.Windows.Forms.Control]::MouseButtons))"
}
Stop-Process -Id $fen.Id -Force
Start-Sleep 2
Get-Process java -ErrorAction SilentlyContinue | Where-Object { $avant -notcontains $_.Id } | ForEach-Object {
  $cl = (Get-CimInstance Win32_Process -Filter "ProcessId=$($_.Id)").CommandLine
  if ($cl -match [regex]::Escape($Dossier)) { Stop-Process -Id $_.Id -Force }
}


