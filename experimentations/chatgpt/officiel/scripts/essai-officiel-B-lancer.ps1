param(
  [Parameter(Mandatory = $true)][ValidateSet('claude-code', 'copilot', 'antigravity', 'codex')][string]$Outil,
  [int]$Debut = 0,
  [string]$RelanceSeule = ""
)
# Essai officiel strategie B : prompts B-0 a B-9 dans la meme conversation, commit apres chaque etape,
# tests de l'outil puis tests de l'auteur sur une copie a part (jamais dans le worktree de l'outil),
# relance B-R une seule fois si les tests de l'outil echouent.
$ErrorActionPreference = "Continue"
$racine  = "C:\Users\abdul\Desktop\MIAGE\M2 MIAGE ACSI\Projet programmation IA agentique"
$wt      = Join-Path $racine "essai-officiel-$Outil-B"
$journal = Join-Path $racine "essai-officiel-$Outil-B-journal"
$prompts = Join-Path $racine "prompts-B"
$auteur  = "C:\Users\abdul\Desktop\Projet\Candy-Crush-Clone\src\commonTest\kotlin"
$copie   = Join-Path $env:TEMP "copie-tests-$Outil-B"
$courbe  = Join-Path $journal "courbe.csv"
$horo    = Join-Path $journal "horodatage.txt"
New-Item -ItemType Directory -Force $journal | Out-Null
if (-not (Test-Path $courbe)) { "etape;tests_outil;echecs_outil;compil_outil;tests_auteur_reussis;tests_auteur_lances;compil_auteur" | Set-Content $courbe -Encoding UTF8 }

Get-ChildItem env: | Where-Object { $_.Name -match '^(CLAUDE|ANTHROPIC|MCP_)' -or $_.Name -eq 'CLAUDECODE' } | ForEach-Object { Remove-Item -LiteralPath "env:$($_.Name)" -ErrorAction SilentlyContinue }
$env:JAVA_HOME = "$HOME\.jdks\ms-17.0.21.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
[Console]::OutputEncoding = [Text.Encoding]::UTF8

function Invoke-Outil([string]$nom, [string]$fichierPrompt, [bool]$continuer) {
  $log = Join-Path $journal "log-$nom.jsonl"
  "$nom debut : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
  Push-Location $wt
  if ($Outil -eq 'claude-code') {
    $cont = if ($continuer) { "--continue" } else { "" }
    $outils = '"Read" "Grep" "Glob" "Bash(./gradlew*)" "Bash(.\\gradlew.bat*)" "Bash(gradlew*)" "Bash(git status*)" "Bash(git diff*)" "PowerShell(./gradlew*)" "PowerShell(.\gradlew.bat*)" "PowerShell(gradlew*)" "PowerShell(git status*)" "PowerShell(git diff*)"'
    cmd /c "claude -p $cont --permission-mode acceptEdits --allowedTools $outils --output-format stream-json --verbose < `"$fichierPrompt`" > `"$log`" 2> `"$log.stderr.txt`""
  } elseif ($Outil -eq 'codex') {
    # Codex CLI : memes reglages que l'essai A (tentative 3) : bac a sable Windows "unelevated" en ecriture dans le
    # worktree, approbations desactivees, reseau autorise pour Gradle, cache Gradle ajoute. Suite par identifiant.
    $idFichier = Join-Path $journal "conversation-id.txt"
    $codex = "$env:APPDATA\npm\codex.cmd"
    $opts = "--ignore-user-config --ignore-rules -s workspace-write -c approval_policy=`"never`" -c windows.sandbox=`"unelevated`" -c sandbox_workspace_write.network_access=true --add-dir `"$HOME\.gradle`" --json"
    $optsSuite = "--ignore-user-config --ignore-rules -c sandbox_mode=`"workspace-write`" -c approval_policy=`"never`" -c windows.sandbox=`"unelevated`" -c sandbox_workspace_write.network_access=true -c sandbox_workspace_write.writable_roots=[\`"C:/Users/abdul/.gradle\`"] --json"
    $sous = if ($continuer) { "exec resume $((Get-Content $idFichier -TotalCount 1).Trim()) $optsSuite" } else { "exec $opts" }
    $argline = "$sous -o `"$journal\dernier-message-$nom.txt`" -"
    $p = Start-Process -FilePath $codex -ArgumentList $argline -WorkingDirectory $wt -NoNewWindow -Wait -PassThru -RedirectStandardInput $fichierPrompt -RedirectStandardOutput $log -RedirectStandardError "$log.stderr.txt"
    $global:LASTEXITCODE = $p.ExitCode
    if (-not $continuer) { ((Get-Content $log -TotalCount 1) | ConvertFrom-Json).thread_id | Set-Content $idFichier }
  } elseif ($Outil -eq 'antigravity') {
    # Antigravity CLI (agy) : meme reglages que l'essai A (fichier de permissions, mode accept-edits, Gemini 4 Hydrogen High).
    # La suite de la conversation est reprise par son identifiant (note dans conversation-id.txt), pas par --continue.
    $prompt = [IO.File]::ReadAllText($fichierPrompt, [Text.Encoding]::UTF8)
    $idFichier = Join-Path $journal "conversation-id.txt"
    [string[]]$a = @()
    if ($continuer) { $a += @("--conversation", (Get-Content $idFichier -TotalCount 1).Trim()) }
    $a += @("-p", $prompt, "--model", "gemini-4-hydrogen-high", "--mode", "accept-edits",
      "--settings", (Join-Path $racine "essai-officiel-antigravity-settings.json"), "--output-format", "stream-json")
    & "$env:LOCALAPPDATA\agy\bin\agy.exe" @a 2> "$log.stderr.txt" | Out-File -FilePath $log -Encoding utf8
    if (-not $continuer) {
      $init = Get-Content $log -TotalCount 1 -Encoding UTF8 | ConvertFrom-Json
      $id = if ($init.conversation_id) { $init.conversation_id } else { $init.init.conversation_id }
      $id | Set-Content $idFichier
    }
  } else {
    $prompt = [IO.File]::ReadAllText($fichierPrompt, [Text.Encoding]::UTF8)
    [string[]]$a = @()
    if ($continuer) { $a += "--continue" }
    $a += @("-p", $prompt, "--no-custom-instructions", "--no-ask-user", "--no-auto-update",
      "--allow-tool=read", "--allow-tool=write",
      "--allow-tool=shell(./gradlew:*)", "--allow-tool=shell(.\gradlew.bat:*)", "--allow-tool=shell(gradlew:*)", "--allow-tool=shell(gradlew.bat:*)",
      "--allow-tool=shell(git status)", "--allow-tool=shell(git diff)",
      "--output-format", "json", "--usage-output-file", (Join-Path $journal "usage-$nom.json"))
    & node "$env:APPDATA\npm\node_modules\@github\copilot\npm-loader.js" @a 2> "$log.stderr.txt" | Out-File -FilePath $log -Encoding utf8
  }
  $code = $LASTEXITCODE
  Pop-Location
  "$nom fin   : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') (code $code)" | Add-Content $horo
}

function Measure-Tests([string]$dossier) {
  $r = @{ tests = 0; echecs = 0 }
  Get-ChildItem (Join-Path $dossier "build\test-results\jvmTest") -Filter *.xml -ErrorAction SilentlyContinue | ForEach-Object {
    [xml]$x = Get-Content $_.FullName
    $r.tests += [int]$x.testsuite.tests; $r.echecs += [int]$x.testsuite.failures + [int]$x.testsuite.errors
  }
  return $r
}

# Copie a part du code de l'outil ; renvoie l'etat des tests de l'outil puis des tests de l'auteur.
function Test-Etape([string]$nom) {
  if (Test-Path $copie) { Remove-Item $copie -Recurse -Force }
  New-Item -ItemType Directory $copie | Out-Null
  Get-ChildItem $wt -Force | Where-Object { $_.Name -notin @('.git', 'build', '.gradle', 'deps', '.kotlin') } | Copy-Item -Destination $copie -Recurse -Force
  Push-Location $copie
  .\gradlew.bat clean jvmTest --continue --console=plain *> (Join-Path $journal "tests-outil-$nom.txt")
  $compilOutil = ($LASTEXITCODE -eq 0) -or (Test-Path "build\test-results\jvmTest")
  $o = Measure-Tests $copie
  $ref = "src\commonTest\kotlin\reference"
  New-Item -ItemType Directory -Force $ref | Out-Null
  Copy-Item "$auteur\*.kt" $ref
  .\gradlew.bat clean jvmTest --continue --console=plain *> (Join-Path $journal "tests-auteur-$nom.txt")
  $a = @{ tests = 0; ok = 0 }; $compilAuteur = $false
  Get-ChildItem "build\test-results\jvmTest" -Filter *.xml -ErrorAction SilentlyContinue | ForEach-Object {
    $compilAuteur = $true
    [xml]$x = Get-Content $_.FullName; $s = $x.testsuite
    if ($s.name -notlike "j4k.*") { $a.tests += [int]$s.tests; $a.ok += [int]$s.tests - [int]$s.failures - [int]$s.errors - [int]$s.skipped }
  }
  Pop-Location
  "$nom;$($o.tests);$($o.echecs);$compilOutil;$($a.ok);$($a.tests);$compilAuteur" | Add-Content $courbe
  return @{ outilOk = ($compilOutil -and $o.echecs -eq 0) }
}

if ($RelanceSeule) {
  # Reprise apres interruption : seulement la relance B-R de l'etape donnee, dans la meme session.
  $etape = $RelanceSeule
  $log = Join-Path $journal "log-$etape-R.jsonl"
  if (Test-Path $log) { Rename-Item $log "log-$etape-R-interrompu.jsonl"; if (Test-Path "$log.stderr.txt") { Rename-Item "$log.stderr.txt" "log-$etape-R-interrompu.jsonl.stderr.txt" } }
  Invoke-Outil "$etape-R" (Join-Path $prompts "B-R.txt") $true
  Push-Location $wt; git add -A 2>$null; git commit -q -m "exp($Outil-B): $etape relance B-R" 2>$null; Pop-Location
  Test-Etape "$etape-R" | Out-Null
  "FIN : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
  return
}
for ($n = $Debut; $n -le 9; $n++) {
  $etape = "B-$n"
  Invoke-Outil $etape (Join-Path $prompts "$etape.txt") ($n -gt 0)
  if ($n -eq 0) { continue }
  Push-Location $wt; git add -A 2>$null; git commit -q -m "exp($Outil-B): $etape" 2>$null; Pop-Location
  $t = Test-Etape $etape
  if (-not $t.outilOk) {
    Invoke-Outil "$etape-R" (Join-Path $prompts "B-R.txt") $true
    Push-Location $wt; git add -A 2>$null; git commit -q -m "exp($Outil-B): $etape relance B-R" 2>$null; Pop-Location
    Test-Etape "$etape-R" | Out-Null
  }
}
"FIN : $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" | Add-Content $horo
