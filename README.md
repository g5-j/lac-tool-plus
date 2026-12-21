<div align="center">

  <img alt="LAC Tool+ icon" src="images/icon.png" width="120px"/>
  
  # LAC Tool+
  Easily manage [LAC](https://play.google.com/store/apps/details?id=com.MA.LAC) maps, wallpapers and screenshots

  <br>

  [![Download](https://img.shields.io/github/v/tag/g5-j/lac-tool-plus?style=for-the-badge&label=Download&labelColor=blue&color=grey)](https://github.com/g5-j/lac-tool-plus/releases/latest/download/lactool-plus.apk) 
  <sub>
    <br>At least <b>Android 7.0</b> is required<br>
    <br>
    For Android 5.0 & 6.0, the latest available version is [v4.2.4](https://github.com/aliernfrog/lac-tool/releases/download/v4.2.4/lactool.apk). It may receive fixes and minor features.<br>
  </sub>

  <br>

  [![Download count](https://img.shields.io/github/downloads/g5-j/lac-tool-plus/total?style=for-the-badge&label=Download%20Count)](https://github.com/g5-j/lac-tool-plus/releases)
  [![Build status](https://img.shields.io/github/actions/workflow/status/g5-j/lac-tool-plus/commit.yml?style=for-the-badge&label=Build%20status)](https://github.com/g5-j/lac-tool-plus/actions/workflows/commit.yml)

  ---

  <img alt="LAC Tool+ screenshot (dark)" src="images/maps.jpg" width="150px"/>
  <img alt="LAC Tool+ screenshot (light)" src="images/maps_light.jpg" width="150px" style="margin-left: 16px;"/>
  
</div>

## 💡 Features

### Maps
- 📥 Import, export, share, rename and duplicate maps
- 🏷️ Edit map options and roles
- 🎨 Create, rename, recolor and delete map roles
- 🪧 Edit Holo Sign coordinates and text
- 🔎 Filter map objects by name, then remove matching objects
- 🔀 Merge multiple maps, choose a base map, adjust map positions and select which object groups to include
- 🖼️ View, set and remove map thumbnails
- ↕️ Sort maps by name, date or size, and switch between list and grid layouts

### Storage and access
- 🔐 Multiple storage access methods, including Android file access, all-files access, Shizuku and root
- ⚙️ Root access through the standard `su` interface, compatible with root solutions such as KernelSU, APatch and Magisk when they provide a working `su` service
- 🦝 Support for Shizuku and compatible Shizuku implementations/forks

### Media and appearance
- 📱 Manage custom wallpapers for the in-game cellphone
- 📷 View and manage screenshots taken using the in-game cellphone
- 🎨 Material You Expressive design with appearance and theme settings
- ⚡ Improved map-list scrolling and thumbnail loading through more efficient list handling and thumbnail caching
- 🌐 Multiple language support (help translate on [Crowdin](https://crowdin.com/project/lac-tool))

## 🧩 About this fork

LAC Tool+ is a community-maintained fork of [aliernfrog/lac-tool](https://github.com/aliernfrog/lac-tool), the original LAC Tool project created by [aliernfrog](https://github.com/aliernfrog).

This fork builds on the original project and includes additional changes, improvements and features. The original author and project remain credited, and the applicable open-source license and notices are retained.

We respect the original project's creator and maintainers. If the original maintainer asks us to take this fork down, we will respect that request and remove it.

LAC Tool+ is an independent community project and is not an official app from the developers of Los Angeles Crimes.

## 🌍 Translations

You can help translate LAC Tool+ on [Crowdin](https://crowdin.com/project/lac-tool).

[![Crowdin](https://badges.crowdin.net/lac-tool/localized.svg)](https://crowdin.com/project/lac-tool)

## 🦝 Shizuku support

[Shizuku](https://github.com/thedjchi/Shizuku) lets other apps use elevated permissions through Android Debug Bridge or root access.

LAC Tool+ supports Shizuku and compatible implementations. The Shizuku access method can be enabled or disabled anytime from settings. It may be enabled automatically when the app cannot access LAC data through another available method; the app will guide you through setup when needed.

> [!NOTE]
> The original Shizuku project may have compatibility issues on some newer Android versions or MediaTek devices. You can try the [thedjchi/Shizuku fork](https://github.com/thedjchi/Shizuku), or another compatible fork you trust.
>
> <sub>LAC Tool+ also supports [original Shizuku](https://github.com/RikkaApps/Shizuku). You can continue using it if it works correctly on your device.</sub>

## ⚙️ Root support

LAC Tool+ supports root access through the standard Android `su` command. It does not require a specific root manager or a dedicated manager API.

The root access method is compatible with root solutions such as [KernelSU](https://github.com/tiann/KernelSU), [APatch](https://github.com/bmax121/APatch) and [Magisk](https://github.com/topjohnwu/Magisk), as long as the installed solution provides a working `su` service and grants LAC Tool+ superuser access.

To use root access:

1. Make sure your device already has a working root solution installed.
2. Open **LAC Tool+ → Settings → Storage**.
3. Open **Storage access type** and select **Root**.
4. When your root manager asks for permission, grant superuser access to LAC Tool+.
5. Return to the app and use the storage features.

> [!NOTE]
> Root access is not enabled by installing LAC Tool+ alone. Your device must already be rooted, and the root manager must allow the app to run `su` commands.
>
> If root access is denied or unavailable, check the superuser permission in your root manager and make sure its `su` service is running. You can also switch to another available storage access method in the app settings.

## 🩹 Project structure

LAC Tool+ is based on the original [LAC Tool](https://github.com/aliernfrog/lac-tool) codebase and uses shared components from ["PF Tool"](https://github.com/aliernfrog/pf-tool). To avoid maintaining duplicated shared code across apps, common components are provided through the `pf-tool` repository: [pftool-shared-base](https://github.com/aliernfrog/pf-tool/tree/main/shared) and [pftool-shared-extra](https://github.com/aliernfrog/pf-tool/tree/main/pftool-shared).

## ⚖️ License

LAC Tool+ is licensed under the GNU General Public License v3.0 (GPL-3.0), in accordance with the original project's licensing. See [LICENSE.md](LICENSE.md) for the full license text and details.

If you distribute a modified version, you must comply with the GPL-3.0 terms, including making the corresponding source code available as required by the license.

## 🔧 Building

<details>
  <summary>Using GitHub Actions</summary>

  - Fork or clone this repository
  - For release builds, add the signing values under **Repository settings > Secrets and variables > Actions > Repository secrets**:
    - `KEYSTORE_ALIAS`
    - `KEYSTORE_BASE64` (generate it with `openssl base64 -in keystore.jks`)
    - `KEYSTORE_PASSWORD`
    - `KEY_PASSWORD`
  - Push a commit to run the Debug build workflow, or manually start it from the Actions tab.
  - To create a release build, push a version tag matching the release workflow pattern. Tags matching `v**` (without a hyphen) create a stable release; tags matching `v**-alpha**` create an alpha release.

</details>
<details>
  <summary>Locally</summary>

  - Clone the repository
  - Add a signing config if you want to build a signed release APK
  - Build APK:
    - Release variant: `./gradlew assembleRelease`
    - Debug variant: `./gradlew assembleDebug`

</details>
<details>
  <summary>Properties</summary>
  
  The following properties can be set in `local.properties`:
  
  - `laclibPath` -> Path to a local [LACLib](https://github.com/aliernfrog/laclib) JAR (optional)
  - `pftoolSharedBaseLibPath` -> Path to a local [pftool-shared-base](https://github.com/aliernfrog/pf-tool/tree/main/shared) AAR (optional)
  - `pftoolSharedExtraLibPath` -> Path to a local [pftool-shared-extra](https://github.com/aliernfrog/pf-tool/tree/main/pftool-shared) AAR (optional)

</details>
