package com.example.shoppinglist.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shoppinglist.R
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(onNavigateToList: () -> Unit) {

    LaunchedEffect(Unit) {
        delay(3000)
        onNavigateToList()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {

            Box(contentAlignment = Alignment.Center) {
                Image(painter = painterResource(id = R.drawable.theshopper),
                      contentDescription = "Shopping Logo",
                      modifier = Modifier.size(100.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(text = "The Shopper",
                 style = MaterialTheme.typography.displaySmall,
                 fontWeight = FontWeight.Bold,
                 color = MaterialTheme.colorScheme.primary)

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Your Personal Shopping List \uD83D\uDECD\uD83C\uDF51\uD83D\uDCDA\uD83D\uDCBB",
                 style = MaterialTheme.typography.bodyMedium,
                 color = MaterialTheme.colorScheme.outline)

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary)

        }
    }
}