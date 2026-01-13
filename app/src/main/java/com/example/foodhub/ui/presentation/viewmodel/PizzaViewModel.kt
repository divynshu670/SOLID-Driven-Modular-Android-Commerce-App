package com.example.foodhub.ui.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.usecases.pizza.GetPizzasUseCase
import com.example.foodhub.domain.util.Result
import com.example.foodhub.ui.base.BaseViewModel
import com.example.foodhub.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PizzaViewModel @Inject constructor(
    private val getPizzasUseCase: GetPizzasUseCase
) : BaseViewModel() {

    private val _pizzasState = MutableStateFlow<UiState<List<PizzaDomain>>>(UiState.Idle())
    val pizzasState: StateFlow<UiState<List<PizzaDomain>>> = _pizzasState.asStateFlow()

    init {
        loadPizzas()
    }

    fun loadPizzas() {
        _pizzasState.value = UiState.Loading()
        viewModelScope.launch {
            val result = getPizzasUseCase()
            _pizzasState.value = when (result) {
                is Result.Success -> UiState.Success(result.data)
                is Result.Error -> UiState.Error(result.message)
                else -> UiState.Idle()
            }
        }
    }
}