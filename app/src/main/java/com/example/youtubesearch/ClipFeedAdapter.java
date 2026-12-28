package com.example.youtubesearch;

import com.example.youtubesearch.databinding.CardClipBinding;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ClipFeedAdapter
        extends RecyclerView.Adapter<ClipFeedAdapter.ClipViewHolder> {

    private List<Clip> clips;

    public ClipFeedAdapter(List<Clip> clips) {
        this.clips = clips;
    }

    @NonNull
    @Override
    public ClipViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        CardClipBinding binding = CardClipBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new ClipViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ClipViewHolder holder, int position) {

        Clip clip = clips.get(position);

        holder.binding.clipTitle.setText(clip.getTitle());

        holder.binding.clipBlurb.setText(
                clip.getDescription()
        );

        holder.binding.channelTag.setText(
                clip.getChannelTitle()
        );

        holder.binding.airDate.setText(
                formatDate(clip.getPublishedAt())
        );

        Glide.with(holder.binding.posterImage.getContext())
                .load(clip.getThumbnailUrl())
                .centerCrop()
                .into(holder.binding.posterImage);
    }

    @Override
    public int getItemCount() {
        return clips == null ? 0 : clips.size();
    }

    private String formatDate(String dateString) {

        try {
            SimpleDateFormat inputFormat =
                    new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss'Z'",
                            Locale.US
                    );

            inputFormat.setTimeZone(
                    TimeZone.getTimeZone("UTC")
            );

            Date date = inputFormat.parse(dateString);

            SimpleDateFormat outputFormat =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.getDefault()
                    );

            return outputFormat.format(date);

        } catch (ParseException | NullPointerException e) {
            return dateString;
        }
    }

    static class ClipViewHolder
            extends RecyclerView.ViewHolder {

        CardClipBinding binding;

        ClipViewHolder(CardClipBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

