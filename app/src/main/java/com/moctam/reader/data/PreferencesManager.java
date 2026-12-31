package com.moctam.reader.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/**
 * Quản lý SharedPreferences cho danh sách yêu thích, tiến độ đọc và cấu hình giao diện đọc.
 */
public class PreferencesManager {
    private static final String PREF_NAME = "moctam_preferences";

    private static final String KEY_FAVORITES = "favorite_story_ids";
    private static final String KEY_LAST_CHAPTER_PREFIX = "last_chapter_";
    private static final String KEY_LAST_SCROLL_PREFIX = "last_scroll_";
    private static final String KEY_HAS_PROGRESS_PREFIX = "has_progress_";

    private static final String KEY_THEME = "reader_theme";
    private static final String KEY_FONT_SIZE = "reader_font_size";
    private static final String KEY_LINE_SPACING = "reader_line_spacing";
    private static final String KEY_FONT_FAMILY = "reader_font_family";

    public static final String THEME_LIGHT = "light";
    public static final String THEME_SEPIA = "sepia";
    public static final String THEME_DARK = "dark";

    public static final String FONT_DEFAULT = "default";
    public static final String FONT_SERIF = "serif";
    public static final String FONT_SANS = "sans-serif";

    public static final int FONT_SIZE_MIN = 14;
    public static final int FONT_SIZE_MAX = 26;
    public static final int FONT_SIZE_DEFAULT = 17;

    public static final float SPACING_COMPACT = 1.35f;
    public static final float SPACING_NORMAL = 1.6f;
    public static final float SPACING_RELAXED = 1.9f;

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // --- Yêu thích ---

    public Set<String> getFavoriteIds() {
        Set<String> saved = prefs.getStringSet(KEY_FAVORITES, null);
        return saved == null ? new HashSet<>() : new HashSet<>(saved);
    }

    public boolean isFavorite(String storyId) {
        return getFavoriteIds().contains(storyId);
    }

    public boolean toggleFavorite(String storyId) {
        Set<String> favorites = getFavoriteIds();
        boolean nowFavorite;
        if (favorites.contains(storyId)) {
            favorites.remove(storyId);
            nowFavorite = false;
        } else {
            favorites.add(storyId);
            nowFavorite = true;
        }
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply();
        return nowFavorite;
    }

    public void removeFavoriteAndProgress(String storyId) {
        Set<String> favorites = getFavoriteIds();
        favorites.remove(storyId);
        prefs.edit()
                .putStringSet(KEY_FAVORITES, favorites)
                .remove(KEY_LAST_CHAPTER_PREFIX + storyId)
                .remove(KEY_LAST_SCROLL_PREFIX + storyId)
                .remove(KEY_HAS_PROGRESS_PREFIX + storyId)
                .apply();
    }

    // --- Tiến độ đọc ---

    public void saveReadingProgress(String storyId, int chapterIndex, int scrollY) {
        prefs.edit()
                .putInt(KEY_LAST_CHAPTER_PREFIX + storyId, Math.max(0, chapterIndex))
                .putInt(KEY_LAST_SCROLL_PREFIX + storyId, Math.max(0, scrollY))
                .putBoolean(KEY_HAS_PROGRESS_PREFIX + storyId, true)
                .apply();
    }

    public boolean hasProgress(String storyId) {
        return prefs.getBoolean(KEY_HAS_PROGRESS_PREFIX + storyId, false);
    }

    public int getLastChapterIndex(String storyId) {
        return prefs.getInt(KEY_LAST_CHAPTER_PREFIX + storyId, 0);
    }

    public int getLastScrollY(String storyId) {
        return prefs.getInt(KEY_LAST_SCROLL_PREFIX + storyId, 0);
    }

    // --- Tùy chỉnh giao diện đọc ---

    public String getReaderTheme() {
        return prefs.getString(KEY_THEME, THEME_LIGHT);
    }

    public void setReaderTheme(String theme) {
        prefs.edit().putString(KEY_THEME, theme).apply();
    }

    public int getFontSizeSp() {
        return prefs.getInt(KEY_FONT_SIZE, FONT_SIZE_DEFAULT);
    }

    public void setFontSizeSp(int sizeSp) {
        int clamped = Math.max(FONT_SIZE_MIN, Math.min(FONT_SIZE_MAX, sizeSp));
        prefs.edit().putInt(KEY_FONT_SIZE, clamped).apply();
    }

    public float getLineSpacing() {
        return prefs.getFloat(KEY_LINE_SPACING, SPACING_NORMAL);
    }

    public void setLineSpacing(float multiplier) {
        prefs.edit().putFloat(KEY_LINE_SPACING, multiplier).apply();
    }

    public String getFontFamily() {
        return prefs.getString(KEY_FONT_FAMILY, FONT_DEFAULT);
    }

    public void setFontFamily(String family) {
        prefs.edit().putString(KEY_FONT_FAMILY, family).apply();
    }
}
