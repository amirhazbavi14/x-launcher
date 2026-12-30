# X LAUNCHER 1.0.0 online installer - one command, downloads and installs everything
$ErrorActionPreference = "Stop"
Write-Host "X LAUNCHER online installer v1.0.0" -ForegroundColor Green
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$zipUrl = "https://muse.ai/files/1494609570405247/2802497983537490/369a4vzyivfgirxe311nq9mj/X-Launcher-1.0.0.zip"
$dest = Join-Path $env:USERPROFILE "X-Launcher"
$tmp = Join-Path $env:TEMP "x-launcher-install"
$zip = Join-Path $tmp "X-Launcher-1.0.0.zip"
$extract = Join-Path $tmp "extracted"

# 1) Download the ready-to-run ZIP
Write-Host "Downloading X LAUNCHER..."
if (Test-Path $tmp) { Remove-Item $tmp -Recurse -Force }
New-Item -ItemType Directory -Force $extract | Out-Null
try {
  Invoke-WebRequest -Uri $zipUrl -OutFile $zip -UseBasicParsing
} catch {
  Write-Host "Download failed. The direct link expires 2027-01-01." -ForegroundColor Red
  Write-Host "Fallback: open https://github.com/amirhazbavi14/x-launcher and use the download button there."
  throw
}

# 2) Extract and save fully into %USERPROFILE%\X-Launcher
Write-Host "Extracting to $dest ..."
Expand-Archive -Path $zip -DestinationPath $extract -Force
$jarFound = Get-ChildItem -Path $extract -Filter "X-Launcher.jar" -Recurse | Select-Object -First 1
if (-not $jarFound) { throw "X-Launcher.jar not found inside the downloaded ZIP" }
$srcDir = $jarFound.Directory.FullName
New-Item -ItemType Directory -Force $dest | Out-Null
Copy-Item -Path (Join-Path $srcDir "*") -Destination $dest -Recurse -Force
$jar = Join-Path $dest "X-Launcher.jar"
if (-not (Test-Path $jar)) { throw "Install failed: $jar was not saved" }
Write-Host "Saved to $dest"

# 3) Check Java 21, install it with winget if missing or too old
function Get-JavaMajor {
  $j = Get-Command java -ErrorAction SilentlyContinue
  if (-not $j) { return 0 }
  $line = (& java -version 2>&1 | Select-Object -First 1).ToString()
  if ($line -match '"(\d+)') { return [int]$Matches[1] }
  return 0
}
if ((Get-JavaMajor) -lt 21) {
  Write-Host "Installing Java 21 (Temurin) via winget..."
  $winget = Get-Command winget -ErrorAction SilentlyContinue
  if (-not $winget) { throw "winget not found. Install Java 21 from https://adoptium.net then run this command again." }
  winget install --id EclipseAdoptium.Temurin.21.JDK --scope user --accept-source-agreements --accept-package-agreements
  $env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")
}
$javaw = (Get-Command javaw -ErrorAction SilentlyContinue).Source
if (-not $javaw) {
  $cand = Get-ChildItem -Path "$env:LOCALAPPDATA\Programs\Eclipse Adoptium", "$env:ProgramFiles\Eclipse Adoptium" -Filter "javaw.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($cand) { $javaw = $cand.FullName }
}
if (-not $javaw) { throw "javaw.exe not found after Java install. Restart PowerShell and run the command again." }
Write-Host "Java OK: $javaw"

# 4) Desktop + Start Menu shortcuts named X LAUNCHER
$icon = Get-ChildItem -Path $dest -Filter "*.ico" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
$shell = New-Object -ComObject WScript.Shell
$desktop = [Environment]::GetFolderPath("Desktop")
$startMenu = Join-Path $env:APPDATA "Microsoft\Windows\Start Menu\Programs"
foreach ($loc in @($desktop, $startMenu)) {
  $lnkPath = Join-Path $loc "X LAUNCHER.lnk"
  if (Test-Path $lnkPath) { Remove-Item $lnkPath -Force }
  $lnk = $shell.CreateShortcut($lnkPath)
  $lnk.TargetPath = $javaw
  $lnk.Arguments = "-jar `"$jar`""
  $lnk.WorkingDirectory = $dest
  $lnk.Description = "X LAUNCHER - Minecraft Launcher"
  if ($icon) { $lnk.IconLocation = $icon.FullName }
  $lnk.Save()
  Write-Host "Shortcut created: $lnkPath"
}

# 5) Clean temp files and launch
Remove-Item $tmp -Recurse -Force -ErrorAction SilentlyContinue
Write-Host "Done! X LAUNCHER is on your Desktop. Starting it now..." -ForegroundColor Green
Start-Process $javaw -ArgumentList "-jar", "`"$jar`"" -WorkingDirectory $dest
