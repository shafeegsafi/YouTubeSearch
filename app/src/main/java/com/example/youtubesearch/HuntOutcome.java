package com.example.youtubesearch;

import java.util.List;

public class HuntOutcome {

    private List<Clip> clips;
    private String errorMessage;

    public HuntOutcome(List<Clip> clips, String errorMessage) {
        this.clips = clips;
        this.errorMessage = errorMessage;
    }

    public List<Clip> getClips() {
        return clips;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isSuccessful() {
        return clips != null && errorMessage == null;
    }
}

