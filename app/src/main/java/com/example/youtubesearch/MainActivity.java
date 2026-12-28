package com.example.youtubesearch;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.youtubesearch.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

import android.widget.ArrayAdapter;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ClipFeedAdapter adapter;
    private List<Clip> clips;
    private List<Clip> allClips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        clips = new ArrayList<>();
        allClips = new ArrayList<>();

        adapter = new ClipFeedAdapter(clips);

        binding.clipFeed.setLayoutManager(
                new LinearLayoutManager(this)
        );
        binding.clipFeed.setAdapter(adapter);

        ArrayAdapter<CharSequence> filterAdapter =
                new ArrayAdapter<>(
                        this,
                        R.layout.item_date_filter,
                        getResources().getTextArray(R.array.date_filter_options)
                );

        filterAdapter.setDropDownViewResource(
                R.layout.item_date_filter
        );

        binding.dateFilter.setAdapter(filterAdapter);

        binding.dateFilter.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        filterClips(position);
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        binding.radarSpinner.setVisibility(android.view.View.GONE);

        binding.huntGoButton.setOnClickListener(v -> startSearch());

        binding.huntField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {

                startSearch();
                return true;
            }
            return false;
        });

        binding.huntField.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    clips.clear();
                    allClips.clear();
                    adapter.notifyDataSetChanged();
                    hideWhisper();
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    private void startSearch() {

        String query = binding.huntField.getText().toString().trim();

        if (query.isEmpty()) {
            clips.clear();
            allClips.clear();
            adapter.notifyDataSetChanged();
            showWhisper(R.string.whisper_empty);
            return;
        }

        if (!isInternetAvailable()) {
            showWhisper(R.string.whisper_offline);
            return;
        }

        hideKeyboard();

        binding.whisperText.setText("");
        binding.radarSpinner.setVisibility(android.view.View.VISIBLE);
        binding.huntGoButton.setEnabled(false);

        new ClipHuntTask(outcome -> {
            hideWhisper();
            binding.radarSpinner.setVisibility(android.view.View.GONE);
            binding.huntGoButton.setEnabled(true);

            if (outcome.isSuccessful()) {
                allClips.clear();
                allClips.addAll(outcome.getClips());

                clips.clear();
                clips.addAll(allClips);

                adapter.notifyDataSetChanged();
                hideWhisper();

            } else {
                clips.clear();
                adapter.notifyDataSetChanged();

                showError(outcome.getErrorMessage());
            }

        }).execute(query);
    }

    private void showError(String error) {

        if (error == null) {
            binding.whisperText.setText(R.string.whisper_offline);
            return;
        }

        switch (error) {
            case "NO_RESULTS":
                showWhisper(R.string.whisper_nothing);
                break;

            case "API_KEY_MISSING":
                showWhisper(R.string.whisper_key_missing);
                break;

            case "API_KEY_INVALID":
                showWhisper(R.string.whisper_key_bad);
                break;

            case "EMPTY_INPUT":
                showWhisper(R.string.whisper_empty);
                break;

            default:
                showWhisper(R.string.whisper_offline);
                break;
        }
    }

    private boolean isInternetAvailable() {

        ConnectivityManager connectivityManager =
                (ConnectivityManager) getSystemService(
                        Context.CONNECTIVITY_SERVICE
                );

        if (connectivityManager == null) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = connectivityManager.getActiveNetwork();

            if (network == null) {
                return false;
            }

            NetworkCapabilities capabilities =
                    connectivityManager.getNetworkCapabilities(network);

            return capabilities != null
                    && capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET
            );
        }

        android.net.NetworkInfo networkInfo =
                connectivityManager.getActiveNetworkInfo();

        return networkInfo != null && networkInfo.isConnected();
    }

    private void hideKeyboard() {

        InputMethodManager manager =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE
                );

        if (manager != null) {
            manager.hideSoftInputFromWindow(
                    binding.huntField.getWindowToken(),
                    0
            );
        }
    }

    private void showWhisper(int messageResId) {
        binding.whisperText.setText(messageResId);
        binding.whisperText.setVisibility(View.VISIBLE);
    }

    private void hideWhisper() {
        binding.whisperText.setVisibility(View.GONE);
    }

    private void filterClips(int position) {

        clips.clear();

        if (position == 0) {
            clips.addAll(allClips);
        } else {

            java.util.Calendar calendar =
                    java.util.Calendar.getInstance();

            long currentTime = calendar.getTimeInMillis();
            long startTime;

            if (position == 1) {

                calendar.set(
                        java.util.Calendar.HOUR_OF_DAY, 0);
                calendar.set(java.util.Calendar.MINUTE, 0);
                calendar.set(java.util.Calendar.SECOND, 0);
                calendar.set(java.util.Calendar.MILLISECOND, 0);

                startTime = calendar.getTimeInMillis();

            } else if (position == 2) {

                calendar.add(java.util.Calendar.DAY_OF_YEAR, -7);
                startTime = calendar.getTimeInMillis();

            } else {

                calendar.add(java.util.Calendar.DAY_OF_YEAR, -30);
                startTime = calendar.getTimeInMillis();
            }

            java.text.SimpleDateFormat dateFormat =
                    new java.text.SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss'Z'",
                            java.util.Locale.US);

            dateFormat.setTimeZone(
                    java.util.TimeZone.getTimeZone("UTC"));

            for (Clip clip : allClips) {
                try {
                    java.util.Date publishedDate =
                            dateFormat.parse(clip.getPublishedAt());

                    if (publishedDate != null) {
                        long publishedTime =
                                publishedDate.getTime();

                        if (publishedTime >= startTime
                                && publishedTime <= currentTime) {
                            clips.add(clip);
                        }
                    }

                } catch (java.text.ParseException e) {
                    e.printStackTrace();
                }
            }
        }

        adapter.notifyDataSetChanged();
    }
}
