package com.manvith.dopaminediet.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val FeedbackBackground = Color(0xFF080808)
private val FeedbackPanel = Color(0xFF1D1D1F)
private val FeedbackText = Color(0xFFF5F5F5)
private val FeedbackMuted = Color(0xFFA5A5A5)
private val FeedbackAccent = Color(0xFFC9B18E)

@Composable
fun FeatureRequestAndIssueScreen(onBack: () -> Unit) {
    var category by rememberSaveable { mutableStateOf("Feature request") }
    var subject by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(FeedbackBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            TextButton(onClick = onBack) { Text("‹  Back", color = FeedbackText) }
            Text(
                "Feature Request & Issues",
                color = FeedbackText,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Help improve Dopamine Diet by describing an idea or a problem.",
                color = FeedbackMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Surface(color = FeedbackPanel, shape = RoundedCornerShape(18.dp)) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("What would you like to share?", color = FeedbackText, style = MaterialTheme.typography.titleMedium)
                    Text("Feedback type", color = FeedbackMuted, style = MaterialTheme.typography.labelLarge)
                    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeedbackTypeChip("Feature request", category == "Feature request") { category = "Feature request" }
                        FeedbackTypeChip("Report an issue", category == "Report an issue") { category = "Report an issue" }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Subject") },
                        placeholder = { Text("Write a short title") },
                        singleLine = true,
                        colors = feedbackFieldColors()
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description") },
                        placeholder = { Text("Explain your idea or the issue you noticed") },
                        minLines = 5,
                        colors = feedbackFieldColors()
                    )
                }
            }
            Surface(color = Color(0xFF29231D), shape = RoundedCornerShape(14.dp)) {
                Text(
                    "Feedback submission is not connected yet. Your text stays in this screen and is not sent anywhere.",
                    modifier = Modifier.padding(15.dp),
                    color = Color(0xFFE8D9C5),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun FeedbackTypeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) FeedbackAccent else Color(0xFF303033),
        contentColor = if (selected) Color(0xFF17120D) else FeedbackText,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun feedbackFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = FeedbackText,
    unfocusedTextColor = FeedbackText,
    focusedBorderColor = FeedbackAccent,
    unfocusedBorderColor = Color(0xFF55555A),
    focusedLabelColor = FeedbackAccent,
    unfocusedLabelColor = FeedbackMuted,
    cursorColor = FeedbackAccent,
    focusedPlaceholderColor = FeedbackMuted,
    unfocusedPlaceholderColor = FeedbackMuted
)
