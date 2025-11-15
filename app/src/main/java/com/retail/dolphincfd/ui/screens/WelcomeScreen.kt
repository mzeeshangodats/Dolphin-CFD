package com.retail.dolphincfd.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.retail.dolphincfd.data.CustomerDisplayDetails

@Composable
fun WelcomeScreen(details: CustomerDisplayDetails) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            // Store Logo
            if (!details.storeLogoUrl.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(details.storeLogoUrl),
                    contentDescription = "Store Logo",
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(200.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Store Logo",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
            
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(48.dp))
            
            // Promotion Image
            if (!details.promotionImageUrl.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(details.promotionImageUrl),
                    contentDescription = "Promotion",
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(300.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Welcome!",
                        style = MaterialTheme.typography.displayLarge
                    )
                }
            }
        }
    }
}

