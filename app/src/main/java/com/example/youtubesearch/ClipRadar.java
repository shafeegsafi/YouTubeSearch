package com.example.youtubesearch;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ClipRadar {

    private static final String BASE_URL =
            "https://www.googleapis.com/youtube/v3/search";

    private static final String API_KEY =
            "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    public static HuntOutcome searchClips(String query) {

        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            return new HuntOutcome(null, "API_KEY_MISSING");
        }

        HttpURLConnection connection = null;

        try {
            Uri uri = Uri.parse(BASE_URL).buildUpon()
                    .appendQueryParameter("part", "snippet")
                    .appendQueryParameter("type", "video")
                    .appendQueryParameter("q", query)
                    .appendQueryParameter("maxResults", "10")
                    .appendQueryParameter("key", API_KEY)
                    .build();

            URL url = new URL(uri.toString());

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int responseCode = connection.getResponseCode();

            InputStream inputStream;

            if (responseCode >= 200 && responseCode < 300) {
                inputStream = connection.getInputStream();
            } else {
                inputStream = connection.getErrorStream();
            }

            StringBuilder response = new StringBuilder();

            if (inputStream != null) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream)
                );

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                inputStream.close();
            }

            JSONObject jsonResponse =
                    new JSONObject(response.toString());

            if (responseCode < 200 || responseCode >= 300) {

                String reason = "";

                if (jsonResponse.has("error")) {
                    JSONObject error =
                            jsonResponse.getJSONObject("error");

                    JSONArray errors = error.optJSONArray("errors");

                    if (errors != null && errors.length() > 0) {
                        reason = errors.getJSONObject(0)
                                .optString("reason", "");
                    }
                }

                if (reason.equals("keyInvalid")
                        || reason.equals("keyExpired")
                        || reason.equals("accessNotConfigured")) {

                    return new HuntOutcome(null, "API_KEY_INVALID");
                }

                return new HuntOutcome(null, "NETWORK_ERROR");
            }

            JSONArray items =
                    jsonResponse.getJSONArray("items");

            List<Clip> clips = new ArrayList<>();

            for (int i = 0; i < items.length(); i++) {

                JSONObject item = items.getJSONObject(i);

                JSONObject snippet =
                        item.getJSONObject("snippet");

                String title =
                        snippet.optString("title", "");

                String description =
                        snippet.optString("description", "");

                String publishedAt =
                        snippet.optString("publishedAt", "");

                String channelTitle =
                        snippet.optString("channelTitle", "");

                JSONObject thumbnails =
                        snippet.optJSONObject("thumbnails");

                String thumbnailUrl = "";

                if (thumbnails != null) {

                    JSONObject thumbnail =
                            thumbnails.optJSONObject("medium");

                    if (thumbnail == null) {
                        thumbnail =
                                thumbnails.optJSONObject("default");
                    }

                    if (thumbnail != null) {
                        thumbnailUrl =
                                thumbnail.optString("url", "");
                    }
                }

                Clip clip = new Clip(
                        title,
                        description,
                        publishedAt,
                        channelTitle,
                        thumbnailUrl
                );

                clips.add(clip);
            }

            if (clips.isEmpty()) {
                return new HuntOutcome(null, "NO_RESULTS");
            }

            return new HuntOutcome(clips, null);

        } catch (IOException e) {

            return new HuntOutcome(null, "NETWORK_ERROR");

        } catch (JSONException e) {

            return new HuntOutcome(null, "DATA_ERROR");

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

