package com.example.individual;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;

public class ScoreManager {

    private static final String PREF_NAME = "speedtap_scores";
    private static final int MAX_SCORES = 25; // ⬅ SAVE 25 SCORES

    private SharedPreferences prefs;

    public ScoreManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // -------------------------------------------------------------------------
    // Score Data Class
    // -------------------------------------------------------------------------
    public static class ScoreItem implements Comparable<ScoreItem> {
        public String name;
        public int score;

        public ScoreItem(String n, int s) {
            name = n;
            score = s;
        }

        @Override
        public int compareTo(ScoreItem other) {
            return Integer.compare(other.score, this.score); // high → low
        }
    }

    // -------------------------------------------------------------------------
    // Save new score
    // -------------------------------------------------------------------------
    public void saveScore(String name, int score) {

        ArrayList<ScoreItem> scores = getScores();

        // Add new entry
        scores.add(new ScoreItem(name, score));

        // Sort high → low
        Collections.sort(scores);

        // Trim list to max 25
        if (scores.size() > MAX_SCORES) {
            scores = new ArrayList<>(scores.subList(0, MAX_SCORES));
        }

        // Store back into SharedPreferences
        SharedPreferences.Editor editor = prefs.edit();

        for (int i = 0; i < scores.size(); i++) {
            editor.putString("name_" + i, scores.get(i).name);
            editor.putInt("score_" + i, scores.get(i).score);
        }

        editor.putInt("count", scores.size());
        editor.apply();
    }

    // -------------------------------------------------------------------------
    // Retrieve all scores (sorted)
    // -------------------------------------------------------------------------
    public ArrayList<ScoreItem> getScores() {

        ArrayList<ScoreItem> list = new ArrayList<>();

        int count = prefs.getInt("count", 0);

        for (int i = 0; i < count; i++) {
            String name = prefs.getString("name_" + i, "Player");
            int score = prefs.getInt("score_" + i, 0);

            list.add(new ScoreItem(name, score));
        }

        Collections.sort(list);

        return list;
    }

    // -------------------------------------------------------------------------
    // Check if score qualifies for top list
    // -------------------------------------------------------------------------
    public boolean isTopScore(int score) {
        ArrayList<ScoreItem> scores = getScores();

        if (scores.size() < MAX_SCORES) return true;

        return score > scores.get(scores.size() - 1).score;
    }
}
