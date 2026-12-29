# Forge | Parent coach for ages 8–10

## Install the supplied test APK

1. Download Forge.apk on your Android phone. The app targets Android 15 and requires Android 8 or later with an up-to-date Android System WebView. Keep Play Protect enabled.
2. Open the APK from Downloads. If prompted, allow this particular file manager or browser to install unknown apps only if you trust the file. Install and then revoke that permission. Respect managed-device restrictions.
3. Open Forge. Tap **Child 1** to update the nickname and age. To create a sibling profile, enter a different nickname and select **Add as new child**. The selected profile is shown at the top.
4. Choose a daily reminder time and enable notifications if desired. Check your system notification settings if no prompt appears. Delivery is approximate and can be delayed by battery management. Reopen after a force stop. The notification contains no child details.

The supplied APK is signed with a temporary test key. Its SHA-256 is
`e678eb788f8852971cdadf63a683a1b9d47e0a91a4585fc35b343e1d37bf7eda`.
The signing key is not included. **Back up before changing builds.** A new build with a different key requires uninstalling the old app first. Uninstalling deletes local records.

## First week

- **Today** opens week 1. Practise stopping and stepping back together. Log the action with **Log practice**. Return on a different day for a changed example. The prompt reflects the number of distinct practice days, not a score.
- **Coach** gives immediate actions for repeated misbehaviour, vandalism, physical harm, discomfort or self-discipline. Follow the safety guidance before discussion. In an emergency in New Zealand call 111.
- **Plan** lets you revisit any week. Use weekly review to advance, repeat or simplify. Look for success on two days and later recall. Repeat and simplify restart the practice-day count while keeping the journal. Reviewed skills stay marked across cycles. Adult judgement determines progress.
- **Journal** stores observations, parent reflections and repairs. Set an optional follow-up date. The Today screen flags due actions when opened for that child. The single daily notification is separate from these flags.
- **Family** has a shared code, a parent reset, an evening examen, Mass and Reconciliation prompts. Ask one question at a time. Do not record a child’s private answers. Save forms before switching screens.

## Privacy and backups

No account, server, analytics or Internet permission. All profiles are accessible to anyone who opens the app. Use a device lock, nicknames and minimal notes. There is no app PIN. The app stores records locally in WebView storage. A preview opened in a browser has separate data and no Android notifications. Some browser privacy modes clear local data.

Tap the profile name, then **Save backup**. Choose a private location outside the app. The JSON file contains all profiles, family code and journal entries in readable text. Do not commit it to GitHub. Check the file before removing the old installation. **Restore backup** replaces all profiles after confirmation. Use only your own backup. Android restore accepts up to 12 MB. Set reminders again after reinstalling. Delete obsolete backups separately. Deleting the last profile creates a blank one and keeps the shared code.

## Build from GitHub

1. Extract the source ZIP. Put its contents at the root of a private repository. Include the hidden .github/workflows/android.yml file. GitHub Desktop can commit the extracted directory. Do not upload the ZIP as a single repository file.
2. Push to main or master, or select Actions → Build Forge → Run workflow on the default branch. Enable Actions if permitted. The workflow uses Ubuntu, JDK 17 and Android SDK 35.
3. When successful, open the run and download the Forge-Android artifact. Extract Forge.apk and follow the installation instructions above.

By default each build creates a different test key. For long-term updates, create a private signing key before your first personal build. On Linux with a JDK, use the following commands outside the repository. Use the same password for the store and key.

    keytool -genkeypair -keystore forge.jks -alias forge -keyalg RSA -keysize 3072 -validity 10000
    base64 -w 0 forge.jks > forge-key.txt

Store the contents of forge-key.txt in the GitHub Actions repository secret FORGE_KEY_BASE64 and the password in FORGE_STOREPASS. Keep the original keystore and password safely backed up outside the repository. Never commit either. Use the same key for future builds and increase versionCode in AndroidManifest.xml. Review workflow changes before running builds with secrets.

## Local build and tests

On Linux install JDK 17 or 21, Android platform 35, build tools 35.0.0, zip and openssl. Set ANDROID_HOME to the SDK directory. Run **bash build.sh** from the project root. Optional environment variables KEYSTORE and STOREPASS select a persistent signing key with alias forge. The script uses Android command-line tools directly, without Gradle.

The interface and coaching content are in app/src/main/assets/index.html. Main.java hosts the offline WebView and document picker. Reminder.java schedules the notification. Open index.html in a modern browser for a preview.

For browser checks, install Python Playwright, run **python -m playwright install chromium** and **python smoke.py**. Test output includes dummy data and a screenshot. On a phone, check layout with the keyboard, Back, notification permission, reminders after reboot, backup and restore using dummy profiles, and offline relaunch. Android hardware and hosted GitHub Actions were not tested during packaging.

## Content

Adapted from the supplied parent coaching and conscience pack. It draws on David Yeager’s mentor mindset, Jocko Willink’s personal code and practice, and Catholic reflections inspired by Aquinas, Kolbe, Thérèse of Lisieux, John Vianney and Alphonsus Liguori. The younger age adaptations and weekly schedule are coaching suggestions. The saint questions are original prompts, not quotations.
