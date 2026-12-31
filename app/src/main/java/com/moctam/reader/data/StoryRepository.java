package com.moctam.reader.data;

import android.content.Context;

import com.moctam.reader.model.Chapter;
import com.moctam.reader.model.Story;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Đọc danh sách truyện mẫu từ assets/stories.json và các truyện TXT đã lưu cục bộ.
 */
public class StoryRepository {
    private static final String ASSET_STORIES_FILE = "stories.json";
    private static final String IMPORTED_DIR_NAME = "imported_stories";

    private final Context context;

    public StoryRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public List<Story> getAllStories() {
        List<Story> result = new ArrayList<>();
        result.addAll(loadImportedStories());
        result.addAll(loadSampleStories());
        return result;
    }

    public Story findStoryById(String storyId) {
        if (storyId == null) {
            return null;
        }
        for (Story story : getAllStories()) {
            if (storyId.equals(story.getId())) {
                return story;
            }
        }
        return null;
    }

    public File getImportedDir() {
        File dir = new File(context.getFilesDir(), IMPORTED_DIR_NAME);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    public void saveImportedStory(Story story) throws IOException, JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", story.getId());
        obj.put("title", story.getTitle());
        obj.put("author", story.getAuthor());
        obj.put("genre", story.getGenre());
        obj.put("description", story.getDescription());
        obj.put("cover", story.getCoverResName());
        obj.put("imported", true);

        JSONArray chaptersArr = new JSONArray();
        for (Chapter ch : story.getChapters()) {
            JSONObject chObj = new JSONObject();
            chObj.put("id", ch.getId());
            chObj.put("title", ch.getTitle());
            chObj.put("content", ch.getContent());
            chaptersArr.put(chObj);
        }
        obj.put("chapters", chaptersArr);

        File outFile = new File(getImportedDir(), story.getId() + ".json");
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(obj.toString(2).getBytes(StandardCharsets.UTF_8));
        }
    }

    public boolean deleteImportedStory(String storyId) {
        if (storyId == null) {
            return false;
        }
        File target = new File(getImportedDir(), storyId + ".json");
        return target.exists() && target.delete();
    }

    private List<Story> loadSampleStories() {
        List<Story> stories = new ArrayList<>();
        try (InputStream is = context.getAssets().open(ASSET_STORIES_FILE)) {
            String jsonText = readStreamUtf8(is);
            JSONArray array = new JSONArray(jsonText);
            for (int i = 0; i < array.length(); i++) {
                Story story = parseStory(array.getJSONObject(i), false);
                if (story != null) {
                    stories.add(story);
                }
            }
        } catch (IOException | JSONException ignored) {
            // Trả về danh sách rỗng nếu tệp mẫu bị hỏng
        }
        return stories;
    }

    private List<Story> loadImportedStories() {
        List<Story> stories = new ArrayList<>();
        File dir = getImportedDir();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            return stories;
        }

        // Sắp xếp truyện mới nhập lên đầu
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());

        for (File file : files) {
            try (FileInputStream fis = new FileInputStream(file)) {
                String jsonText = readStreamUtf8(fis);
                JSONObject obj = new JSONObject(jsonText);
                Story story = parseStory(obj, true);
                if (story != null) {
                    stories.add(story);
                }
            } catch (IOException | JSONException ignored) {
                // Bỏ qua tệp nhập bị lỗi
            }
        }
        return stories;
    }

    private Story parseStory(JSONObject obj, boolean defaultImported) {
        try {
            String id = obj.getString("id");
            String title = obj.getString("title");
            String author = obj.optString("author", "Không rõ tác giả");
            String genre = obj.optString("genre", "Khác");
            String description = obj.optString("description", "");
            String cover = obj.optString("cover", "cover_imported_default");
            boolean imported = obj.optBoolean("imported", defaultImported);

            List<Chapter> chapters = new ArrayList<>();
            JSONArray chaptersArr = obj.optJSONArray("chapters");
            if (chaptersArr != null) {
                for (int i = 0; i < chaptersArr.length(); i++) {
                    JSONObject chObj = chaptersArr.getJSONObject(i);
                    chapters.add(new Chapter(
                            chObj.optString("id", id + "_ch_" + (i + 1)),
                            chObj.optString("title", "Chương " + (i + 1)),
                            chObj.optString("content", "")
                    ));
                }
            }
            if (chapters.isEmpty()) {
                return null;
            }
            return new Story(id, title, author, genre, description, cover, imported, chapters);
        } catch (JSONException e) {
            return null;
        }
    }

    private String readStreamUtf8(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int bytesRead;
        while ((bytesRead = is.read(chunk)) != -1) {
            buffer.write(chunk, 0, bytesRead);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }
}
