package com.example.foodhub.ui.presentation.components

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.foodhub.R

class OfferTaskAdapter(
    private val items: List<Triple<String, String, Int>>,
    private val onComplete: (taskId: String, points: Int, position: Int) -> Unit
) : RecyclerView.Adapter<OfferTaskAdapter.TaskViewHolder>() {

    private val completed = mutableSetOf<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_offer_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val (id, title, pts) = items[position]
        holder.title.text = title
        holder.points.text = "+${pts}"
        val enabled = !completed.contains(position)
        holder.action.isEnabled = enabled
        holder.action.isClickable = enabled
        holder.action.alpha = if (enabled) 1f else 0.5f
        // ensure text color remains legible when disabled
        val textColor = if (enabled) ContextCompat.getColor(holder.action.context, R.color.colorOnPrimary)
        else ContextCompat.getColor(holder.action.context, R.color.colorOnSurface)
        holder.action.setTextColor(textColor)

        holder.action.setOnClickListener {
            if (!completed.contains(position)) {
                completed.add(position)
                holder.action.isEnabled = false
                holder.action.isClickable = false
                holder.action.alpha = 0.5f
                holder.action.setTextColor(ContextCompat.getColor(holder.action.context, R.color.colorOnSurface))
                onComplete(id, pts, position)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun markCompleted(position: Int) {
        if (position in 0 until itemCount) {
            completed.add(position)
            notifyItemChanged(position)
        }
    }

    fun unmarkCompleted(position: Int) {
        if (position in 0 until itemCount) {
            if (completed.remove(position)) {
                notifyItemChanged(position)
            }
        }
    }

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.task_title)
        val points: TextView = view.findViewById(R.id.task_points)
        val action: Button = view.findViewById(R.id.task_action)
    }
}
