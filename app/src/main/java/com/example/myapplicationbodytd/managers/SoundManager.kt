package com.example.myapplicationbodytd.managers

import android.content.Context
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import com.example.myapplicationbodytd.R

class SoundManager private constructor(private val context: Context) {
    private val soundPool: SoundPool
    private val sounds = mutableMapOf<SoundType, Int>()
    private var backgroundMusic: MediaPlayer? = null
    private var isMuted = false
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, ToneGenerator.MAX_VOLUME)

    companion object {
        @Volatile
        private var instance: SoundManager? = null

        fun getInstance(context: Context): SoundManager {
            return instance ?: synchronized(this) {
                instance ?: SoundManager(context.applicationContext).also { instance = it }
            }
        }
    }

    init {
        Log.d("SoundManager", "Initialisation du SoundManager")
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attributes)
            .build()

        // Charger les sons
        try {
            Log.d("SoundManager", "Chargement des sons")
            sounds[SoundType.TOWER_PLACED] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.ENEMY_HIT] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.TOWER_UPGRADED] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.ENEMY_DEATH] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.WAVE_START] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.WAVE_COMPLETE] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.GAME_OVER] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.BUTTON_CLICK] = soundPool.load(context, R.raw.tower_placed, 1)
            sounds[SoundType.ERROR] = soundPool.load(context, R.raw.tower_placed, 1)
            Log.d("SoundManager", "Sons chargés avec succès")
        } catch (e: Exception) {
            Log.e("SoundManager", "Erreur lors du chargement des sons", e)
        }
    }

    fun playSound(soundType: SoundType) {
        if (isMuted) {
            Log.d("SoundManager", "Son muet, pas de lecture")
            return
        }
        try {
            Log.d("SoundManager", "Lecture du son: $soundType")
            when (soundType) {
                SoundType.ENEMY_HIT -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 100)
                SoundType.TOWER_PLACED -> toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
                SoundType.TOWER_UPGRADED -> toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 100)
                SoundType.ENEMY_DEATH -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 200)
                SoundType.WAVE_START -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 300)
                SoundType.WAVE_COMPLETE -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_INCALL_LITE, 300)
                SoundType.GAME_OVER -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_ABBR_INTERCEPT, 500)
                SoundType.BUTTON_CLICK -> toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
                SoundType.ERROR -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 300)
            }
        } catch (e: Exception) {
            Log.e("SoundManager", "Erreur lors de la lecture du son", e)
        }
    }



    fun pauseBackgroundMusic() {
        try {
            backgroundMusic?.pause()
        } catch (e: Exception) {
            Log.e("SoundManager", "Erreur lors de la pause de la musique", e)
        }
    }



    fun release() {
        try {
            soundPool.release()
            backgroundMusic?.release()
            backgroundMusic = null
            toneGenerator.release()
        } catch (e: Exception) {
            Log.e("SoundManager", "Erreur lors de la libération des ressources", e)
        }
    }

    fun reset() {
        // Arrêter la musique de fond si elle est en cours
        backgroundMusic?.stop()
        backgroundMusic?.release()
        backgroundMusic = null
        
        // Réinitialiser l'état de muet
        isMuted = false
        
        Log.d("SoundManager", "Sons réinitialisés")
    }
}

enum class SoundType {
    TOWER_PLACED,
    TOWER_UPGRADED,
    ENEMY_HIT,
    ENEMY_DEATH,
    WAVE_START,
    WAVE_COMPLETE,
    GAME_OVER,
    BUTTON_CLICK,
    ERROR
} 