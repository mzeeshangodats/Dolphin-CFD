package com.retail.dolphincfd.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retail.dolphincfd.data.DisplayStatus
import com.retail.dolphincfd.ui.theme.DolphinCFDTheme

@Composable
fun CardStatusScreen(status: DisplayStatus) {
    val isApproved = status == DisplayStatus.CARD_APPROVED_SCREEN
    
    val color = if (isApproved) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    val message = if (isApproved) "Card Approved" else "Card Declined"
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(48.dp)
        ) {
            if (isApproved) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = message,
                    modifier = Modifier.size(200.dp),
                    tint = color
                )
            } else {
                // Use a large "X" text as fallback for declined
                Text(
                    text = "✕",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 200.sp),
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.size(32.dp))
            
            Text(
                text = message,
                style = MaterialTheme.typography.displayLarge,
                color = color
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1920px,height=1080px,dpi=240")
@Composable
private fun CardApprovedScreenPreview() {
    DolphinCFDTheme {
        CardStatusScreen(DisplayStatus.CARD_APPROVED_SCREEN)
    }
}

@Preview(showBackground = true, device = "spec:width=1920px,height=1080px,dpi=240")
@Composable
private fun CardDeclinedScreenPreview() {
    DolphinCFDTheme {
        CardStatusScreen(DisplayStatus.CARD_DECLINED_SCREEN)
    }
}

