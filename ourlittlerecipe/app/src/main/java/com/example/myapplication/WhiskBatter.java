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
        whiskcounter = 0;
        //startCookingButton = findViewById(R.id.startCookingButton);
        //imageDisplay = findViewById(R.id.whisk);

        setupGoBackButton();
        setupWhiskClick();

        }

    private void setupWhiskClick() {
        whisk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isStirring) {
                    animateWhisk();
                    isStirring = true;
                }
            }
        });
    }

    /*private void setupWhiskClick() {
        whisk.setOnClickListener(view -> {
            Toast.makeText(WhiskBatter.this, "The batter is being stirred", Toast.LENGTH_SHORT).show();
            animateWhisk(whisk);
        });
    }*/

    private void animateWhisk() {
        // Define the path for circular motion
        Path path = new Path();
        RectF oval = new RectF(this.whisk.getLeft() + 50, this.whisk.getTop() + 50, this.whisk.getRight() - 50, this.whisk.getBottom() - 50);
        path.addArc(oval, 0, 360);

        // Create an ObjectAnimator for rotation around the path
        ObjectAnimator animator = ObjectAnimator.ofFloat(whisk, whisk.X, whisk.Y, path);
        animator.setDuration(500); // Set the duration of the animation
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
        Intent intent = new Intent(this, FryPancake.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public void onMessageReceived(String message) {
        whiskcounter++;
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
