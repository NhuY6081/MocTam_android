package com.moctam.reader.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.moctam.reader.R
import com.moctam.reader.adapter.StoryAdapter
import com.moctam.reader.data.PreferencesManager
import com.moctam.reader.data.StoryRepository
import com.moctam.reader.model.Story
import com.moctam.reader.util.TxtImportHelper
import java.util.Locale

/**
 * Màn hình thư viện chính của Mộc tầm.
 */
class LibraryActivity : AppCompatActivity() {

    private lateinit var repository: StoryRepository
    private lateinit var prefs: PreferencesManager
    private lateinit var adapter: StoryAdapter

    private lateinit var etSearch: EditText
    private lateinit var tabAll: TextView
    private lateinit var tabFavorites: TextView
    private lateinit var tvEmptyState: TextView
    private lateinit var rvStories: RecyclerView

    private var allStories: List<Story> = emptyList()
    private var showFavoritesOnly: Boolean = false
    private var currentQuery: String = ""

    private val txtPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            handleImportTxt(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_library)

        repository = StoryRepository(this)
        prefs = PreferencesManager(this)

        initViews()
        setupListeners()
        loadStoriesAndFilter()
    }

    override fun onResume() {
        super.onResume()
        loadStoriesAndFilter()
    }

    private fun initViews() {
        etSearch = findViewById(R.id.etSearch)
        tabAll = findViewById(R.id.tabAll)
        tabFavorites = findViewById(R.id.tabFavorites)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        rvStories = findViewById(R.id.rvStories)

        adapter = StoryAdapter(prefs, object : StoryAdapter.OnStoryListener {
            override fun onStoryClick(story: Story) {
                val intent = Intent(this@LibraryActivity, StoryDetailActivity::class.java)
                intent.putExtra(StoryDetailActivity.EXTRA_STORY_ID, story.id)
                startActivity(intent)
            }

            override fun onFavoriteToggle(story: Story) {
                val nowFavorite = prefs.toggleFavorite(story.id)
                val msg = if (nowFavorite) {
                    "Đã thêm vào yêu thích"
                } else {
                    "Đã xóa khỏi yêu thích"
                }
                Toast.makeText(this@LibraryActivity, msg, Toast.LENGTH_SHORT).show()
                applyFilter()
            }
        })

        rvStories.layoutManager = LinearLayoutManager(this)
        rvStories.adapter = adapter
    }

    private fun setupListeners() {
        findViewById<ImageButton>(R.id.btnAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        findViewById<View>(R.id.btnImportTxt).setOnClickListener {
            txtPickerLauncher.launch(arrayOf("text/plain", "text/*"))
        }

        tabAll.setOnClickListener {
            showFavoritesOnly = false
            updateTabAppearance()
            applyFilter()
        }

        tabFavorites.setOnClickListener {
            showFavoritesOnly = true
            updateTabAppearance()
            applyFilter()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString()?.trim().orEmpty()
                applyFilter()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun updateTabAppearance() {
        val activeText = ContextCompat.getColor(this, R.color.surface_white)
        val inactiveText = ContextCompat.getColor(this, R.color.pastel_green_dark)

        if (showFavoritesOnly) {
            tabAll.background = null
            tabAll.setTextColor(inactiveText)
            tabFavorites.setBackgroundResource(R.drawable.bg_button_primary)
            tabFavorites.setTextColor(activeText)
        } else {
            tabAll.setBackgroundResource(R.drawable.bg_button_primary)
            tabAll.setTextColor(activeText)
            tabFavorites.background = null
            tabFavorites.setTextColor(inactiveText)
        }
    }

    private fun loadStoriesAndFilter() {
        allStories = repository.getAllStories()
        applyFilter()
    }

    private fun applyFilter() {
        val normalizedQuery = currentQuery.lowercase(Locale.ROOT)
        val favorites = prefs.favoriteIds

        val filtered = allStories.filter { story ->
            val matchTab = !showFavoritesOnly || favorites.contains(story.id)
            val matchQuery = normalizedQuery.isEmpty() ||
                story.title.lowercase(Locale.ROOT).contains(normalizedQuery) ||
                story.author.lowercase(Locale.ROOT).contains(normalizedQuery)
            matchTab && matchQuery
        }

        adapter.submitList(filtered)

        if (filtered.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            tvEmptyState.setText(
                if (showFavoritesOnly && normalizedQuery.isEmpty()) {
                    R.string.empty_favorites
                } else {
                    R.string.empty_search
                }
            )
        } else {
            tvEmptyState.visibility = View.GONE
        }
    }

    private fun handleImportTxt(uri: Uri) {
        try {
            val importedStory = TxtImportHelper.readStoryFromUri(this, uri)
            repository.saveImportedStory(importedStory)
            loadStoriesAndFilter()
            Toast.makeText(
                this,
                getString(R.string.import_success, importedStory.title),
                Toast.LENGTH_LONG
            ).show()
        } catch (e: TxtImportHelper.ImportException) {
            Toast.makeText(
                this,
                e.message ?: getString(R.string.import_error_read),
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                getString(R.string.import_error_read),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
