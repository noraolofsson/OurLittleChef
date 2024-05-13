package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.graphics.Path;

import androidx.appcompat.app.AppCompatActivity;

//simport java.nio.file.Path;

public class WhiskBatter extends AppCompatActivity implements OurApplicationsGlobalState.MessageReceivedListener {
    //Global State
    private OurApplicationsGlobalState globalState;

    // Clickables
    private Button goback;
    private ImageView whisk;
    private ImageView bowl;
    private ImageView imageDisplay;
    private boolean isStirring = false;

    private int whiskcounter;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("Loki", "started the whisk activity");
        super.onCreate(savedInstanceState);
        globalState = ((OurApplicationsGlobalState) getApplication());
        globalState.setMessageReceivedListener(this);
        setContentView(R.layout.activity_whisking);

        goback = findViewById(R.id.goback);
        whisk = findViewById(R.id.whisk);
        bowl = findViewById(R.id.whiskbatter);
        whiskcounter = 0;
        //startCookingButton = findViewById(R.id.startCookingButton);
        //imageDisplay = findViewById(R.id.whisk);

        setupGoBackButton();
        setupWhiskClick();

        }

    private void setupWhiskClick() {
        bowl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    animateWhisk();
                    /*if (whiskcounter == 5) {
                        batterFinished();
                    }*/
            }
        });
    }


    private void animateWhisk() {

        // Calculate the center of the circular path
        float centerX = bowl.getX() + ((float) bowl.getWidth())/4;
        float centerY = bowl.getY() + ((float) bowl.getHeight())/4;

        // Define the path for circular motion, centered around the whisk
        Path path = new Path();
        path.addCircle(centerX, centerY, 250, Path.Direction.CW); // Add circle with radius 50

        // Create an ObjectAnimator for rotation around the path
        ObjectAnimator animator = ObjectAnimator.ofFloat(whisk, "x", "y", path);
        animator.setDuration(250); // Set the duration of the animation
        animator.setRepeatCount(1); // Set it to repeat indefinitely
        animator.setRepeatMode(ObjectAnimator.RESTART); // Restart the animation when it finishes
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                isStirring = false;
            }
        });
        animator.start();
        path.moveTo(centerX, centerY); // Move to the center
        whiskcounter++;
    }


/*
    private void animateWhisk() {
        // Calculate the center of the circular path
        float centerX = whisk.getX() + whisk.getWidth() / 2f;
        float centerY = whisk.getY() + whisk.getHeight() / 2f;

        // Define the path for circular motion
        Path path = new Path();
        RectF oval = new RectF(this.whisk.getLeft() + 20, this.whisk.getTop() + 20, this.whisk.getRight() - 20, this.whisk.getBottom() - 20);
        path.addArc(oval, 0, 360);

        // Create an ObjectAnimator for rotation around the path
        ObjectAnimator animator = ObjectAnimator.ofFloat(whisk, whisk.X, whisk.Y, path);
        animator.setDuration(250); // Set the duration of the animation
        animator.setRepeatCount(1); // Set it to repeat indefinitely
        animator.setRepeatMode(ObjectAnimator.RESTART); // Restart the animation when it finishes
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                isStirring = false;
            }
        });
        animator.start();
        whiskcounter++;
    }
*/


    private void setupGoBackButton() {
        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void batterFinished() {
        Intent intent = new Intent(this, FryPancake.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public void onMessageReceived(String message) {
        animateWhisk();
        if (whiskcounter == 11) {
            //batterFinished();
        }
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
