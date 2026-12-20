package com.manvith.dopaminediet.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class FaqItem(val question: String, val answer: String)

private val faqItems = listOf(
    FaqItem("What is Dopamine Diet?", "Dopamine Diet is a digital-wellbeing app designed to help you understand your screen habits and make more intentional choices about app and short-video use."),
    FaqItem("What does the Scroll section show?", "The Scroll section is intended to show your short-video scrolling activity and related progress indicators."),
    FaqItem("How is screen time measured?", "Screen-time information is read through Android's Usage Access facility. Android may update usage statistics with a delay."),
    FaqItem("Why does the app need Usage Access?", "Usage Access allows the app to read device usage statistics so it can display screen-time information."),
    FaqItem("Why is Accessibility access requested?", "Accessibility access is used by supported app-blocking and activity-detection features. Android displays a system confirmation before this access is enabled."),
    FaqItem("How does app blocking work?", "When configured, the app-blocking feature uses the access you explicitly enable to detect selected app usage and show the configured blocking experience."),
    FaqItem("How does website blocking work?", "Website blocking uses an Android VPN-based service when enabled. Android asks you to approve the VPN connection."),
    FaqItem("Can Dopamine Diet grant permissions automatically?", "No. Sensitive Android permissions and special access must be reviewed and approved by you through Android's system screens."),
    FaqItem("Why are some activity numbers approximate?", "Android may aggregate or delay usage events, and short-video activity detection can vary by app. Treat these numbers as helpful estimates rather than exact measurements."),
    FaqItem("Where can I report a problem or suggest a feature?", "Open Feature Request & Issues from Settings. The feedback form UI is being prepared; sending feedback will be connected in a later implementation.")
)

private val FaqBackground = Color(0xFF080808)
private val FaqCard = Color(0xFF1D1D1F)
private val FaqText = Color(0xFFF5F5F5)
private val FaqMuted = Color(0xFFA5A5A5)

@Composable
fun FAQScreen(onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(FaqBackground),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack) { Text("‹  Back", color = FaqText) }
            Text("FAQ", color = FaqText, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "A few helpful answers about Dopamine Diet.",
                color = FaqMuted,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 5.dp, bottom = 8.dp)
            )
        }
        items(faqItems) { item ->
            FaqCard(item)
        }
    }
}

@Composable
private fun FaqCard(item: FaqItem) {
    var expanded by rememberSaveable(item.question) { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        color = FaqCard,
        shape = RoundedCornerShape(17.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.question,
                    modifier = Modifier.weight(1f),
                    color = FaqText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(if (expanded) "−" else "+", color = FaqMuted, style = MaterialTheme.typography.titleLarge)
            }
            if (expanded) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color(0xFF3A3A3A)
                )
                Text(item.answer, color = FaqMuted, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
