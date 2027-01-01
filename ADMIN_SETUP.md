# English Quest admin panel

The responsive admin UI lives in `admin-panel/` and is deployed through Firebase Hosting.

## Current implementation
- Google sign-in UI is prepared in the web panel.
- Access is controlled by the Firebase Auth custom claim `admin: true`.
- Dashboard reads aggregate data from `adminMetrics/overview`.
- Firestore rules deny browser writes to admin metrics and raw events.
- The Android app remains offline-first; online account sync and telemetry are not yet implemented.

## Provision the first administrator
1. In Google Cloud Console, grant the service account used by GitHub Actions the **Firebase Authentication Admin** role (`roles/firebaseauth.admin`) at project level. Keep its existing Hosting deployment roles.
2. Ensure the intended Google account has signed in to the Firebase Authentication app at least once and has a verified email.
3. Merge the reviewed PR into `main` after its build and Hosting checks pass. GitHub only allows `workflow_dispatch` for workflows present on the default branch.
4. Open GitHub Actions → **Grant English Quest administrator** → **Run workflow**.
5. Enter the verified email address and run the workflow. It is restricted to the repository owner and uses the existing GitHub service-account secret. It merges the `admin: true` claim with existing claims; no private key is exposed in the browser or repository.
6. Sign out and sign in again on the admin panel so Firebase refreshes the ID token.

Do not create a client-side admin registration or allow users to grant themselves admin privileges.

## Metrics still to implement
The dashboard is a scaffold until a trusted backend produces `adminMetrics/overview`. Before showing real usage metrics, implement consent-aware app-side event reporting and server-side aggregation. Keep the app useful offline if the user declines or has no network connection.

## Privacy and security
Do not collect precise GPS, contact lists, advertising IDs, or hidden device fingerprints. Prefer aggregate counts and coarse analytics with clear notice, minimal retention, and access restrictions. Never expose service-account JSON or private keys in browser code or repository files.

## Android app
The app currently stores progress locally. Firebase Authentication/Firestore dependencies are present, but app-side sign-in, sync, conflict handling, and telemetry are not complete. These must be implemented and tested without breaking offline lessons or local progress.
