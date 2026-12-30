<p align="center"><img src="assets/logo.svg" alt="X LAUNCHER logo" width="180"></p>

# X LAUNCHER 1.0.0 — X GREEN VOID

[English](README.md) | [فارسی](README.fa.md)

Professional Minecraft Java launcher for Windows 10/11. Persian RTL primary, English toggle. Black/green gaming theme (`#101010`, `#16C75A`, `#00FF66`, `#FF8A24`).


<p align="center"><a href="https://muse.ai/files/1494609570405247/2802497983537490/369a4vzyivfgirxe311nq9mj/X-Launcher-1.0.0.zip"><img src="https://img.shields.io/badge/%E2%AC%87%20Download%20X%20LAUNCHER%201.0.0-16C75A?style=for-the-badge" alt="Download X LAUNCHER 1.0.0"></a></p>

> **Direct download:** [https://muse.ai/files/1494609570405247/2802497983537490/369a4vzyivfgirxe311nq9mj/X-Launcher-1.0.0.zip](https://muse.ai/files/1494609570405247/2802497983537490/369a4vzyivfgirxe311nq9mj/X-Launcher-1.0.0.zip) — one click, ready-to-run ZIP (JAR + installer). Link expires **2027-01-01**; after that use Code → Download ZIP or build from source.

## One-Command Install (PowerShell)
Open PowerShell, paste this one line and press Enter. It downloads X LAUNCHER by itself, saves it fully in `%USERPROFILE%\X-Launcher`, installs Java 21 if missing, puts an **X LAUNCHER** shortcut on your Desktop and Start Menu, and launches it:

```powershell
irm https://raw.githubusercontent.com/amirhazbavi14/x-launcher/main/install-online.ps1 | iex
```

![Screenshot](docs/screenshot.png)

## Features
- **Dashboard** with Minecraft artwork, profile, news, quick settings and a real PLAY button that launches the Minecraft process.
- **Installation engine**: official Mojang piston-meta manifest, install/repair any version (1.21.1 primary), client + libraries + natives + assets, SHA1 verification, resumable downloads, progress + logs.
- **Loaders**: Vanilla and Fabric (official Fabric meta API) fully; Forge/NeoForge via their official installers (guided in-app, shared mods folder).
- **Accounts**: offline profiles; Microsoft device-code login (Xbox Live → XSTS → Minecraft services, ownership checked) using your own Azure Client ID in Settings. No auth bypass, no plain-text passwords.
- **Profile stats**: real playtime/sessions tracked from game process start/end, stored in SQLite.
- **Skins**: upload 64x64/64x32 PNG, front render preview, local history.
- **Mod manager**: import/enable/disable/remove/search, `fabric.mod.json` dependency check, one-click Sodium + Lithium + FerriteCore + ImmediatelyFast from Modrinth with version/loader compatibility.
- **Mod Store**: 200 mods, catalog refreshed **every day** by GitHub Actions (`mods/catalog.json` in this repo, generated from Modrinth API), installable from inside the launcher. Bundled catalog works offline.
- **X-Ray**: optional resource-pack generator, configurable visible blocks, disabled by default.
- **Low-end optimization**: hardware detection, RAM recommendation/allocation, JVM args, presets Potato PC/Low/Balanced/High/Custom, writes `options.txt`.
- **Servers**: CRUD, favorites, real Server List Ping status, quick connect.
- **Live monitor**: real CPU/RAM/process status. FPS is shown as N/A because vanilla does not expose it.
- **Recording**: FFmpeg screen recording (360p–1080p, 24/30/60 FPS), history in SQLite. Install FFmpeg: `winget install Gyan.FFmpeg`.
- **Worlds**: detect saves, backup/restore/import/export/delete with confirmation.
- **Settings**: language, RAM, Java path, directories, Azure Client ID, mod catalog URL, animations/notifications/auto-update. Persisted in SQLite.

## Download & Install Tutorial (Windows)
📖 Full step-by-step guide with troubleshooting: **[docs/download-guide.md](docs/download-guide.md)** (Persian + English)

1. **Download** `X-Launcher-1.0.0.zip` and extract it (or Code → Download ZIP on GitHub for the source). Inside you will find `X-Launcher.jar` and `install.ps1`.
2. **Java 21**: the installer checks/installs it via winget, or run `winget install --id EclipseAdoptium.Temurin.21.JDK --scope user` and verify with `java -version`.
3. **Install**: right-click `install.ps1` → Run with PowerShell. It copies the launcher to `%LOCALAPPDATA%\X-Launcher`, creates Desktop + Start Menu shortcuts and starts it.
   - Or run directly: `java -jar X-Launcher.jar`
4. **First launch**: create an offline profile, or sign in with Microsoft using your own Azure Client ID in Settings.
5. **Install Minecraft**: pick **1.21.1** + Vanilla/Fabric and press install/play; files come from official Mojang servers with SHA1 verification and resume.
6. **Play**: press the green PLAY button; playtime/sessions are tracked automatically.
7. **Mod Store**: install any of the 200 catalog mods from inside the launcher (compatibility checked); Sodium, Lithium, FerriteCore and ImmediatelyFast are one-click.

Uninstall: `uninstall.ps1` (game data in `%APPDATA%\.x-launcher` is kept).

## Build
Requires JDK 21 + Maven:
```bash
mvn -DskipTests package
java -jar target/X-Launcher.jar
java -jar target/X-Launcher.jar --smoke          # self test
java -jar target/X-Launcher.jar --install 1.21.1 fabric
```

## Honest limitations
- UI is Swing with the X GREEN VOID theme (JavaFX not bundled); fully functional, Persian RTL.
- No Windows EXE/installer binary yet: JAR + `install.ps1` is the deliverable; GitHub Actions builds the JAR on Windows.
- Microsoft login needs your own Azure app Client ID (public client, `XboxLive.signin` scope) and a Microsoft account that owns Minecraft Java.
- Forge/NeoForge use their official installers; Fabric/Vanilla are fully automatic.
- Token storage is obfuscated locally, not OS-keychain grade.
- X-Ray is forbidden on many servers; use only where allowed.

## Mod Store daily update
`.github/workflows/update-mods.yml` runs daily, executes `scripts/update_mods.py`, regenerates `mods/catalog.json` with 200 mods from Modrinth and commits it. The launcher fetches that file from GitHub raw.
