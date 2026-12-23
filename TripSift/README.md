# TripSift — Android starter MVP

TripSift is an offline-first Kotlin Android starter project.

## Included
- Local settings: minimum trip km, maximum trip km, minimum pickup km, minimum ₹/km.
- AccessibilityService scaffold that reads exposed text/content descriptions from the active window.
- Local storage using SharedPreferences.
- No backend, login, analytics, or cloud dependency.

## Important current limitation
This is a starter scaffold, not a production-ready ride-card parser. The service stores the latest visible screen text locally, but it does not yet reliably distinguish pickup distance, trip distance, or fare across different ride apps. Each target app needs sample accessibility-tree output and app-specific parsing rules. This version does not auto-accept, auto-reject, or tap controls.

## Open in Android Studio
1. Extract the ZIP.
2. Open the `TripSift` folder in Android Studio.
3. Allow Gradle sync and install on a test Android device.
4. Open Android Settings → Accessibility → TripSift booking reader and enable it.
5. Return to TripSift and save your filter values.

## Rule meaning
A booking matches when:
- trip distance is within the configured min/max,
- pickup distance is at least the configured minimum,
- fare divided by trip distance is at least the configured minimum rate per km.

## Next development step
Capture accessibility node text from a test booking screen (with private details removed), then implement an app-specific parser and a visible match notification. Accessibility availability and permitted use depend on the target ride app and its terms.
