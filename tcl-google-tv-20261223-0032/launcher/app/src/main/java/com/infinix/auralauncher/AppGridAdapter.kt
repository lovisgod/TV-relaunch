package com.infinix.auralauncher

import android.graphics.Outline
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class AppGridAdapter(
    private val repo: AppRepository,
    private val spanCount: Int,
    private val onAppClick: (AppEntry) -> Unit,
    private val onAppLongClick: (AppEntry) -> Unit,
    private val onMoveUpFromTopRow: () -> Boolean,
    private val onMoveDownFromBottomRow: () -> Boolean
) : RecyclerView.Adapter<AppGridAdapter.TileViewHolder>() {

    private var apps: List<AppEntry> = emptyList()
    private val interpolator = DecelerateInterpolator(2f)

    fun submitList(newApps: List<AppEntry>) {
        apps = newApps
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = apps.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_tile, parent, false)
        return TileViewHolder(view)
    }

    override fun onBindViewHolder(holder: TileViewHolder, position: Int) {
        holder.bind(apps[position], position)
    }

    inner class TileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tileCard: FrameLayout = itemView.findViewById(R.id.tileCard)
        private val ivBanner: ImageView = itemView.findViewById(R.id.ivBanner)
        private val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
        private val tvAppName: TextView = itemView.findViewById(R.id.tvAppName)

        init {
            val radiusPx = itemView.resources.displayMetrics.density * 12f
            ivBanner.outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, radiusPx)
                }
            }
            ivBanner.clipToOutline = true
        }

        fun bind(entry: AppEntry, position: Int) {
            tvAppName.text = entry.label
            tvAppName.alpha = 0.65f
            tvAppName.setTextColor(ContextCompat.getColor(itemView.context, R.color.text_secondary))

            val banner = repo.getBanner(entry)
            if (banner != null) {
                ivBanner.visibility = View.VISIBLE
                ivIcon.visibility = View.GONE
                ivBanner.setImageDrawable(banner)
            } else {
                ivBanner.visibility = View.GONE
                ivIcon.visibility = View.VISIBLE
                ivIcon.setImageDrawable(repo.getIcon(entry))
            }

            itemView.setOnClickListener { onAppClick(entry) }
            itemView.setOnLongClickListener {
                onAppLongClick(entry)
                true
            }

            itemView.setOnFocusChangeListener { v, hasFocus ->
                val targetScale = if (hasFocus) 1.07f else 1.0f
                v.animate()
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .setDuration(140L)
                    .setInterpolator(interpolator)
                    .start()
                v.elevation = if (hasFocus) 14f else 0f
                tileCard.isSelected = hasFocus
                tvAppName.alpha = if (hasFocus) 1.0f else 0.65f
                tvAppName.setTextColor(
                    ContextCompat.getColor(
                        itemView.context,
                        if (hasFocus) R.color.text_primary else R.color.text_secondary
                    )
                )
            }

            itemView.setOnKeyListener { _, keyCode, event ->
                if (event.action != KeyEvent.ACTION_DOWN) return@setOnKeyListener false
                when (keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        if (position < spanCount) onMoveUpFromTopRow() else false
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        val lastRowStart = ((apps.size - 1) / spanCount) * spanCount
                        if (position >= lastRowStart) onMoveDownFromBottomRow() else false
                    }
                    KeyEvent.KEYCODE_MENU -> {
                        onAppLongClick(entry)
                        true
                    }
                    else -> false
                }
            }
        }
    }
}
