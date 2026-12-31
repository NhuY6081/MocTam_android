package com.moctam.reader.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Đại diện cho một bộ truyện (có sẵn trong assets hoặc được người dùng nhập từ tệp TXT).
 */
public class Story implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String title;
    private final String author;
    private final String genre;
    private final String description;
    private final String coverResName;
    private final boolean imported;
    private final List<Chapter> chapters;

    public Story(
            String id,
            String title,
            String author,
            String genre,
            String description,
            String coverResName,
            boolean imported,
            List<Chapter> chapters
    ) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
        this.coverResName = coverResName;
        this.imported = imported;
        this.chapters = chapters == null
                ? new ArrayList<>()
                : new ArrayList<>(chapters);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getDescription() {
        return description;
    }

    public String getCoverResName() {
        return coverResName;
    }

    public boolean isImported() {
        return imported;
    }

    public List<Chapter> getChapters() {
        return Collections.unmodifiableList(chapters);
    }

    public int getChapterCount() {
        return chapters.size();
    }
}
