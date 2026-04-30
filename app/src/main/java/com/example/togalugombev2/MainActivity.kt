package com.example.togalugombev2

import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

// 1. DATA CLASS (Blueprint)
data class PuppetScene(
    val imageRes: Int,
    val description: String,
    val timestampMs: Int
)

// 2. THE MAIN CLASS
class MainActivity : AppCompatActivity() {

    private var sceneIndex = 0
    private lateinit var videoView: VideoView

    override fun onPause() {
        super.onPause()
        videoView.pause()
    }

    override fun onResume() {
        super.onResume()
        videoView.start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ensure volume keys control the media volume
        volumeControlStream = AudioManager.STREAM_MUSIC

        // Find all the UI parts
        videoView = findViewById(R.id.videoView)
        val imageView = findViewById<ImageView>(R.id.imageView)
        val textView = findViewById<TextView>(R.id.textView)
        val btnNext = findViewById<Button>(R.id.btnNext)
        val btnPrevious = findViewById<Button>(R.id.btnPrevious)
        val tvCounter = findViewById<TextView>(R.id.tvCounter)
        val btnPlayPause = findViewById<ImageButton>(R.id.btnPlayPause)

        // Define your 3 Scenes
        val scenes = listOf(
            PuppetScene(
                R.drawable.puppet_one,
                "Scene 1: Here comes Rama and Seetha dancing! Notice the animals sleeping peacefully on the grass and rocks.\n\nದೃಶ್ಯ 1: ಇಲ್ಲಿ ರಾಮ ಮತ್ತು ಸೀತೆ ನೃತ್ಯ ಮಾಡುತ್ತಾ ಬರುತ್ತಿದ್ದಾರೆ! ಹುಲ್ಲು ಮತ್ತು ಬಂಡೆಗಳ ಮೇಲೆ ಪ್ರಾಣಿಗಳು ಶಾಂತವಾಗಿ ಮಲಗಿರುವುದನ್ನು ಗಮನಿಸಿ.",
                0
            ),
            PuppetScene(
                R.drawable.puppet_two,
                "Scene 2: Hanuman expressing his deep devotion to Rama. The intricate patterns on the puppets show the artist's skill.\n\nದೃಶ್ಯ 2: ಹನುಮಂತನು ರಾಮನ ಮೇಲಿರುವ ತನ್ನ ಆಳವಾದ ಭಕ್ತಿಯನ್ನು ವ್ಯಕ್ತಪಡಿಸುತ್ತಿದ್ದಾನೆ. ಗೊಂಬೆಗಳ ಮೇಲಿನ ಸಂಕೀರ್ಣ ವಿನ್ಯಾಸಗಳು ಕಲಾವಿದನ ಕೌಶಲ್ಯವನ್ನು ತೋರಿಸುತ್ತವೆ.",
                23000
            ),
            PuppetScene(
                R.drawable.puppet_three,
                "Scene 3: The art of Togalu Gombeyaata uses these vibrant leather puppets to bring the Ramayana to life.\n\nದೃಶ್ಯ 3: ತೊಗಲು ಬೊಂಬೆಯಾಟದ ಕಲೆಯು ರಾಮಾಯಣವನ್ನು ಜೀವಂತಗೊಳಿಸಲು ಈ ರೋಮಾಂಚಕ ಚರ್ಮದ ಗೊಂಬೆಗಳನ್ನು ಬಳಸುತ್ತದೆ.",
                34000
            )
        )

        // Function to refresh the screen
        fun updateUI() {
            val currentScene = scenes[sceneIndex]
            imageView.setImageResource(currentScene.imageRes)
            textView.text = currentScene.description
            tvCounter.text = "Scene ${sceneIndex + 1} of ${scenes.size}"
            videoView.seekTo(currentScene.timestampMs)
        }

        // 5. BUTTON LISTENERS
        btnPlayPause.setOnClickListener {
            if (videoView.isPlaying) {
                videoView.pause()
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play)
            } else {
                videoView.start()
                btnPlayPause.setImageResource(android.R.drawable.ic_media_pause)
            }
        }

        btnNext.setOnClickListener {
            sceneIndex = (sceneIndex + 1) % scenes.size
            updateUI()
        }

        btnPrevious.setOnClickListener {
            sceneIndex = if (sceneIndex > 0) sceneIndex - 1 else scenes.size - 1
            updateUI()
        }

        // 6. VIDEO SETUP
        val videoPath = "android.resource://" + packageName + "/" + R.raw.performance_clip
        videoView.setVideoURI(Uri.parse(videoPath))

        videoView.setOnPreparedListener { mediaPlayer ->
            mediaPlayer.isLooping = true
            // Explicitly set volume to maximum for the media player
            mediaPlayer.setVolume(1.0f, 1.0f)
            videoView.start()
            updateUI()
        }

        // 7. AUTO-HIDE PLAY BUTTON LOGIC
        videoView.setOnInfoListener { _, what, _ ->
            if (what == android.media.MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                Handler(Looper.getMainLooper()).postDelayed({
                    btnPlayPause.animate().alpha(0f).setDuration(500).start()
                }, 3000)
            }
            true
        }

        videoView.setOnClickListener {
            btnPlayPause.alpha = 1f
        }
    }
}