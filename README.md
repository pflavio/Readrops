# Readrops OLED

Readrops OLED is an Android RSS reader with a true-black theme. Sage-green headlines mark unread stories on charcoal cards. Read headlines become gray, and a filled sage star marks saved articles. Date badges, links, and the selected tab carry the same accent. The built-in article reader uses the same black background.

## Install or update

In [Obtainium](https://github.com/ImranR98/Obtainium), select **Add app** and paste `https://github.com/pflavio/Readrops`. If you already track this fork, refresh its existing entry. You can also download **Readrops-OLED.apk** from the [latest release](https://github.com/pflavio/Readrops/releases/latest).

To select the theme, open **More → Preferences → Theme → OLED black**.

## Screenshots from the earlier grayscale OLED theme

<img src="images/oled-timeline.png" alt="OLED timeline with unread, read and saved articles" width="265"> <img src="images/oled-reader.png" alt="Article on a black background with a block quote and code sample" width="265">

## About this fork

[Readrops](https://github.com/readrops/Readrops) provides local RSS, Atom and JSON Feed subscriptions, FreshRSS, Nextcloud News, Fever and Google Reader API accounts, and OPML import and export. This fork builds on the work of the Readrops developers. Both projects use the [GPLv3 license](LICENSE).

## Build

Use JDK 17 and Android SDK 35, then run `./gradlew :app:assembleDebug`. The APK is written to `app/build/outputs/apk/debug/`. The published OLED builds retain the Android package ID `com.readrops.app.debug` and use the same signing certificate from `v2.1.1-oled.2` onward.
