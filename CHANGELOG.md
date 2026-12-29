# Changelog

All notable changes to Densha are recorded here. Release notes are taken
from the matching version section when a `densha-v*` tag is pushed.

## 1.0.4 - 2026-12-29

### Fixed
- Push notifications now arrive: Densha's FCM pushes go through the
  Densha push relay (`densha-push.11ax.net`) instead of the upstream
  SubwayTooter relay, and existing subscriptions migrate automatically.
- Fixed notifications showing as "unknown notification" and push
  subscriptions registering with no enabled alert types in release builds.

### Changed
- Release builds are minified and resource-shrunk with R8, cutting the
  AAB from ~44.7 MB to ~33.1 MB and the APK from ~52.7 MB to ~35.1 MB;
  Play receives the deobfuscation mapping.
- Release workflow publishes release notes from this changelog to the
  GitHub Release and Google Play, and uploads to Play as drafts.

### Added
- Public Child Safety (CSAE) standards page for Google Play.

## 1.0.3 - 2026-12-27

### Changed
- Release builds now upload to the Google Play open testing track (`beta`)
  instead of internal testing.

## 1.0.2 - 2026-12-27

### Fixed
- Admin report notifications now show both the reporter and the reported
  account (for example "Alice reported Bob"), and the reported account card
  opens that account's profile.
- Removed the duplicated "reported." suffix in the notification list.

## 1.0.1 - 2026-12-27

### Fixed
- Target Android 16 (API level 36) to meet Google Play's target API level
  requirement.

### Changed
- Updated GitHub Actions workflow dependencies to Node 24-compatible
  releases.

## 1.0.0 - 2026-12-27

First release of the Densha fork.

### Branding
- Renamed the app to Densha with new launcher and splash icons.
- Application IDs are `io.github.tribela.densha` (FCM) and
  `io.github.tribela.densha.noFcm` (no FCM).
- Updated the privacy policy, About screen, README, OAuth client name and
  callback scheme, User-Agent, export file names, bug report metadata, and
  release links for Densha.

### Features
- Native Mastodon API translation rendered like the Mastodon web client,
  with target language, loading state, and show-original toggle.
- Mastodon 4.4 quote posts: nested quote rendering, composing quotes,
  quote notifications, and Misskey quote fallbacks with mute/filter checks.
- Profile media gallery tab and per-column media grid.
- Improved hashtag menus, cross-account actions, and account selection.
- Optimistic rendering for seeded columns and profile headers.
- Parallel and non-blocking API loading; HTTP caching follows server
  Cache-Control/ETag/Vary headers.
- Theme contrast and readability fixes, including code blocks and faint
  secondary text.

### Tooling
- Added GitHub Actions CI and signed release workflows.
- Local debug and release builds share one signing key across machines.
