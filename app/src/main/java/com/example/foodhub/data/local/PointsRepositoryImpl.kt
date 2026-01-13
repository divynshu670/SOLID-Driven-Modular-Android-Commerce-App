package com.example.foodhub.data.local

import android.content.Context
import com.example.foodhub.domain.repository.PointsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PointsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PointsRepository {

    companion object {
        private const val PREFS_NAME = "offer_prefs"
        private const val KEY_POINTS = "points"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _points = MutableStateFlow(prefs.getInt(KEY_POINTS, 0))
    override val points: StateFlow<Int> = _points

    override fun addPoints(amount: Int) {
        val new = (_points.value + amount).coerceAtLeast(0)
        prefs.edit().putInt(KEY_POINTS, new).apply()
        _points.value = new
    }

    override fun redeemPoints(amount: Int): Boolean {
        val current = _points.value
        return if (current >= amount) {
            val new = current - amount
            prefs.edit().putInt(KEY_POINTS, new).apply()
            _points.value = new
            true
        } else {
            false
        }
    }

    override fun setPoints(amount: Int) {
        val safe = amount.coerceAtLeast(0)
        prefs.edit().putInt(KEY_POINTS, safe).apply()
        _points.value = safe
    }
}
