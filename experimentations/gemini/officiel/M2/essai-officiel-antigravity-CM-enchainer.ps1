# Enchaine les essais Antigravity C, M-1 puis M-2, chacun dans une conversation neuve,
# avec le surveillant qui ferme les fenetres du jeu laissees ouvertes.
param([string[]]$Essais = @('C', 'M1', 'M2'))
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
foreach ($essai in $Essais) {
  $s = Start-Process powershell -ArgumentList "-ExecutionPolicy Bypass -File `"$racine\essai-officiel-B-surveiller.ps1`" -Outil antigravity -Essai $essai" -WindowStyle Hidden -PassThru
  & powershell -ExecutionPolicy Bypass -File "$racine\essai-officiel-CM-lancer.ps1" -Outil antigravity -Essai $essai
  Start-Sleep 35
  if (-not $s.HasExited) { Stop-Process -Id $s.Id -Force }
  "antigravity $essai termine : $(Get-Date -Format 'HH:mm:ss')"
}
