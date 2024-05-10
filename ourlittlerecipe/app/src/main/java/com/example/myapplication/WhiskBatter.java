package com.example.myapplication;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.file.Path;

public class WhiskBatter extends AppCompatActivity implements OurApplicationsGlobalState.MessageReceivedListener {
    private OurApplicationsGlobalState globalState;
    private Button goback;
    private ImageView whisk;
    private ImageView imageDisplay;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        globalState = ((OurApplicationsGlobalState) getApplication());
        globalState.setMessageReceivedListener(this);
        setContentView(R.layout.activity_whisking);

        goback = findViewById(R.id.goback);
        whisk = findViewById(R.id.whisk);

        setupGoBackButton();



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
        }

    }*/

    private void batterFinished() {
        Intent intent = new Intent(this, FryPancake.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public void onMessageReceived(String message) {

    }

}
