# AIMCORE
Windows desktop crosshair overlay.

## Requirements
- Windows 10/11
- .NET 8 SDK

## Build
Open `AIMCORE.sln` in Visual Studio 2022 or run:
```powershell
dotnet build AIMCORE/AIMCORE.csproj -c Release
dotnet run --project AIMCORE/AIMCORE.csproj
```

AIMCORE displays a transparent, click-through overlay and keeps it alive in the notification area after the settings window is closed. Use the tray icon to reopen or exit. Some games (especially exclusive-fullscreen titles or games with anti-cheat restrictions) may block third-party overlays. Use only where permitted by the game's rules.

## Features
- 20 presets
- Color, opacity, scale, line length, thickness, gap, outline, dot
- Static or gentle animated pulse mode
- Global show/hide hotkey (F8)
- Minimize to tray, optional Windows startup
- Settings saved locally in %AppData%\AIMCORE
