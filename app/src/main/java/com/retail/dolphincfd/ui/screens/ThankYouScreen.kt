package com.retail.dolphincfd.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.data.DisplayStatus
import com.retail.dolphincfd.ui.theme.DolphinCFDTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ThankYouScreen(details: CustomerDisplayDetails) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Thank You",
                modifier = Modifier.size(150.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Thank You!",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Total: ${currencyFormat.format(details.total)}",
                style = MaterialTheme.typography.headlineMedium
            )
            
            if (details.loyaltyPointsEarned > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "You earned ${details.loyaltyPointsEarned} loyalty points!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Please come again!",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1920px,height=1080px,dpi=240")
@Composable
private fun ThankYouScreenPreview() {
    DolphinCFDTheme {
        ThankYouScreen(
            CustomerDisplayDetails(
                total = 25.90,
                loyaltyPointsEarned = 25,
                status = DisplayStatus.THANK_YOU_SCREEN.name
            )
        )
    }
}

