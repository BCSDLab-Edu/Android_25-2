package com.example.android_25_2

import android.content.Context
import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.motion.widget.MotionScene.Transition.TransitionOnClick
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder

class MusicAdapter(private val musicList: List<MusicItem>, private val onClick: (MusicItem) -> Unit): RecyclerView.Adapter<ViewHolder>(){
    private var mediaPlayer: MediaPlayer? = null

    class MusicViewHolder(view: View) : RecyclerView.ViewHolder(view){
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item, parent, false)

        return MusicViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val music = musicList[position]
        val displayName: TextView = holder.itemView.findViewById(R.id.text_display_name)
        val artists: TextView = holder.itemView.findViewById(R.id.text_artist)
        val duration: TextView = holder.itemView.findViewById(R.id.text_duration)
        displayName.text = music.displayName
        artists.text = music.artist
        duration.text = music.duration.toString()

        holder.itemView.setOnClickListener{
            mediaPlayer?.stop()
            mediaPlayer?.release()
            onClick(music)

            mediaPlayer = MediaPlayer().apply {
                setDataSource(holder.itemView.context, music.uri)
                prepare()
                start()
            }
        }
    }

    override fun getItemCount() = musicList.size
}