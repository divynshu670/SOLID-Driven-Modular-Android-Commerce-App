package com.example.pizzaadsdk.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzaadsdk.domain.usecase.GetAdImagesUseCase
import com.example.pizzaadsdk.presentation.state.AdPopupState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdPopupViewModel(
    private val getAds: GetAdImagesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AdPopupState())
    val state: StateFlow<AdPopupState> = _state

    init {
        viewModelScope.launch {
            val ads = getAds()
            _state.value = _state.value.copy(ads = ads)

            scheduleNextPopup()
        }
    }

    private fun scheduleNextPopup() {
        viewModelScope.launch {
            delay(10_000) // 10 seconds
            showNextAd()
        }
    }

    private fun showNextAd() {
        if (_state.value.ads.isEmpty()) return

        _state.value = _state.value.copy(
            isVisible = true
        )
    }

    fun dismiss() {
        val nextIndex =
            (_state.value.currentIndex + 1) % _state.value.ads.size

        _state.value = _state.value.copy(
            isVisible = false,
            currentIndex = nextIndex
        )

        // Schedule next popup AFTER user closes
        scheduleNextPopup()
    }
}
