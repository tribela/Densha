# Densha

Densha is a fork of [SubwayTooter](https://github.com/tateisu/SubwayTooter), an Android client for Mastodon and compatible services such as Misskey.

## Requirements
- Android 8.0 or later

## Supported SNS service
- Mastodon https://joinmastodon.org/
- Misskey and ActivityPub-compatible services

## Features
- **Multiple account**
- **Multiple column** with freely rearrangement
- **Pseudo account** that can read instance timeline without login
- **Cross account action** that can fav/boost/reply toots or follow users over accounts/instances
- **Emoji** same glyphs as the PC browser version
- **Custom emoji** fully supported
- **Tablet mode** that shows multiple columns at once
- **Many filters** media TL, app mute, word mute, regex filter, etc.
- **Auto CW** that folds very long texts automatically
- **Push notification** (Google Play service required for the FCM build. if not found, this app uses pull notification 15 min period.)
- Native Mastodon API translation, quote posts, and Misskey quote fallbacks

## Install

### from GitHub releases
APK and AAB files are attached to release pages.
- https://github.com/tribela/Densha/releases

### Google Play (fcm flavor)
- Application ID: `io.github.tribela.densha`
- Built and uploaded by `.github/workflows/release.yml` on `densha-v*` tags

### F-Droid / IzzyOnDroid (nofcm flavor)
- Application ID: `io.github.tribela.densha.noFcm`
- F-Droid metadata: `fdroid/metadata/io.github.tribela.densha.noFcm.yml`
- The nofcm build has no Firebase Cloud Messaging dependency.

## Original project and credits
- [SubwayTooter](https://github.com/tateisu/SubwayTooter) by tateisu (upstream)
- Original upstream blog: http://subwaytooter.hatenadiary.jp/
- Original Matrix room: https://matrix.juggler.jp/#/#subwayTooter:matrix.juggler.jp

## License
Apache License 2.0 (see LICENSE). Densha is a fork of SubwayTooter and keeps the original license and attribution.
