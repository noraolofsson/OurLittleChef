package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class TheGame extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thegame);

        ImageView startWhiskingImage = findViewById(R.id.startWhiskingImage);
        ImageView startFryingImage = findViewById((R.id.startFryingImage));
        Button goback = findViewById(R.id.goback);

        // Set OnClickListener on ImageView
        startWhiskingImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // launchWhiskBatter(v);
            }
        });

        startFryingImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchFryPancake(v);
            }
        });

        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }

    public void launchFryPancake(View view) {
        Intent i = new Intent(this, FryPancake.class);
        startActivity(i);
    }

    /*
     * public void launchWhiskBatter(View view) {
     * Intent i = new Intent(this, WhiskBatter.class);
     * startActivity(i);
     * }
     */

}
