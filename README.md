# Automotive Sensor Monitor

Kotlin prototype for reading vehicle properties on Android Automotive OS (AAOS).

## Implementation

- `SensorService.kt` connects to the Android Car property service and registers callbacks for vehicle speed and outside temperature.
- Speed is converted from m/s to km/h.
- Kotlin StateFlow exposes the latest values.
- Service cleanup unregisters callbacks and disconnects from the car service.
- The manifest requires automotive hardware and declares vehicle-related permissions.

## Development

Open the repository in Android Studio, configure the local Android SDK, synchronize Gradle and use a compatible AAOS emulator or authorized test environment. The included Gradle wrapper can be used for builds once SDK configuration is complete.

## Limitations and next steps

Vehicle property availability and permission grants depend on the platform. Validate unsupported properties, permission failures, lifecycle handling and sensor values in an emulator before any vehicle integration. This prototype is not a safety-certified instrument or vehicle control system. Review committed machine-specific configuration before redistribution.
