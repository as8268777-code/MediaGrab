package com.example.mediagrab

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private data class MediaItem(
        val title: String,
        val url: String
    )

    private data class AppTheme(
        val name: String,
        val bgStart: String,
        val bgEnd: String,
        val card: String,
        val cardStroke: String,
        val inputBg: String,
        val inputStroke: String,
        val titleText: String,
        val subText: String,
        val labelText: String,
        val primaryStart: String,
        val primaryEnd: String,
        val secondaryStart: String,
        val secondaryEnd: String,
        val neutralBtn: String,
        val neutralBtnText: String,
        val dangerText: String,
        val spinnerBg: String,
        val hintText: String
    )

    private val themes = listOf(
        AppTheme(
            name = "Obsidian Aurora (Pro Glass)",
            bgStart = "#0B0F1A", bgEnd = "#1E1B4B",
            card = "#28FFFFFF", cardStroke = "#40FFFFFF",
            inputBg = "#550B0F1A", inputStroke = "#45FFFFFF",
            titleText = "#FFFFFF", subText = "#CBD5E1", labelText = "#C4B5FD",
            primaryStart = "#7C3AED", primaryEnd = "#4F46E5",
            secondaryStart = "#0284C7", secondaryEnd = "#06B6D4",
            neutralBtn = "#2EFFFFFF", neutralBtnText = "#FFFFFF",
            dangerText = "#FCA5A5", spinnerBg = "#550B0F1A", hintText = "#94A3B8"
        ),
        AppTheme(
            name = "Midnight Purple",
            bgStart = "#0F0F1A", bgEnd = "#16162A",
            card = "#1A1A2E", cardStroke = "#32325A",
            inputBg = "#121224", inputStroke = "#32325A",
            titleText = "#FFFFFF", subText = "#A0A3BD", labelText = "#C4B5FD",
            primaryStart = "#6C5CE7", primaryEnd = "#8B5CF6",
            secondaryStart = "#0984E3", secondaryEnd = "#00CEC9",
            neutralBtn = "#262645", neutralBtnText = "#E0E0FF",
            dangerText = "#FF6B6B", spinnerBg = "#252542", hintText = "#6E7191"
        ),
        AppTheme(
            name = "YouTube Red",
            bgStart = "#0F0F0F", bgEnd = "#1F0606",
            card = "#22FFFFFF", cardStroke = "#35FFFFFF",
            inputBg = "#40000000", inputStroke = "#35FFFFFF",
            titleText = "#FFFFFF", subText = "#E5E5E5", labelText = "#FF8A8A",
            primaryStart = "#E50914", primaryEnd = "#B91C1C",
            secondaryStart = "#DC2626", secondaryEnd = "#991B1B",
            neutralBtn = "#2C2C2C", neutralBtnText = "#FFFFFF",
            dangerText = "#FF6B6B", spinnerBg = "#40000000", hintText = "#AAAAAA"
        ),
        AppTheme(
            name = "Ocean Cyan",
            bgStart = "#07111E", bgEnd = "#0C2D48",
            card = "#26FFFFFF", cardStroke = "#4038BDF8",
            inputBg = "#4007111E", inputStroke = "#3538BDF8",
            titleText = "#F0F9FF", subText = "#BAE6FD", labelText = "#7DD3FC",
            primaryStart = "#0284C7", primaryEnd = "#0EA5E9",
            secondaryStart = "#0891B2", secondaryEnd = "#14B8A6",
            neutralBtn = "#2638BDF8", neutralBtnText = "#E0F2FE",
            dangerText = "#FB7185", spinnerBg = "#4007111E", hintText = "#93C5FD"
        ),
        AppTheme(
            name = "Emerald Green",
            bgStart = "#071610", bgEnd = "#064E3B",
            card = "#24FFFFFF", cardStroke = "#4034D399",
            inputBg = "#40071610", inputStroke = "#3534D399",
            titleText = "#ECFDF5", subText = "#A7F3D0", labelText = "#6EE7B7",
            primaryStart = "#059669", primaryEnd = "#10B981",
            secondaryStart = "#0D9488", secondaryEnd = "#14B8A6",
            neutralBtn = "#2634D399", neutralBtnText = "#ECFDF5",
            dangerText = "#FCA5A5", spinnerBg = "#40071610", hintText = "#6EE7B7"
        ),
        AppTheme(
            name = "Clean Light",
            bgStart = "#EEF2FF", bgEnd = "#F8FAFC",
            card = "#E6FFFFFF", cardStroke = "#CBD5E1",
            inputBg = "#F1F5F9", inputStroke = "#CBD5E1",
            titleText = "#0F172A", subText = "#475569", labelText = "#4338CA",
            primaryStart = "#4F46E5", primaryEnd = "#7C3AED",
            secondaryStart = "#0284C7", secondaryEnd = "#2563EB",
            neutralBtn = "#E2E8F0", neutralBtnText = "#1E293B",
            dangerText = "#DC2626", spinnerBg = "#E2E8F0", hintText = "#64748B"
        ),
        AppTheme(
            name = "Pure Black (AMOLED)",
            bgStart = "#000000", bgEnd = "#0A0A0A",
            card = "#111111", cardStroke = "#2A2A2A",
            inputBg = "#0A0A0A", inputStroke = "#333333",
            titleText = "#FFFFFF", subText = "#AAAAAA", labelText = "#BBBBBB",
            primaryStart = "#27272A", primaryEnd = "#3F3F46",
            secondaryStart = "#18181B", secondaryEnd = "#27272A",
            neutralBtn = "#1A1A1A", neutralBtnText = "#FFFFFF",
            dangerText = "#FF5555", spinnerBg = "#111111", hintText = "#666666"
        )
    )

    private var currentThemeIndex = 0

    private lateinit var scrollView: ScrollView
    private lateinit var titleText: TextView
    private lateinit var proBadge: TextView
    private lateinit var subtitleText: TextView
    private lateinit var sitesLabel: TextView
    private lateinit var inputCard: LinearLayout
    private lateinit var linkLabel: TextView
    private lateinit var urlInput: EditText
    private lateinit var btnPaste: Button
    private lateinit var btnClear: Button
    private lateinit var btnSettings: Button
    private lateinit var qualityCard: LinearLayout
    private lateinit var videoLabel: TextView
    private lateinit var audioLabel: TextView
    private lateinit var videoQualitySpinner: Spinner
    private lateinit var audioQualitySpinner: Spinner
    private lateinit var btnVideo: Button
    private lateinit var btnAudio: Button
    private lateinit var btnPhoto: Button
    private lateinit var btnStories: Button
    private lateinit var btnPauseResume: Button
    private val currentProcessId = "mediagrab_download"
    private var isPaused = false
    private var lastDownloadIsAudio = false
    private var lastDownloadQuality: String? = null
    private var lastBatchUrls: List<String> = emptyList()

    private lateinit var statusCard: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView

    private val videoQualities = arrayOf("360p", "480p", "720p", "1080p", "4K (2160p)", "Best Available")
    private val audioQualities = arrayOf("64k (Small)", "128k (Standard)", "192k (Good)", "320k (Best)")

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun getPrefs() = getSharedPreferences("mediagrab_prefs", Context.MODE_PRIVATE)

    // Cookies folder (Internal Private Storage)
    private fun getCookiesDir(): File {
        val dir = File(filesDir, "cookies")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun getCookieFile(platform: String): File = File(getCookiesDir(), "${platform}_cookies.txt")

    private fun getPlatformForUrl(url: String): String? {
        val lower = url.lowercase()
        return when {
            lower.contains("instagram.com") || lower.contains("instagr.am") -> "instagram"
            lower.contains("twitter.com") || lower.contains("x.com") || lower.contains("t.co") -> "twitter"
            lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("fb.com") -> "facebook"
            lower.contains("threads.net") || lower.contains("threads.com") -> "threads"
            lower.contains("reddit.com") || lower.contains("redd.it") -> "reddit"
            else -> null
        }
    }

    private fun getCookieHeaderForUrl(url: String): String? {
        val platform = getPlatformForUrl(url) ?: return null
        val file = getCookieFile(platform)
        if (!file.exists() || file.length() == 0L) return null
        val pairs = mutableListOf<String>()
        file.readLines().forEach { line ->
            if (!line.startsWith("#") && line.isNotBlank()) {
                val parts = line.split("\t")
                if (parts.size >= 7) {
                    pairs.add("${parts[5]}=${parts[6]}")
                }
            }
        }
        return if (pairs.isNotEmpty()) pairs.joinToString("; ") else null
    }

    private fun attachCookiesIfAvailable(request: YoutubeDLRequest, url: String) {
        val platform = getPlatformForUrl(url) ?: return
        val file = getCookieFile(platform)
        if (file.exists() && file.length() > 0L) {
            request.addOption("--cookies", file.absolutePath)
        }
    }

    private fun saveWebViewCookiesAsNetscape(platform: String, domains: List<String>): Boolean {
        val cookieManager = CookieManager.getInstance()
        cookieManager.flush()
        val sb = StringBuilder()
        sb.append("# Netscape HTTP Cookie File\n")
        sb.append("# Generated by MediaGrab PRO\n\n")
        var count = 0

        domains.forEach { domain ->
            val raw = cookieManager.getCookie("https://$domain") ?: return@forEach
            val host = if (domain.startsWith(".")) domain else ".$domain"
            raw.split(";").forEach { cookie ->
                val trimmed = cookie.trim()
                val eq = trimmed.indexOf('=')
                if (eq > 0) {
                    val name = trimmed.substring(0, eq).trim()
                    val value = trimmed.substring(eq + 1).trim()
                    val expiry = (System.currentTimeMillis() / 1000L) + 31536000L
                    sb.append("$host\tTRUE\t/\tTRUE\t$expiry\t$name\t$value\n")
                    count++
                }
            }
        }

        if (count > 0) {
            getCookieFile(platform).writeText(sb.toString())
            return true
        }
        return false
    }

    private fun formatTime(ms: Int): String {
        val totalSec = (ms / 1000).coerceAtLeast(0)
        val min = totalSec / 60
        val sec = totalSec % 60
        return String.format("%02d:%02d", min, sec)
    }

    private fun extractLinksFromText(rawText: String): List<String> {
        val urlRegex = Regex("""https?://[^\s"'<>]+""")
        return urlRegex.findAll(rawText).map { it.value.trim() }.distinct().toList()
    }

    private fun getVaultFolder(subFolder: String): File {
        val dir = File(filesDir, "MediaGrab/$subFolder")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun exportToPublicStorage(file: File, subFolder: String) {
        thread {
            try {
                val ext = file.extension.lowercase()
                val mimeType = when {
                    subFolder == "Photos" || ext in listOf("jpg", "jpeg") -> "image/jpeg"
                    ext == "png" -> "image/png"
                    ext == "webp" -> "image/webp"
                    subFolder == "MP3" || ext == "mp3" -> "audio/mpeg"
                    ext == "m4a" -> "audio/mp4"
                    ext == "wav" -> "audio/wav"
                    ext == "mkv" -> "video/x-matroska"
                    ext == "webm" -> "video/webm"
                    else -> "video/mp4"
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val collection: Uri
                    val relativePath: String
                    when (subFolder) {
                        "Photos" -> {
                            collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                            relativePath = "${Environment.DIRECTORY_PICTURES}/MediaGrab"
                        }
                        "MP3" -> {
                            collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                            relativePath = "${Environment.DIRECTORY_MUSIC}/MediaGrab"
                        }
                        else -> {
                            collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                            relativePath = "${Environment.DIRECTORY_MOVIES}/MediaGrab"
                        }
                    }

                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    }

                    val uri = contentResolver.insert(collection, values)
                        ?: throw Exception("Storage access nahi mila")

                    contentResolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    } ?: throw Exception("File likhi nahi ja saki")

                    runOnUiThread {
                        Toast.makeText(
                            this,
                            "Save ho gayi! ($relativePath)",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    val publicDir = when (subFolder) {
                        "Photos" -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                        "MP3" -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
                        else -> Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                    }
                    val targetDir = File(publicDir, "MediaGrab")
                    if (!targetDir.exists()) targetDir.mkdirs()
                    val destFile = File(targetDir, file.name)
                    file.copyTo(destFile, overwrite = true)

                    runOnUiThread {
                        Toast.makeText(
                            this,
                            "Save ho gayi! (${targetDir.name}/${destFile.name})",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Save error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun roundedBg(colorHex: String, radiusDp: Float = 16f, strokeHex: String? = null, strokeDp: Float = 1f): GradientDrawable {
        val density = resources.displayMetrics.density
        return GradientDrawable().apply {
            setColor(Color.parseColor(colorHex))
            cornerRadius = radiusDp * density
            if (strokeHex != null) {
                setStroke((strokeDp * density).toInt(), Color.parseColor(strokeHex))
            }
        }
    }

    private fun gradientBtnBg(startHex: String, endHex: String, radiusDp: Float = 16f, strokeHex: String? = "#3DFFFFFF"): GradientDrawable {
        val density = resources.displayMetrics.density
        return GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor(startHex), Color.parseColor(endHex))
        ).apply {
            cornerRadius = radiusDp * density
            if (strokeHex != null) {
                setStroke((1f * density).toInt(), Color.parseColor(strokeHex))
            }
        }
    }

    private fun gradientBg(startHex: String, endHex: String): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor(startHex), Color.parseColor(endHex))
        )
    }

    private fun applyGlassDialog(dialog: AlertDialog) {
        val t = themes[currentThemeIndex]
        dialog.window?.setBackgroundDrawable(roundedBg("#EC0F172A", 22f, t.cardStroke, 1.4f))
        val btnColor = Color.parseColor("#A78BFA")
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(btnColor)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(btnColor)
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setTextColor(btnColor)
    }

    private fun makeSiteBadge(name: String, bgHex: String): TextView {
        return TextView(this).apply {
            text = name
            textSize = 11.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = roundedBg(bgHex, 20f, "#44FFFFFF", 1f)
            setPadding(dp(13), dp(6), dp(13), dp(6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(8)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        scrollView = ScrollView(this).apply {
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(48), dp(20), dp(28))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brandContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        titleText = TextView(this).apply {
            text = "MediaGrab"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = -0.02f
        }

        proBadge = TextView(this).apply {
            text = "PRO"
            textSize = 10f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(7), dp(3), dp(7), dp(3))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(8)
            }
        }

        brandContainer.addView(titleText)
        brandContainer.addView(proBadge)

        btnSettings = Button(this).apply {
            text = "⚙️ Settings"
            isAllCaps = false
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(16), dp(4), dp(16), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(40)
            )
            setOnClickListener { showSettingsDialog() }
        }

        topRow.addView(brandContainer)
        topRow.addView(btnSettings)

        subtitleText = TextView(this).apply {
            text = "All-in-One Private Downloader & HD Player"
            textSize = 13f
            setPadding(0, dp(4), 0, dp(14))
        }

        sitesLabel = TextView(this).apply {
            text = "SUPPORTED PLATFORMS"
            textSize = 10.5f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.08f
            setPadding(0, 0, 0, dp(8))
        }

        val sitesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(18)
            }
        }

        val sitesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(makeSiteBadge("YouTube", "#FF0000"))
            addView(makeSiteBadge("Instagram", "#E1306C"))
            addView(makeSiteBadge("Facebook", "#1877F2"))
            addView(makeSiteBadge("Twitter / X", "#0EA5E9"))
            addView(makeSiteBadge("Threads", "#18181B"))
            addView(makeSiteBadge("Reddit", "#FF4500"))
            addView(makeSiteBadge("Stories", "#C13584"))
            addView(makeSiteBadge("Pinterest", "#E60023"))
            addView(makeSiteBadge("+1000 Sites", "#7C3AED"))
        }
        sitesScroll.addView(sitesRow)

        inputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            elevation = dp(6).toFloat()
        }

        linkLabel = TextView(this).apply {
            text = "MEDIA LINK (SINGLE / PLAYLIST / STORIES)"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.06f
            setPadding(0, 0, 0, dp(10))
        }

        urlInput = EditText(this).apply {
            hint = "YT, Insta, FB, X, Threads, Reddit link paste karein"
            textSize = 14f
            setPadding(dp(14), dp(14), dp(14), dp(14))
            maxLines = 5
        }

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(12), 0, 0)
        }

        btnPaste = Button(this).apply {
            text = "📋 Paste"
            isAllCaps = false
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginEnd = dp(8)
            }
            setOnClickListener { pasteFromClipboard() }
        }

        btnClear = Button(this).apply {
            text = "🗑 Clear"
            isAllCaps = false
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginStart = dp(8)
            }
            setOnClickListener { urlInput.text.clear() }
        }

        actionRow.addView(btnPaste)
        actionRow.addView(btnClear)
        inputCard.addView(linkLabel)
        inputCard.addView(urlInput)
        inputCard.addView(actionRow)

        qualityCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            elevation = dp(6).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
        }

        videoLabel = TextView(this).apply {
            text = "VIDEO QUALITY (MP4)"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.06f
            setPadding(0, 0, 0, dp(8))
        }

        videoQualitySpinner = Spinner(this).apply {
            setPadding(dp(10), dp(6), dp(10), dp(6))
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                videoQualities
            )
            setSelection(2)
        }

        audioLabel = TextView(this).apply {
            text = "AUDIO QUALITY (MP3)"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.06f
            setPadding(0, dp(16), 0, dp(8))
        }

        audioQualitySpinner = Spinner(this).apply {
            setPadding(dp(10), dp(6), dp(10), dp(6))
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                audioQualities
            )
            setSelection(2)
        }

        qualityCard.addView(videoLabel)
        qualityCard.addView(videoQualitySpinner)
        qualityCard.addView(audioLabel)
        qualityCard.addView(audioQualitySpinner)

        btnVideo = Button(this).apply {
            text = "⬇ Download Video(s) (MP4)"
            isAllCaps = false
            textSize = 15.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            elevation = dp(6).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(20)
            }
            setOnClickListener { startMultiAwareDownload(isAudio = false) }
        }

        btnAudio = Button(this).apply {
            text = "🎵 Download Audio(s) (MP3)"
            isAllCaps = false
            textSize = 15.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            elevation = dp(6).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { startMultiAwareDownload(isAudio = true) }
        }

        btnPhoto = Button(this).apply {
            text = "🖼️ Download Photos (Single / Multi-Post)"
            isAllCaps = false
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            elevation = dp(4).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { startCommunityPostDownload() }
        }

        btnStories = Button(this).apply {
            text = "⚡ Download Stories / Highlights (IG / FB)"
            isAllCaps = false
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            elevation = dp(5).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { startStoriesDownload() }
        }

        btnPauseResume = Button(this).apply {
            text = "⏸ Pause / Stop"
            isAllCaps = false
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            isEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener {
                if (!isPaused) {
                    isPaused = true
                    YoutubeDL.getInstance().destroyProcessById(currentProcessId)
                    text = "▶️ Resume Download"
                    statusText.text = "Paused! Wahin se shuru karne ke liye 'Resume Download' dabayein."
                } else {
                    isPaused = false
                    text = "⏸ Pause / Stop"
                    if (lastBatchUrls.isNotEmpty()) {
                        downloadBatchUrls(lastBatchUrls, lastDownloadIsAudio, lastDownloadQuality)
                    } else {
                        startMultiAwareDownload(isAudio = lastDownloadIsAudio, overrideQuality = lastDownloadQuality)
                    }
                }
            }
        }

        statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            elevation = dp(4).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(18)
            }
        }

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(10)
            )
        }

        statusText = TextView(this).apply {
            text = "Engine ready ho raha hai..."
            textSize = 13f
            gravity = Gravity.START
            setPadding(0, dp(10), 0, 0)
        }

        statusCard.addView(progressBar)
        statusCard.addView(statusText)

        root.addView(topRow)
        root.addView(subtitleText)
        root.addView(sitesLabel)
        root.addView(sitesScroll)
        root.addView(inputCard)
        root.addView(qualityCard)
        root.addView(btnVideo)
        root.addView(btnAudio)
        root.addView(btnPhoto)
        root.addView(btnStories)
        root.addView(btnPauseResume)
        root.addView(statusCard)

        val devCredit = TextView(this).apply {
            text = "Crafted by Nitin Teotia • MediaGrab PRO"
            textSize = 11.5f
            setTypeface(null, Typeface.BOLD)
            letterSpacing = 0.04f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(20), 0, dp(14))
        }
        root.addView(devCredit)

        scrollView.addView(root)
        setContentView(scrollView)

        val savedIndex = getPrefs().getInt("theme_index", 0).coerceIn(0, themes.lastIndex)
        applyTheme(savedIndex)

        thread {
            try {
                YoutubeDL.getInstance().init(this)
                FFmpeg.getInstance().init(this)

                // Auto-Update: Har 3 din mein ek baar background mein apne-aap update hoga
                val lastUpdate = getPrefs().getLong("last_ytdlp_update", 0L)
                val threeDaysMs = 3L * 24 * 60 * 60 * 1000
                if (System.currentTimeMillis() - lastUpdate > threeDaysMs) {
                    runOnUiThread {
                        statusText.text = "Engine auto-update ho raha hai..."
                    }
                    try {
                        YoutubeDL.getInstance().updateYoutubeDL(this)
                        getPrefs().edit().putLong("last_ytdlp_update", System.currentTimeMillis()).apply()
                    } catch (_: Exception) {
                        // Offline hone par app crash nahi hoga
                    }
                }

                runOnUiThread {
                    statusText.text = "Ready! Login, Vault aur Theme ke liye upar ⚙️ Settings mein jayein."
                }
            } catch (e: Exception) {
                runOnUiThread { statusText.text = "Init error: ${e.message}" }
            }
        }

        handleShareIntent(intent)
    }

    private fun showSettingsDialog() {
        val currentPin = getPrefs().getString("vault_pin", "") ?: ""
        val pinStatus = if (currentPin.isEmpty()) "Off" else "On"
        val options = arrayOf(
            "🔒 My Private Vault (Videos | MP3 | Photos)",
            "🔑 Social Accounts Login (IG | X | FB | TH | RD)",
            "🎨 Theme (${themes[currentThemeIndex].name})",
            "🔐 Vault PIN Lock ($pinStatus)",
            "🔄 Update Engine (yt-dlp)"
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("⚙️ Settings")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openVaultWithPinCheck()
                    1 -> showSocialLoginMenu()
                    2 -> showThemePickerDialog()
                    3 -> showPinSettingsDialog()
                    else -> updateYtDlp()
                }
            }
            .setNegativeButton("Close", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun showSocialLoginMenu() {
        val igStatus = if (getCookieFile("instagram").exists()) "✅ Logged In" else "Not Logged In"
        val xStatus = if (getCookieFile("twitter").exists()) "✅ Logged In" else "Not Logged In"
        val fbStatus = if (getCookieFile("facebook").exists()) "✅ Logged In" else "Not Logged In"
        val thStatus = if (getCookieFile("threads").exists()) "✅ Logged In" else "Not Logged In"
        val rdStatus = if (getCookieFile("reddit").exists()) "✅ Logged In" else "Not Logged In"

        val options = arrayOf(
            "📸 Instagram Login ($igStatus)",
            "🐦 Twitter / X Login ($xStatus)",
            "📘 Facebook Login ($fbStatus)",
            "🧵 Threads Login ($thStatus)",
            "👽 Reddit Login ($rdStatus)",
            "🗑 Logout / Clear All Cookies"
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("🔑 Social Accounts Login")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showInAppLoginDialog(
                        platform = "instagram",
                        title = "Instagram Login",
                        loginUrl = "https://www.instagram.com/accounts/login/",
                        domains = listOf("instagram.com", ".instagram.com")
                    )
                    1 -> showInAppLoginDialog(
                        platform = "twitter",
                        title = "Twitter / X Login",
                        loginUrl = "https://x.com/i/flow/login",
                        domains = listOf("x.com", ".x.com", "twitter.com", ".twitter.com")
                    )
                    2 -> showInAppLoginDialog(
                        platform = "facebook",
                        title = "Facebook Login",
                        loginUrl = "https://m.facebook.com/login/",
                        domains = listOf("facebook.com", ".facebook.com", "m.facebook.com")
                    )
                    3 -> showInAppLoginDialog(
                        platform = "threads",
                        title = "Threads Login",
                        loginUrl = "https://www.threads.net/login",
                        domains = listOf("threads.net", ".threads.net", "threads.com", ".threads.com", "instagram.com", ".instagram.com")
                    )
                    4 -> showInAppLoginDialog(
                        platform = "reddit",
                        title = "Reddit Login",
                        loginUrl = "https://www.reddit.com/login/",
                        domains = listOf("reddit.com", ".reddit.com", "old.reddit.com")
                    )
                    else -> {
                        listOf("instagram", "twitter", "facebook", "threads", "reddit").forEach {
                            getCookieFile(it).delete()
                        }
                        CookieManager.getInstance().removeAllCookies(null)
                        CookieManager.getInstance().flush()
                        Toast.makeText(this, "Saare accounts logout & cookies clear ho gayin!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Back") { _, _ -> showSettingsDialog() }
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showInAppLoginDialog(platform: String, title: String, loginUrl: String, domains: List<String>) {
        val t = themes[currentThemeIndex]
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0F1A"))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(28), dp(12), dp(10))
            setBackgroundColor(Color.parseColor("#1E1B4B"))
        }

        val tvTitle = TextView(this).apply {
            text = title
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnSave = Button(this).apply {
            text = "✅ Save Login Cookies"
            isAllCaps = false
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = gradientBtnBg(t.primaryStart, t.primaryEnd, 12f)
            setPadding(dp(10), 0, dp(10), 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(38)
            ).apply { marginEnd = dp(6) }
            setOnClickListener {
                val ok = saveWebViewCookiesAsNetscape(platform, domains)
                if (ok) {
                    Toast.makeText(this@MainActivity, "$title cookies save ho gayin!", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this@MainActivity, "Pehle account mein login poora karein!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnClose = Button(this).apply {
            text = "Close"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = roundedBg("#2EFFFFFF", 12f, "#44FFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(38)
            )
            setOnClickListener { dialog.dismiss() }
        }

        topBar.addView(tvTitle)
        topBar.addView(btnSave)
        topBar.addView(btnClose)

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.userAgentString =
                "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webViewClient = WebViewClient()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        webView.loadUrl(loginUrl)

        root.addView(topBar)
        root.addView(webView)
        dialog.setContentView(root)
        dialog.show()
    }

    private fun openVaultWithPinCheck() {
        val savedPin = getPrefs().getString("vault_pin", "") ?: ""
        if (savedPin.isEmpty()) {
            showVaultFolderPicker()
            return
        }

        val input = EditText(this).apply {
            hint = "4-digit PIN daalein"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(4))
            gravity = Gravity.CENTER
            textSize = 22f
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("🔐 Enter Vault PIN")
            .setView(input)
            .setPositiveButton("Unlock") { _, _ ->
                if (input.text.toString() == savedPin) {
                    showVaultFolderPicker()
                } else {
                    Toast.makeText(this, "Galat PIN! Phir se try karein.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun showPinSettingsDialog() {
        val savedPin = getPrefs().getString("vault_pin", "") ?: ""
        val options = if (savedPin.isEmpty()) {
            arrayOf("Set 4-Digit PIN Lock")
        } else {
            arrayOf("Change PIN", "Turn Off PIN Lock")
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("🔐 Vault PIN Lock")
            .setItems(options) { _, which ->
                if (savedPin.isEmpty() || which == 0) {
                    val input = EditText(this).apply {
                        hint = "Naya 4-digit PIN"
                        inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
                        filters = arrayOf(InputFilter.LengthFilter(4))
                        gravity = Gravity.CENTER
                        textSize = 22f
                        setPadding(dp(16), dp(14), dp(16), dp(14))
                    }
                    val pinDialog = AlertDialog.Builder(this)
                        .setTitle("Set 4-Digit PIN")
                        .setView(input)
                        .setPositiveButton("Save") { _, _ ->
                            val newPin = input.text.toString()
                            if (newPin.length == 4) {
                                getPrefs().edit().putString("vault_pin", newPin).apply()
                                Toast.makeText(this, "PIN Lock chalu ho gaya!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this, "PIN 4 digits ka hona chahiye.", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Cancel", null)
                        .create()
                    pinDialog.show()
                    applyGlassDialog(pinDialog)
                } else {
                    getPrefs().edit().remove("vault_pin").apply()
                    Toast.makeText(this, "PIN Lock band ho gaya.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Back") { _, _ -> showSettingsDialog() }
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun showVaultFolderPicker() {
        val videoCount = getVaultFolder("Videos").listFiles()?.count { it.isFile } ?: 0
        val audioCount = getVaultFolder("MP3").listFiles()?.count { it.isFile } ?: 0
        val photoCount = getVaultFolder("Photos").listFiles()?.count { it.isFile } ?: 0

        val folders = arrayOf(
            "🎬 Videos ($videoCount)",
            "🎵 MP3 / Audio ($audioCount)",
            "🖼️ Photos ($photoCount)"
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("🔒 My Private Vault")
            .setItems(folders) { _, which ->
                when (which) {
                    0 -> showFolderFilesDialog("Videos", "🎬 Videos")
                    1 -> showFolderFilesDialog("MP3", "🎵 MP3 / Audio")
                    else -> showFolderFilesDialog("Photos", "🖼️ Photos")
                }
            }
            .setNegativeButton("Close", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun showFolderFilesDialog(subFolder: String, title: String) {
        val dir = getVaultFolder(subFolder)
        val files = dir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() }.orEmpty()
        if (files.isEmpty()) {
            val dialog = AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Is folder mein abhi koi file nahi hai.")
                .setPositiveButton("Back") { _, _ -> showVaultFolderPicker() }
                .setNegativeButton("Close", null)
                .create()
            dialog.show()
            applyGlassDialog(dialog)
            return
        }

        val fileNames = files.map { it.name }.toTypedArray()
        val dialog = AlertDialog.Builder(this)
            .setTitle("$title (${files.size})")
            .setItems(fileNames) { _, which ->
                openDownloadedFile(files[which], subFolder, title)
            }
            .setPositiveButton("Back") { _, _ -> showVaultFolderPicker() }
            .setNegativeButton("Close", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun openDownloadedFile(file: File, subFolder: String, title: String) {
        val ext = file.extension.lowercase()
        when {
            subFolder == "Photos" || ext in listOf("jpg", "jpeg", "png", "webp") ->
                showFullScreenImageViewer(file, subFolder, title)
            else ->
                showFullScreenMediaPlayer(file, subFolder, title)
        }
    }

    private fun showFullScreenImageViewer(file: File, subFolder: String, title: String) {
        val t = themes[currentThemeIndex]
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        if (bitmap == null) {
            Toast.makeText(this, "Photo load nahi ho saki.", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val imageView = ImageView(this).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
        }

        val topBar = TextView(this).apply {
            text = file.name
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#99000000"))
            setPadding(dp(16), dp(24), dp(16), dp(10))
            maxLines = 1
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        }

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#99000000"))
            setPadding(dp(12), dp(12), dp(12), dp(24))
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
        }

        val btnBack = Button(this).apply {
            text = "Back"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedBg("#2EFFFFFF", 14f, "#44FFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginEnd = dp(6) }
            setOnClickListener {
                dialog.dismiss()
                showFolderFilesDialog(subFolder, title)
            }
        }
        val btnSave = Button(this).apply {
            text = "Save to Gallery"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = gradientBtnBg(t.primaryStart, t.primaryEnd, 14f)
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1.3f).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            }
            setOnClickListener { exportToPublicStorage(file, subFolder) }
        }
        val btnDel = Button(this).apply {
            text = "Delete"
            isAllCaps = false
            setTextColor(Color.parseColor("#FCA5A5"))
            background = roundedBg("#2EFFFFFF", 14f, "#44FCA5A5", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginStart = dp(6) }
            setOnClickListener {
                if (file.delete()) Toast.makeText(this@MainActivity, "Photo delete ho gayi!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                showFolderFilesDialog(subFolder, title)
            }
        }

        bottomRow.addView(btnBack)
        bottomRow.addView(btnSave)
        bottomRow.addView(btnDel)

        var controlsVisible = true
        imageView.setOnClickListener {
            controlsVisible = !controlsVisible
            val vis = if (controlsVisible) View.VISIBLE else View.GONE
            topBar.visibility = vis
            bottomRow.visibility = vis
        }

        root.addView(imageView)
        root.addView(topBar)
        root.addView(bottomRow)

        dialog.setContentView(root)
        dialog.show()
    }

    private fun showFullScreenMediaPlayer(file: File, subFolder: String, title: String) {
        val t = themes[currentThemeIndex]
        val isAudio = subFolder == "MP3" || file.extension.lowercase() in listOf("mp3", "m4a", "wav")
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val handler = Handler(Looper.getMainLooper())
        var isLandscape = false
        var isUserSeeking = false
        var isPlayerActive = true
        var controlsVisible = true

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        if (isAudio) {
            val audioBadge = TextView(this).apply {
                text = "🎵 Now Playing\n${file.name}"
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            }
            root.addView(audioBadge)
        }

        val videoView = VideoView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                if (isAudio) dp(1) else FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
        }
        videoView.setVideoURI(Uri.fromFile(file))
        root.addView(videoView)

        val topBar = TextView(this).apply {
            text = file.name
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#B3000000"))
            setPadding(dp(16), dp(20), dp(16), dp(10))
            maxLines = 1
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            )
        }

        val controlsPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg("#CC0B0F1A", 20f, "#33FFFFFF", 1f)
            setPadding(dp(12), dp(10), dp(12), dp(14))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            ).apply {
                setMargins(dp(6), 0, dp(6), dp(8))
            }
        }

        val seekRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val timeCurrent = TextView(this).apply {
            text = "00:00"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(0, 0, dp(8), 0)
        }

        val seekBar = SeekBar(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val timeTotal = TextView(this).apply {
            text = "00:00"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(dp(8), 0, 0, 0)
        }

        seekRow.addView(timeCurrent)
        seekRow.addView(seekBar)
        seekRow.addView(timeTotal)

        val playerBtnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(6))
        }

        val btnVolDown = Button(this).apply {
            text = "🔉-"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            background = roundedBg("#2EFFFFFF", 12f, "#3DFFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(3) }
            setOnClickListener {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0)
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val pct = if (maxVol > 0) (cur * 100) / maxVol else 0
                Toast.makeText(this@MainActivity, "Volume: $pct%", Toast.LENGTH_SHORT).show()
            }
        }

        val btnRewind = Button(this).apply {
            text = "⏪10s"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = roundedBg("#2EFFFFFF", 12f, "#3DFFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            }
            setOnClickListener {
                val target = (videoView.currentPosition - 10000).coerceAtLeast(0)
                videoView.seekTo(target)
            }
        }

        val btnPlayPause = Button(this).apply {
            text = "⏸ Pause"
            isAllCaps = false
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = gradientBtnBg(t.primaryStart, t.primaryEnd, 14f)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1.35f).apply {
                marginStart = dp(3)
                marginEnd = dp(3)
            }
            setOnClickListener {
                if (videoView.isPlaying) {
                    videoView.pause()
                    text = "▶️ Play"
                } else {
                    videoView.start()
                    text = "⏸ Pause"
                }
            }
        }

        val btnForward = Button(this).apply {
            text = "10s⏩"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = roundedBg("#2EFFFFFF", 12f, "#3DFFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            }
            setOnClickListener {
                val dur = videoView.duration
                val target = (videoView.currentPosition + 10000).coerceAtMost(dur.coerceAtLeast(0))
                videoView.seekTo(target)
            }
        }

        val btnVolUp = Button(this).apply {
            text = "🔊+"
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            background = roundedBg("#2EFFFFFF", 12f, "#3DFFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginStart = dp(3) }
            setOnClickListener {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0)
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val pct = if (maxVol > 0) (cur * 100) / maxVol else 0
                Toast.makeText(this@MainActivity, "Volume: $pct%", Toast.LENGTH_SHORT).show()
            }
        }

        playerBtnRow.addView(btnVolDown)
        playerBtnRow.addView(btnRewind)
        playerBtnRow.addView(btnPlayPause)
        playerBtnRow.addView(btnForward)
        playerBtnRow.addView(btnVolUp)

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, 0)
            gravity = Gravity.CENTER
        }

        val btnBack = Button(this).apply {
            text = "Back"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = roundedBg("#24FFFFFF", 12f, "#33FFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 0.9f).apply { marginEnd = dp(3) }
            setOnClickListener {
                isPlayerActive = false
                videoView.stopPlayback()
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                dialog.dismiss()
                showFolderFilesDialog(subFolder, title)
            }
        }

        val btnRotate = Button(this).apply {
            text = "↻ Landscape"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = roundedBg("#24FFFFFF", 12f, "#33FFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1.25f).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            }
            setOnClickListener {
                isLandscape = !isLandscape
                requestedOrientation = if (isLandscape) {
                    text = "↻ Portrait"
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    text = "↻ Landscape"
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }
        }

        val btnSave = Button(this).apply {
            text = "Save"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.WHITE)
            background = roundedBg("#24FFFFFF", 12f, "#33FFFFFF", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 0.9f).apply {
                marginStart = dp(2)
                marginEnd = dp(2)
            }
            setOnClickListener { exportToPublicStorage(file, subFolder) }
        }

        val btnDel = Button(this).apply {
            text = "Delete"
            isAllCaps = false
            textSize = 12f
            setTextColor(Color.parseColor("#FCA5A5"))
            background = roundedBg("#24FFFFFF", 12f, "#44FCA5A5", 1f)
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 0.9f).apply { marginStart = dp(3) }
            setOnClickListener {
                isPlayerActive = false
                videoView.stopPlayback()
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                if (file.delete()) Toast.makeText(this@MainActivity, "File delete ho gayi!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                showFolderFilesDialog(subFolder, title)
            }
        }

        bottomRow.addView(btnBack)
        if (!isAudio) bottomRow.addView(btnRotate)
        bottomRow.addView(btnSave)
        bottomRow.addView(btnDel)

        controlsPanel.addView(seekRow)
        controlsPanel.addView(playerBtnRow)
        controlsPanel.addView(bottomRow)

        root.addView(topBar)
        root.addView(controlsPanel)

        val updateProgress = object : Runnable {
            override fun run() {
                if (!isPlayerActive) return
                if (!isUserSeeking && videoView.duration > 0) {
                    seekBar.max = videoView.duration
                    seekBar.progress = videoView.currentPosition
                    timeCurrent.text = formatTime(videoView.currentPosition)
                    timeTotal.text = formatTime(videoView.duration)
                }
                handler.postDelayed(this, 500)
            }
        }

        val toggleControls = View.OnClickListener {
            if (!isAudio) {
                controlsVisible = !controlsVisible
                val vis = if (controlsVisible) View.VISIBLE else View.GONE
                topBar.visibility = vis
                controlsPanel.visibility = vis
            }
        }
        root.setOnClickListener(toggleControls)
        videoView.setOnClickListener(toggleControls)

        videoView.setOnPreparedListener { mp ->
            seekBar.max = mp.duration
            timeTotal.text = formatTime(mp.duration)
            videoView.start()
            btnPlayPause.text = "⏸ Pause"
            handler.post(updateProgress)
        }

        videoView.setOnCompletionListener {
            btnPlayPause.text = "▶️ Play"
            controlsVisible = true
            topBar.visibility = View.VISIBLE
            controlsPanel.visibility = View.VISIBLE
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) timeCurrent.text = formatTime(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {
                isUserSeeking = true
            }
            override fun onStopTrackingTouch(sb: SeekBar?) {
                sb?.let { videoView.seekTo(it.progress) }
                isUserSeeking = false
            }
        })

        dialog.setContentView(root)
        dialog.setOnDismissListener {
            isPlayerActive = false
            handler.removeCallbacks(updateProgress)
            videoView.stopPlayback()
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        dialog.show()
    }

    private fun applyTheme(index: Int) {
        currentThemeIndex = index
        val t = themes[index]
        scrollView.background = gradientBg(t.bgStart, t.bgEnd)
        titleText.setTextColor(Color.parseColor(t.titleText))
        proBadge.background = gradientBtnBg(t.primaryStart, t.primaryEnd, 8f, "#44FFFFFF")
        subtitleText.setTextColor(Color.parseColor(t.subText))
        sitesLabel.setTextColor(Color.parseColor(t.labelText))

        btnSettings.background = roundedBg(t.neutralBtn, 14f, t.cardStroke, 1f)
        btnSettings.setTextColor(Color.parseColor(t.neutralBtnText))

        inputCard.background = roundedBg(t.card, 22f, t.cardStroke, 1.1f)
        linkLabel.setTextColor(Color.parseColor(t.labelText))
        urlInput.background = roundedBg(t.inputBg, 14f, t.inputStroke, 1f)
        urlInput.setTextColor(Color.parseColor(t.titleText))
        urlInput.setHintTextColor(Color.parseColor(t.hintText))

        btnPaste.background = roundedBg(t.neutralBtn, 12f, t.cardStroke, 1f)
        btnPaste.setTextColor(Color.parseColor(t.neutralBtnText))
        btnClear.background = roundedBg(t.neutralBtn, 12f, t.cardStroke, 1f)
        btnClear.setTextColor(Color.parseColor(t.dangerText))

        qualityCard.background = roundedBg(t.card, 22f, t.cardStroke, 1.1f)
        videoLabel.setTextColor(Color.parseColor(t.labelText))
        audioLabel.setTextColor(Color.parseColor(t.labelText))
        videoQualitySpinner.background = roundedBg(t.spinnerBg, 14f, t.inputStroke, 1f)
        audioQualitySpinner.background = roundedBg(t.spinnerBg, 14f, t.inputStroke, 1f)

        btnVideo.background = gradientBtnBg(t.primaryStart, t.primaryEnd, 16f)
        btnAudio.background = gradientBtnBg(t.secondaryStart, t.secondaryEnd, 16f)
        btnPhoto.background = roundedBg(t.neutralBtn, 16f, t.cardStroke, 1.1f)
        btnPhoto.setTextColor(Color.parseColor(t.neutralBtnText))
        btnStories.background = gradientBtnBg("#C13584", "#1877F2", 16f)
        btnPauseResume.background = roundedBg(t.neutralBtn, 14f, t.cardStroke, 1f)
        btnPauseResume.setTextColor(Color.parseColor(t.neutralBtnText))

        statusCard.background = roundedBg(t.card, 18f, t.cardStroke, 1f)
        statusText.setTextColor(Color.parseColor(t.titleText))
    }

    private fun showThemePickerDialog() {
        val names = themes.map { it.name }.toTypedArray()
        val dialog = AlertDialog.Builder(this)
            .setTitle("Theme Color chunein")
            .setItems(names) { _, which ->
                getPrefs().edit().putInt("theme_index", which).apply()
                applyTheme(which)
                Toast.makeText(this, "Theme: ${themes[which].name}", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun pasteFromClipboard() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).text?.toString()?.trim().orEmpty()
            if (text.isNotEmpty()) {
                urlInput.setText(text)
                Toast.makeText(this, "Link paste ho gaya!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Clipboard khali hai", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { sharedText ->
                urlInput.setText(sharedText)
                showFormatChoiceDialog()
            }
        }
    }

    private fun showFormatChoiceDialog() {
        val shared = urlInput.text.toString().lowercase()
        if (shared.contains("/stories/")) {
            startStoriesDownload()
            return
        }
        val options = arrayOf(
            "Video(s) (MP4)",
            "Audio(s) (MP3)",
            "Photos (Single / Multi-Post)",
            "Stories / Highlights (IG / FB)"
        )
        val dialog = AlertDialog.Builder(this)
            .setTitle("Kya download karna hai?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showVideoQualityDialog()
                    1 -> showAudioQualityDialog()
                    2 -> startCommunityPostDownload()
                    else -> startStoriesDownload()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun showVideoQualityDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("Video Quality chunein")
            .setItems(videoQualities) { _, which ->
                videoQualitySpinner.setSelection(which)
                startMultiAwareDownload(isAudio = false, overrideQuality = videoQualities[which])
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun showAudioQualityDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle("MP3 Quality chunein")
            .setItems(audioQualities) { _, which ->
                audioQualitySpinner.setSelection(which)
                startMultiAwareDownload(isAudio = true, overrideQuality = audioQualities[which])
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun updateYtDlp() {
        statusText.text = "yt-dlp update ho raha hai, wait karein..."
        progressBar.progress = 0
        thread {
            try {
                YoutubeDL.getInstance().updateYoutubeDL(this)
                getPrefs().edit().putLong("last_ytdlp_update", System.currentTimeMillis()).apply()
                runOnUiThread {
                    statusText.text = "Update complete! Ab koi bhi video, MP3, photo ya story download karein."
                    Toast.makeText(this, "Engine Updated!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "Update error: ${e.message}"
                }
            }
        }
    }

    // Stories / Highlights Multi-Downloader (Instagram + Facebook + Cookie Support)
    private fun startStoriesDownload() {
        val rawInput = urlInput.text.toString().trim()
        val links = extractLinksFromText(rawInput)
        if (links.isEmpty()) {
            Toast.makeText(this, "Pehle kisi Story ya Highlight ka link paste karein!", Toast.LENGTH_SHORT).show()
            return
        }

        val storyUrl = links.first()
        statusText.text = "Stories scan ho rahi hain (with login cookies)..."
        progressBar.progress = 15

        thread {
            val foundStories = mutableListOf<MediaItem>()
            try {
                val probe = YoutubeDLRequest(storyUrl)
                attachCookiesIfAvailable(probe, storyUrl)
                probe.addOption("--flat-playlist")
                probe.addOption("--dump-json")
                probe.addOption("--playlist-end", "40")

                val response = YoutubeDL.getInstance().execute(probe)
                val outLines = response.out?.lines().orEmpty().filter { it.trim().startsWith("{") }

                outLines.forEachIndexed { idx, line ->
                    try {
                        val obj = JSONObject(line)
                        val title = obj.optString("title", "Story ${idx + 1}")
                        val itemUrl = obj.optString("webpage_url").ifEmpty {
                            obj.optString("url").let { u ->
                                if (u.startsWith("http")) u else storyUrl
                            }
                        }
                        foundStories.add(MediaItem("⚡ Story ${idx + 1}: ${title.take(35)}", itemUrl))
                    } catch (_: Exception) {
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.progress = 0
                    statusText.text = "Stories fetch nahi hui. Settings -> Social Accounts Login se login karke try karein! (${e.message})"
                }
                return@thread
            }

            when {
                foundStories.isEmpty() -> {
                    runOnUiThread {
                        progressBar.progress = 0
                        statusText.text = "Koi story nahi mili. Settings -> Social Accounts Login mein jaakar IG/FB login karein."
                    }
                }
                foundStories.size == 1 -> {
                    downloadBatchUrls(listOf(foundStories.first().url), isAudio = false, overrideQuality = "Best Available")
                }
                else -> {
                    runOnUiThread {
                        progressBar.progress = 0
                        statusText.text = "${foundStories.size} Stories mili! Jo download karni hain unhe tick karein."
                        showMultiMediaSelectionDialog(foundStories, isAudio = false, quality = "Best Available")
                    }
                }
            }
        }
    }

    // Multi-Photo Post Extractor (YT / IG / FB / X / Threads / Reddit + Login Cookie Support)
    private fun startCommunityPostDownload() {
        val rawInput = urlInput.text.toString().trim()
        val links = extractLinksFromText(rawInput)
        if (links.isEmpty()) {
            Toast.makeText(this, "Pehle kisi bhi post ya photo ka link paste karein!", Toast.LENGTH_SHORT).show()
            return
        }
        statusText.text = "Post se saari photos dhoondh raha hai..."
        progressBar.progress = 20

        thread {
            try {
                val foundUrls = LinkedHashSet<String>()

                links.forEach { url ->
                    val directImage = url.lowercase().let {
                        it.contains(".jpg") || it.contains(".jpeg") || it.contains(".png") || it.contains(".webp")
                    }

                    if (directImage) {
                        foundUrls.add(url)
                    } else {
                        try {
                            val conn = URL(url).openConnection() as HttpURLConnection
                            conn.setRequestProperty(
                                "User-Agent",
                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                            )
                            getCookieHeaderForUrl(url)?.let { cookieHeader ->
                                conn.setRequestProperty("Cookie", cookieHeader)
                            }
                            conn.instanceFollowRedirects = true
                            conn.connectTimeout = 15000
                            conn.readTimeout = 15000
                            val html = conn.inputStream.bufferedReader().use { it.readText() }

                            val metaRegex = Regex("""(?:property="og:image"|name="twitter:image")\s+content="([^"]+)"""")
                            metaRegex.findAll(html).forEach { m ->
                                foundUrls.add(m.groupValues[1].replace("&amp;", "&"))
                            }

                            val ytImgRegex = Regex("""https://yt3\.ggpht\.com/[^\s"'\\<>]+""")
                            ytImgRegex.findAll(html).forEach { m ->
                                val raw = m.value.replace("\\u003d", "=").replace("\\u0026", "&")
                                if (!raw.contains("s48-") && !raw.contains("s88-") && !raw.contains("s176-") && !raw.contains("s68-")) {
                                    foundUrls.add(raw)
                                }
                            }

                            val generalImgRegex = Regex("""https?://[^\s"'\\<>]+\.(?:jpg|jpeg|png|webp)(?:\?[^\s"'\\<>]*)?""", RegexOption.IGNORE_CASE)
                            generalImgRegex.findAll(html).forEach { m ->
                                val clean = m.value.replace("\\u0026", "&").replace("&amp;", "&")
                                if (!clean.contains("avatar") && !clean.contains("icon") && !clean.contains("logo") && !clean.contains("thumb")) {
                                    foundUrls.add(clean)
                                }
                            }
                        } catch (_: Exception) {
                        }
                    }
                }

                val uniqueList = foundUrls.take(30).toList()

                if (uniqueList.isEmpty()) {
                    runOnUiThread {
                        progressBar.progress = 0
                        statusText.text = "Is link mein photo nahi mili. Private post ke liye Settings -> Social Accounts Login se login karein."
                    }
                    return@thread
                }

                if (uniqueList.size == 1) {
                    downloadSelectedImages(uniqueList)
                } else {
                    runOnUiThread {
                        progressBar.progress = 0
                        statusText.text = "${uniqueList.size} photos mili! Jo download karni hain unhe select karein."
                        showMultiPhotoSelectionDialog(uniqueList)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.progress = 0
                    statusText.text = "Error: ${e.message}"
                }
            }
        }
    }

    private fun showMultiPhotoSelectionDialog(imageUrls: List<String>) {
        val labels = imageUrls.mapIndexed { index, _ -> "🖼️ Photo ${index + 1}" }.toTypedArray()
        val checkedItems = BooleanArray(imageUrls.size) { true }

        val dialog = AlertDialog.Builder(this)
            .setTitle("${imageUrls.size} Photos mili — Select karein")
            .setMultiChoiceItems(labels, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Download Selected") { _, _ ->
                val selected = imageUrls.filterIndexed { index, _ -> checkedItems[index] }
                if (selected.isEmpty()) {
                    Toast.makeText(this, "Kam se kam 1 photo tick karein!", Toast.LENGTH_SHORT).show()
                } else {
                    downloadSelectedImages(selected)
                }
            }
            .setNeutralButton("Download All") { _, _ ->
                downloadSelectedImages(imageUrls)
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun downloadSelectedImages(urls: List<String>) {
        val downloadDir = getVaultFolder("Photos")
        val total = urls.size
        var successCount = 0

        runOnUiThread {
            progressBar.progress = 0
            statusText.text = "$total photo download shuru ho rahi hain..."
        }

        thread {
            urls.forEachIndexed { index, imageUrl ->
                try {
                    val imgConn = URL(imageUrl).openConnection() as HttpURLConnection
                    imgConn.setRequestProperty("User-Agent", "Mozilla/5.0")
                    getCookieHeaderForUrl(imageUrl)?.let { cookieHeader ->
                        imgConn.setRequestProperty("Cookie", cookieHeader)
                    }
                    imgConn.instanceFollowRedirects = true
                    imgConn.connectTimeout = 15000
                    imgConn.readTimeout = 15000

                    val ext = when {
                        imageUrl.contains(".png", ignoreCase = true) -> "png"
                        imageUrl.contains(".webp", ignoreCase = true) -> "webp"
                        else -> "jpg"
                    }
                    val outFile = File(downloadDir, "Photo_${System.currentTimeMillis()}_${index + 1}.$ext")

                    imgConn.inputStream.use { input ->
                        outFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    successCount++
                } catch (_: Exception) {
                }

                val pct = ((index + 1) * 100) / total
                runOnUiThread {
                    progressBar.progress = pct
                    statusText.text = "Downloading photos... (${index + 1}/$total)"
                }
            }

            runOnUiThread {
                progressBar.progress = 100
                statusText.text = "Done! $successCount/$total photos saved. Settings -> My Private Vault -> Photos mein dekhein."
                Toast.makeText(this, "$successCount Photos Private Vault mein save ho gayin!", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startMultiAwareDownload(isAudio: Boolean, overrideQuality: String? = null) {
        val rawInput = urlInput.text.toString().trim()
        val links = extractLinksFromText(rawInput)
        if (links.isEmpty()) {
            Toast.makeText(this, "Pehle link daalein!", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedQuality = overrideQuality ?: if (isAudio) {
            audioQualitySpinner.selectedItem.toString()
        } else {
            videoQualitySpinner.selectedItem.toString()
        }

        if (links.size > 1) {
            val items = links.mapIndexed { idx, link ->
                MediaItem("🎬 Link ${idx + 1}: ${link.take(42)}...", link)
            }
            showMultiMediaSelectionDialog(items, isAudio, selectedQuality)
            return
        }

        val singleUrl = links.first()
        statusText.text = "Checking link (single ya multiple videos)..."
        progressBar.progress = 10

        thread {
            val detectedItems = mutableListOf<MediaItem>()
            try {
                val probeRequest = YoutubeDLRequest(singleUrl)
                attachCookiesIfAvailable(probeRequest, singleUrl)
                probeRequest.addOption("--flat-playlist")
                probeRequest.addOption("--dump-json")
                probeRequest.addOption("--playlist-end", "30")

                val response = YoutubeDL.getInstance().execute(probeRequest)
                val outLines = response.out?.lines().orEmpty().filter { it.trim().startsWith("{") }

                outLines.forEachIndexed { idx, line ->
                    try {
                        val obj = JSONObject(line)
                        val title = obj.optString("title", "Video ${idx + 1}")
                        val itemUrl = obj.optString("webpage_url").ifEmpty {
                            obj.optString("url").let { u ->
                                if (u.startsWith("http")) u else singleUrl
                            }
                        }
                        detectedItems.add(MediaItem(title, itemUrl))
                    } catch (_: Exception) {
                    }
                }
            } catch (_: Exception) {
            }

            if (detectedItems.size > 1) {
                runOnUiThread {
                    progressBar.progress = 0
                    statusText.text = "${detectedItems.size} items mile! Jo download karne hain unhe tick karein."
                    showMultiMediaSelectionDialog(detectedItems, isAudio, selectedQuality)
                }
            } else {
                downloadBatchUrls(listOf(singleUrl), isAudio, selectedQuality)
            }
        }
    }

    private fun showMultiMediaSelectionDialog(items: List<MediaItem>, isAudio: Boolean, quality: String) {
        val typeLabel = if (isAudio) "MP3" else "MP4"
        val labels = items.mapIndexed { idx, item -> "${idx + 1}. ${item.title}" }.toTypedArray()
        val checkedItems = BooleanArray(items.size) { true }

        val dialog = AlertDialog.Builder(this)
            .setTitle("${items.size} $typeLabel mile — Select karein")
            .setMultiChoiceItems(labels, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Download Selected") { _, _ ->
                val selectedUrls = items.filterIndexed { idx, _ -> checkedItems[idx] }.map { it.url }
                if (selectedUrls.isEmpty()) {
                    Toast.makeText(this, "Kam se kam 1 item tick karein!", Toast.LENGTH_SHORT).show()
                } else {
                    downloadBatchUrls(selectedUrls, isAudio, quality)
                }
            }
            .setNeutralButton("Download All") { _, _ ->
                downloadBatchUrls(items.map { it.url }, isAudio, quality)
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun downloadBatchUrls(urls: List<String>, isAudio: Boolean, overrideQuality: String? = null) {
        val selectedQuality = overrideQuality ?: if (isAudio) {
            audioQualitySpinner.selectedItem.toString()
        } else {
            videoQualitySpinner.selectedItem.toString()
        }

        val typeLabel = if (isAudio) "MP3" else "MP4"
        val downloadDir = if (isAudio) getVaultFolder("MP3") else getVaultFolder("Videos")
        val total = urls.size

        runOnUiThread {
            statusText.text = "Download shuru ho raha hai (1/$total • $typeLabel - $selectedQuality)..."
            progressBar.progress = 0
            isPaused = false
            lastDownloadIsAudio = isAudio
            lastDownloadQuality = selectedQuality
            lastBatchUrls = urls
            btnPauseResume.isEnabled = true
            btnPauseResume.text = "⏸ Pause / Stop"
        }

        thread {
            var completedCount = 0
            urls.forEachIndexed { idx, url ->
                if (isPaused) return@forEachIndexed
                try {
                    val request = YoutubeDLRequest(url)
                    attachCookiesIfAvailable(request, url)
                    request.addOption("-o", "${downloadDir.absolutePath}/%(title)s.%(ext)s")
                    // Max Speed Boost for 5G / Large Files
                    request.addOption("--concurrent-fragments", "16")
                    request.addOption("--http-chunk-size", "10M")
                    request.addOption("--buffer-size", "16K")
                    request.addOption("--retries", "10")
                    request.addOption("--no-playlist")

                    if (isAudio) {
                        val bitrate = when (selectedQuality) {
                            "64k (Small)" -> "64K"
                            "128k (Standard)" -> "128K"
                            "192k (Good)" -> "192K"
                            else -> "320K"
                        }
                        request.addOption("-x")
                        request.addOption("--audio-format", "mp3")
                        request.addOption("--audio-quality", bitrate)
                    } else {
                        val format = when (selectedQuality) {
                            "360p" -> "bestvideo[height<=360][ext=mp4]+bestaudio[ext=m4a]/best[height<=360]/best"
                            "480p" -> "bestvideo[height<=480][ext=mp4]+bestaudio[ext=m4a]/best[height<=480]/best"
                            "720p" -> "bestvideo[height<=720][ext=mp4]+bestaudio[ext=m4a]/best[height<=720]/best"
                            "1080p" -> "bestvideo[height<=1080][ext=mp4]+bestaudio[ext=m4a]/best[height<=1080]/best"
                            "4K (2160p)" -> "bestvideo[height<=2160]+bestaudio/best[height<=2160]/best"
                            else -> "bestvideo+bestaudio/best"
                        }
                        request.addOption("-f", format)
                        request.addOption("--merge-output-format", "mp4")
                    }

                    YoutubeDL.getInstance().execute(request, currentProcessId) { progress, _, _ ->
                        val pct = progress.toInt().coerceIn(0, 100)
                        runOnUiThread {
                            progressBar.progress = pct
                            statusText.text = "Downloading (${idx + 1}/$total • $typeLabel - $selectedQuality)... $pct%"
                        }
                    }
                    completedCount++
                } catch (e: Exception) {
                    runOnUiThread {
                        if (!isPaused) {
                            statusText.text = "Error (${idx + 1}/$total): ${e.message}"
                        }
                    }
                }
            }

            if (!isPaused) {
                runOnUiThread {
                    progressBar.progress = 100
                    val folderName = if (isAudio) "MP3 / Audio" else "Videos"
                    statusText.text = "Done! $completedCount/$total saved. Settings -> My Private Vault -> $folderName mein play karein."
                    Toast.makeText(this, "$completedCount/$total files Private Vault mein save ho gayin!", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
