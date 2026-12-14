# CS2 3D Mobile Demo Player

Android-first prototype for a mobile Counter-Strike 2 demo analysis viewer.

## Current prototype
- Mobile landscape-friendly tactical 3D-style scene
- Local `.dem` file picker
- Playback controls and timeline UI
- First-person / free-camera interface controls
- GitHub Actions APK build

## Important
This first build is a UI and interaction prototype. It does **not yet decode CS2 demo files or reproduce the original game renderer**. Demo parsing, event extraction, accurate map geometry, and synchronized player POV playback are subsequent engineering milestones.

## Build
Push to GitHub and open **Actions → Build Android APK**. Download the APK from the successful workflow run's artifacts.
