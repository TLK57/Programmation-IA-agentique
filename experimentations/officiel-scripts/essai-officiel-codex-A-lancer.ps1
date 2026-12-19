param([int]$Relance = 0)
# Essai officiel OpenAI Codex CLI, strategie A (A-1 si Relance=0, sinon relance n via "exec resume --last").
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$wt = Join-Path $racine "essai-officiel-codex-A"
Get-ChildItem env: | Where-Object { $_.Name -match '^(CLAUDE|ANTHROPIC|MCP_)' -or $_.Name -eq 'CLAUDECODE' } | ForEach-Object { Remove-Item -LiteralPath "env:$($_.Name)" -ErrorAction SilentlyContinue }
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location $wt
$codex = "$env:APPDATA\npm\codex.cmd"
$gradle = "$HOME\.gradle"
$opts = "--ignore-user-config --ignore-rules -s workspace-write -c sandbox_workspace_write.network_access=true --add-dir `"$gradle`" --json"
if ($Relance -eq 0) {
  $entree = Join-Path $racine "essai-officiel-claude-code-A-prompt-A1.txt"
  $suffixe = ""; $cmdline = "`"$codex`" exec $opts -o `"$racine\essai-officiel-codex-A-dernier-message.txt`" -"
} else {
  $entree = Join-Path $racine "essai-officiel-codex-A-prompt-relance.txt"
  $suffixe = "-relance$Relance"; $cmdline = "`"$codex`" exec resume --last $opts -o `"$racine\essai-officiel-codex-A-dernier-message$suffixe.txt`" -"
}
$log = Join-Path $racine "essai-officiel-codex-A-log$suffixe.jsonl"
$horo = Join-Path $racine "essai-officiel-codex-A-horodatage.txt"
"Run $Relance debut : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
$argline = $cmdline.Substring($cmdline.IndexOf('exec'))
$p = Start-Process -FilePath $codex -ArgumentList $argline -WorkingDirectory $wt -NoNewWindow -Wait -PassThru -RedirectStandardInput $entree -RedirectStandardOutput $log -RedirectStandardError "$log.stderr.txt"
$global:LASTEXITCODE = $p.ExitCode
"Run $Relance fin   : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') (code $LASTEXITCODE)" | Add-Content $horo
