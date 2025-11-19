package com.retail.dolphincfd.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.retail.dolphincfd.data.ConnectionStatus
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.data.DisplayStatus
import com.retail.dolphincfd.ui.theme.DolphinCFDTheme
import com.retail.dolphincfd.ui.viewmodel.DisplayViewModel
import com.retail.dolphincfd.ui.viewmodel.SplashViewModel

@Composable
fun MainDisplayScreen(
    viewModel: DisplayViewModel,
    splashViewModel: SplashViewModel = viewModel()
) {
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val displayDetails by viewModel.displayDetails.collectAsState()
    val demoMode by viewModel.demoMode.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Connection Status Bar
        AnimatedVisibility(
            visible = connectionStatus != ConnectionStatus.CONNECTED && !demoMode,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = when (connectionStatus) {
                        ConnectionStatus.CONNECTING -> "Connecting..."
                        ConnectionStatus.FAILED -> "Connection Failed"
                        ConnectionStatus.DISCONNECTED -> "Disconnected"
                        else -> ""
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp),
                    color = when (connectionStatus) {
                        ConnectionStatus.FAILED -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        // Demo Mode Indicator
        AnimatedVisibility(
            visible = demoMode,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = "DEMO MODE",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Main Content
        Crossfade(
            targetState = displayDetails,
            modifier = Modifier.fillMaxSize(),
            label = "DisplayState"
        ) { details ->
            if (details != null) {
                // Show actual display screens when data is received
                when (DisplayStatus.valueOf(details.status)) {
                    DisplayStatus.WELCOME_SCREEN -> WelcomeScreen(details, splashViewModel)
                    DisplayStatus.CHECKOUT_SCREEN -> CheckoutScreen(details, splashViewModel)
                    DisplayStatus.CARD_APPROVED_SCREEN -> CardStatusScreen(DisplayStatus.CARD_APPROVED_SCREEN)
                    DisplayStatus.CARD_DECLINED_SCREEN -> CardStatusScreen(DisplayStatus.CARD_DECLINED_SCREEN)
                    DisplayStatus.THANK_YOU_SCREEN -> ThankYouScreen(details)
                }
            } else {
                // Show WelcomeScreen when no data received yet
                WelcomeScreen(
                    details = CustomerDisplayDetails(
                        status = DisplayStatus.WELCOME_SCREEN.name
                    ),
                    viewModel = splashViewModel
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1920px,height=1080px,dpi=240")
@Composable
private fun MainDisplayScreenPreview() {
    DolphinCFDTheme {
        // Preview with sample data
        val sampleDetails = CustomerDisplayDetails(
            cartItems = listOf(
                com.retail.dolphincfd.data.CartItem("Coffee", 2, 4.50, 9.00),
                com.retail.dolphincfd.data.CartItem("Sandwich", 1, 8.99, 8.99)
            ),
            subtotal = 17.99,
            tax = 1.44,
            discount = 0.0,
            total = 19.43,
            status = DisplayStatus.CHECKOUT_SCREEN.name
        )
        CheckoutScreen(sampleDetails)
    }
}

