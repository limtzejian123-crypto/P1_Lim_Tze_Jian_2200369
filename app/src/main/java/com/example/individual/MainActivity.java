package com.example.individual;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    Button btnStart, btnScores, btnExit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnStart = findViewById(R.id.btnStart);
        btnScores = findViewById(R.id.btnScores);
        btnExit = findViewById(R.id.btnExit);

        // open custom dialog
        btnStart.setOnClickListener(v -> showNameDialog());

        btnScores.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HighScoreActivity.class);
            startActivity(intent);
        });

        btnExit.setOnClickListener(v -> finishAffinity());
    }

    private void showNameDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_enter_name, null);
        EditText input = dialogView.findViewById(R.id.edtPlayerName);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        dialog.show();

        dialogView.findViewById(R.id.btnStartGame).setOnClickListener(v -> {
            String playerName = input.getText().toString().trim();
            if (playerName.isEmpty()) playerName = "Player";

            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("playerName", playerName);
            dialog.dismiss();
            startActivity(intent);
        });

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
    }

}
