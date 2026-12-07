# Privacy Policy — Dashing Magnifier

**Last updated:** December 7, 2026

## Overview

Dashing Magnifier ("the App") is a free, open-source magnifier utility for Android. The App is designed with privacy in mind and does **not** collect, transmit, or share any personal data.

## Camera Permission

The App requires access to your device's camera solely to provide live magnification functionality. Camera frames are processed entirely on-device in real time and are **never** recorded, stored, uploaded, or transmitted to any server.

When you tap **Save** on a captured snapshot, it is saved **locally** to your device's photo gallery (via Android MediaStore). A snapshot stays on your device until you choose to send it: with **Share** it goes to the app you pick, and with **Text** it goes to Google Lens.

## Google Lens (the Text button)

When you tap **Text** on a captured snapshot, the App gives that one image to the Google app on your device. The Google app opens it in Google Lens, where you can copy, translate or listen to the text. From that point, Google handles the image under the [Google Privacy Policy](https://policies.google.com/privacy). The App sends an image to Google only when you tap **Text**. The App itself has no internet access.

## Data Collection

The App does **not**:

- Collect or store personal information
- Use analytics, tracking, or telemetry of any kind
- Contain advertisements
- Make network requests of any kind
- Use third-party SDKs that collect data

## Data Storage

The App stores a small amount of user preferences (zoom level, exposure, torch state) locally on-device using Android SharedPreferences. This data is private to the App, never leaves the device, and is deleted when the App is uninstalled.

When you send a snapshot with **Share** or **Text**, the App writes a copy to its private cache so that the other app can read it. Each time you send a new snapshot, the App deletes copies older than one hour. Android can also clear this cache at any time.

## Third-Party Services

The App connects to no server and uses no third-party service. An image leaves the App only when you tap **Share** or **Text** (see above).

## Children's Privacy

The App does not knowingly collect any data from children. Since the App collects no data at all, it is safe for use by all age groups.

## Changes to This Policy

If this privacy policy is updated, the revised version will be posted in this repository with an updated date.

## Contact

If you have questions about this privacy policy, please open an issue in the [GitHub repository](https://github.com/dashing-ws/dashing-magnifier).
