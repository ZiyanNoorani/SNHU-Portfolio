# ZiyanNooraniModuleSix: Light Sensor Reader

CS 360 Module Six assignment. A one-screen Android app (Java) that uses `SensorManager` to read the ambient light sensor (`Sensor.TYPE_LIGHT`) and shows each new value on screen and in Logcat.

## How it works

- `MainActivity.onCreate()` gets `SensorManager` from `getSystemService(Context.SENSOR_SERVICE)` and asks for the default light sensor. If the device has none, the screen says so.
- `onResume()` registers the activity as a `SensorEventListener`; `onPause()` unregisters it so the sensor stops when the app is not visible.
- `onSensorChanged()` reads `event.values[0]` (lux), sets it on the screen with a plain-language light level, and logs it under the tag `LightSensorApp`.
- `LightLevel` maps lux to a level (Dark, Dim, Indoor, Bright, Sunlight). `LightLevelTest` unit tests it.

## Testing in the emulator

1. Run the app on an emulator (API 34 or newer).
2. Open Extended Controls (the `...` button), then Virtual sensors > Additional sensors.
3. Move the Light slider. The on-screen value, light level, and change count update.
4. In Logcat, filter by `tag:LightSensorApp` to see each value.
5. For debugging, set a breakpoint on `float lux = event.values[0];` in `onSensorChanged()`, run with Debug, and move the slider again.

Unit tests: right-click `app/src/test/.../LightLevelTest` and choose Run.
