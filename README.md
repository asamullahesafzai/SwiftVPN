# SwiftVPN (Android demo)

SwiftVPN is an Android demo app that showcases a VPN-style UI built with Kotlin and Jetpack Compose.

## What it includes
- Server/country selection UI and "fastest server" mode
- Android `VpnService`-based local tunnel setup (demo)
- Foreground notification and live session stats (simulated throughput/ping)
- Settings for kill switch, auto-reconnect, split tunneling, DNS options, IPv6, and MTU

## Important note
This project is a **demo/prototype**. It establishes a local Android VPN interface for app-flow/control demonstration, but it does **not** implement a real WireGuard/production VPN protocol backend or remote server connectivity. Do not treat it as a security product.

## Build
1. Open the `SwiftVPN` folder in Android Studio.
2. Provide any required local config (`.env`/secrets) if you enable optional integrations.
3. Build and run on an Android device/emulator (VPN permission will be requested).

## Project structure
- `app/src/main/java/com/example/MainActivity.kt` - app entry/UI host
- `app/src/main/java/com/example/vpn/` - VpnService and VPN controller
- `app/src/main/java/com/example/ui/` - Compose screens/components/viewmodel
