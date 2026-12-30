# X LAUNCHER online installer - one command, downloads and installs everything
$ErrorActionPreference = "Stop"
Write-Host "X LAUNCHER online installer v1.0.2" -ForegroundColor Green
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
# java -version writes to stderr; with ErrorActionPreference Stop that becomes a
# terminating NativeCommandError, so the check runs with Continue + try/catch.
function Get-JavaMajor {
  param([string]$JavaExe = "java")
  $prev = $ErrorActionPreference
  try {
    $ErrorActionPreference = "Continue"
    if ($JavaExe -eq "java" -and -not (Get-Command java -ErrorAction SilentlyContinue)) { return 0 }
    $out = & $JavaExe -version 2>&1 | ForEach-Object { $_.ToString() }
    $line = $out | Select-Object -First 1
    if (-not $line) { return 0 }
    if ($line -match '"1\.(\d+)') { return [int]$Matches[1] }
    if ($line -match '"(\d+)') { return [int]$Matches[1] }
    return 0
  } catch {
    return 0
  } finally {
    $ErrorActionPreference = $prev
  }
}
function Find-Javaw21 {
  $roots = @((Join-Path $dest "jdk21"), "$env:LOCALAPPDATA\Programs\Eclipse Adoptium", "$env:ProgramFiles\Eclipse Adoptium")
  foreach ($root in $roots) {
    if (-not (Test-Path $root)) { continue }
    $cands = Get-ChildItem -Path $root -Filter "javaw.exe" -Recurse -ErrorAction SilentlyContinue |
      Sort-Object FullName -Descending
    foreach ($cand in $cands) {
      $javaExe = Join-Path $cand.Directory.FullName "java.exe"
      if ((Test-Path $javaExe) -and (Get-JavaMajor $javaExe) -ge 21) { return $cand.FullName }
    }
  }
  $cmd = Get-Command javaw -ErrorAction SilentlyContinue
  if ($cmd) {
    $javaExe = Join-Path (Split-Path $cmd.Source) "java.exe"
    if ((Test-Path $javaExe) -and (Get-JavaMajor $javaExe) -ge 21) { return $cmd.Source }
  }
  return $null
}

function Install-Java21Direct {
  $jdkDir = Join-Path $dest "jdk21"
  $existing = Get-ChildItem -Path $jdkDir -Filter "javaw.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($existing) {
    $javaExe = Join-Path $existing.Directory.FullName "java.exe"
    if ((Test-Path $javaExe) -and (Get-JavaMajor $javaExe) -ge 21) { return $existing.FullName }
  }
  Write-Host "Downloading Temurin JDK 21 directly from Adoptium (no admin needed)..."
  $jdkZip = Join-Path $env:TEMP "temurin-jdk21.zip"
  $jdkExtract = Join-Path $env:TEMP "temurin-jdk21-extract"
  $url = "https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse"
  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
  Invoke-WebRequest -Uri $url -OutFile $jdkZip -UseBasicParsing
  if (Test-Path $jdkExtract) { Remove-Item $jdkExtract -Recurse -Force }
  New-Item -ItemType Directory -Force $jdkExtract | Out-Null
  Expand-Archive -Path $jdkZip -DestinationPath $jdkExtract -Force
  $javawFound = Get-ChildItem -Path $jdkExtract -Filter "javaw.exe" -Recurse | Select-Object -First 1
  if (-not $javawFound) { throw "javaw.exe not found in downloaded JDK 21" }
  $jdkHome = Split-Path (Split-Path $javawFound.FullName)
  if (Test-Path $jdkDir) { Remove-Item $jdkDir -Recurse -Force }
  New-Item -ItemType Directory -Force $jdkDir | Out-Null
  Copy-Item -Path (Join-Path $jdkHome "*") -Destination $jdkDir -Recurse -Force
  Remove-Item $jdkZip -Force -ErrorAction SilentlyContinue
  Remove-Item $jdkExtract -Recurse -Force -ErrorAction SilentlyContinue
  $javawLocal = Join-Path $jdkDir "bin\javaw.exe"
  $javaLocal = Join-Path $jdkDir "bin\java.exe"
  if (-not (Test-Path $javawLocal)) { throw "JDK 21 extract failed: $javawLocal missing" }
  if ((Get-JavaMajor $javaLocal) -lt 21) { throw "Downloaded JDK is not version 21" }
  Write-Host "Java 21 saved to $jdkDir"
  return $javawLocal
}
$javaMajor = Get-JavaMajor
Write-Host "Detected Java major version: $javaMajor"
if ($javaMajor -lt 21) {
  Write-Host "Java 21 is required. Installing Temurin JDK 21 via winget..."
  $winget = Get-Command winget -ErrorAction SilentlyContinue
  if ($winget) {
    $prev = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    winget install --id EclipseAdoptium.Temurin.21.JDK --scope user --accept-source-agreements --accept-package-agreements
    $ErrorActionPreference = $prev
    $env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")
  } else {
    Write-Host "winget not found; using direct JDK download instead."
  }
}
$javaw = Find-Javaw21
if (-not $javaw) {
  Write-Host "winget did not provide Java 21. Falling back to direct download..."
  $javaw = Install-Java21Direct
}
if (-not $javaw) { throw "Java 21 javaw.exe not found. Check your internet and run the command again." }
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
