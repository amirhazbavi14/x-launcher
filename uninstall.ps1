# X LAUNCHER uninstaller (keeps game data in %APPDATA%\.x-launcher)
$dir = Join-Path $env:LOCALAPPDATA "X-Launcher"
Remove-Item $dir -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item (Join-Path ([Environment]::GetFolderPath("Desktop")) "X LAUNCHER.lnk") -Force -ErrorAction SilentlyContinue
Remove-Item (Join-Path $env:APPDATA "Microsoft\Windows\Start Menu\Programs\X LAUNCHER.lnk") -Force -ErrorAction SilentlyContinue
Write-Host "X LAUNCHER removed. Game data kept in $env:APPDATA\.x-launcher"
