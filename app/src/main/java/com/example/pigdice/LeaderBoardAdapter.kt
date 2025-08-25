package com.example.pigdice

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.NonNull
import androidx.recyclerview.widget.RecyclerView

internal class LeaderBoardAdapter(private var leaderBoardList: List<LeaderBoardItem>) :
    RecyclerView.Adapter<LeaderBoardAdapter.MyViewHolder>() {
    internal inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        var item: TextView = view.findViewById(R.id.leaderBoardItemText)
    }

    @NonNull
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.leader_board_item, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val leaderBoardItem = leaderBoardList[position]
        holder.item.text = leaderBoardItem.toString()
        //Change the Color
        if (leaderBoardItem.player == "You" || leaderBoardItem.player == "Tú")
            holder.item.setTextColor(Color.BLUE)
        else holder.item.setTextColor(Color.RED)
    }

    override fun getItemCount(): Int {
        return leaderBoardList.size
    }
}