package com.example.individual;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private GridLayout gridLayout;
    private TextView timerText, txtLevel, txtScore;
    private ProgressBar timerBar;
    private Button btnPause;
    private View gameRoot;

    private int currentLevelIndex = 0;
    private final int[] levelTiles = {4, 9, 16, 25};
    private int score = 0;

    private CountDownTimer timer;
    private boolean isPaused = false;
    private long timeRemainingMs = 5000;

    private int highlightedIndex = -1;
    private final Random random = new Random();

    private MediaPlayer tapSound;
    private Vibrator vibrator;

    private String playerName = "Player";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameRoot = findViewById(R.id.gameRoot);
        gridLayout = findViewById(R.id.gridLayout);
        timerText = findViewById(R.id.timerText);
        timerBar = findViewById(R.id.timerBar);
        txtLevel = findViewById(R.id.txtLevel);
        txtScore = findViewById(R.id.txtScore);
        btnPause = findViewById(R.id.btnPause);
        ClickSound.init(this);


        // Initialize tap + ting sounds
        tapSound = MediaPlayer.create(this, R.raw.correct);
        SoundPlayer.init(this);

        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

        Intent intent = getIntent();
        if (intent != null) {
            String name = intent.getStringExtra("playerName");
            if (name != null && !name.trim().isEmpty()) {
                playerName = name.trim();
            }
        }

        btnPause.setOnClickListener(v -> togglePause());

        startLevelWithDialog();
    }

    private void applyLevelBackground() {
        switch (currentLevelIndex) {
            case 0:
                gameRoot.setBackgroundResource(R.drawable.bg_level1);
                break;
            case 1:
                gameRoot.setBackgroundResource(R.drawable.bg_level2);
                break;
            case 2:
                gameRoot.setBackgroundResource(R.drawable.bg_level3);
                break;
            case 3:
                gameRoot.setBackgroundResource(R.drawable.bg_level4);
                break;
        }
    }

    private void startLevelWithDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_level_start, null);

        TextView title = dialogView.findViewById(R.id.txtLevelTitle);
        TextView message = dialogView.findViewById(R.id.txtLevelMessage);
        TextView btnStart = dialogView.findViewById(R.id.btnLevelStart);

        int levelNumber = currentLevelIndex + 1;

        title.setText("LEVEL " + levelNumber);
        message.setText("Get ready, " + playerName + "!");

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        dialog.getWindow().setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(
                        android.graphics.Color.TRANSPARENT));

        dialog.show();

        btnStart.setOnClickListener(v -> {
            dialog.dismiss();
            startLevel();
        });
    }

    private void startLevel() {

        applyLevelBackground();

        txtLevel.setText("Level " + (currentLevelIndex + 1));

        buildGrid();

        timeRemainingMs = 5000;
        timerBar.setMax(5000);
        timerBar.setProgress(5000);

        startTimer();
    }

    private void buildGrid() {
        gridLayout.removeAllViews();

        int tiles = levelTiles[currentLevelIndex];
        int side = (int) Math.sqrt(tiles);

        gridLayout.setColumnCount(side);
        gridLayout.setRowCount(side);

        for (int i = 0; i < tiles; i++) {

            Button tile = new Button(this);
            tile.setBackgroundResource(R.drawable.tile_neon_default);

            int index = i;
            tile.setOnClickListener(v -> onTileClicked(index, tile));

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            params.setGravity(Gravity.FILL);

            tile.setLayoutParams(params);

            gridLayout.addView(tile);
        }

        highlightRandomTile();
    }

    private void onTileClicked(int index, Button tile) {
        if (isPaused) return;

        if (index == highlightedIndex) {

            score++;
            txtScore.setText("Score: " + score);

            ClickSound.playCorrect();   // 🔊 Correct sound

            tile.setBackgroundResource(R.drawable.tile_neon_highlight);

            highlightRandomTile();

        } else {

            ClickSound.playWrong();     // 🔊 Wrong sound

            if (vibrator != null && vibrator.hasVibrator()) {
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(120);
                }
            }
        }
    }


    private void highlightRandomTile() {
        int count = gridLayout.getChildCount();

        for (int i = 0; i < count; i++) {
            gridLayout.getChildAt(i).setBackgroundResource(R.drawable.tile_neon_default);
        }

        highlightedIndex = random.nextInt(count);
        gridLayout.getChildAt(highlightedIndex)
                .setBackgroundResource(R.drawable.tile_neon_highlight);
    }

    private void startTimer() {
        if (timer != null) timer.cancel();

        timerBar.setMax(5000);
        timerBar.setProgress((int) timeRemainingMs);

        timer = new CountDownTimer(timeRemainingMs, 20) {

            @Override
            public void onTick(long millisUntilFinished) {
                timeRemainingMs = millisUntilFinished;

                timerText.setText(String.format("Time: %.2fs", millisUntilFinished / 1000f));

                timerBar.setProgress((int) millisUntilFinished);
            }

            @Override
            public void onFinish() {
                timerBar.setProgress(0);
                showLevelEndDialog();
            }
        }.start();

        isPaused = false;
        btnPause.setText("Pause");
    }

    private void togglePause() {
        if (isPaused) {
            startTimer();
        } else {
            if (timer != null) timer.cancel();
            isPaused = true;
            btnPause.setText("Resume");
        }
    }

    private void showLevelEndDialog() {

        View view = getLayoutInflater().inflate(R.layout.dialog_level_end, null);

        TextView title = view.findViewById(R.id.txtLevelEndTitle);
        TextView scoreView = view.findViewById(R.id.txtLevelEndScore);
        TextView btnEnd = view.findViewById(R.id.btnLevelEnd);
        TextView btnNext = view.findViewById(R.id.btnNextLevel);

        title.setText("LEVEL " + (currentLevelIndex + 1) + " COMPLETE");
        scoreView.setText("Score: " + score);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create();

        dialog.show();

        btnEnd.setOnClickListener(v -> {
            dialog.dismiss();
            endGame();
        });

        if (currentLevelIndex == levelTiles.length - 1) {
            btnNext.setVisibility(View.GONE);
        }

        btnNext.setOnClickListener(v -> {
            dialog.dismiss();
            currentLevelIndex++;
            startLevelWithDialog();
        });
    }

    private void endGame() {

        if (timer != null) timer.cancel();

        ScoreManager manager = new ScoreManager(this);
        boolean isTop = manager.isTopScore(score);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_highscore, null);

        TextView title = dialogView.findViewById(R.id.txtHighTitle);
        TextView message = dialogView.findViewById(R.id.txtHighMessage);
        LinearLayout list = dialogView.findViewById(R.id.highScoreList);
        Button okBtn = dialogView.findViewById(R.id.btnHighOk);

        message.setText(playerName + ", you scored " + score + " points!");

        ArrayList<ScoreManager.ScoreItem> scores = manager.getScores();

        list.removeAllViews();
        for (ScoreManager.ScoreItem s : scores) {
            TextView row = new TextView(this);
            row.setText(s.name + " : " + s.score);
            row.setTextColor(Color.WHITE);
            row.setTextSize(16f);
            row.setPadding(10, 6, 10, 6);
            list.addView(row);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        dialog.show();

        okBtn.setOnClickListener(v -> {
            manager.saveScore(playerName, score);
            dialog.dismiss();
            finish();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (timer != null) {
            timer.cancel();
            isPaused = true;
            btnPause.setText("Resume");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        if (tapSound != null) {
            tapSound.release();
            tapSound = null;
        }
        SoundPlayer.release();
    }
}
