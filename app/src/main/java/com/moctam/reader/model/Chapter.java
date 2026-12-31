package com.moctam.reader.model;

import java.io.Serializable;

/**
 * Đại diện cho một chương truyện trong ứng dụng Mộc tầm.
 */
public class Chapter implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String title;
    private final String content;

    public Chapter(String id, String title, String content) {
        this.id = id;
        this.title = title;
        this.content = content;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }
}
