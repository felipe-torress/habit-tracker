package com.example.habittracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor() : ViewModel() {
    private val _shouldHideSplashScreen = MutableStateFlow(false)
    val shouldHideSplashScreen: StateFlow<Boolean> get() = _shouldHideSplashScreen.asStateFlow()

    init {
        viewModelScope.launch {
            delay(1000L)
            _shouldHideSplashScreen.update { true }
        }
    }
}
