package com.moctam.reader.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.moctam.reader.R
import com.moctam.reader.adapter.ChapterAdapter
import com.moctam.reader.data.PreferencesManager
import com.moctam.reader.data.StoryRepository
import com.moctam.reader.model.Story

/**
 * Màn hình chi tiết truyện và danh sách chương.
 */
class StoryDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_STORY_ID = "extra_story_id"
    }

    private lateinit var repository: StoryRepository
    private lateinit var prefs: PreferencesManager
    private var story: Story? = null
    private var chapterAdapter: ChapterAdapter? = null

    private lateinit var btnContinueReading: TextView
    private lateinit var btnToggleFavorite: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_story_detail)

        repository = StoryRepository(this)
        prefs = PreferencesManager(this)

        val storyId = intent.getStringExtra(EXTRA_STORY_ID)
        story = repository.findStoryById(storyId)

        if (story == null) {
            Toast.makeText(this, "Không tìm thấy thông tin truyện.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bindStory(story!!)
    }

    override fun onResume() {
        super.onResume()
        story?.let { updateProgressAndFavoriteUI(it) }
    }

    private fun bindStory(currentStory: Story) {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val ivCover = findViewById<ImageView>(R.id.ivDetailCover)
        val coverResId = resources.getIdentifier(
            currentStory.coverResName,
            "drawable",
            packageName
        )
        ivCover.setImageResource(
            if (coverResId != 0) coverResId else R.drawable.cover_imported_default
        )

        findViewById<TextView>(R.id.tvDetailGenre).text = currentStory.genre
        findViewById<TextView>(R.id.tvDetailTitle).text = currentStory.title
        findViewById<TextView>(R.id.tvDetailAuthor).text = currentStory.author
        findViewById<TextView>(R.id.tvDetailChapterCount).text =
            "${currentStory.chapterCount} chương · Đọc offline"
        findViewById<TextView>(R.id.tvDetailDescription).text = currentStory.description

        btnContinueReading = findViewById(R.id.btnContinueReading)
        btnToggleFavorite = findViewById(R.id.btnToggleFavorite)

        btnContinueReading.setOnClickListener {
            val chapterIndex = prefs.getLastChapterIndex(currentStory.id)
                .coerceIn(0, (currentStory.chapterCount - 1).coerceAtLeast(0))
            openReader(currentStory, chapterIndex, restoreScroll = true)
        }

        btnToggleFavorite.setOnClickListener {
            val nowFav = prefs.toggleFavorite(currentStory.id)
            Toast.makeText(
                this,
                if (nowFav) "Đã thêm vào yêu thích" else "Đã xóa khỏi yêu thích",
                Toast.LENGTH_SHORT
            ).show()
            updateProgressAndFavoriteUI(currentStory)
        }

        val btnDelete = findViewById<TextView>(R.id.btnDeleteStory)
        if (currentStory.isImported) {
            btnDelete.visibility = View.VISIBLE
            btnDelete.setOnClickListener { confirmDelete(currentStory) }
        }

        val rvChapters = findViewById<RecyclerView>(R.id.rvChapters)
        val lastIdx = if (prefs.hasProgress(currentStory.id)) {
            prefs.getLastChapterIndex(currentStory.id)
        } else {
            -1
        }
        chapterAdapter = ChapterAdapter(currentStory.chapters, lastIdx) { index ->
            openReader(currentStory, index, restoreScroll = (index == lastIdx))
        }
        rvChapters.layoutManager = LinearLayoutManager(this)
        rvChapters.adapter = chapterAdapter

        updateProgressAndFavoriteUI(currentStory)
    }

    private fun updateProgressAndFavoriteUI(currentStory: Story) {
        val isFav = prefs.isFavorite(currentStory.id)
        btnToggleFavorite.setText(
            if (isFav) R.string.btn_remove_favorite else R.string.btn_add_favorite
        )

        if (prefs.hasProgress(currentStory.id)) {
            val lastIndex = prefs.getLastChapterIndex(currentStory.id)
                .coerceIn(0, (currentStory.chapterCount - 1).coerceAtLeast(0))
            btnContinueReading.text = "${getString(R.string.btn_continue_reading)} (Ch.${lastIndex + 1})"
            chapterAdapter?.updateLastReadIndex(lastIndex)
        } else {
            btnContinueReading.setText(R.string.btn_start_reading)
            chapterAdapter?.updateLastReadIndex(-1)
        }
    }

    private fun openReader(currentStory: Story, chapterIndex: Int, restoreScroll: Boolean) {
        val intent = Intent(this, ReaderActivity::class.java).apply {
            putExtra(ReaderActivity.EXTRA_STORY_ID, currentStory.id)
            putExtra(ReaderActivity.EXTRA_CHAPTER_INDEX, chapterIndex)
            putExtra(ReaderActivity.EXTRA_RESTORE_SCROLL, restoreScroll)
        }
        startActivity(intent)
    }

    private fun confirmDelete(currentStory: Story) {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(R.string.confirm_delete_msg)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                repository.deleteImportedStory(currentStory.id)
                prefs.removeFavoriteAndProgress(currentStory.id)
                Toast.makeText(this, "Đã xóa truyện.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }
}
