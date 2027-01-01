# English Quest admin panel

The responsive admin UI lives in `admin-panel/` and is intended for Firebase Hosting.

## Current status
- UI scaffold and Google sign-in flow are prepared.
- The panel requires a Firebase Web App config and an administrator custom claim.
- Dashboard metrics are read from `adminMetrics/overview`.
- Metrics must be produced by trusted server-side code (for example Cloud Functions); browser clients cannot write them.
- Firestore rules deny access by default and restrict metrics to users with the `admin: true` custom claim.

## Setup after the Firebase project exists
1. Create a Firebase project and register an Android app with package `com.myapp.english`.
2. Register a separate Web App named `English Quest Admin`.
3. Put its public web config in a local `admin-panel/firebase-config.js` file (this file is git-ignored in the next setup step). Firebase web config is not a service-account credential, but keep server keys private.
4. Enable Google Authentication and create Firestore in production mode.
5. Assign the admin custom claim only to the owner's verified account using trusted Admin SDK code. Never allow the browser to grant admin privileges.
6. Deploy Firestore rules and Hosting after verifying the project ID and administrator identity.
7. Add consent-aware, minimal analytics and server-side aggregation before displaying real device/activity metrics.

## Privacy and security
Do not collect precise GPS, contact lists, advertising IDs, or hidden device fingerprints. Device model and Android/app version should be collected only when necessary, disclosed clearly, and linked to an account only with appropriate consent. Prefer aggregate counts and coarse country-level analytics. Never expose service-account JSON or private keys in the repository or browser code.

## Android app
The current Android build remains offline-first. Firebase SDK integration and cloud sync are intentionally a separate step because the Firebase project, app registration, and credentials do not exist yet. The app must continue to support lessons and local progress without a network connection.
