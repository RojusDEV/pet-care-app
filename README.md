# Pet Care App

- `backend/` - Spring Boot REST API
- `desktop/` - JavaFX app for admins and companies
- `android/` - Android app for pet owners

All three use the same MySQL database `PetCareJpa`.

## Setup

Copy `.env.example` to `.env` in the repo root and set your database login.
`.env` is ignored by git. Without it the apps use `root` with an empty password.

The Android app server address is `HOME_URL` in `android/app/src/main/java/com/example/androidcoursework/Utils.java`.
