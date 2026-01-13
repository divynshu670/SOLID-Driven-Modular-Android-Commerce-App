package com.example.foodhub.ui.presentation.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

/**
 * Small app top bar used across screens. Keeps a minimal API so callers can
 * provide an optional navigation icon and any action content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
	title: String,
	navigationIcon: @Composable (() -> Unit) = {},
	actions: @Composable RowScope.() -> Unit = {}
) {
	TopAppBar(
		title = { Text(title) },
		navigationIcon = navigationIcon,
		actions = actions

	)
}

