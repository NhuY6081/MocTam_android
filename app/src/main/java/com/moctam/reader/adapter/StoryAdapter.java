package com.moctam.reader.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moctam.reader.R;
import com.moctam.reader.data.PreferencesManager;
import com.moctam.reader.model.Story;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter hiển thị danh sách truyện trên màn hình thư viện.
 */
public class StoryAdapter extends RecyclerView.Adapter<StoryAdapter.StoryViewHolder> {

    public interface OnStoryListener {
        void onStoryClick(Story story);
        void onFavoriteToggle(Story story);
    }

    private final List<Story> items = new ArrayList<>();
    private final PreferencesManager prefs;
    private final OnStoryListener listener;

    public StoryAdapter(PreferencesManager prefs, OnStoryListener listener) {
        this.prefs = prefs;
        this.listener = listener;
    }

    public void submitList(List<Story> stories) {
        items.clear();
        if (stories != null) {
            items.addAll(stories);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_story, parent, false);
        return new StoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        Story story = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTitle.setText(story.getTitle());
        holder.tvAuthor.setText(story.getAuthor());
        holder.tvDescription.setText(story.getDescription());

        String meta = story.getGenre() + " · " + story.getChapterCount() + " chương";
        if (prefs.hasProgress(story.getId())) {
            int lastChapter = prefs.getLastChapterIndex(story.getId()) + 1;
            meta += " · Đang đọc Ch." + lastChapter;
        }
        holder.tvGenreMeta.setText(meta);

        int coverResId = context.getResources().getIdentifier(
                story.getCoverResName(),
                "drawable",
                context.getPackageName()
        );
        holder.ivCover.setImageResource(
                coverResId != 0 ? coverResId : R.drawable.cover_imported_default
        );

        boolean fav = prefs.isFavorite(story.getId());
        holder.btnFavorite.setImageResource(
                fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
        );
        holder.btnFavorite.setContentDescription(context.getString(
                fav ? R.string.btn_remove_favorite : R.string.btn_add_favorite
        ));

        holder.itemView.setOnClickListener(v -> listener.onStoryClick(story));
        holder.btnFavorite.setOnClickListener(v -> listener.onFavoriteToggle(story));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class StoryViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivCover;
        final TextView tvGenreMeta;
        final TextView tvTitle;
        final TextView tvAuthor;
        final TextView tvDescription;
        final ImageButton btnFavorite;

        StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvGenreMeta = itemView.findViewById(R.id.tvGenreMeta);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
