# PAQT

**PAQT — parcel tracking, quietly.**

PAQT is an Android parcel-tracking application focused on clear information and a calm interface. Add a tracking number, carrier link, or shipping email to follow deliveries, review scan history, and receive arrival notifications.

## Project status

PAQT is an independent Android fork. It currently retains the original project's API and authentication services while its own application identity and F-Droid packaging are being established.

- Android application ID: `com.tizzenn.paqt`
- F-Droid flavor: `fdroid`
- Source: https://github.com/tizzenn/paqt
- Issues: https://github.com/tizzenn/paqt/issues

## Important licensing and service notes

PAQT is based on [Peek by Paul-Louis Hery](https://github.com/plhery/peek-delivery-tracker). The source is distributed under the GNU Affero General Public License, version 3 only, with the additional attribution term in [NOTICE](NOTICE). The required credit is: **Based on Peek by Paul-Louis Hery**.

The upstream Universal Parcel Scraper component is licensed for non-commercial use only. The original hosted API and authentication services are retained for the initial PAQT releases. These service and licensing constraints must be reviewed before operating alternative infrastructure or offering a public service.

## Building Android

Use the Android Gradle project in `android/`. The F-Droid-compatible variant is `fdroid`; it is built without Google Play libraries.

## Upstream

- Original project: https://github.com/plhery/peek-delivery-tracker
- License: [AGPL-3.0-only](LICENSE) plus [NOTICE](NOTICE)
