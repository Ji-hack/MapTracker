# MapTracker - Android GPS Map App

An Android application that displays the user's real-time location on a Google Map with speed tracking, circle overlays, and map type switching.

## Features

- Real-time GPS location tracking with live marker updates
- Speed display (km/h) via toast notifications
- Accuracy circle drawn around current position
- Dynamic zoom level based on movement speed
- Toggle between Satellite (Hybrid) and Normal map views
- Re-center button to snap back to current location
- GPS disabled alert with redirect to settings

## Setup

1. Clone the repository
2. Add your Google Maps API key in `app/src/main/res/values/google_maps_api.xml`
3. Build and run on a physical device or emulator with location enabled

## Permissions

- `ACCESS_FINE_LOCATION`
- `ACCESS_COARSE_LOCATION`
- `INTERNET`

## Tech Stack

- Java (Android SDK)
- Google Maps SDK for Android
- LocationManager API
