package com.example.youtubesearch;
public class Clip {

    private String title;
    private String description;
    private String publishedAt;
    private String channelTitle;
    private String thumbnailUrl;

    public Clip(String title, String description,
                String publishedAt, String channelTitle,
                String thumbnailUrl) {

        this.title = title;
        this.description = description;
        this.publishedAt = publishedAt;
        this.channelTitle = channelTitle;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getPublishedAt() {
        return publishedAt;
    }

    public String getChannelTitle() {
        return channelTitle;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
}