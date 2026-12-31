package com.moctam.reader.util;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import com.moctam.reader.model.Chapter;
import com.moctam.reader.model.Story;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hỗ trợ đọc và tách chương từ tệp văn bản TXT UTF-8 thông qua Storage Access Framework.
 */
public final class TxtImportHelper {
    private static final int MAX_FILE_BYTES = 5 * 1024 * 1024; // Giới hạn an toàn 5 MB
    private static final Pattern CHAPTER_HEADING_PATTERN = Pattern.compile(
            "^(chương|chuong|phần|phan)\\s+([0-9ivxlcdm]+)([\\s:.\u2013\u2014-].*)?$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private TxtImportHelper() {
    }

    public static class ImportException extends Exception {
        public ImportException(String message) {
            super(message);
        }
    }

    public static Story readStoryFromUri(Context context, Uri uri) throws ImportException {
        ContentResolver resolver = context.getContentResolver();
        String displayName = resolveDisplayName(resolver, uri);
        String mimeType = resolver.getType(uri);

        boolean isTxtExtension = displayName != null
                && displayName.toLowerCase(Locale.ROOT).endsWith(".txt");
        boolean isPlainMime = mimeType == null
                || mimeType.startsWith("text/")
                || "application/octet-stream".equals(mimeType);

        if (!isTxtExtension && !isPlainMime) {
            throw new ImportException("Vui lòng chọn tệp văn bản có định dạng .txt.");
        }

        String rawContent;
        try (InputStream is = resolver.openInputStream(uri)) {
            if (is == null) {
                throw new ImportException("Không thể mở tệp đã chọn.");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int total = 0;
            int read;
            while ((read = is.read(buffer)) != -1) {
                total += read;
                if (total > MAX_FILE_BYTES) {
                    throw new ImportException("Tệp TXT vượt quá kích thước cho phép (5 MB).");
                }
                out.write(buffer, 0, read);
            }
            rawContent = new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ImportException("Không thể đọc nội dung tệp TXT.");
        }

        // Loại bỏ ký tự BOM nếu có ở đầu tệp UTF-8
        if (rawContent.startsWith("\uFEFF")) {
            rawContent = rawContent.substring(1);
        }

        String normalized = rawContent.replace("\r\n", "\n").replace("\r", "\n").trim();
        if (normalized.isEmpty()) {
            throw new ImportException("Tệp TXT rỗng hoặc không có nội dung hợp lệ.");
        }

        String title = buildTitleFromFileName(displayName);
        String storyId = "txt_" + System.currentTimeMillis();
        List<Chapter> chapters = splitIntoChapters(storyId, normalized);

        String preview = normalized.length() > 120
                ? normalized.substring(0, 120).replace("\n", " ").trim() + "…"
                : normalized.replace("\n", " ");

        return new Story(
                storyId,
                title,
                "Tệp TXT cá nhân",
                "Truyện đã nhập",
                preview,
                "cover_imported_default",
                true,
                chapters
        );
    }

    private static List<Chapter> splitIntoChapters(String storyId, String text) {
        String[] lines = text.split("\n");
        List<Chapter> chapters = new ArrayList<>();

        String currentTitle = null;
        StringBuilder currentBody = new StringBuilder();

        for (String line : lines) {
            String trimmed = line.trim();
            Matcher matcher = CHAPTER_HEADING_PATTERN.matcher(trimmed);
            if (matcher.matches() && trimmed.length() <= 100) {
                if (currentTitle != null && currentBody.toString().trim().length() > 0) {
                    chapters.add(new Chapter(
                            storyId + "_ch_" + (chapters.size() + 1),
                            currentTitle,
                            currentBody.toString().trim()
                    ));
                } else if (currentTitle == null && currentBody.toString().trim().length() > 0) {
                    chapters.add(new Chapter(
                            storyId + "_ch_1",
                            "Mở đầu",
                            currentBody.toString().trim()
                    ));
                }
                currentTitle = trimmed;
                currentBody.setLength(0);
            } else {
                currentBody.append(line).append("\n");
            }
        }

        String remaining = currentBody.toString().trim();
        if (currentTitle != null && !remaining.isEmpty()) {
            chapters.add(new Chapter(
                    storyId + "_ch_" + (chapters.size() + 1),
                    currentTitle,
                    remaining
            ));
        }

        if (chapters.isEmpty()) {
            chapters.add(new Chapter(storyId + "_ch_1", "Nội dung đầy đủ", text));
        }
        return chapters;
    }

    private static String resolveDisplayName(ContentResolver resolver, Uri uri) {
        Cursor cursor = null;
        try {
            cursor = resolver.query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    return cursor.getString(idx);
                }
            }
        } catch (Exception ignored) {
            // Bỏ qua nếu provider không cung cấp DISPLAY_NAME
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return uri.getLastPathSegment();
    }

    private static String buildTitleFromFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "Truyện mới nhập";
        }
        String clean = fileName.trim();
        int slashIdx = clean.lastIndexOf('/');
        if (slashIdx >= 0 && slashIdx < clean.length() - 1) {
            clean = clean.substring(slashIdx + 1);
        }
        if (clean.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            clean = clean.substring(0, clean.length() - 4);
        }
        clean = clean.replace('_', ' ').replace('-', ' ').trim();
        return clean.isEmpty() ? "Truyện mới nhập" : clean;
    }
}
