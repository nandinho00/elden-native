# Elden Native Nando — KBM1 (Switch 2 experimental)
 
Based on Elden Native 0.30, commit `e615918ee4ebc62fe2eb3da34baa729ef2c81896`.
Upstream and all imported engine/third-party licenses remain in place.
No game files included. This is an independent source candidate, not a verified APK.

## Controls
Connect a physical USB/Bluetooth keyboard and mouse. Start the Switch 2 edition.
Press **F8** in gameplay to enable keyboard + capture the pointer; F8 again
releases the pointer and returns to ordinary controls. The Android overlay,
focus loss, pause and device removal also release all held input.
F6/F7 decrease/increase mouse sensitivity (saved per app).

| PC input | Console action (default Elden Ring layout) |
|---|---|
| WASD | Move; opposite directions cancel, diagonals normalized |
| Left or right Alt | Walk while held |
| Mouse movement | Camera (right stick, relative captured motion) |
| Left mouse / Shift+left mouse | Right-hand attack / heavy attack |
| Right mouse / Shift+right mouse | Guard / left-hand skill |
| Ctrl | Skill |
| Space (hold to sprint) | Dodge / sprint |
| F | Jump |
| E | Interact |
| R | Use item |
| Q or middle mouse | Lock-on |
| 1 / 2 or left / right arrow | Cycle left/right equipment |
| Wheel up/down or up/down arrow | Cycle spells/items |
| G | Map |
| Esc | Game menu |
| Enter / Backspace | Nintendo confirm/cancel |

The mouse is mapped to a console right stick, not direct PC mouse aim; its speed
is bounded by the game's camera and sensitivity. Physical gameplay, menus,
low-FPS sampling, Bluetooth/USB differences, remapping and the PS4 edition
must still be validated. No touch hitboxes are simulated; input is merged with
existing touch state without disturbing physical-gamepad routing.

## Testing
The pure Java state is covered by `KeyboardMouseStateJvmTest` (23 assertions).
The actual Android UI and JNI bridge still need an Android build and device test.
Run with a full JDK from the repository root:

```sh
mkdir -p /tmp/elden-kbm-test
javac -d /tmp/elden-kbm-test runtime/android/app/src/main/java/dev/nxnative/android/KeyboardMouseState.java runtime/android/app/src/jvmtest/java/dev/nxnative/android/KeyboardMouseStateJvmTest.java
java -cp /tmp/elden-kbm-test dev.nxnative.android.KeyboardMouseStateJvmTest
```

Build according to BUILDING.md: install the pinned SDK/NDKs and verified upstream
prerequisites. The standalone script outputs `draft/Elden-Native-Nando.apk`.
It uses application ID `dev.nando.eldennative.android` and a separate debug
signing identity to avoid overwriting the standard Elden Native installation.
Back up and import saves via the app; never uninstall the original or modify
game data. Do not install updates intended for a different app identity.
 
## Physical acceptance checklist
1. Keep original app installed; use the same legitimate game and driver.
2. Enable F8, test WASD diagonals, simultaneous movement + camera + attack,
   press/release modifiers, menus, scroll, rapidly moving mouse and lock-on.
3. Open drawer, background app, disconnect the mouse or keyboard; verify
   neutral input and visible pointer, then explicitly re-enable F8.
4. Compare frametimes under the same scene and resolution with KBM mode
   inactive/active (no recording). Do not claim a performance improvement
   until measured on the POCO F5.
