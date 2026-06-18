package com.example.hw1.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hw1.R
import com.example.hw1.model.ScoreRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScoresAdapter(
    private val onClick: (ScoreRecord) -> Unit
) : RecyclerView.Adapter<ScoresAdapter.ScoreViewHolder>() {

    private val items = ArrayList<ScoreRecord>()
    private val dateFormat = SimpleDateFormat(DATE_PATTERN, Locale.getDefault())

    @SuppressLint("NotifyDataSetChanged")
    fun submit(records: List<ScoreRecord>) {
        items.clear()
        items.addAll(records)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScoreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_score, parent, false)
        return ScoreViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScoreViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    inner class ScoreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val rank: TextView = itemView.findViewById(R.id.item_LBL_rank)
        private val name: TextView = itemView.findViewById(R.id.item_LBL_name)
        private val score: TextView = itemView.findViewById(R.id.item_LBL_score)
        private val detail: TextView = itemView.findViewById(R.id.item_LBL_detail)

        fun bind(record: ScoreRecord, position: Int) {
            val context = itemView.context
            rank.text = context.getString(R.string.score_rank_format, position + RANK_OFFSET)
            name.text = record.playerName
            score.text = context.getString(R.string.score_value_format, record.score)
            detail.text = context.getString(
                R.string.score_detail_format,
                dateFormat.format(Date(record.timestamp)),
                formatLocation(context, record)
            )
            itemView.setOnClickListener { onClick(record) }
        }

        private fun formatLocation(context: Context, record: ScoreRecord): String =
            if (record.hasLocation) {
                String.format(Locale.getDefault(), LOCATION_PATTERN, record.latitude, record.longitude)
            } else {
                context.getString(R.string.location_unavailable)
            }
    }

    companion object {
        private const val DATE_PATTERN = "dd/MM/yyyy HH:mm"
        private const val LOCATION_PATTERN = "%.3f, %.3f"
        private const val RANK_OFFSET = 1
    }
}
