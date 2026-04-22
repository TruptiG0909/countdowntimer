package com.androidstudio.countdown_timer;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etMinutes, etSeconds;
    TextView tvTimer;
    Button btnStart, btnPause, btnReset;

    CountDownTimer countDownTimer;
    long timeLeftMillis = 0;
    boolean isRunning = false;
    boolean isPaused  = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etMinutes = findViewById(R.id.etMinutes);
        etSeconds = findViewById(R.id.etSeconds);
        tvTimer   = findViewById(R.id.tvTimer);
        btnStart  = findViewById(R.id.btnStart);
        btnPause  = findViewById(R.id.btnPause);
        btnReset  = findViewById(R.id.btnReset);

        btnPause.setEnabled(false);
        btnReset.setEnabled(false);

        btnStart.setOnClickListener(v -> startTimer());
        btnPause.setOnClickListener(v -> pauseResumeTimer());
        btnReset.setOnClickListener(v -> resetTimer());
    }

    // ── Start ─────────────────────────────────────────────────────────────────

    private void startTimer() {
        if (isRunning) return;

        String minStr = etMinutes.getText().toString().trim();
        String secStr = etSeconds.getText().toString().trim();

        if (minStr.isEmpty() && secStr.isEmpty()) {
            Toast.makeText(this, "Please enter minutes or seconds", Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes = minStr.isEmpty() ? 0 : Integer.parseInt(minStr);
        int seconds = secStr.isEmpty() ? 0 : Integer.parseInt(secStr);

        if (minutes == 0 && seconds == 0) {
            Toast.makeText(this, "Time cannot be zero", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isPaused) {
            timeLeftMillis = (minutes * 60L + seconds) * 1000L;
        }

        runTimer();

        btnStart.setEnabled(false);
        btnPause.setEnabled(true);
        btnReset.setEnabled(true);
        etMinutes.setEnabled(false);
        etSeconds.setEnabled(false);
    }

    // ── Core CountDownTimer ───────────────────────────────────────────────────

    private void runTimer() {
        countDownTimer = new CountDownTimer(timeLeftMillis, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateTimerDisplay(millisUntilFinished);

                // Turn red in last 10 seconds
                if (millisUntilFinished <= 10_000) {
                    tvTimer.setTextColor(Color.RED);
                } else {
                    tvTimer.setTextColor(Color.parseColor("#1D9E75"));
                }
            }

            @Override
            public void onFinish() {
                tvTimer.setText("00:00");
                tvTimer.setTextColor(Color.RED);
                Toast.makeText(MainActivity.this, "Time's up!", Toast.LENGTH_LONG).show();
                resetState();
            }
        }.start();

        isRunning = true;
    }

    // ── Pause / Resume ────────────────────────────────────────────────────────

    private void pauseResumeTimer() {
        if (isRunning) {
            countDownTimer.cancel();
            isRunning = false;
            isPaused  = true;
            btnPause.setText("Resume");
            btnStart.setEnabled(false);
        } else {
            runTimer();
            isPaused = false;
            btnPause.setText("Pause");
        }
    }

    // ── Reset ─────────────────────────────────────────────────────────────────

    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        resetState();
        tvTimer.setText("00:00");
        tvTimer.setTextColor(Color.parseColor("#1D9E75"));
        etMinutes.setText("");
        etSeconds.setText("");
    }

    private void resetState() {
        isRunning = false;
        isPaused  = false;
        timeLeftMillis = 0;
        btnStart.setEnabled(true);
        btnPause.setEnabled(false);
        btnPause.setText("Pause");
        btnReset.setEnabled(false);
        etMinutes.setEnabled(true);
        etSeconds.setEnabled(true);
    }

    // ── Display helper ────────────────────────────────────────────────────────

    private void updateTimerDisplay(long millis) {
        int minutes = (int) (millis / 1000) / 60;
        int seconds = (int) (millis / 1000) % 60;
        tvTimer.setText(String.format("%02d:%02d", minutes, seconds));
    }

    // ── Lifecycle: clean up timer if app is closed ────────────────────────────

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}