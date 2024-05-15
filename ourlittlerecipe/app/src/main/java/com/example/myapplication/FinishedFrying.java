package com.example.myapplication;

import static android.system.Os.connect;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

public class FinishedFrying extends OurActivities {
    private ImageView donePancake;
    private Button goback;

    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finished_frying);
        ImageView imageDisplay = findViewById(R.id.donePancake);
        imageDisplay.setImageResource(R.mipmap.done_pancake_foreground);

        goback = findViewById(R.id.goback);

        mediaPlayer = mediaPlayer.create(this, R.raw.finished);
        mediaPlayer.start();

        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    @Override
    public void onBackPressed() {
        mediaPlayer.stop();
        // Create an intent to navigate back to the landing screen (MainActivity)
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        // Finish the current activity so it is removed from the stack
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mediaPlayer.release();
    }
}
