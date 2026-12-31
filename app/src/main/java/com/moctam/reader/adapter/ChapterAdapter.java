package com.moctam.reader.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.moctam.reader.R;
import com.moctam.reader.model.Chapter;

import java.util.List;

/**
 * Adapter hiển thị danh sách chương trong màn hình chi tiết truyện.
 */
public class ChapterAdapter extends RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder> {

    public interface OnChapterClickListener {
        void onChapterClick(int chapterIndex);
    }

    private final List<Chapter> chapters;
    private int lastReadIndex;
    private final OnChapterClickListener listener;

    public ChapterAdapter(List<Chapter> chapters, int lastReadIndex, OnChapterClickListener listener) {
        this.chapters = chapters;
        this.lastReadIndex = lastReadIndex;
        this.listener = listener;
    }

    public void updateLastReadIndex(int index) {
        this.lastReadIndex = index;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChapterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chapter, parent, false);
        return new ChapterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChapterViewHolder holder, int position) {
        Chapter chapter = chapters.get(position);
        holder.tvChapterIndex.setText(String.format("%02d", position + 1));
        holder.tvChapterTitle.setText(chapter.getTitle());
        holder.tvReadingBadge.setVisibility(position == lastReadIndex ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(v -> listener.onChapterClick(position));
    }

    @Override
    public int getItemCount() {
        return chapters.size();
    }

    static class ChapterViewHolder extends RecyclerView.ViewHolder {
        final TextView tvChapterIndex;
        final TextView tvChapterTitle;
        final TextView tvReadingBadge;

        ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChapterIndex = itemView.findViewById(R.id.tvChapterIndex);
            tvChapterTitle = itemView.findViewById(R.id.tvChapterTitle);
            tvReadingBadge = itemView.findViewById(R.id.tvReadingBadge);
        }
    }
}
