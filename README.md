# XP LIVE

**A modern Android console streaming studio focused on broadcast design and scene customization.**

XP LIVE is being built in stages. The current stage is dedicated to the complete studio interface and visual production workspace. The streaming engine and real console video input are intentionally excluded until the interface is finished and approved.

## Interface workspace

- Home dashboard with studio status and workspace overview
- Studio editor with switchable portrait 9:16 and landscape 16:9 design canvases
- Direct drag-to-position interaction for overlay layers
- One-tap layer centering and style reset controls
- Four starter scene layouts: Starting, Gameplay, BRB, and Ending
- Create and save additional custom scenes with independent layer collections
- Scene-specific starter overlays and contextual preview labels
- Stream title and category controls
- Overlay layer list with selection, visibility toggles, duplication, reordering, and removal
- Live preview rendering for visible overlay labels
- Selected-layer highlight in the design preview
- Selected-layer controls for name, opacity, scale, and X/Y placement
- Overlay library with text, device-imported image artwork, chat panel, and widget elements
- Persistent Android document access for imported overlay images
- Imported artwork rendered inside the selected image layer preview
- Starter design presets for branding, gamer identity, chat frame, and alerts
- Distinct text, brand, image-slot, chat, widget, and alert layer previews
- Local persistence for stream title, category, active scene, canvas format, and per-scene layer settings
- Settings workspace
- Dark graphite and silver Material Design 3 visual system
- Vector Material icons and responsive Compose layouts

## Development stages

1. **Interface and visual editor** — current stage.
2. Scene customization and overlay editing polish.
3. Interface review and approval.
4. Only after approval: inspect and integrate the existing Remote Play / streaming engine without replacing its working connection logic.
5. End-to-end testing.

## Important scope boundary

The current preview is a design mockup, not a live PS4 feed. No Remote Play connection, video capture, TikTok connection, RTMP streaming, or broadcast engine is included in this stage. These will not be added until the interface work is complete and approved.

## Build

GitHub Actions builds the Android debug APK on pushes to `main`. Download the `XP-LIVE-debug` artifact from the successful workflow run.

## Android

- Package: `com.xplive.studio`
- Minimum SDK: 26
- Compile SDK: 35
- Kotlin + Jetpack Compose
- Material Design 3
