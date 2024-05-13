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

    private void setupGoBackButton() {
        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /*private void animated whisk(imageView imageDisplay){

        //whisk.animate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Path path = new Path();
            path.arcTo(0f, 0f, 1000f, 1000f, 270f, -180f, true);
            ObjectAnimator animator = ObjectAnimator.ofFloat(whisk, View.X, View.Y, path);
            animator.setDuration(2000);
            animator.start();
        } else {
            // Create animator without using curved path
        } */
    /*private void setupWhiskStirring() {
        whisk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isStirring) {
                    animateWhisk();
                    isStirring = true;
                } else {
                    // Stop the animation or perform any other action if already stirring
                }
            }
        });
    }

    private void animateWhisk() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            RectF oval = new RectF(0f, 0f, 1000f, 1000f); // Define the oval shape
            Path path = Path.ofArc(oval, 270f, -180f); // Define the arc

            ObjectAnimator translationXAnimator = ObjectAnimator.ofFloat(whisk, View.TRANSLATION_X, View.TRANSLATION_Y, path);
            ObjectAnimator translationYAnimator = ObjectAnimator.ofFloat(whisk, View.TRANSLATION_Y, path);

            AnimatorSet animatorSet = new AnimatorSet();
            animatorSet.playTogether(translationXAnimator, translationYAnimator);
            animatorSet.setDuration(2000);
            animatorSet.start();

            animatorSet.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    isStirring = false; // Reset stirring status after animation ends
                    batterFinished(); // Perform action after stirring is complete
                }
            });
        } else {
            // Create animator without using curved path
        }
    } */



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
