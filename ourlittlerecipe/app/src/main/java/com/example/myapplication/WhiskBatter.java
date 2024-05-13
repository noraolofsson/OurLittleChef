package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.file.Path;

public class WhiskBatter extends AppCompatActivity implements OurApplicationsGlobalState.MessageReceivedListener {
    //Global State
    private OurApplicationsGlobalState globalState;

    // Clickables
    private Button goback;
    private ImageView whisk;
    private ImageView imageDisplay;
    private boolean isStirring = false;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("Loki", "started the whisk activity");
        super.onCreate(savedInstanceState);
        globalState = ((OurApplicationsGlobalState) getApplication());
        globalState.setMessageReceivedListener(this);
        setContentView(R.layout.activity_whisking);

        goback = findViewById(R.id.goback);
        whisk = findViewById(R.id.whisk);
        //startCookingButton = findViewById(R.id.startCookingButton);
        //imageDisplay = findViewById(R.id.whisk);


        setupGoBackButton();
        //setupWhiskStirring();



    }
    private void setupWhiskClick() {
        whisk.setOnClickListener(view -> {
            Toast.makeText(WhiskBatter.this, "The batter is being stirred", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupGoBackButton() {
        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void animateWhisk(ImageView imageDisplay) {
        float moveDistance = 200f;
        whisk.animate()
                .translationYBy(-moveDistance)
                .setDuration(500)
                .withEndAction(() -> whisk.animate()
                        .translationYBy(moveDistance)
                        .setDuration(500)
                        .start())
                .start();
    }






    private void batterFinished() {
        Intent intent = new Intent(this, FryPancake.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public void onMessageReceived(String message) {

    }

    @Override
    protected void onDestroy() {
        //disconnectFromMQTT(); //decided to run this when whole app is terminated
        globalState.publish(globalState.pub_topic, "game ended");
        globalState.setMessageReceivedListener(null);
        super.onDestroy();
        //soundPool.release();
    }

}
