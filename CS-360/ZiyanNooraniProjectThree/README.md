# StockKeeper Inventory App (CS 360 Project Three)

Ziyan Noorani, Southern New Hampshire University

An Android inventory tracker written in Java. Warehouse staff log in, keep a
grid of items and counts, and can get a text message when an item runs low.

## Requirements

- Android Studio with Android SDK Platform 36 installed
- An emulator running Android 14 (API 34) or newer
- JDK 17 (bundled with Android Studio)

Open the folder in Android Studio, let Gradle sync, then press Run.

## Features and where they live

| Requirement | What it does | Code |
|---|---|---|
| Log in | Checks username and password against the `users` table. Wrong name or wrong password gives the same message. | `ui/LoginActivity`, `data/UserRepository` |
| New account | First-time users tap Create account. The app saves a salted PBKDF2 hash, never the plain password. | `auth/PasswordHasher`, `auth/CredentialValidator` |
| Database shell | SQLite file `inventory.db` with empty `users` and `items` tables. Data persists after the app closes. | `data/DatabaseHelper` |
| Create | + button opens the editor in add mode. | `ui/ItemEditorActivity`, `InventoryRepository.addItem` |
| Read | All items show as cards in a 2-column grid (3 on tablets). | `ui/InventoryActivity`, `ui/InventoryAdapter` |
| Update | +/- buttons change the count; tapping a card edits name, count and threshold. | `updateQuantity`, `updateItem` |
| Delete | Trash button, with a confirmation dialog. | `InventoryRepository.deleteItem` |
| SMS permission | Asks for SEND_SMS at runtime from the Text alerts screen. | `ui/SmsSettingsActivity` |
| SMS alert | One text when an item drops to its low-stock level. | `notify/SmsAlertManager` |
| Permission denied | Alerts stay off; low-stock warnings still show in the app. | `SmsAlertManager.handleStockChange` |

## Testing on the emulator

1. Run the app, tap **Create account**, and enter a username and an 8+ character password.
2. Add an item, for example "Packing Tape", quantity 6, alert at 5.
3. When the "Get low-stock texts?" dialog appears, tap **Set up**.
4. Enter `5554` as the phone number (the emulator texts itself) and tap **Turn on text alerts**.
5. **Allow path:** tap Allow. Tap - on Packing Tape. A message at the bottom of the screen reports
   whether the network accepted the text (results also appear in Logcat under the tag `SmsAlertManager`).
   If an emulator does not deliver texts to its own number, start a second emulator (it becomes 5556),
   set the alert number to 5556, and the text arrives in the second emulator's Messages app.
6. **Deny path:** in system Settings, revoke SMS for StockKeeper (or wipe data and choose Don't allow).
   Tap - again on an item at its threshold + 1. The app shows "low on stock" in-app and keeps working.
7. Close and reopen the app. Your account and items are still there.

## Testing notes (December 12, 2026)

Tested on a Medium Phone emulator running Android 17 (API 37).

- Account creation, login, and adding, viewing, and editing items worked.
- After fully closing and reopening the app, the account and all items were still there (SQLite data persists).
- Denying the SMS permission left alerts off, showed a message saying so, and the rest of the app kept working.
- After allowing the permission, every send reported "Text sent. The network accepted it." Logcat (tag `SmsAlertManager`)
  showed "Sending low-stock text" followed by "Text accepted by the network" for each attempt.
- The emulator's simulated network accepted the texts but never delivered them, either back to the same emulator
  or to a second emulator, with both short (5554/5556) and full (1555521555x) numbers. This is a limitation of the
  emulator's simulated network, not of the app: the send result comes back from the radio as success.

## Unit tests

`app/src/test` holds JVM tests for password hashing, credential rules and the
low-stock check. Run them with **Run > Run 'All Tests'** or `./gradlew test`.

## AI acknowledgment

Generative AI (Claude, Anthropic) was used to help format this project and to
brainstorm how to word the code comments and messages.
