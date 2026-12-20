param([int]$Relance = 0)
# Tentative 3 (20 dec) : approbations desactivees (exec ne peut pas les demander) et bac a sable Windows "unelevated",
# qui bloque l'ecriture hors du worktree (verifie avant l'essai).
# Essai officiel OpenAI Codex CLI, strategie A (A-1 si Relance=0, sinon relance n via "exec resume --last").
$racine = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$wt = Join-Path $racine "essai-officiel-codex-A"
Get-ChildItem env: | Where-Object { $_.Name -match '^(CLAUDE|ANTHROPIC|MCP_)' -or $_.Name -eq 'CLAUDECODE' } | ForEach-Object { Remove-Item -LiteralPath "env:$($_.Name)" -ErrorAction SilentlyContinue }
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location $wt
$codex = "$env:APPDATA\npm\codex.cmd"
$gradle = "$HOME\.gradle"
$opts = "--ignore-user-config --ignore-rules -s workspace-write -c approval_policy=`"never`" -c windows.sandbox=`"unelevated`" -c sandbox_workspace_write.network_access=true --add-dir `"$gradle`" --json"
# "exec resume" refuse -s et --add-dir : memes reglages passes par -c.
$optsSuite = "--ignore-user-config --ignore-rules -c sandbox_mode=`"workspace-write`" -c approval_policy=`"never`" -c windows.sandbox=`"unelevated`" -c sandbox_workspace_write.network_access=true -c sandbox_workspace_write.writable_roots=[\`"C:/Users/abdul/.gradle\`"] --json"
if ($Relance -eq 0) {
  $entree = Join-Path $racine "essai-officiel-claude-code-A-prompt-A1.txt"
  $suffixe = ""; $cmdline = "`"$codex`" exec $opts -o `"$racine\essai-officiel-codex-A-dernier-message.txt`" -"
} else {
  $entree = Join-Path $racine "essai-officiel-codex-A-prompt-relance.txt"
  # Reprise de la conversation de A-1 par son identifiant (et non --last, qui peut viser une autre session).
  $thread = ((Get-Content (Join-Path $racine "essai-officiel-codex-A-log.jsonl") -TotalCount 1) | ConvertFrom-Json).thread_id
  $suffixe = "-relance$Relance"; $cmdline = "`"$codex`" exec resume $thread $optsSuite -o `"$racine\essai-officiel-codex-A-dernier-message$suffixe.txt`" -"
}
$log = Join-Path $racine "essai-officiel-codex-A-log$suffixe.jsonl"
$horo = Join-Path $racine "essai-officiel-codex-A-horodatage.txt"
"Run $Relance debut : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
$argline = $cmdline.Substring($cmdline.IndexOf('exec'))
$p = Start-Process -FilePath $codex -ArgumentList $argline -WorkingDirectory $wt -NoNewWindow -Wait -PassThru -RedirectStandardInput $entree -RedirectStandardOutput $log -RedirectStandardError "$log.stderr.txt"
$global:LASTEXITCODE = $p.ExitCode
"Run $Relance fin   : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') (code $LASTEXITCODE)" | Add-Content $horo
