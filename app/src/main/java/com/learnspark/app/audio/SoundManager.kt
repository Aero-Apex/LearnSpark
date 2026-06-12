package com.learnspark.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.learnspark.app.R
import com.learnspark.app.audio.SoundManager

object SoundManager {

    enum class Sfx { CORRECT, WRONG, LEVEL_COMPLETE, STREAK, TAP, XP, HEART_LOST }

    @Volatile
    var soundEnabled: Boolean = true

    private var pool: SoundPool? = null
    private var ids: Map<Sfx, Int> = emptyMap()

    fun init(context: Context) {
        if (pool != null) return
        val sp = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        val app = context.applicationContext
        ids = mapOf(
            Sfx.CORRECT        to sp.load(app, R.raw.sfx_correct, 1),
            Sfx.WRONG          to sp.load(app, R.raw.sfx_wrong, 1),
            Sfx.LEVEL_COMPLETE to sp.load(app, R.raw.sfx_level_complete, 1),
            Sfx.STREAK         to sp.load(app, R.raw.sfx_streak, 1),
            Sfx.TAP            to sp.load(app, R.raw.sfx_tap, 1),
            Sfx.XP             to sp.load(app, R.raw.sfx_xp, 1),
            Sfx.HEART_LOST     to sp.load(app, R.raw.sfx_heart_lost, 1),
        )
        pool = sp
    }

    fun play(sfx: Sfx, volume: Float = 1f) {
        if (!soundEnabled) return
        val sp = pool ?: return
        val id = ids[sfx] ?: return
        sp.play(id, volume, volume, 1, 0, 1f)
    }

    fun release() {
        pool?.release()
        pool = null
        ids = emptyMap()
    }
}
