package com.manvith.dopaminediet.ui.websiteblocking

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.feature.websiteblocking.WebsiteBlockingViewModel
import com.manvith.dopaminediet.platform.websiteblocking.WebsiteBlockingVpnService

@Composable
fun WebsiteBlockingScreen(viewModel: WebsiteBlockingViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val vpnPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            context.startForegroundService(Intent(context, WebsiteBlockingVpnService::class.java).setAction(WebsiteBlockingVpnService.ACTION_START))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Website Blocking", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Add domains to block them in apps and browsers that use Android's standard DNS path.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (state.isProtectionActive) "Website protection is running" else "Website protection is off", fontWeight = FontWeight.SemiBold)
                Text(
                    "Local VPN DNS filtering. Encrypted DNS (DoH/DoT), direct IP access, some IPv6 paths and apps using their own DNS can bypass this first version.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !state.isProtectionActive,
                        onClick = {
                            val prepare = VpnService.prepare(context)
                            if (prepare == null) {
                                context.startForegroundService(Intent(context, WebsiteBlockingVpnService::class.java).setAction(WebsiteBlockingVpnService.ACTION_START))
                            } else vpnPermissionLauncher.launch(prepare)
                        }
                    ) { Text("Start protection") }
                    TextButton(
                        enabled = state.isProtectionActive,
                        onClick = { context.startService(Intent(context, WebsiteBlockingVpnService::class.java).setAction(WebsiteBlockingVpnService.ACTION_STOP)) }
                    ) { Text("Stop") }
                }
            }
        }
        OutlinedTextField(
            value = state.domainInput,
            onValueChange = viewModel::updateDomainInput,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Website domain") },
            placeholder = { Text("example.com") },
            supportingText = { Text("Enter a domain, not a full page URL. Subdomains are included.") }
        )
        Button(onClick = viewModel::addWebsite, enabled = !state.isSaving && state.domainInput.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            if (state.isSaving) CircularProgressIndicator() else Text("Add website")
        }
        state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("${state.websites.size} blocked domains", style = MaterialTheme.typography.titleSmall)
        if (state.websites.isEmpty()) {
            Text("Your blocked website list is empty.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.websites, key = { it.domain }) { website ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(website.domain, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            TextButton(onClick = { viewModel.removeWebsite(website.domain) }) { Text("Remove") }
                        }
                    }
                }
            }
        }
    }
}
