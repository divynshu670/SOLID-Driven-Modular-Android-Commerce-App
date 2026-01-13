package com.example.pizzaadsdk

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.pizzaadsdk.data.repository.AdRepositoryImpl
import com.example.pizzaadsdk.data.source.RemoteAdSource
import com.example.pizzaadsdk.domain.usecase.GetAdImagesUseCase
import com.example.pizzaadsdk.presentation.ui.AdPopup
import com.example.pizzaadsdk.presentation.viewmodel.AdPopupViewModel

object AdPopupSdk {

    @Composable
    fun Show() {
        val repository = remember { AdRepositoryImpl(RemoteAdSource()) }
        val useCase = remember { GetAdImagesUseCase(repository) }
        val viewModel = remember { AdPopupViewModel(useCase) }

        AdPopup(viewModel)
    }
}
