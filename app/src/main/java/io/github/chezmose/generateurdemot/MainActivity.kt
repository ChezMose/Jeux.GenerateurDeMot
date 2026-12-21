package io.github.chezmose.generateurdemot

import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.chezmose.generateurdemot.data.FilterSettings
import io.github.chezmose.generateurdemot.speech.Beeper
import io.github.chezmose.generateurdemot.speech.Speaker
import io.github.chezmose.generateurdemot.ui.WordApp
import io.github.chezmose.generateurdemot.ui.WordTheme

class MainActivity : ComponentActivity() {
    private lateinit var speaker: Speaker
    private lateinit var beeper: Beeper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Interface toujours sombre : icônes claires dans les barres système.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Les touches de volume règlent le volume de la voix, même quand elle ne parle pas.
        volumeControlStream = AudioManager.STREAM_MUSIC
        speaker = Speaker(this)
        beeper = Beeper()
        val settings = FilterSettings(this)
        setContent {
            WordTheme {
                WordApp(settings = settings, speaker = speaker, beeper = beeper)
            }
        }
    }

    // Au retour des réglages, la voix française vient peut-être d'être installée.
    override fun onResume() {
        super.onResume()
        speaker.checkFrench()
    }

    override fun onStop() {
        speaker.stop()
        super.onStop()
    }

    override fun onDestroy() {
        speaker.shutdown()
        beeper.release()
        super.onDestroy()
    }
}
