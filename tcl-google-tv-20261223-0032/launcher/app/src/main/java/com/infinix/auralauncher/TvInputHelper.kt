package com.infinix.auralauncher

import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager

data class TvInputOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val isPassthrough: Boolean
)

object TvInputHelper {

    fun getAvailableInputs(context: Context): List<TvInputOption> {
        val manager = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager
            ?: return emptyList()

        val rawInputs = runCatching { manager.tvInputList }.getOrDefault(emptyList())
        val options = ArrayList<TvInputOption>()
        var tunerAdded = false

        for (info in rawInputs) {
            if (info.isHidden(context)) continue
            val state = runCatching { manager.getInputState(info.id) }
                .getOrDefault(TvInputManager.INPUT_STATE_CONNECTED)

            val label = runCatching { info.loadCustomLabel(context)?.toString() }.getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: runCatching { info.loadLabel(context)?.toString() }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                ?: fallbackLabel(info)

            if (info.type == TvInputInfo.TYPE_TUNER) {
                if (!tunerAdded) {
                    tunerAdded = true
                    options.add(
                        TvInputOption(
                            id = info.id,
                            label = "Live TV",
                            subtitle = "Tuner",
                            isPassthrough = false
                        )
                    )
                }
                continue
            }

            if (info.isPassthroughInput) {
                val stateText = when (state) {
                    TvInputManager.INPUT_STATE_CONNECTED -> "Connected"
                    TvInputManager.INPUT_STATE_CONNECTED_STANDBY -> "Standby"
                    else -> "Disconnected"
                }
                options.add(
                    TvInputOption(
                        id = info.id,
                        label = label,
                        subtitle = stateText,
                        isPassthrough = true
                    )
                )
            }
        }

        // Order HDMI first, then AV/Composite, then Live TV
        return options.sortedWith(
            compareBy<TvInputOption> {
                when {
                    it.label.contains("HDMI", ignoreCase = true) -> 0
                    it.label.contains("AV", ignoreCase = true) ||
                        it.label.contains("Composite", ignoreCase = true) -> 1
                    else -> 2
                }
            }.thenBy { it.label }
        )
    }

    private fun fallbackLabel(info: TvInputInfo): String = when (info.type) {
        TvInputInfo.TYPE_HDMI -> "HDMI"
        TvInputInfo.TYPE_COMPOSITE -> "AV / Composite"
        TvInputInfo.TYPE_COMPONENT -> "Component"
        TvInputInfo.TYPE_VGA -> "VGA"
        TvInputInfo.TYPE_TUNER -> "Live TV"
        else -> "Input"
    }

    fun switchToInput(context: Context, option: TvInputOption): Boolean {
        return runCatching {
            val intent = if (option.isPassthrough) {
                val uri = TvContract.buildChannelUriForPassthroughInput(option.id)
                Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
