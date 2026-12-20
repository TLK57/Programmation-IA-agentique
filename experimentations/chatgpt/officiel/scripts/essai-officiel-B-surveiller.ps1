param([Parameter(Mandatory = $true)][string]$Outil, [string]$Essai = "B")
# Ferme la fenetre du jeu laissee ouverte par l'outil (runJvm en arriere-plan) quand l'etape est terminee
# (evenement "result" ecrit depuis plus de 60 s), sinon le processus de l'outil ne rend pas la main.
$racine  = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$journal = Join-Path $racine "essai-officiel-$Outil-$Essai-journal"
$trace   = Join-Path $journal "fenetres-fermees.txt"
while ($true) {
  Start-Sleep 30
  $h = Get-Content (Join-Path $journal "horodatage.txt") -ErrorAction SilentlyContinue
  if ($h -match '^FIN') { break }
  $log = Get-ChildItem $journal -Filter 'log-*.jsonl' | Sort-Object LastWriteTime | Select-Object -Last 1
  if (-not $log) { continue }
  $fin = $false
  if ($Outil -eq 'claude-code') { $fin = (Get-Content $log.FullName -Tail 1) -match '"(type|event)":"(result|turn\.completed)"' }
  else { $fin = (Get-Content $log.FullName -Tail 1) -match '"(type|event)":"(result|turn\.completed)"' }
  if ($fin -and ((Get-Date) - $log.LastWriteTime).TotalSeconds -gt 60) {
    Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match "essai-officiel-$Outil-$Essai" } | ForEach-Object {
      $p = Get-Process -Id $_.ProcessId -ErrorAction SilentlyContinue
      if ($p -and $p.MainWindowTitle) {
        "$(Get-Date -Format 'HH:mm:ss') fenetre '$($p.MainWindowTitle)' (pid $($p.Id)) fermee apres $($log.Name)" | Add-Content $trace
        Stop-Process -Id $p.Id
      }
    }
  }
}

