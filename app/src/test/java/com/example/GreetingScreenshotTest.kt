package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.ConnectionStatus
import com.example.model.Region
import com.example.model.VpnServer
import com.example.model.VpnSessionStats
import com.example.model.VpnSettings
import com.example.ui.screens.ConnectScreen
import com.example.ui.theme.SwiftVpnTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      SwiftVpnTheme {
        ConnectScreen(
          selectedServer = VpnServer("us_ny", "United States", "US", "🇺🇸", "New York", "198.51.100.12", 28, 38, region = Region.AMERICAS),
          isFastestAutoMode = true,
          connectionStatus = ConnectionStatus.CONNECTED,
          sessionStats = VpnSessionStats(
            connectedDurationSeconds = 868,
            downloadSpeedMbps = 87.4,
            uploadSpeedMbps = 24.1,
            currentPingMs = 32
          ),
          settings = VpnSettings(),
          onConnectClick = {},
          onNavigateToServers = {},
          onToggleFastestAuto = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}

