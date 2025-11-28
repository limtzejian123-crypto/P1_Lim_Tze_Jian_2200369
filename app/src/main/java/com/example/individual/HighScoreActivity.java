package com.example.individual;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class HighScoreActivity extends AppCompatActivity {

    private LinearLayout scoreList;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_highscore);

        // FIX: Correct view type
        scoreList = findViewById(R.id.scoreList);
        btnBack = findViewById(R.id.btnBack);

        loadScores();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadScores() {
        ScoreManager manager = new ScoreManager(this);
        ArrayList<ScoreManager.ScoreItem> scores = manager.getScores();

        scoreList.removeAllViews();

        for (int i = 0; i < scores.size(); i++) {

            ScoreManager.ScoreItem s = scores.get(i);
            int position = i + 1;

            // Inflate row layout
            View row = getLayoutInflater().inflate(R.layout.leaderboard_row, scoreList, false);

            TextView txtRank = row.findViewById(R.id.txtRank);
            TextView txtPlayer = row.findViewById(R.id.txtNameScore);
            ImageView medalIcon = row.findViewById(R.id.iconMedal);

            txtRank.setText("#" + position);
            txtPlayer.setText(s.name + " – " + s.score);

            if (position == 1) {
                medalIcon.setVisibility(View.VISIBLE);
                medalIcon.setImageResource(R.drawable.ic_gold);
                txtRank.setTextColor(0xFFFFD700);
            }
            else if (position == 2) {
                medalIcon.setVisibility(View.VISIBLE);
                medalIcon.setImageResource(R.drawable.ic_silver);
                txtRank.setTextColor(0xFFC0C0C0);
            }
            else if (position == 3) {
                medalIcon.setVisibility(View.VISIBLE);
                medalIcon.setImageResource(R.drawable.ic_bronze);
                txtRank.setTextColor(0xFFCD7F32);
            }
            else {
                medalIcon.setVisibility(View.GONE);
                txtRank.setTextColor(0xFFFFFFFF);
            }

            row.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_left));

            scoreList.addView(row);
        }
    }
}
