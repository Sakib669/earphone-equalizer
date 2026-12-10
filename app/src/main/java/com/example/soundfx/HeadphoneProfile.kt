package com.example.soundfx

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class HeadphoneProfile(
    val id: String,
    val name: String,
    val description: String,
    /** 5-band offsets in millibels (60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz) */
    val bandLevelsMb: ShortArray,
    val bassBoostStrength: Short = 0,
    val virtualizerStrength: Short = 0
)

object HeadphoneProfiles {
    val presets: List<HeadphoneProfile> = listOf(
        HeadphoneProfile("general", "General", "Balanced", shortArrayOf(0, 0, 0, 0, 0), 150, 100),
        HeadphoneProfile("general_in_ear", "General In-Ear", "Warm & Clear", shortArrayOf(200, 100, 0, 150, 200), 250, 150),
        HeadphoneProfile("mi_earbuds", "Mi Earbuds", "Vocal & Clarity", shortArrayOf(200, 150, 250, 200, 100), 300, 200),
        HeadphoneProfile("mi_in_ear_2013", "Mi In-Ear (2013)", "Classic", shortArrayOf(250, 100, 50, 150, 150), 300, 150),
        HeadphoneProfile("mi_piston_1", "Mi Piston-1", "Punchy Bass", shortArrayOf(350, 200, 0, 150, 200), 400, 200),
        HeadphoneProfile("mi_piston_2", "Mi Piston-2", "Dynamic", shortArrayOf(300, 150, 50, 200, 250), 350, 200),
        HeadphoneProfile("basic_edition", "Basic Edition", "Natural", shortArrayOf(100, 50, 0, 100, 100), 200, 100),
        HeadphoneProfile("standard_edition", "Standard Edition", "Balanced+", shortArrayOf(150, 100, 50, 150, 150), 250, 150),
        HeadphoneProfile("mi_headphones", "Mi Headphones", "Wide Stage", shortArrayOf(150, 50, 0, 150, 200), 250, 450),
        HeadphoneProfile("youth_edition", "Youth Edition", "Bright", shortArrayOf(150, 100, 100, 250, 250), 250, 150),
        HeadphoneProfile("color_edition", "Color Edition", "Pop", shortArrayOf(250, 150, 100, 200, 200), 300, 200),
        HeadphoneProfile("mi_in_ear", "Mi In-Ear", "Crisp", shortArrayOf(200, 100, 50, 200, 250), 300, 200),
        HeadphoneProfile("mi_capsule", "Mi Capsule", "Smooth", shortArrayOf(200, 150, 100, 150, 150), 250, 200),
        HeadphoneProfile("mi_in_ear_pro", "Mi In-Ear Pro", "Hi-Fi Hybrid", shortArrayOf(150, 50, 0, 250, 350), 250, 300),
        HeadphoneProfile("mi_comfort", "Mi Comfort", "Over-Ear", shortArrayOf(150, 100, 50, 150, 150), 250, 400),
        HeadphoneProfile("mi_anc_typec", "Mi Noise Cancelling Type-C", "ANC Type-C", shortArrayOf(300, 100, 50, 200, 300), 400, 300),
        HeadphoneProfile("mi_anc_35mm", "Mi Noise Cancelling 3.5mm", "ANC 3.5mm", shortArrayOf(300, 100, 50, 200, 250), 400, 300),
        HeadphoneProfile("mi_half_in_ear", "Mi Half In-Ear", "Open Fit", shortArrayOf(250, 150, 100, 150, 150), 350, 200),
        HeadphoneProfile("mi_in_ear_2", "Mi In-Ear 2", "Clear Bass", shortArrayOf(300, 150, 50, 200, 250), 350, 200)
    )
}

class HeadphoneProfileAdapter(
    private val profiles: List<HeadphoneProfile>,
    private var selectedId: String,
    private val onSelect: (HeadphoneProfile) -> Unit
) : RecyclerView.Adapter<HeadphoneProfileAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivProfileIcon)
        val tvName: TextView = view.findViewById(R.id.tvProfileName)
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

        if (isSelected) {
            val pill = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 40f
                setColor(Color.parseColor("#8CCDF7"))
            }
            holder.tvName.background = pill
            holder.tvName.setTextColor(Color.WHITE)
            holder.ivIcon.alpha = 1.0f
        } else {
            holder.tvName.background = null
            holder.tvName.setTextColor(Color.parseColor("#99000000"))
            holder.ivIcon.alpha = 0.55f
        }

        holder.itemView.setOnClickListener {
            selectedId = profile.id
            notifyDataSetChanged()
            onSelect(profile)
        }
    }

    override fun getItemCount(): Int = profiles.size
}
