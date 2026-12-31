package com.example.mediagrab

import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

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
        val primaryBtn: String,
        val secondaryBtn: String,
        val neutralBtn: String,
        val neutralBtnText: String,
        val dangerText: String,
        val spinnerBg: String,
        val hintText: String
    )

    private val themes = listOf(
        AppTheme(
            name = "Glass Midnight (Light Glass)",
            bgStart = "#0F172A", bgEnd = "#1E1B4B",
            card = "#40FFFFFF", cardStroke = "#55FFFFFF",
            inputBg = "#330F172A", inputStroke = "#44FFFFFF",
            titleText = "#FFFFFF", subText = "#E2E8F0", labelText = "#DDD6FE",
            primaryBtn = "#7C3AED", secondaryBtn = "#0284C7",
            neutralBtn = "#33FFFFFF", neutralBtnText = "#FFFFFF",
            dangerText = "#FCA5A5", spinnerBg = "#330F172A", hintText = "#CBD5E1"
        ),
        AppTheme(
            name = "Midnight Purple",
            bgStart = "#0F0F1A", bgEnd = "#0F0F1A",
            card = "#1A1A2E", cardStroke = "#2D2D4E",
            inputBg = "#121224", inputStroke = "#2D2D4E",
            titleText = "#FFFFFF", subText = "#A0A3BD", labelText = "#C4B5FD",
            primaryBtn = "#6C5CE7", secondaryBtn = "#0984E3",
            neutralBtn = "#262645", neutralBtnText = "#E0E0FF",
            dangerText = "#FF6B6B", spinnerBg = "#252542", hintText = "#6E7191"
        ),
        AppTheme(
            name = "YouTube Red",
            bgStart = "#0F0F0F", bgEnd = "#1A0505",
            card = "#26FFFFFF", cardStroke = "#38FFFFFF",
            inputBg = "#33000000", inputStroke = "#30FFFFFF",
            titleText = "#FFFFFF", subText = "#E5E5E5", labelText = "#FF8A8A",
            primaryBtn = "#E50914", secondaryBtn = "#B91C1C",
            neutralBtn = "#2C2C2C", neutralBtnText = "#FFFFFF",
            dangerText = "#FF6B6B", spinnerBg = "#33000000", hintText = "#AAAAAA"
        ),
        AppTheme(
            name = "Ocean Cyan",
            bgStart = "#07111E", bgEnd = "#0C2D48",
            card = "#26FFFFFF", cardStroke = "#3D38BDF8",
            inputBg = "#3307111E", inputStroke = "#3338BDF8",
            titleText = "#F0F9FF", subText = "#BAE6FD", labelText = "#7DD3FC",
            primaryBtn = "#0284C7", secondaryBtn = "#0891B2",
            neutralBtn = "#2638BDF8", neutralBtnText = "#E0F2FE",
            dangerText = "#FB7185", spinnerBg = "#3307111E", hintText = "#93C5FD"
        ),
        AppTheme(
            name = "Emerald Green",
            bgStart = "#071610", bgEnd = "#064E3B",
            card = "#24FFFFFF", cardStroke = "#3834D399",
            inputBg = "#33071610", inputStroke = "#3334D399",
            titleText = "#ECFDF5", subText = "#A7F3D0", labelText = "#6EE7B7",
            primaryBtn = "#059669", secondaryBtn = "#0D9488",
            neutralBtn = "#2634D399", neutralBtnText = "#ECFDF5",
            dangerText = "#FCA5A5", spinnerBg = "#33071610", hintText = "#6EE7B7"
        ),
        AppTheme(
            name = "Clean Light",
            bgStart = "#EEF2FF", bgEnd = "#F8FAFC",
            card = "#CCFFFFFF", cardStroke = "#CBD5E1",
            inputBg = "#F1F5F9", inputStroke = "#CBD5E1",
            titleText = "#0F172A", subText = "#475569", labelText = "#4338CA",
            primaryBtn = "#4F46E5", secondaryBtn = "#0284C7",
            neutralBtn = "#E2E8F0", neutralBtnText = "#1E293B",
            dangerText = "#DC2626", spinnerBg = "#E2E8F0", hintText = "#64748B"
        ),
        AppTheme(
            name = "Pure Black (AMOLED)",
            bgStart = "#000000", bgEnd = "#000000",
            card = "#000000", cardStroke = "#222222",
            inputBg = "#0A0A0A", inputStroke = "#333333",
            titleText = "#FFFFFF", subText = "#AAAAAA", labelText = "#BBBBBB",
            primaryBtn = "#222222", secondaryBtn = "#1A1A1A",
            neutralBtn = "#111111", neutralBtnText = "#FFFFFF",
            dangerText = "#FF5555", spinnerBg = "#111111", hintText = "#666666"
        )
    )

    private var currentThemeIndex = 0

    private lateinit var scrollView: ScrollView
    private lateinit var titleText: TextView
    private lateinit var subtitleText: TextView
    private lateinit var sitesLabel: TextView
    private lateinit var inputCard: LinearLayout
    private lateinit var linkLabel: TextView
    private lateinit var urlInput: EditText
    private lateinit var btnPaste: Button
    private lateinit var btnClear: Button
    private lateinit var btnTheme: Button
    private lateinit var qualityCard: LinearLayout
    private lateinit var videoLabel: TextView
    private lateinit var audioLabel: TextView
    private lateinit var videoQualitySpinner: Spinner
    private lateinit var audioQualitySpinner: Spinner
    private lateinit var btnVideo: Button
    private lateinit var btnAudio: Button
    private lateinit var btnPhoto: Button
    private lateinit var btnDownloads: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnPauseResume: Button
    private val currentProcessId = "mediagrab_download"
    private var isPaused = false
    private var lastDownloadIsAudio = false
    private var lastDownloadQuality: String? = null

    private lateinit var statusCard: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView

    private val videoQualities = arrayOf("360p", "480p", "720p", "1080p", "4K (2160p)", "Best Available")
    private val audioQualities = arrayOf("64k (Small)", "128k (Standard)", "192k (Good)", "320k (Best)")

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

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

    private fun gradientBg(startHex: String, endHex: String): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor(startHex), Color.parseColor(endHex))
        )
    }

    private fun applyGlassDialog(dialog: AlertDialog) {
        val t = themes[currentThemeIndex]
        dialog.window?.setBackgroundDrawable(roundedBg(t.card, 20f, t.cardStroke, 1.2f))
    }

    private fun makeSiteBadge(name: String, bgHex: String): TextView {
        return TextView(this).apply {
            text = name
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = roundedBg(bgHex, 20f, "#44FFFFFF", 1f)
            setPadding(dp(12), dp(6), dp(12), dp(6))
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

        // Top Row (Title + Theme Switcher Button)
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        titleText = TextView(this).apply {
            text = "MediaGrab"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        btnTheme = Button(this).apply {
            text = "🎨 Theme"
            isAllCaps = false
            textSize = 13f
            setPadding(dp(14), dp(4), dp(14), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(38)
            )
            setOnClickListener { showThemePickerDialog() }
        }

        topRow.addView(titleText)
        topRow.addView(btnTheme)

        subtitleText = TextView(this).apply {
            text = "All-in-One Video, MP3 & Photo Downloader"
            textSize = 13f
            setPadding(0, dp(4), 0, dp(12))
        }

        // Supported Sites Badges (Horizontal Scroll)
        sitesLabel = TextView(this).apply {
            text = "Supported Platforms:"
            textSize = 12f
            setPadding(0, 0, 0, dp(6))
        }

        val sitesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(16)
            }
        }

        val sitesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(makeSiteBadge("YouTube", "#FF0000"))
            addView(makeSiteBadge("Instagram", "#E1306C"))
            addView(makeSiteBadge("Reddit", "#FF4500"))
            addView(makeSiteBadge("Twitter / X", "#1DA1F2"))
            addView(makeSiteBadge("Facebook", "#1877F2"))
            addView(makeSiteBadge("Pinterest", "#E60023"))
            addView(makeSiteBadge("+1000 Sites", "#6C5CE7"))
        }
        sitesScroll.addView(sitesRow)

        // Input Card
        inputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        linkLabel = TextView(this).apply {
            text = "Media Link"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(8))
        }

        urlInput = EditText(this).apply {
            hint = "YouTube, Insta, Reddit, X, Photo link paste karein"
            textSize = 14f
            setPadding(dp(14), dp(12), dp(14), dp(12))
            maxLines = 3
        }

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), 0, 0)
        }

        btnPaste = Button(this).apply {
            text = "Paste"
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                marginEnd = dp(8)
            }
            setOnClickListener { pasteFromClipboard() }
        }

        btnClear = Button(this).apply {
            text = "Clear"
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                marginStart = dp(8)
            }
            setOnClickListener { urlInput.text.clear() }
        }

        actionRow.addView(btnPaste)
        actionRow.addView(btnClear)
        inputCard.addView(linkLabel)
        inputCard.addView(urlInput)
        inputCard.addView(actionRow)

        // Quality Card
        qualityCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
        }

        videoLabel = TextView(this).apply {
            text = "Video Quality (MP4)"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        }

        videoQualitySpinner = Spinner(this).apply {
            setPadding(dp(8), dp(4), dp(8), dp(4))
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                videoQualities
            )
            setSelection(2)
        }

        audioLabel = TextView(this).apply {
            text = "Audio Quality (MP3)"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(14), 0, dp(6))
        }

        audioQualitySpinner = Spinner(this).apply {
            setPadding(dp(8), dp(4), dp(8), dp(4))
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

        // Download Buttons
        btnVideo = Button(this).apply {
            text = "Download Video (MP4)"
            isAllCaps = false
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                topMargin = dp(18)
            }
            setOnClickListener { startDownload(isAudio = false) }
        }

        btnAudio = Button(this).apply {
            text = "Download Audio (MP3)"
            isAllCaps = false
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { startDownload(isAudio = true) }
        }

        // Photo Download Button (NEW)
        btnPhoto = Button(this).apply {
            text = "🖼️ Download Photo (Post / Image)"
            isAllCaps = false
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { startCommunityPostDownload() }
        }

        // Open Downloads Button
        btnDownloads = Button(this).apply {
            text = "📂 My Downloads (Videos, MP3 & Photos)"
            isAllCaps = false
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { showDownloadsDialog() }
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
                topMargin = dp(10)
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
                    startDownload(isAudio = lastDownloadIsAudio, overrideQuality = lastDownloadQuality)
                }
            }
        }

        btnUpdate = Button(this).apply {
            text = "Update Engine (yt-dlp)"
            isAllCaps = false
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener { updateYtDlp() }
        }

        // Status Card
        statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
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
                dp(12)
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

        // Add all to root
        root.addView(topRow)
        root.addView(subtitleText)
        root.addView(sitesLabel)
        root.addView(sitesScroll)
        root.addView(inputCard)
        root.addView(qualityCard)
        root.addView(btnVideo)
        root.addView(btnAudio)
        root.addView(btnPhoto)
        root.addView(btnDownloads)
        root.addView(btnPauseResume)
        root.addView(btnUpdate)
        root.addView(statusCard)

        val devCredit = TextView(this).apply {
            text = "Developed by Nitin Teotia"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(16), 0, dp(12))
        }
        root.addView(devCredit)

        scrollView.addView(root)
        setContentView(scrollView)

        val prefs = getSharedPreferences("mediagrab_prefs", Context.MODE_PRIVATE)
        val savedIndex = prefs.getInt("theme_index", 0).coerceIn(0, themes.lastIndex)
        applyTheme(savedIndex)

        thread {
            try {
                YoutubeDL.getInstance().init(this)
                FFmpeg.getInstance().init(this)
                runOnUiThread {
                    statusText.text = "Ready! Pehli baar 'Update Engine (yt-dlp)' zaroor dabayein."
                }
            } catch (e: Exception) {
                runOnUiThread { statusText.text = "Init error: ${e.message}" }
            }
        }

        handleShareIntent(intent)
    }

    private fun showDownloadsDialog() {
        val downloadDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "MediaGrab"
        )
        if (!downloadDir.exists()) downloadDir.mkdirs()

        val files = downloadDir.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() }.orEmpty()
        if (files.isEmpty()) {
            val dialog = AlertDialog.Builder(this)
                .setTitle("My Downloads")
                .setMessage("Abhi koi file download nahi hui hai.\nFolder: Download/MediaGrab")
                .setPositiveButton("OK", null)
                .create()
            dialog.show()
            applyGlassDialog(dialog)
            return
        }

        val fileNames = files.map { it.name }.toTypedArray()
        val dialog = AlertDialog.Builder(this)
            .setTitle("Downloaded Files (${files.size})")
            .setItems(fileNames) { _, which ->
                openDownloadedFile(files[which])
            }
            .setNegativeButton("Close", null)
            .create()
        dialog.show()
        applyGlassDialog(dialog)
    }

    private fun openDownloadedFile(file: File) {
        try {
            val uri = Uri.fromFile(file)
            val mimeType = when (file.extension.lowercase()) {
                "mp4", "mkv", "webm" -> "video/*"
                "mp3", "m4a", "wav" -> "audio/*"
                "jpg", "jpeg", "png", "webp" -> "image/*"
                else -> "*/*"
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "File Manager -> Download/MediaGrab se kholein: ${file.name}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun applyTheme(index: Int) {
        currentThemeIndex = index
        val t = themes[index]
        scrollView.background = gradientBg(t.bgStart, t.bgEnd)
        titleText.setTextColor(Color.parseColor(t.titleText))
        subtitleText.setTextColor(Color.parseColor(t.subText))
        sitesLabel.setTextColor(Color.parseColor(t.labelText))

        btnTheme.background = roundedBg(t.neutralBtn, 12f, t.cardStroke, 1f)
        btnTheme.setTextColor(Color.parseColor(t.neutralBtnText))

        inputCard.background = roundedBg(t.card, 18f, t.cardStroke, 1f)
        linkLabel.setTextColor(Color.parseColor(t.labelText))
        urlInput.background = roundedBg(t.inputBg, 12f, t.inputStroke, 1f)
        urlInput.setTextColor(Color.parseColor(t.titleText))
        urlInput.setHintTextColor(Color.parseColor(t.hintText))

        btnPaste.background = roundedBg(t.neutralBtn, 10f, t.cardStroke, 1f)
        btnPaste.setTextColor(Color.parseColor(t.neutralBtnText))
        btnClear.background = roundedBg(t.neutralBtn, 10f, t.cardStroke, 1f)
        btnClear.setTextColor(Color.parseColor(t.dangerText))

        qualityCard.background = roundedBg(t.card, 18f, t.cardStroke, 1f)
        videoLabel.setTextColor(Color.parseColor(t.labelText))
        audioLabel.setTextColor(Color.parseColor(t.labelText))
        videoQualitySpinner.background = roundedBg(t.spinnerBg, 10f, t.inputStroke, 1f)
        audioQualitySpinner.background = roundedBg(t.spinnerBg, 10f, t.inputStroke, 1f)

        btnVideo.background = roundedBg(t.primaryBtn, 14f, "#33FFFFFF", 1f)
        btnAudio.background = roundedBg(t.secondaryBtn, 14f, "#33FFFFFF", 1f)
        btnPhoto.background = roundedBg(t.neutralBtn, 14f, t.cardStroke, 1f)
        btnPhoto.setTextColor(Color.parseColor(t.neutralBtnText))
        btnDownloads.background = roundedBg(t.neutralBtn, 14f, t.cardStroke, 1f)
        btnDownloads.setTextColor(Color.parseColor(t.neutralBtnText))
        btnPauseResume.background = roundedBg(t.neutralBtn, 14f, t.cardStroke, 1f)
        btnPauseResume.setTextColor(Color.parseColor(t.neutralBtnText))

        btnUpdate.background = roundedBg(t.neutralBtn, 14f, t.cardStroke, 1f)
        btnUpdate.setTextColor(Color.parseColor(t.neutralBtnText))

        statusCard.background = roundedBg(t.card, 16f, t.cardStroke, 1f)
        statusText.setTextColor(Color.parseColor(t.titleText))
    }

    private fun showThemePickerDialog() {
        val names = themes.map { it.name }.toTypedArray()
        val dialog = AlertDialog.Builder(this)
            .setTitle("Theme Color chunein")
            .setItems(names) { _, which ->
                getSharedPreferences("mediagrab_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("theme_index", which)
                    .apply()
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
        val options = arrayOf("Video (MP4)", "Audio (MP3)", "Photo (JPG/PNG)")
        val dialog = AlertDialog.Builder(this)
            .setTitle("Kya download karna hai?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showVideoQualityDialog()
                    1 -> showAudioQualityDialog()
                    else -> startCommunityPostDownload()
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
                startDownload(isAudio = false, overrideQuality = videoQualities[which])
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
                startDownload(isAudio = true, overrideQuality = audioQualities[which])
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
                runOnUiThread {
                    statusText.text = "Update complete! Ab koi bhi video, MP3 ya photo download karein."
                    Toast.makeText(this, "Engine Updated!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "Update error: ${e.message}"
                }
            }
        }
    }

    private fun startCommunityPostDownload() {
        val url = urlInput.text.toString().trim()
        if (url.isEmpty()) {
            Toast.makeText(this, "Pehle kisi bhi post ya photo ka link paste karein!", Toast.LENGTH_SHORT).show()
            return
        }
        statusText.text = "Photo dhoondh raha hai..."
        progressBar.progress = 20

        val downloadDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "MediaGrab"
        )
        if (!downloadDir.exists()) downloadDir.mkdirs()

        thread {
            try {
                val directImage = url.lowercase().let {
                    it.contains(".jpg") || it.contains(".jpeg") || it.contains(".png") || it.contains(".webp")
                }

                val imageUrl: String? = if (directImage) {
                    url
                } else {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                    )
                    conn.instanceFollowRedirects = true
                    conn.connectTimeout = 15000
                    conn.readTimeout = 15000
                    val html = conn.inputStream.bufferedReader().use { it.readText() }

                    val ogRegex = Regex("""(?:property="og:image"|name="twitter:image")\s+content="([^"]+)"""")
                    val match = ogRegex.find(html)
                    match?.groupValues?.get(1)?.replace("&amp;", "&")
                }

                if (imageUrl.isNullOrEmpty()) {
                    runOnUiThread {
                        progressBar.progress = 0
                        statusText.text = "Is link mein koi public photo nahi mili. (Private/login posts supported nahi hain.)"
                    }
                    return@thread
                }

                runOnUiThread {
                    progressBar.progress = 60
                    statusText.text = "Photo mil gayi! Download ho rahi hai..."
                }

                val imgConn = URL(imageUrl).openConnection() as HttpURLConnection
                imgConn.setRequestProperty("User-Agent", "Mozilla/5.0")
                imgConn.instanceFollowRedirects = true
                val ext = when {
                    imageUrl.contains(".png", ignoreCase = true) -> "png"
                    imageUrl.contains(".webp", ignoreCase = true) -> "webp"
                    else -> "jpg"
                }
                val outFile = File(downloadDir, "Photo_${System.currentTimeMillis()}.$ext")

                imgConn.inputStream.use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                runOnUiThread {
                    progressBar.progress = 100
                    statusText.text = "Done! Photo 'Download/MediaGrab' mein save ho gayi: ${outFile.name}"
                    Toast.makeText(this, "Photo Download Complete!", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.progress = 0
                    statusText.text = "Error: ${e.message}"
                }
            }
        }
    }

    private fun startDownload(isAudio: Boolean, overrideQuality: String? = null) {
        val url = urlInput.text.toString().trim()
        if (url.isEmpty()) {
            Toast.makeText(this, "Pehle link daalein!", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedQuality = overrideQuality ?: if (isAudio) {
            audioQualitySpinner.selectedItem.toString()
        } else {
            videoQualitySpinner.selectedItem.toString()
        }

        val typeLabel = if (isAudio) "MP3" else "MP4"
        statusText.text = "Download shuru ho raha hai ($typeLabel - $selectedQuality)..."
        progressBar.progress = 0
        isPaused = false
        lastDownloadIsAudio = isAudio
        lastDownloadQuality = selectedQuality
        btnPauseResume.isEnabled = true
        btnPauseResume.text = "⏸ Pause / Stop"

        val downloadDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "MediaGrab"
        )
        if (!downloadDir.exists()) downloadDir.mkdirs()

        thread {
            try {
                val request = YoutubeDLRequest(url)
                request.addOption("-o", "${downloadDir.absolutePath}/%(title)s.%(ext)s")
                request.addOption("--concurrent-fragments", "4")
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
                        statusText.text = "Downloading ($typeLabel - $selectedQuality)... $pct%"
                    }
                }

                runOnUiThread {
                    progressBar.progress = 100
                    statusText.text = "Done! 'My Downloads' button se dekhein (Downloads/MediaGrab)."
                    Toast.makeText(this, "Download Complete!", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isPaused) {
                        statusText.text = "Error: ${e.message}"
                    }
                }
            }
        }
    }
}
