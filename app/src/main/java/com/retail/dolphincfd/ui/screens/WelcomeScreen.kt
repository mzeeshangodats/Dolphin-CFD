package com.retail.dolphincfd.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.retail.dolphincfd.R
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.data.DisplayStatus
import com.retail.dolphincfd.ui.component.HeaderAppBarAuth
import com.retail.dolphincfd.ui.theme.DolphinCFDTheme
import com.retail.dolphincfd.ui.viewmodel.SplashViewModel

@Composable
fun WelcomeScreen(
    details: CustomerDisplayDetails,
    viewModel: SplashViewModel? = null
) {
    val currentTime = if (viewModel != null) {
        val time by viewModel.currentTime.collectAsState()
        time
    } else {
        remember { 
            val timeFormat = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
            timeFormat.format(java.util.Date())
        }
    }
    
    val currentDate = if (viewModel != null) {
        val date by viewModel.currentDate.collectAsState()
        date
    } else {
        remember {
            val dateFormat = java.text.SimpleDateFormat("EEEE, dd MMM yyyy", java.util.Locale.getDefault())
            dateFormat.format(java.util.Date())
        }
    }
    
    SplashScreenContent(
        currentTime = currentTime,
        currentDate = currentDate
    )
}

@Composable
private fun SplashScreenContent(
    currentTime: String,
    currentDate: String
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.bg_image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // Header
        HeaderAppBarAuth()
        
        // Content
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(
                text = currentTime,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 80.sp),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = currentDate,
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1920px,height=1080px,dpi=240")
@Composable
private fun WelcomeScreenPreview() {
    DolphinCFDTheme {
        SplashScreenContent(
            currentTime = "09:43 AM",
            currentDate = "Friday, 10 Oct 2025"
        )
    }
}

