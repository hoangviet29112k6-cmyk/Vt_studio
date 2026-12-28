# Canon Photo Studio — EOS 750D

Android starter project for connecting an Android phone to a Canon EOS 750D over USB OTG.

## Current implementation
- Dark, event-photography studio-style starter screen.
- Detects USB devices attached to the Android phone.
- Requests Android USB permission and attempts to open the selected USB device.
- Lists USB interfaces and endpoint types for connection diagnostics.
- GitHub Actions workflow builds a debug APK and publishes it as an artifact.

## Important status
This is an initial USB-connection/diagnostic build, not yet a complete camera tethering application. It does not yet implement the Canon PTP session, camera event polling, image enumeration/download, automatic presets/LUT processing, frame/logo compositing, or MediaStore export. Those features require protocol implementation and testing with a real EOS 750D and OTG cable. Do not assume that image transfer works until tested on the camera.

## Build
Open this repository in Android Studio, allow Gradle sync, then run the app on an Android phone with USB host/OTG support.

Or use GitHub Actions:
1. Open the Actions tab.
2. Run Build Canon Photo Studio APK (or push a commit to main).
3. Download the CanonPhotoStudio-debug-apk artifact from the completed run.

## Camera test checklist
- Use a USB OTG adapter and a data-capable USB cable.
- Turn off camera Wi-Fi/NFC during USB testing.
- Set Auto Power Off to Disable temporarily.
- Connect the EOS 750D, unlock the phone, and grant USB access when prompted.
- Check the app's USB diagnostics before implementing/testing PTP.

Package: vn.canonphotobridge
