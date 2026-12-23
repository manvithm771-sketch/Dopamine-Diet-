package com.manvith.dopaminediet.ui.dashboard.screentime.applimits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manvith.dopaminediet.domain.applimits.model.AppLimit
import com.manvith.dopaminediet.feature.applimits.AppLimitsViewModel

@Composable
fun AppLimitsScreen(viewModel: AppLimitsViewModel = hiltViewModel()) {
 val state by viewModel.uiState.collectAsStateWithLifecycle()
 var selectedPackage by remember { mutableStateOf("") }
 var hours by remember { mutableStateOf("0") }
 var minutes by remember { mutableStateOf("30") }
 var seconds by remember { mutableStateOf("0") }
 val bg=Color(0xFF080808); val card=Color(0xFF1B1B1B); val fg=Color(0xFFF4F1EA)
 LazyColumn(Modifier.fillMaxSize().background(bg).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
  item {
   Text("App Limits",color=fg,style=MaterialTheme.typography.headlineSmall)
   Text("Set a daily allowance for each app. Once used, the app is blocked until the next day.",color=Color.LightGray)
  }
  item {
   Card(colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(18.dp)) {
    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
     Text("Choose an app",color=fg)
     state.installedApps.forEach { app ->
      TextButton(onClick={
       selectedPackage=app.packageName
       state.limits.firstOrNull { it.packageName==app.packageName }?.let { limit ->
        hours=(limit.limitSeconds/3600L).toString()
        minutes=((limit.limitSeconds%3600L)/60L).toString()
        seconds=(limit.limitSeconds%60L).toString()
       }
      }) { Text(if(selectedPackage==app.packageName) "✓ "+app.appName else app.appName) }
     }
     if(selectedPackage.isNotBlank()) {
      Text("Daily allowance",color=fg)
      Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
       OutlinedTextField(hours,{hours=it.filter(Char::isDigit)},label={Text("Hours")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
       OutlinedTextField(minutes,{minutes=it.filter(Char::isDigit).take(2)},label={Text("Minutes")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
       OutlinedTextField(seconds,{seconds=it.filter(Char::isDigit).take(2)},label={Text("Seconds")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
      }
      Button(onClick={viewModel.saveLimit(selectedPackage,hours.toLongOrNull()?:0L,minutes.toLongOrNull()?:0L,seconds.toLongOrNull()?:0L)},modifier=Modifier.fillMaxWidth()) { Text("Save limit") }
     }
     state.errorMessage?.let { Text(it,color=Color(0xFFFF8A80)) }
    }
   }
  }
  item { Text("Active limits",color=fg) }
  items(state.limits,key={it.packageName}) { limit ->
   val appName=state.installedApps.firstOrNull { it.packageName==limit.packageName }?.appName ?: limit.packageName
   Card(colors=CardDefaults.cardColors(containerColor=card),shape=RoundedCornerShape(16.dp)) {
    Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.SpaceBetween) {
     Column(Modifier.weight(1f)) { Text(appName,color=fg); Text(formatLimit(limit),color=Color.LightGray) }
     TextButton(onClick={selectedPackage=limit.packageName;hours=(limit.limitSeconds/3600L).toString();minutes=((limit.limitSeconds%3600L)/60L).toString();seconds=(limit.limitSeconds%60L).toString()}) { Text("Edit") }
     TextButton(onClick={viewModel.removeLimit(limit.packageName);if(selectedPackage==limit.packageName) selectedPackage=""}) { Text("Remove") }
    }
   }
  }
 }
}
private fun formatLimit(limit:AppLimit):String {
 val h=limit.limitSeconds/3600L; val m=(limit.limitSeconds%3600L)/60L; val s=limit.limitSeconds%60L
 return "Daily limit: ${h}h ${m}m ${s}s"
}
