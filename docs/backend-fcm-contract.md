# FCM push integration (Laravel repo)

Status: **implemented on both sides.** The Android app registers its FCM
registration token with the backend and the backend sends FCM HTTP v1 messages
for stored notifications (see `D:\Projects\fitness-app-laravel\docs\api.md`).

## Backend endpoints (Bearer Sanctum)

- `POST /api/devices/push-token` body
  `{ "token": "<fcm registration token>", "platform": "android", "device_id": "<uuid>" }`
  -> `201 { "message": "Push token registered.", "device": { "id", "platform", "device_id" } }`
- `DELETE /api/devices/push-token` body `{ "token": "<fcm registration token>" }`
  -> `{ "message": "...", "deleted_count": n }`

Tokens are upserted by a hash of the token, so a reinstall or a different user on
the same device moves the token instead of duplicating it.

## Android behaviour

- `FitnessApplication` caches `FirebaseMessaging`'s token
  (`data/local/FcmTokenStore.kt`) and, whenever a session token exists, calls
  `NotificationRepository.registerPushToken()`.
- `FitnessMessagingService.onNewToken` saves a rotated token and re-registers it.
- Logout unregisters the token before revoking the session, then clears the local
  notification cache (`ProfileViewModel`).
- Registration is a no-op when signed out or before Firebase has produced a
  token, so callers can fire it at startup, login and rotation alike.
- Incoming messages are shown as an in-app toaster while the app is in the
  foreground, as a system notification otherwise, and cached for the
  Notifications screen until marked read.

## FCM message shape

`data` keys: `notification_id`, `recipient_id`, `type`, `message`, `created_at`,
and `data` (JSON-encoded object, omitted when null). All values are strings.
