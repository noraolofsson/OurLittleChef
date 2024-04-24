package com.example.myapplication;
import static android.system.Os.connect;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;


public class FinishedGame extends AppCompatActivity {
    private ImageView donePancake;
    private Button goback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finished);
        ImageView imageDisplay = findViewById(R.id.donePancake);
        imageDisplay.setImageResource(R.mipmap.done_pancake_foreground);

        goback = findViewById(R.id.goback);


        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(FinishedGame.this, MainActivity.class);
                startActivity(intent);

            }
        });
    }

    @Override
    public void onBackPressed() {
        // Create an intent to navigate back to the landing screen (MainActivity)
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        // Finish the current activity so it is removed from the stack
        finish();
    }



}
