# X LAUNCHER installer for Windows 10/11
$ErrorActionPreference = "Stop"
Write-Host "X LAUNCHER installer v1.0.1"
$dir = Join-Path $env:LOCALAPPDATA "X-Launcher"
New-Item -ItemType Directory -Force $dir | Out-Null
# Check Java 21. java -version writes to stderr; with ErrorActionPreference
# Stop that becomes a terminating NativeCommandError, so use Continue here.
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
  $roots = @("$env:LOCALAPPDATA\Programs\Eclipse Adoptium", "$env:ProgramFiles\Eclipse Adoptium")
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
$javaMajor = Get-JavaMajor
Write-Host "Detected Java major version: $javaMajor"
if ($javaMajor -lt 21) {
  Write-Host "Java 21 is required. Installing Temurin JDK 21 via winget..."
  $winget = Get-Command winget -ErrorAction SilentlyContinue
  if (-not $winget) { throw "winget not found. Install Java 21 from https://adoptium.net then run this again." }
  $prev = $ErrorActionPreference
  $ErrorActionPreference = "Continue"
  winget install --id EclipseAdoptium.Temurin.21.JDK --scope user --accept-source-agreements --accept-package-agreements
  $ErrorActionPreference = $prev
  $env:Path = [Environment]::GetEnvironmentVariable("Path", "Machine") + ";" + [Environment]::GetEnvironmentVariable("Path", "User")
}
$jar = Join-Path $PSScriptRoot "X-Launcher.jar"
if (-not (Test-Path $jar)) { $jar = Join-Path (Get-Location) "target\X-Launcher.jar" }
if (-not (Test-Path $jar)) { throw "X-Launcher.jar not found next to install.ps1" }
Copy-Item $jar (Join-Path $dir "X-Launcher.jar") -Force
$javaw = Find-Javaw21
if (-not $javaw) { throw "Java 21 javaw.exe not found after install. Restart PowerShell and run this again." }
Write-Host "Java OK: $javaw"
$shell = New-Object -ComObject WScript.Shell
foreach ($loc in @([Environment]::GetFolderPath("Desktop"), (Join-Path $env:APPDATA "Microsoft\Windows\Start Menu\Programs"))) {
  $lnk = $shell.CreateShortcut((Join-Path $loc "X LAUNCHER.lnk"))
  $lnk.TargetPath = $javaw
  $lnk.Arguments = "-jar `"$dir\X-Launcher.jar`""
  $lnk.WorkingDirectory = $dir
  $lnk.Save()
}
Write-Host "Installed. Desktop shortcut: X LAUNCHER"
Start-Process $javaw -ArgumentList "-jar", "`"$dir\X-Launcher.jar`""
