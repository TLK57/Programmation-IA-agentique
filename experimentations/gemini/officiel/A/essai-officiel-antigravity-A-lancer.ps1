param([int]$Relance = 0)
# Essai officiel Antigravity CLI (agy), strategie A (A-1 si Relance=0, sinon relance n avec --continue).
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$wt = Join-Path $racine "essai-officiel-antigravity-A"
Get-ChildItem env: | Where-Object { $_.Name -match '^(CLAUDE|ANTHROPIC|MCP_)' -or $_.Name -eq 'CLAUDECODE' } | ForEach-Object { Remove-Item -LiteralPath "env:$($_.Name)" -ErrorAction SilentlyContinue }
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location $wt
$agy = "$env:LOCALAPPDATA\agy\bin\agy.exe"
if ($Relance -eq 0) {
  $prompt = [IO.File]::ReadAllText((Join-Path $racine "essai-officiel-claude-code-A-prompt-A1.txt"), [Text.Encoding]::UTF8)
  $suffixe = ""; $cont = @()
} else {
  $prompt = [IO.File]::ReadAllText((Join-Path $racine "essai-officiel-codex-A-prompt-relance.txt"), [Text.Encoding]::UTF8)
  $suffixe = "-relance$Relance"; $cont = @("--continue")
}
# Autorisations (tentative 3, 19 dec) : lecture et ecriture dans le projet (mode accept-edits), commandes
# autorisees sauf la liste "deny" du fichier de reglages (installations, reseau, chemins absolus ou hors du worktree,
# git qui modifie l'historique, lancement de processus) ; modele Gemini 4 Hydrogen (High) impose.
$settings = Join-Path $racine "essai-officiel-antigravity-A-settings.json"
$log = Join-Path $racine "essai-officiel-antigravity-A-log$suffixe.jsonl"
$horo = Join-Path $racine "essai-officiel-antigravity-A-horodatage.txt"
$args2 = $cont + @("-p", $prompt, "--model", "gemini-4-hydrogen-high", "--mode", "accept-edits", "--settings", $settings, "--output-format", "stream-json")
"Run $Relance debut : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
[Console]::OutputEncoding = [Text.Encoding]::UTF8
& $agy @args2 2> "$log.stderr.txt" | Out-File -FilePath $log -Encoding utf8
"Run $Relance fin   : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') (code $LASTEXITCODE)" | Add-Content $horo

