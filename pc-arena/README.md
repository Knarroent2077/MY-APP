# NEON STRIKE — Drone Arena

A standalone desktop/browser sci-fi FPS arena. The targets are fictional training drones; all emitters and effects are fictional and non-graphic.

## Play in a browser
Open \`index.html\` in a modern desktop browser, or use the GitHub Pages deployment when its workflow has finished.

## Windows desktop build
The repository includes an Electron wrapper. To build locally:

1. Install Node.js 20 or newer.
2. Open a terminal in this folder.
3. Run \`npm install\`.
4. Run \`npm start\` to play.
5. Run \`npm run dist:win\` to create the Windows installer in \`dist/\`.

A GitHub Actions workflow also builds a Windows installer and uploads it as an artifact.

## Controls
- **W A S D** — move
- **Mouse** — look around
- **Left mouse button** — send an energy pulse
- **R** — recharge the selected emitter
- **1 / 2 / 3** — switch emitter
- **Shift** — sprint
- **Esc** — pause

## Modes
- **Quick Match** — 90-second score challenge
- **Survival** — endless waves
- **Training** — practice without a timer or incoming damage

## Progress and cosmetics
Credits and pilot progress are saved locally on the device. Cosmetic collections have a fixed, visible reward order. There are no random drops, betting, real-money purchases, accounts, analytics, or multiplayer services.
