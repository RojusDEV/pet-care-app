# Pet Care App

- `backend/` - Spring Boot REST API
- `desktop/` - JavaFX app for admins and companies
- `android/` - Android app for pet owners

All three use the same MySQL database `PetCareJpa`.

## Setup

Copy `.env.example` to `.env` in the repo root and set your database login.
`.env` is ignored by git. Without it the apps use `root` with an empty password.

The Android app server address is `HOME_URL` in `android/app/src/main/java/com/example/androidcoursework/Utils.java`.

## Screenshots

### Desktop

![Users](docs/screenshots/desktop-users.png)

![Reservations](docs/screenshots/desktop-reservations.png)

![Comments](docs/screenshots/desktop-comments.png)

### Android

<p>
  <img src="docs/screenshots/android-login.png" width="250">
  <img src="docs/screenshots/android-registration.png" width="250">
  <img src="docs/screenshots/android-main.png" width="250">
</p>
