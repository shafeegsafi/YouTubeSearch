package com.example.youtubesearch;

import android.os.AsyncTask;

public class ClipHuntTask extends AsyncTask<String, Void, HuntOutcome> {

    private OnHuntFinishedListener listener;

    public interface OnHuntFinishedListener {
        void onHuntFinished(HuntOutcome outcome);
    }

    public ClipHuntTask(OnHuntFinishedListener listener) {
        this.listener = listener;
    }

    @Override
    protected HuntOutcome doInBackground(String... queries) {

        if (queries == null || queries.length == 0) {
            return new HuntOutcome(null, "EMPTY_INPUT");
        }

        return ClipRadar.searchClips(queries[0]);
    }

    @Override
    protected void onPostExecute(HuntOutcome outcome) {

        if (listener != null) {
            listener.onHuntFinished(outcome);
        }
    }
}

