package com.example.missiontwo

import android.graphics.Color
import android.icu.text.SimpleDateFormat // Note: Use java.text.SimpleDateFormat for broader compatibility or check minSdk. Using java.text for safety.
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTaskName: TextView = itemView.findViewById(R.id.tvTaskName)
        val tvDeadline: TextView = itemView.findViewById(R.id.tvDeadline)
        val tvTimeRemaining: TextView = itemView.findViewById(R.id.tvTimeRemaining)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTaskName.text = task.name
        
        val deadlineDate = Date(task.deadline)
        val dateFormat = java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        holder.tvDeadline.text = "Due: " + dateFormat.format(deadlineDate)
        
        val now = System.currentTimeMillis()
        val remaining = task.deadline - now
        
        if (remaining > 0) {
            holder.tvTimeRemaining.text = formatTime(remaining)
            holder.tvTimeRemaining.setTextColor(Color.parseColor("#3700B3")) // purple_700
        } else {
            holder.tvTimeRemaining.text = "OVERDUE"
            holder.tvTimeRemaining.setTextColor(Color.RED)
        }

        holder.btnDelete.setOnClickListener { onDeleteClick(task) }
    }

    override fun getItemCount() = tasks.size

    private fun formatTime(millis: Long): String {
        val seconds = (millis / 1000) % 60
        val minutes = (millis / (1000 * 60)) % 60
        val hours = (millis / (1000 * 60 * 60)) % 24
        val days = (millis / (1000 * 60 * 60 * 24))
        
        return if (days > 0) {
            String.format(Locale.getDefault(), "%dd %02d:%02d:%02d", days, hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        }
    }
    
    fun addTask(task: Task) {
        tasks.add(task)
        sortTasks()
        notifyDataSetChanged()
    }
    
    fun removeTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks.removeAt(index)
            notifyItemRemoved(index)
        }
    }
    
    fun updateTimers() {
        // Efficiently we might want to update only visible items or use payloads
        // But for simplicity notifyDataSetChanged works for small lists to refresh timestamps
        notifyDataSetChanged()
    }
    
    private fun sortTasks() {
        tasks.sortBy { it.deadline }
    }
}
