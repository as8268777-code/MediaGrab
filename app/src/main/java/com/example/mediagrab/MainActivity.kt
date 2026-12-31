package com.example.mediagrab

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var urlInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
        }

        val title = TextView(this).apply {
            text = "MediaGrab Downloader"
            textSize = 22f
            setPadding(0, 0, 0, 32)
        }

        urlInput = EditText(this).apply {
            hint = "YouTube, Insta ya X ka link paste karein"
        }

        val btnVideo = Button(this).apply {
            text = "Download Video (MP4)"
            setOnClickListener { startDownload(isAudio = false) }
        }

        val btnAudio = Button(this).apply {
            text = "Download Audio (MP3)"
            setOnClickListener { startDownload(isAudio = true) }
        }

        statusText = TextView(this).apply {
            text = "Engine ready ho raha hai..."
            setPadding(0, 32, 0, 0)
        }

        layout.addView(title)
        layout.addView(urlInput)
        layout.addView(btnVideo)
        layout.addView(btnAudio)
        layout.addView(statusText)
        setContentView(layout)

        thread {
            try {
                YoutubeDL.getInstance().init(this)
                FFmpeg.getInstance().init(this)
                runOnUiThread { statusText.text = "Ready! Link daalein ya Share karein." }
            } catch (e: Exception) {
                runOnUiThread { statusText.text = "Init error: ${e.message}" }
            }
        }

        handleShareIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { sharedText ->
                urlInput.setText(sharedText)
            }
        }
    }

    private fun startDownload(isAudio: Boolean) {
        val url = urlInput.text.toString().trim()
        if (url.isEmpty()) {
            Toast.makeText(this, "Pehle link daalein!", Toast.LENGTH_SHORT).show()
            return
        }

        statusText.text = "Download shuru ho raha hai..."
        val downloadDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "MediaGrab"
        )
        if (!downloadDir.exists()) downloadDir.mkdirs()

        thread {
            try {
                val request = YoutubeDLRequest(url)
                request.addOption("-o", "${downloadDir.absolutePath}/%(title)s.%(ext)s")
                if (isAudio) {
                    request.addOption("-x")
                    request.addOption("--audio-format", "mp3")
                } else {
                    request.addOption("-f", "best[ext=mp4]/best")
                }

                YoutubeDL.getInstance().execute(request) { progress, _, _ ->
                    runOnUiThread {
                        statusText.text = "Downloading... ${progress.toInt()}%"
                    }
                }

                runOnUiThread {
                    statusText.text = "Done! Downloads/MediaGrab folder mein save ho gaya."
                    Toast.makeText(this, "Download Complete!", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "Error: ${e.message}"
                }
            }
        }
    }
}
