package com.retail.dolphincfd.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.retail.dolphincfd.R
import com.retail.dolphincfd.data.ConnectionStatus
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.data.DisplayStatus
import com.retail.dolphincfd.ui.viewmodel.DisplayViewModel
import com.retail.dolphincfd.util.NetworkUtils

@Composable
fun MainDisplayScreen(
    viewModel: DisplayViewModel
) {
    val deviceIp = remember { NetworkUtils.getLocalIpAddress() }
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
                    DisplayStatus.WELCOME_SCREEN -> WelcomeScreen(details)
                    DisplayStatus.CHECKOUT_SCREEN -> CheckoutScreen(details)
                    DisplayStatus.CARD_APPROVED_SCREEN -> CardStatusScreen(DisplayStatus.CARD_APPROVED_SCREEN)
                    DisplayStatus.CARD_DECLINED_SCREEN -> CardStatusScreen(DisplayStatus.CARD_DECLINED_SCREEN)
                    DisplayStatus.THANK_YOU_SCREEN -> ThankYouScreen(details)
                }
            } else {
                // Show status screen when no data received yet
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        // Show different message based on connection status
                        val statusMessage = when (connectionStatus) {
                            ConnectionStatus.CONNECTED -> "Connected! Waiting for POS data..."
                            ConnectionStatus.CONNECTING -> "Connecting to POS..."
                            ConnectionStatus.FAILED -> "Connection failed. Retrying..."
                            ConnectionStatus.DISCONNECTED -> "Waiting for POS connection..."
                        }

                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.headlineMedium,
                            color = when (connectionStatus) {
                                ConnectionStatus.CONNECTED -> colorResource(id = R.color.color_primary)
                                ConnectionStatus.FAILED -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )

                        if (!demoMode) {
                            Spacer(modifier = Modifier.padding(24.dp))
                            Card(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Connection Status",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colorResource(id = R.color.color_primary)
                                    )
                                    Spacer(modifier = Modifier.padding(8.dp))
                                    Text(
                                        text = "Endpoint: 127.0.0.1:8080",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
//                                    Text(
//                                        text = "Path: /customer-display",
//                                        style = MaterialTheme.typography.bodyMedium,
//                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
//                                    )
                                    Spacer(modifier = Modifier.padding(8.dp))
                                    Text(
                                        text = when (connectionStatus) {
                                            ConnectionStatus.CONNECTED -> "✓ WebSocket Connected"
                                            ConnectionStatus.CONNECTING -> "⟳ Connecting..."
                                            ConnectionStatus.FAILED -> "✗ Connection Failed"
                                            else -> "○ Disconnected"
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = when (connectionStatus) {
                                            ConnectionStatus.CONNECTED -> colorResource(id = R.color.color_primary)
                                            ConnectionStatus.FAILED -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        }
                                    )
                                    if (connectionStatus == ConnectionStatus.CONNECTED) {
                                        Spacer(modifier = Modifier.padding(8.dp))
                                        Text(
                                            text = "Make sure Customer Display is enabled in POS",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.padding(16.dp))
                                    Button(
                                        onClick = { viewModel.reconnect() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colorResource(id = R.color.color_primary)
                                        )
                                    ) {
                                        Text(text = "Reconnect")
                                    }
                                    if (deviceIp != null) {
                                        Spacer(modifier = Modifier.padding(16.dp))
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.padding(8.dp))
                                        Text(
                                            text = "Device IP: $deviceIp",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            text = "For remote connection, use this IP",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

