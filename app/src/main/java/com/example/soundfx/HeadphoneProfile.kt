package com.example.soundfx

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

data class HeadphoneProfile(
    val id: String,
    val name: String,
    val description: String,
    /** 5-band offsets in millibels (e.g. 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz) */
    val bandLevelsMb: ShortArray,
    val bassBoostStrength: Short = 0,
    val virtualizerStrength: Short = 0
)

object HeadphoneProfiles {
    val presets: List<HeadphoneProfile> = listOf(
        HeadphoneProfile("general", "General", "Balanced", shortArrayOf(0, 0, 0, 0, 0), 150, 100),
        HeadphoneProfile("in_ear", "General In-Ear", "Warm & Clear", shortArrayOf(250, 100, 0, 150, 200), 300, 150),
        HeadphoneProfile("earbuds", "Earbuds", "Vocal Boost", shortArrayOf(200, 150, 250, 200, 100), 350, 200),
        HeadphoneProfile("in_ear_pro", "In-Ear Pro", "Hi-Fi Detail", shortArrayOf(150, 50, 0, 200, 350), 250, 250),
        HeadphoneProfile("over_ear", "Over-Ear Headphones", "Wide Stage", shortArrayOf(100, 50, 0, 100, 150), 200, 450),
        HeadphoneProfile("bass_iem", "Bass Edition IEM", "Deep Punch", shortArrayOf(500, 300, 0, 100, 150), 650, 200),
        HeadphoneProfile("anc_typec", "ANC Type-C", "Crisp & Punchy", shortArrayOf(300, 100, 50, 200, 300), 400, 300),
        HeadphoneProfile("studio", "Studio Monitor", "Flat Reference", shortArrayOf(0, 0, 0, 0, 0), 0, 0)
    )
}

class HeadphoneProfileAdapter(
    private val profiles: List<HeadphoneProfile>,
    private var selectedId: String,
    private val onSelect: (HeadphoneProfile) -> Unit
) : RecyclerView.Adapter<HeadphoneProfileAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardProfile)
        val tvName: TextView = view.findViewById(R.id.tvProfileName)
        val tvDesc: TextView = view.findViewById(R.id.tvProfileDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_headphone_profile, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val profile = profiles[position]
        val isSelected = profile.id == selectedId
        holder.tvName.text = profile.name
        holder.tvDesc.text = profile.description

        if (isSelected) {
            holder.card.strokeColor = Color.parseColor("#1A73E8")
            holder.card.strokeWidth = 4
            holder.tvName.setTextColor(Color.parseColor("#1A73E8"))
        } else {
            holder.card.strokeColor = Color.parseColor("#22000000")
            holder.card.strokeWidth = 2
            holder.tvName.setTextColor(holder.tvDesc.currentTextColor)
        }

        holder.itemView.setOnClickListener {
            selectedId = profile.id
            notifyDataSetChanged()
            onSelect(profile)
        }
    }

    override fun getItemCount(): Int = profiles.size
}
