package com.example.android_25_2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder

class MusicAdapter(private val musicList: List<MusicItem>): RecyclerView.Adapter<ViewHolder>(){

    class MusicViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val displayName: TextView = itemView.findViewById(R.id.text_display_name)
        val artists: TextView = itemView.findViewById(R.id.text_artist)
        val duration: TextView = itemView.findViewById(R.id.text_duration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item, parent, false)

        return MusicViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val music = musicList[position]
        holder.itemView
    }

    override fun getItemCount() = musicList.size
}