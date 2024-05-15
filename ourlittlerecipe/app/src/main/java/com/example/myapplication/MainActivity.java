package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private ImageView logo;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        logo = findViewById(R.id.logo);
        mediaPlayer = mediaPlayer.create(this, R.raw.homepage);
        mediaPlayer.start();
    }

    public void launchGame(View view) {
        mediaPlayer.stop();
        Intent i = new Intent(this, TheGame.class);
        startActivity(i);
    }
}




