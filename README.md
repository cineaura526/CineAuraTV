<div align="center">

<img src="screenshots/logo.jpg" width="140" alt="CineAura logo">

# CineAura TV

**Movies, series and anime on your Android TV, built for the remote.**

[**Download the latest APK**](https://github.com/Cineaura526/CineAuraTV/releases/latest)

</div>

## Features

- **Made for TV:** D-pad navigation, profiles with PIN lock, a kids mode and an OLED black theme.
- **Player:** quality filters, audio passthrough, subtitle styling and delay controls, Skip Intro and Next Episode.
- **Sources:** plugins, Stremio addons, Real-Debrid, AllDebrid and TorBox. P2P can be switched off.
- **Sync:** Trakt and Simkl.
- **Phone control:** pair with a QR code to manage setup and use your phone as a remote.

## Install

Requires Android 8.0 or newer.

1. Download the `.apk` file from [Releases](https://github.com/Cineaura526/CineAuraTV/releases/latest).
2. Send it to your TV with a file transfer app, or run `adb install -r <file>.apk`.
3. Open **CineAura** from your TV's apps.

## Build from source

You need JDK 17 and the Android SDK (API 36).

```bash
git clone https://github.com/Cineaura526/CineAuraTV.git
cd CineAuraTV
./gradlew assembleRelease
```

## Disclaimer

CineAura does not host or distribute any media. Content comes from plugins and addons that you add. Follow the copyright laws where you live.

CineAura uses the Trakt and TMDB APIs but is not endorsed or certified by either.
