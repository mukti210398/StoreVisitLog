# Store Wizard

An Android app for logging shop visits in the field. Visits are saved in Room and remain available after a restart.

## Run

Open this folder in Android Studio, select the app configuration and run it on an emulator or device with Android 8.0 or later. Install Android SDK 35 when prompted.

With a connected device or running emulator, install from the terminal using JDK 17 or later.

```sh
./gradlew :app:installDebug
```

Run the unit tests with `./gradlew :app:testDebugUnitTest`.

## Design

The XML screens use ViewBinding and ViewPager2. ViewModels expose state from Room using Flow. The repository owns local storage, and a separate WorkManager job uploads each visit.

Saving a visit writes it to Room as pending. When connected, the worker sends a JSON POST with the visit ID as an idempotency key. A failed request gets one automatic retry with backoff. After the second failure, the visit stays on the phone and its retry button starts a new attempt. Other visits have independent jobs. Pending visits are scheduled again when the app starts.

## API

The URL in `app/build.gradle.kts` is a placeholder and intentionally does not resolve. Replace `VISITS_API_URL` with a service accepting the JSON fields in `HttpVisitApi` to enable successful uploads. With the placeholder, visits will become failed after the retry and can be retried manually.

## Next step

Connect a real authenticated API that stores and deduplicates visit IDs. Add integration tests for interrupted uploads and server responses.
**Log page**
<img width="460" height="1018" alt="image" src="https://github.com/user-attachments/assets/ed1f6bf0-2248-46a8-9d8f-1ca8a36ec237" />
**Empty Screen for Visit Page**
<img width="466" height="1020" alt="image" src="https://github.com/user-attachments/assets/9c1014de-0804-4e76-a5d6-5bcd312d60c8" />
**Visit Entry** 
<img width="468" height="1016" alt="image" src="https://github.com/user-attachments/assets/1de8293c-69f8-4f79-a51a-1c42c2909681" />

