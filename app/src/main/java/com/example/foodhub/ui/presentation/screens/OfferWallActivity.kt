package com.example.foodhub.ui.presentation.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.foodhub.R
import com.example.foodhub.ui.presentation.components.OfferTaskAdapter
import com.example.foodhub.ui.presentation.viewmodel.OfferWallViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class OfferWallActivity : AppCompatActivity() {

    private val viewModel: OfferWallViewModel by viewModels()
    private val cartViewModel: com.example.foodhub.ui.presentation.viewmodel.CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_offer_wall)

            val pointsText = findViewById<TextView>(R.id.points_balance)
            val redeemButton = findViewById<Button>(R.id.redeem_button)
            val watchButton = findViewById<Button>(R.id.watch_video_button)
            val tasksRecycler = findViewById<RecyclerView>(R.id.tasks_recycler)

            val prefs = getSharedPreferences("offerwall_prefs", MODE_PRIVATE)
            val ONE_DAY_MS = 24 * 60 * 60 * 1000L
            val handler = Handler(Looper.getMainLooper())

            // wrapper to check last-claim time
            fun canClaim(taskId: String): Boolean {
                val last = prefs.getLong("last_claim_$taskId", 0L)
                val now = System.currentTimeMillis()
                return now - last >= ONE_DAY_MS
            }

            fun markClaimed(taskId: String) {
                prefs.edit().putLong("last_claim_$taskId", System.currentTimeMillis()).apply()
            }

            val adapter = OfferTaskAdapter(viewModel.tasks) { taskId, pts, adapterPos ->
                if (!canClaim(taskId)) {
                    Toast.makeText(this, "You already claimed this within 24 hours", Toast.LENGTH_SHORT).show()
                    (tasksRecycler.adapter as? OfferTaskAdapter)?.markCompleted(adapterPos)
                    return@OfferTaskAdapter
                }

                viewModel.completeTask(pts)
                markClaimed(taskId)
                (tasksRecycler.adapter as? OfferTaskAdapter)?.markCompleted(adapterPos)
                Toast.makeText(this, "+${pts} points", Toast.LENGTH_SHORT).show()

                // schedule re-enable after ONE_DAY_MS
                handler.postDelayed({
                    (tasksRecycler.adapter as? OfferTaskAdapter)?.unmarkCompleted(adapterPos)
                }, ONE_DAY_MS)
            }

            tasksRecycler.layoutManager = LinearLayoutManager(this)
            tasksRecycler.adapter = adapter

            // If some tasks were claimed within last 24h, mark them completed in adapter
            // mark and schedule re-enable for tasks claimed within last 24 hours
            viewModel.tasks.forEachIndexed { index, triple ->
                val taskId = triple.first
                if (!canClaim(taskId)) {
                    adapter.markCompleted(index)
                    val last = prefs.getLong("last_claim_$taskId", 0L)
                    val now = System.currentTimeMillis()
                    val remaining = ONE_DAY_MS - (now - last)
                    if (remaining > 0) {
                        handler.postDelayed({
                            adapter.unmarkCompleted(index)
                        }, remaining)
                    }
                }
            }

            // observe points
            lifecycleScope.launch {
                viewModel.points.collect { pts ->
                    pointsText.text = String.format("%d", pts)
                    redeemButton.isEnabled = pts >= 100
                }
            }

            watchButton.setOnClickListener {
                val taskId = "watch_video"
                if (!canClaim(taskId)) {
                    Toast.makeText(this, "You already watched and claimed within 24 hours", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.completeTask(50)
                    markClaimed(taskId)
                    Toast.makeText(this, "+50 points awarded", Toast.LENGTH_SHORT).show()
                    // schedule re-enable
                    handler.postDelayed({
                        adapter.unmarkCompleted(0) // watch_video is at index 0 in tasks list
                    }, ONE_DAY_MS)
                }
            }

            redeemButton.setOnClickListener {
                // ensure cart has items before allowing redeem
                val cartItems = cartViewModel.cartItems.value
                if (cartItems.isEmpty()) {
                    val dlg = AlertDialog.Builder(this)
                        .setTitle("Cart empty")
                        .setMessage("Please add a pizza to your cart before applying a redeemed discount.")
                        .setPositiveButton("OK", null)
                        .create()
                    dlg.show()
                    // Ensure positive button text is visible regardless of dialog theme
                    dlg.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(
                        ContextCompat.getColor(this, R.color.colorPrimary)
                    )
                    return@setOnClickListener
                }

                val discount = viewModel.redeem(100) // redeem 100 pts = $5
                if (discount > 0.0) {
                    val data = Intent().putExtra("redeemed_discount", discount)
                    setResult(RESULT_OK, data)
                    finish()
                } else {
                    Toast.makeText(this, "Not enough points to redeem", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (t: Throwable) {
            t.printStackTrace()
            Toast.makeText(this, "Offer wall unavailable", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}