package com.moctam.reader.ui

import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.moctam.reader.R
import com.moctam.reader.data.PreferencesManager
import com.moctam.reader.data.StoryRepository
import com.moctam.reader.model.Story

/**
 * Màn hình đọc truyện với tùy chỉnh giao diện đọc và tự động lưu vị trí cuộn.
 */
class ReaderActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_STORY_ID = "extra_story_id"
        const val EXTRA_CHAPTER_INDEX = "extra_chapter_index"
        const val EXTRA_RESTORE_SCROLL = "extra_restore_scroll"
    }

    private lateinit var repository: StoryRepository
    private lateinit var prefs: PreferencesManager

    private lateinit var story: Story
    private var chapterIndex: Int = 0
    private var shouldRestoreScroll: Boolean = false

    private lateinit var readerRoot: LinearLayout
    private lateinit var readerTopBar: LinearLayout
    private lateinit var readerBottomBar: LinearLayout
    private lateinit var readerTopDivider: View
    private lateinit var readerBottomDivider: View
    private lateinit var btnReaderBack: ImageButton
    private lateinit var btnReaderSettings: ImageButton
    private lateinit var tvStoryTitle: TextView
    private lateinit var tvChapterTitle: TextView
    private lateinit var tvProgressInfo: TextView
    private lateinit var tvContent: TextView
    private lateinit var tvChapterCounter: TextView
    private lateinit var btnPrevChapter: TextView
    private lateinit var btnNextChapter: TextView
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reader)

        repository = StoryRepository(this)
        prefs = PreferencesManager(this)

        val storyId = intent.getStringExtra(EXTRA_STORY_ID)
        val loaded = repository.findStoryById(storyId)
        if (loaded == null || loaded.chapters.isEmpty()) {
            Toast.makeText(this, "Không thể mở nội dung truyện.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        story = loaded
        chapterIndex = intent.getIntExtra(
            EXTRA_CHAPTER_INDEX,
            prefs.getLastChapterIndex(story.id)
        ).coerceIn(0, story.chapterCount - 1)
        shouldRestoreScroll = intent.getBooleanExtra(EXTRA_RESTORE_SCROLL, true)

        initViews()
        setupListeners()
        applyReaderAppearance()
        displayChapter(chapterIndex, restoreScroll = shouldRestoreScroll)
    }

    override fun onPause() {
        super.onPause()
        saveCurrentProgress()
    }

    private fun initViews() {
        readerRoot = findViewById(R.id.readerRoot)
        readerTopBar = findViewById(R.id.readerTopBar)
        readerBottomBar = findViewById(R.id.readerBottomBar)
        readerTopDivider = findViewById(R.id.readerTopDivider)
        readerBottomDivider = findViewById(R.id.readerBottomDivider)
        btnReaderBack = findViewById(R.id.btnReaderBack)
        btnReaderSettings = findViewById(R.id.btnReaderSettings)
        tvStoryTitle = findViewById(R.id.tvReaderStoryTitle)
        tvChapterTitle = findViewById(R.id.tvReaderChapterTitle)
        tvProgressInfo = findViewById(R.id.tvReaderProgressInfo)
        tvContent = findViewById(R.id.tvReaderContent)
        tvChapterCounter = findViewById(R.id.tvChapterCounter)
        btnPrevChapter = findViewById(R.id.btnPrevChapter)
        btnNextChapter = findViewById(R.id.btnNextChapter)
        scrollView = findViewById(R.id.readerScrollView)

        tvStoryTitle.text = story.title
    }

    private fun setupListeners() {
        btnReaderBack.setOnClickListener {
            saveCurrentProgress()
            finish()
        }

        btnReaderSettings.setOnClickListener {
            showSettingsSheet()
        }

        btnPrevChapter.setOnClickListener {
            if (chapterIndex > 0) {
                chapterIndex -= 1
                displayChapter(chapterIndex, restoreScroll = false)
                saveCurrentProgress()
            } else {
                Toast.makeText(this, R.string.msg_first_chapter, Toast.LENGTH_SHORT).show()
            }
        }

        btnNextChapter.setOnClickListener {
            if (chapterIndex < story.chapterCount - 1) {
                chapterIndex += 1
                displayChapter(chapterIndex, restoreScroll = false)
                saveCurrentProgress()
            } else {
                Toast.makeText(this, R.string.msg_last_chapter, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayChapter(index: Int, restoreScroll: Boolean) {
        val chapter = story.chapters[index]
        tvChapterTitle.text = chapter.title
        tvProgressInfo.text = "${story.author} · Chương ${index + 1}/${story.chapterCount}"
        tvContent.text = chapter.content
        tvChapterCounter.text = "${index + 1} / ${story.chapterCount}"

        btnPrevChapter.alpha = if (index > 0) 1f else 0.4f
        btnNextChapter.alpha = if (index < story.chapterCount - 1) 1f else 0.4f

        val savedY = if (restoreScroll && prefs.getLastChapterIndex(story.id) == index) {
            prefs.getLastScrollY(story.id)
        } else {
            0
        }

        scrollView.post {
            scrollView.scrollTo(0, savedY)
        }
    }

    private fun saveCurrentProgress() {
        if (::story.isInitialized) {
            prefs.saveReadingProgress(story.id, chapterIndex, scrollView.scrollY)
        }
    }

    private fun applyReaderAppearance() {
        val theme = prefs.getReaderTheme()
        val bgColor: Int
        val surfaceColor: Int
        val textColor: Int
        val subColor: Int
        val dividerColor: Int
        val accentColor: Int

        when (theme) {
            PreferencesManager.THEME_DARK -> {
                bgColor = ContextCompat.getColor(this, R.color.reader_dark_bg)
                surfaceColor = ContextCompat.getColor(this, R.color.reader_dark_surface)
                textColor = ContextCompat.getColor(this, R.color.reader_dark_text)
                subColor = ContextCompat.getColor(this, R.color.reader_dark_sub)
                dividerColor = ContextCompat.getColor(this, R.color.reader_dark_divider)
                accentColor = ContextCompat.getColor(this, R.color.pastel_green_muted)
            }
            PreferencesManager.THEME_SEPIA -> {
                bgColor = ContextCompat.getColor(this, R.color.reader_sepia_bg)
                surfaceColor = ContextCompat.getColor(this, R.color.reader_sepia_surface)
                textColor = ContextCompat.getColor(this, R.color.reader_sepia_text)
                subColor = ContextCompat.getColor(this, R.color.reader_sepia_sub)
                dividerColor = ContextCompat.getColor(this, R.color.reader_sepia_divider)
                accentColor = ContextCompat.getColor(this, R.color.pastel_green_dark)
            }
            else -> {
                bgColor = ContextCompat.getColor(this, R.color.reader_light_bg)
                surfaceColor = ContextCompat.getColor(this, R.color.reader_light_surface)
                textColor = ContextCompat.getColor(this, R.color.reader_light_text)
                subColor = ContextCompat.getColor(this, R.color.reader_light_sub)
                dividerColor = ContextCompat.getColor(this, R.color.reader_light_divider)
                accentColor = ContextCompat.getColor(this, R.color.pastel_green_dark)
            }
        }

        readerRoot.setBackgroundColor(bgColor)
        readerTopBar.setBackgroundColor(surfaceColor)
        readerBottomBar.setBackgroundColor(surfaceColor)
        readerTopDivider.setBackgroundColor(dividerColor)
        readerBottomDivider.setBackgroundColor(dividerColor)
        tvStoryTitle.setTextColor(textColor)
        tvChapterTitle.setTextColor(textColor)
        tvContent.setTextColor(textColor)
        tvProgressInfo.setTextColor(subColor)
        tvChapterCounter.setTextColor(subColor)
        btnReaderBack.setColorFilter(textColor)
        btnReaderSettings.setColorFilter(textColor)
        btnPrevChapter.setTextColor(accentColor)
        btnNextChapter.setTextColor(accentColor)

        val sizeSp = prefs.fontSizeSp.toFloat()
        val spacing = prefs.lineSpacing
        val typeface = when (prefs.fontFamily) {
            PreferencesManager.FONT_SERIF -> Typeface.SERIF
            PreferencesManager.FONT_SANS -> Typeface.SANS_SERIF
            else -> Typeface.DEFAULT
        }

        tvContent.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        tvContent.setLineSpacing(0f, spacing)
        tvContent.typeface = typeface
        tvChapterTitle.typeface = Typeface.create(typeface, Typeface.BOLD)
    }

    private fun showSettingsSheet() {
        val dialog = BottomSheetDialog(this, R.style.Theme_MocTam_BottomSheet)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_reader_settings, null)
        dialog.setContentView(view)

        val optLight = view.findViewById<TextView>(R.id.optThemeLight)
        val optSepia = view.findViewById<TextView>(R.id.optThemeSepia)
        val optDark = view.findViewById<TextView>(R.id.optThemeDark)

        val tvSize = view.findViewById<TextView>(R.id.tvCurrentFontSize)
        val btnDec = view.findViewById<TextView>(R.id.btnFontDecrease)
        val btnInc = view.findViewById<TextView>(R.id.btnFontIncrease)
        val optSmall = view.findViewById<TextView>(R.id.optSizeSmall)
        val optMedium = view.findViewById<TextView>(R.id.optSizeMedium)
        val optLarge = view.findViewById<TextView>(R.id.optSizeLarge)

        val optCompact = view.findViewById<TextView>(R.id.optSpacingCompact)
        val optNormal = view.findViewById<TextView>(R.id.optSpacingNormal)
        val optRelaxed = view.findViewById<TextView>(R.id.optSpacingRelaxed)

        val optFontDefault = view.findViewById<TextView>(R.id.optFontDefault)
        val optFontSerif = view.findViewById<TextView>(R.id.optFontSerif)
        val optFontSans = view.findViewById<TextView>(R.id.optFontSans)

        fun styleToggle(target: TextView, selected: Boolean) {
            if (selected) {
                target.setBackgroundResource(R.drawable.bg_button_primary)
                target.setTextColor(ContextCompat.getColor(this, R.color.surface_white))
            } else {
                target.setBackgroundResource(R.drawable.bg_button_secondary)
                target.setTextColor(ContextCompat.getColor(this, R.color.pastel_green_dark))
            }
        }

        fun refreshSheetState() {
            val theme = prefs.readerTheme
            styleToggle(optLight, theme == PreferencesManager.THEME_LIGHT)
            styleToggle(optSepia, theme == PreferencesManager.THEME_SEPIA)
            styleToggle(optDark, theme == PreferencesManager.THEME_DARK)

            val size = prefs.fontSizeSp
            tvSize.text = "$size sp"
            styleToggle(optSmall, size == 15)
            styleToggle(optMedium, size == 17)
            styleToggle(optLarge, size == 20)

            val spacing = prefs.lineSpacing
            styleToggle(optCompact, spacing < 1.45f)
            styleToggle(optNormal, spacing in 1.45f..1.75f)
            styleToggle(optRelaxed, spacing > 1.75f)

            val family = prefs.fontFamily
            styleToggle(optFontDefault, family == PreferencesManager.FONT_DEFAULT)
            styleToggle(optFontSerif, family == PreferencesManager.FONT_SERIF)
            styleToggle(optFontSans, family == PreferencesManager.FONT_SANS)
        }

        optLight.setOnClickListener {
            prefs.readerTheme = PreferencesManager.THEME_LIGHT
            applyReaderAppearance()
            refreshSheetState()
        }
        optSepia.setOnClickListener {
            prefs.readerTheme = PreferencesManager.THEME_SEPIA
            applyReaderAppearance()
            refreshSheetState()
        }
        optDark.setOnClickListener {
            prefs.readerTheme = PreferencesManager.THEME_DARK
            applyReaderAppearance()
            refreshSheetState()
        }

        btnDec.setOnClickListener {
            prefs.fontSizeSp = prefs.fontSizeSp - 1
            applyReaderAppearance()
            refreshSheetState()
        }
        btnInc.setOnClickListener {
            prefs.fontSizeSp = prefs.fontSizeSp + 1
            applyReaderAppearance()
            refreshSheetState()
        }
        optSmall.setOnClickListener {
            prefs.fontSizeSp = 15
            applyReaderAppearance()
            refreshSheetState()
        }
        optMedium.setOnClickListener {
            prefs.fontSizeSp = 17
            applyReaderAppearance()
            refreshSheetState()
        }
        optLarge.setOnClickListener {
            prefs.fontSizeSp = 20
            applyReaderAppearance()
            refreshSheetState()
        }

        optCompact.setOnClickListener {
            prefs.lineSpacing = PreferencesManager.SPACING_COMPACT
            applyReaderAppearance()
            refreshSheetState()
        }
        optNormal.setOnClickListener {
            prefs.lineSpacing = PreferencesManager.SPACING_NORMAL
            applyReaderAppearance()
            refreshSheetState()
        }
        optRelaxed.setOnClickListener {
            prefs.lineSpacing = PreferencesManager.SPACING_RELAXED
            applyReaderAppearance()
            refreshSheetState()
        }

        optFontDefault.setOnClickListener {
            prefs.fontFamily = PreferencesManager.FONT_DEFAULT
            applyReaderAppearance()
            refreshSheetState()
        }
        optFontSerif.setOnClickListener {
            prefs.fontFamily = PreferencesManager.FONT_SERIF
            applyReaderAppearance()
            refreshSheetState()
        }
        optFontSans.setOnClickListener {
            prefs.fontFamily = PreferencesManager.FONT_SANS
            applyReaderAppearance()
            refreshSheetState()
        }

        view.findViewById<TextView>(R.id.btnCloseSettings).setOnClickListener {
            dialog.dismiss()
        }

        refreshSheetState()
        dialog.show()
    }
}
