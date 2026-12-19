# Enchaine les essais de maintenance : M-1 puis M-2, Claude Code puis Copilot, chacun dans une session neuve,
# avec le surveillant qui ferme les fenetres du jeu laissees ouvertes.
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
foreach ($essai in 'M1', 'M2') {
  foreach ($outil in 'claude-code', 'copilot') {
    $s = Start-Process powershell -ArgumentList "-ExecutionPolicy Bypass -File `"$racine\essai-officiel-B-surveiller.ps1`" -Outil $outil -Essai $essai" -WindowStyle Hidden -PassThru
    & powershell -ExecutionPolicy Bypass -File "$racine\essai-officiel-CM-lancer.ps1" -Outil $outil -Essai $essai
    Start-Sleep 35
    if (-not $s.HasExited) { Stop-Process -Id $s.Id -Force }
    "$outil $essai termine : $(Get-Date -Format 'HH:mm:ss')"
  }
}
