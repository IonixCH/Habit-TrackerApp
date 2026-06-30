package com.lunaloui.habittracker.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lunaloui.habittracker.R
import com.lunaloui.habittracker.model.Habit

class HabitAdapter(
    private val todayKey: String,
    private val onToggle: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    private val items = mutableListOf<Habit>()

    fun submitList(newItems: List<Habit>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = items[position]
        val done = habit.isDoneOn(todayKey)

        holder.tvName.text = habit.name
        holder.tvName.alpha = if (done) 0.5f else 1f

        val streakText = if (habit.streak > 0) "🔥 ${habit.streak} hari beruntun" else "Belum ada streak"
        holder.tvMeta.text = "${habit.timeLabel} · $streakText"

        holder.btnCheck.text = if (done) "✓" else "○"
        holder.btnCheck.setOnClickListener { onToggle(habit) }

        holder.btnDelete.visibility = if (habit.isCustom) View.VISIBLE else View.GONE
        holder.btnDelete.setOnClickListener { onDelete(habit) }
    }

    override fun getItemCount(): Int = items.size

    class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvHabitName)
        val tvMeta: TextView = view.findViewById(R.id.tvHabitMeta)
        val btnCheck: TextView = view.findViewById(R.id.btnHabitCheck)
        val btnDelete: ImageButton = view.findViewById(R.id.btnHabitDelete)
    }
}
