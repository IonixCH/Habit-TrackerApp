package com.lunaloui.habittracker.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lunaloui.habittracker.R
import com.lunaloui.habittracker.model.BusyBlock

class BusyBlockAdapter(
    private val onDelete: (BusyBlock) -> Unit
) : RecyclerView.Adapter<BusyBlockAdapter.BusyViewHolder>() {

    private val items = mutableListOf<BusyBlock>()

    fun submitList(newItems: List<BusyBlock>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): BusyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_busy_block, parent, false)
        return BusyViewHolder(view)
    }

    override fun onBindViewHolder(holder: BusyViewHolder, position: Int) {
        val block = items[position]
        holder.tvLabel.text = "${block.label} · ${block.displayRange()}"
        holder.btnDelete.setOnClickListener { onDelete(block) }
    }

    override fun getItemCount(): Int = items.size

    class BusyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLabel: TextView = view.findViewById(R.id.tvBusyLabel)
        val btnDelete: ImageButton = view.findViewById(R.id.btnBusyDelete)
    }
}
