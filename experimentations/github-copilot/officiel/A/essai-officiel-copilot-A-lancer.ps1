param([int]$Relance = 0)
# Essai officiel GitHub Copilot CLI, strategie A (A-1 si Relance=0, sinon relance n avec --continue).
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$wt = Join-Path $racine "essai-officiel-copilot-A"
Get-ChildItem env: | Where-Object { $_.Name -match '^(CLAUDE|ANTHROPIC|MCP_)' -or $_.Name -eq 'CLAUDECODE' } | ForEach-Object { Remove-Item -LiteralPath "env:$($_.Name)" -ErrorAction SilentlyContinue }
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location $wt
$loader = "$env:APPDATA\npm\node_modules\@github\copilot\npm-loader.js"
if ($Relance -eq 0) {
  $prompt = [IO.File]::ReadAllText((Join-Path $racine "essai-officiel-claude-code-A-prompt-A1.txt"), [Text.Encoding]::UTF8)
  $suffixe = ""; $cont = @()
} else {
  $prompt = "Continue jusqu'à ce que tout le cahier des charges soit réalisé, puis vérifie que ./gradlew jvmTest réussit et que ./gradlew runJvm lance le jeu."
  $suffixe = "-relance$Relance"; $cont = @("--continue")
}
$log = Join-Path $racine "essai-officiel-copilot-A-log$suffixe.jsonl"
$usage = Join-Path $racine "essai-officiel-copilot-A-usage$suffixe.json"
$share = Join-Path $racine "essai-officiel-copilot-A-transcript$suffixe.md"
$horo = Join-Path $racine "essai-officiel-copilot-A-horodatage.txt"
$args2 = $cont + @(
  "-p", $prompt,
  "--no-custom-instructions", "--no-ask-user", "--no-auto-update",
  "--allow-tool=read", "--allow-tool=write",
  "--allow-tool=shell(./gradlew:*)", "--allow-tool=shell(.\gradlew.bat:*)", "--allow-tool=shell(gradlew:*)", "--allow-tool=shell(gradlew.bat:*)",
  "--allow-tool=shell(git status)", "--allow-tool=shell(git diff)",
  "--output-format", "json", "--usage-output-file", $usage, "--share", $share
)
"Run $Relance debut : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
[Console]::OutputEncoding = [Text.Encoding]::UTF8
& node $loader @args2 2> "$log.stderr.txt" | Out-File -FilePath $log -Encoding utf8
"Run $Relance fin   : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') (code $LASTEXITCODE)" | Add-Content $horo
