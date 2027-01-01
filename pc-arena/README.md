# NEON STRIKE — Drone Arena

Updated desktop FPS arena prototype with a procedural 3D-style raycast renderer.

## Latest visual update
- Textured red-brick masonry and concrete wall panels, plus a worn tiled arena floor.
- Perspective floor shading, lighting, and subtle glossy floor reflections.
- Vertical mouse look (look up and down) as well as horizontal look.
- A detailed fictional first-person energy carbine with a classic FPS rifle-inspired silhouette.
- Cosmetic skin and case menus are hidden for this version; the armory now focuses on the three selectable carbines.

## Play in a browser
Open `index.html` in a modern desktop browser.

## Windows desktop build
1. Install Node.js 20 or newer.
2. Open a terminal in this folder.
3. Run `npm install`.
4. Run `npm start` to play.
5. Run `npm run dist:win` to create the Windows installer in `dist/`.

GitHub Actions builds a Windows installer and uploads it as an artifact.

## Controls
- **W A S D** — move
- **Mouse left/right** — turn
- **Mouse up/down** — look vertically
- **Left mouse button** — send an energy pulse
- **R** — recharge the selected carbine
- **1 / 2 / 3** — switch carbine
- **Shift** — sprint
- **Esc** — pause

## Modes
- **Quick Match** — 90-second score challenge
- **Survival** — endless waves
- **Training** — practice without a timer or incoming damage

## Progress
Credits, level, experience, and statistics are saved locally on the device. The game has no real-money purchases, loot-box randomness, accounts, analytics, or multiplayer services.
