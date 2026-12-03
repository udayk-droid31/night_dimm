# NightDim

Makes your screen dimmer than Android's minimum brightness. Black see-through
layer over everything (status bar and notification panel included), with a
slider and a Quick Settings tile. No internet permission, no data collected.

## 1. Get the APK (pick one)

### Option A - Android Studio (on a laptop)
1. Install Android Studio, then File > Open > select this `NightDim` folder.
2. Wait for "Gradle sync" to finish (first time downloads stuff, needs internet).
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Click "locate" in the popup. The file is `app/build/outputs/apk/debug/app-debug.apk`.

### Option B - GitHub builds it for you (no Android Studio)
1. Make a free GitHub account and a new repository.
2. Upload everything in this folder, including the hidden `.github` folder.
   (If the web uploader skips `.github`: "Add file > Create new file", type the
   name `.github/workflows/build-apk.yml`, paste the contents of that file.)
3. Open the **Actions** tab > "Build APK" > wait for the green tick (3-6 min).
   If it did not start by itself: Run workflow.
4. Open the finished run, download **NightDim-apk** (a zip), unzip it: `app-debug.apk`.

## 2. Install on your Nothing phone
1. Copy `app-debug.apk` to the phone (USB, Drive, Telegram, anything).
2. Open it from the Files app. Allow "Install unknown apps" for that app if asked.
3. Tap Install.

## 3. Turn it on (one time)
1. Open NightDim > "Open Accessibility settings".
2. Installed apps (or Downloaded apps) > "NightDim screen dimmer" > switch ON.
3. If the switch is greyed out / "Restricted setting": NightDim's **App info**
   page > three dots (top right) > **Allow restricted settings**, then retry.
   (Android does this for any app installed from an APK file.)
4. Open NightDim again: use the switch and slider.

Add the tile: swipe down twice > pencil/edit icon > drag "Screen dimmer" in.

## Notes
- Dimness is capped at 85% on purpose so the screen can never go fully black.
- If the screen ever gets too dark to see: Settings > Accessibility >
  NightDim screen dimmer > off. Or uninstall the app.
- It survives reboots (Android restarts accessibility services itself).
- Screenshots may or may not include the dimming, depending on the phone.
