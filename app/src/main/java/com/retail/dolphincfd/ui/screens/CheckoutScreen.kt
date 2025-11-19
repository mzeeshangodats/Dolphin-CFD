package com.retail.dolphincfd.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.retail.dolphincfd.R
import com.retail.dolphincfd.data.CartItem
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.data.CustomerInfo
import com.retail.dolphincfd.data.DisplayStatus
import com.retail.dolphincfd.ui.theme.DolphinCFDTheme
import com.retail.dolphincfd.ui.viewmodel.SplashViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CheckoutScreen(
    details: CustomerDisplayDetails,
    splashViewModel: SplashViewModel? = null
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    val currentTime = if (splashViewModel != null) {
        val time by splashViewModel.currentTime.collectAsState()
        time
    } else {
        remember {
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            mutableStateOf(timeFormat.format(Date()))
        }.value
    }

    val currentDate = if (splashViewModel != null) {
        val date by splashViewModel.currentDate.collectAsState()
        date
    } else {
        remember {
            val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
            mutableStateOf(dateFormat.format(Date()))
        }.value
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image covering entire screen
        Image(
            painter = painterResource(id = R.drawable.bg_image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Left Section - Time and Date
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.65f) // Takes up the remaining space on the left
                .padding(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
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

        // Right Section - Checkout Summary (white cart box)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .fillMaxHeight()
                    .background(Color.White)
            ) {
            // Blue Header with Cart Item Count
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(colorResource(id = R.color.color_primary)),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Cart Item: ${details.cartItems.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Single Card for Cart Items and Total Calculations
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Cart Items Section with vertical and end padding
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(start = 0.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                    ) {
                        itemsIndexed(details.cartItems) { index, item ->
                            CartItemCard(
                                item = item,
                                currencyFormat = currencyFormat
                            )
                        }
                    }

                    // Divider separating cart items and total calculations
                    Divider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    )

                    // Total Calculations Section
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        SummaryRow("Subtotal", details.subtotal, currencyFormat)

                        // Show discounts separately
                        if (details.orderDiscount > 0) {
                            SummaryRow("Order Discount", -details.orderDiscount, currencyFormat)
                        }
                        if (details.cashDiscount > 0) {
                            SummaryRow("Cash Discount", -details.cashDiscount, currencyFormat)
                        }

                        if (details.tax > 0) {
                            SummaryRow("Tax:", details.tax, currencyFormat)
                        }

                        // Dashed divider
                        Divider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )

                        SummaryRow(
                            "Total:",
                            details.total,
                            currencyFormat,
                            isTotal = true
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun ProductPromotionSection(details: CustomerDisplayDetails) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(48.dp)
        ) {
            // Store Logo
            if (!details.storeLogoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = details.storeLogoUrl,
                    contentDescription = "Store Logo",
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(200.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                // Default logo placeholder
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Store Logo",
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(200.dp),
                    contentScale = ContentScale.Fit
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // DOLPHIN POS Text
            Text(
                text = "Dolphin POS",
                style = MaterialTheme.typography.displayMedium,
                color = colorResource(id = R.color.logo_colour),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    currencyFormat: NumberFormat
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Item Name and Quantity
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Qty: ${item.quantity}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF757575)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Price
        Text(
            text = currencyFormat.format(item.total),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.End
        )
    }
}

@Preview(showBackground = true, device = "spec:width=1920px,height=1080px,dpi=240")
@Composable
private fun CheckoutScreenPreview() {
    DolphinCFDTheme {
        CheckoutScreen(
            CustomerDisplayDetails(
                cartItems = listOf(
                    CartItem("Premium Coffee", 2, 4.50, 9.00, imageUrl = null),
                    CartItem("Turkey Sandwich", 1, 8.99, 8.99, imageUrl = null),
                    CartItem("Chocolate Cake", 1, 5.99, 5.99, imageUrl = null)
                ),
                subtotal = 23.98,
                tax = 1.92,
                discount = 0.0,
                orderDiscount = 0.0,
                cashDiscount = 0.0,
                total = 25.90,
                customerInfo = CustomerInfo(name = "John Doe"),
                status = DisplayStatus.CHECKOUT_SCREEN.name,
                loyaltyPointsEarned = 25
            )
        )
    }
}

@Composable
private fun SummaryRow(
    label: String,
    amount: Double,
    currencyFormat: NumberFormat,
    isTotal: Boolean = false,
    isPercentage: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isTotal) {
                MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp)
            } else {
                MaterialTheme.typography.bodyLarge
            },
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = if (isTotal) colorResource(id = R.color.color_primary) else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = if (isPercentage) {
                "-${amount.toInt()}%"
            } else {
                currencyFormat.format(amount)
            },
            style = if (isTotal) {
                MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp)
            } else {
                MaterialTheme.typography.bodyLarge
            },
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = if (isTotal) colorResource(id = R.color.color_primary) else MaterialTheme.colorScheme.onSurface
        )
    }
}
