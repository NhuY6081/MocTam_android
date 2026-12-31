package com.moctam.reader.ui

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.moctam.reader.R

/**
 * Màn hình giới thiệu tác giả, học phần và ý tưởng dự án Mộc Tầm.
 */
class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        findViewById<ImageButton>(R.id.btnAboutBack).setOnClickListener {
            finish()
        }
    }
}
