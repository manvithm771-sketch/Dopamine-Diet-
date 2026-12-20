package com.manvith.dopaminediet.feature.applimits
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manvith.dopaminediet.domain.appblocking.usecase.GetInstalledAppsUseCase
import com.manvith.dopaminediet.domain.applimits.usecase.ObserveAppLimitsUseCase
import com.manvith.dopaminediet.domain.applimits.usecase.RemoveAppLimitUseCase
import com.manvith.dopaminediet.domain.applimits.usecase.SetAppLimitUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
@HiltViewModel
class AppLimitsViewModel @Inject constructor(
 private val getInstalledApps: GetInstalledAppsUseCase,
 private val observeLimits: ObserveAppLimitsUseCase,
 private val setAppLimit: SetAppLimitUseCase,
 private val removeAppLimit: RemoveAppLimitUseCase
): ViewModel() {
 private val _uiState=MutableStateFlow(AppLimitsUiState())
 val uiState: StateFlow<AppLimitsUiState> = _uiState.asStateFlow()
 init {
  viewModelScope.launch { runCatching { getInstalledApps() }.onSuccess { apps -> _uiState.update { it.copy(installedApps=apps,isLoading=false) } }.onFailure { e -> _uiState.update { it.copy(isLoading=false,errorMessage=e.message) } } }
  viewModelScope.launch { observeLimits().collect { limits -> _uiState.update { it.copy(limits=limits) } } }
 }
 fun saveLimit(packageName:String,hours:Long,minutes:Long,seconds:Long) {
  if(hours<0 || minutes !in 0..59 || seconds !in 0..59) { _uiState.update { it.copy(errorMessage="Enter valid hours, minutes and seconds.") }; return }
  val total=hours*3600L+minutes*60L+seconds
  if(total<=0L) { _uiState.update { it.copy(errorMessage="The limit must be greater than zero.") }; return }
  viewModelScope.launch { runCatching { setAppLimit(packageName,total) }.onFailure { e -> _uiState.update { it.copy(errorMessage=e.message ?: "Unable to save limit.") } }.onSuccess { _uiState.update { it.copy(errorMessage=null) } } }
 }
 fun removeLimit(packageName:String) { viewModelScope.launch { runCatching { removeAppLimit(packageName) }.onFailure { e -> _uiState.update { it.copy(errorMessage=e.message ?: "Unable to remove limit.") } } } }
}
