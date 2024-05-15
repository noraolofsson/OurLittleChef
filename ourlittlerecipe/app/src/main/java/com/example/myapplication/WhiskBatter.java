package com.example.myapplication;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.graphics.Path;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

//simport java.nio.file.Path;

public class WhiskBatter extends OurActivities implements OurApplicationsGlobalState.MessageReceivedListener {
    //Global State
    private OurApplicationsGlobalState globalState;

    // Clickables
    private Button goback;

    private ImageView instructionIcon;
    private ImageView whisk;
    private ImageView bowl;
    private ConstraintLayout backgroundLayout;

    private VideoView videoView;
    private MediaPlayer mediaPlayer;

    //Other
    private int whiskcounter;
    private boolean startedCooking;






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("Loki", "started the whisk activity");
        super.onCreate(savedInstanceState);
        globalState = super.globalState;
        globalState.setMessageReceivedListener(this);
        setContentView(R.layout.activity_whisking);

        goback = findViewById(R.id.goback);
        bowl = findViewById(R.id.whiskbatter);
        whisk = findViewById(R.id.whisk);
        backgroundLayout = findViewById(R.id.background);
        whiskcounter = 0;
        instructionIcon = findViewById(R.id.instruction_icon);
        //imageDisplay = findViewById(R.id.whisk);
        videoView = findViewById(R.id.videoView);
        videoView.setVisibility(View.INVISIBLE);
        mediaPlayer = mediaPlayer.create(this, R.raw.swoosh_trimmed);

        setupGoBackButton();
        setupInstructionIcon();
        setupWhiskClick();

        }

    private void setupInstructionIcon() {
        instructionIcon.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                videoView.setVisibility(View.VISIBLE);
                String videoPath = "android.resource://" + getPackageName() + "/" + R.raw.batter_instructions;
                Uri videoUri = Uri.parse(videoPath);
                videoView.setVideoURI(videoUri);
                videoView.start();
                //videoView.setVisibility(View.INVISIBLE);
            }

        });

        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                // Hide the VideoView when playback is complete
                videoView.setVisibility(View.INVISIBLE);
            }
        });
    }

    private void setupWhiskClick() {
        bowl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mediaPlayer.start();
                animateWhisk();
                if (whiskcounter == 5) {
                        batterFinished();
                }
            }
        });
    }


    private void animateWhisk() {

        // Calculate the center of the circular path
        float centerX = 330f; //backgroundLayout.getX() + backgroundLayout.getWidth()/2f;
        float centerY = 400f; //backgroundLayout.getY() + backgroundLayout.getHeight()/2f;

        // Define the path for circular motion, centered around the whisk
        Path path = new Path();
        path.addCircle(centerX, centerY, 250, Path.Direction.CW); // Add circle with radius 50

        // Create an ObjectAnimator for rotation around the path
        ObjectAnimator animator = ObjectAnimator.ofFloat(whisk, "x", "y", path);
        animator.setDuration(300); // Set the duration of the animation
        animator.setRepeatCount(0); // Set it to repeat indefinitely
        animator.setRepeatMode(ObjectAnimator.RESTART); // Restart the animation when it finishes
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
            }
        });
        animator.start();
        whiskcounter++;
        Log.d("whiskbatter", "Xcoordinate of whisk: " + whisk.getX() + ", Ycoordinate of whisk: " + whisk.getY());
    }


    private void setupGoBackButton() {
        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void batterFinished() {
        Intent intent = new Intent(this, FinishedWhisking.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public void onMessageReceived(String message) {
        if (startedCooking) {
            animateWhisk();
            if (whiskcounter == 11) {
                batterFinished();
            }
        }
    }

    @Override
    protected void onDestroy() {
        //disconnectFromMQTT(); //decided to run this when whole app is terminated
        super.onDestroy();
        //soundPool.release();
    }

}
