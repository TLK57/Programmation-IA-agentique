param([int]$Relance = 0)
# Lance l'essai officiel Claude Code A (A-1 si Relance=0, sinon relance n avec --continue).
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$wt = Join-Path $racine "essai-officiel-claude-code-A"
Get-ChildItem env: | Where-Object { $_.Name -match '^(CLAUDE|ANTHROPIC|MCP_)' -or $_.Name -eq 'CLAUDECODE' } | ForEach-Object { Remove-Item -LiteralPath "env:$($_.Name)" -ErrorAction SilentlyContinue }
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location $wt
$outils = '"Read" "Grep" "Glob" "Bash(./gradlew*)" "Bash(.\\gradlew.bat*)" "Bash(gradlew*)" "Bash(git status*)" "Bash(git diff*)" "PowerShell(./gradlew*)" "PowerShell(.\gradlew.bat*)" "PowerShell(gradlew*)" "PowerShell(git status*)" "PowerShell(git diff*)"'
if ($Relance -eq 0) {
  $entree = Join-Path $racine "essai-officiel-claude-code-A-prompt-A1.txt"
  $log = Join-Path $racine "essai-officiel-claude-code-A-log.jsonl"
  $cont = ""
} else {
  $entree = Join-Path $racine "essai-officiel-claude-code-A-prompt-relance.txt"
  $log = Join-Path $racine "essai-officiel-claude-code-A-log-relance$Relance.jsonl"
  $cont = "--continue"
}
$horo = Join-Path $racine "essai-officiel-claude-code-A-horodatage.txt"
"Run $Relance debut : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
cmd /c "claude -p $cont --permission-mode acceptEdits --allowedTools $outils --output-format stream-json --verbose < `"$entree`" > `"$log`" 2> `"$log.stderr.txt`""
"Run $Relance fin   : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') (code $LASTEXITCODE)" | Add-Content $horo
