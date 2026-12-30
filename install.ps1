# X LAUNCHER 1.0.0 installer for Windows 10/11
$ErrorActionPreference = "Stop"
Write-Host "X LAUNCHER installer v1.0.0"
$dir = Join-Path $env:LOCALAPPDATA "X-Launcher"
New-Item -ItemType Directory -Force $dir | Out-Null
# Check Java 21
$java = Get-Command java -ErrorAction SilentlyContinue
$ok = $false
if ($java) { $v = & java -version 2>&1 | Select-Object -First 1; if ($v -match '"21') { $ok = $true } }
if (-not $ok) {
  Write-Host "Installing Java 21 (Temurin) via winget..."
  winget install --id EclipseAdoptium.Temurin.21.JDK --scope user --accept-source-agreements --accept-package-agreements
}
$jar = Join-Path $PSScriptRoot "X-Launcher.jar"
if (-not (Test-Path $jar)) { $jar = Join-Path (Get-Location) "target\X-Launcher.jar" }
if (-not (Test-Path $jar)) { throw "X-Launcher.jar not found next to install.ps1" }
Copy-Item $jar (Join-Path $dir "X-Launcher.jar") -Force
$javaw = (Get-Command javaw -ErrorAction SilentlyContinue).Source
if (-not $javaw) { $javaw = "javaw" }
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
