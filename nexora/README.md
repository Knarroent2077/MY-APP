# NEXORA

NEXORA is a lightweight installable daily assistant (PWA) for phones and desktop browsers.

## Features
- Daily tasks with priority and completion progress
- Events and date/time planner
- Local notes
- Custom lists and a reusable work-shift checklist
- Focus timer with work/break modes
- Search across tasks, notes and events
- Installable app shell and offline caching
- Responsive layout and reduced-motion support

## Run
Open `index.html` through a local static server or publish this folder with GitHub Pages. For installation, open the HTTPS site in a supported browser and choose **Add to Home screen / Install app**.

## Privacy
All user content is stored in browser `localStorage` on the current device. There is no account, cloud sync, analytics, location tracking or backend. Clearing browser data may erase saved content; export/backup is not currently included.

## Performance
The interface uses lightweight CSS and browser-native JavaScript, with transform/opacity transitions and responsive layout. Displays that support 120 Hz can render at their available refresh rate, but actual frame rate depends on device, browser, power mode and system load. No app can guarantee zero stutter on every device.
