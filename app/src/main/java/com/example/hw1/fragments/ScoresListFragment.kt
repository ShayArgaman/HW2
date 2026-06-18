package com.example.hw1.fragments

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hw1.R
import com.example.hw1.adapters.ScoresAdapter
import com.example.hw1.data.ScoreRepository
import com.example.hw1.model.ScoreRecord

/** Fragment A: the top-10 list. Clicks are forwarded to the host via [OnScoreSelectedListener]. */
class ScoresListFragment : Fragment(R.layout.fragment_scores_list) {

    interface OnScoreSelectedListener {
        fun onScoreSelected(record: ScoreRecord)
    }

    private var listener: OnScoreSelectedListener? = null
    private lateinit var adapter: ScoresAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        listener = context as? OnScoreSelectedListener
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.scores_LST_scores)
        val emptyView = view.findViewById<TextView>(R.id.scores_LBL_empty)

        adapter = ScoresAdapter { record -> listener?.onScoreSelected(record) }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val scores = ScoreRepository(requireContext()).getTopScores()
        adapter.submit(scores)
        emptyView.visibility = if (scores.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}
