package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Bundle;

import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.constraintlayout.widget.ConstraintLayout;

public class FryPancake extends OurActivities implements OurApplicationsGlobalState.MessageReceivedListener {

    //Global State
    private OurApplicationsGlobalState globalState;

    // Clickables
    private Button goback;
    private ImageView batterInstructionIcon;
    private ImageView fryingInstructionIcon;

    // Timer
    private CountDownTimer countdownTimer;
    private PieCountdownView pieCountdownView;

    // Sound
    private MediaPlayer mediaPlayer;
    private MediaPlayer mediaPlayer2;
    private SoundPool soundPool = new SoundPool.Builder().setMaxStreams(1).build();
    private AudioManager audioManager;
    int soundId;

    // Drawables
    private Drawable originalIcon;
    private Drawable greyedOutIcon;

    // Pancake variables
    private ImageView spatel;
    private ImageView imageDisplay;
    private int pancakeStage = 0;
    private long lastFlipTime = 0;

    private VideoView videoView;

    private boolean batterAdded;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("Loki", "started the pancake activity");
        super.onCreate(savedInstanceState);
        globalState = super.globalState;
        globalState.setMessageReceivedListener(this);
        setContentView(R.layout.activity_frypancake);

        // Assigning up a lot of variables
        // Views
        goback = findViewById(R.id.goback);
        batterInstructionIcon = findViewById(R.id.batter_instruction_icon);
        fryingInstructionIcon = findViewById(R.id.frying_instruction_icon);
        fryingInstructionIcon.setColorFilter(Color.GRAY, PorterDuff.Mode.SRC_IN);
        pieCountdownView = findViewById(R.id.pieView);
        spatel = findViewById(R.id.spatel);
        imageDisplay = findViewById(R.id.pale_pancake);
        videoView = findViewById(R.id.video_view);
        videoView.setVisibility(View.INVISIBLE);
        batterAdded = false;

        // Others
        mediaPlayer = MediaPlayer.create(this, R.raw.sound);
        audioManager = (AudioManager) getSystemService(this.AUDIO_SERVICE);
        soundId = soundPool.load(this, R.raw.cookingsound, 1);
        // Example to set the pie to 5 slices filled
        pieCountdownView.setCurrentSlice(0);

        // Setting up callbacks
        setupBatterIcon();
        setupGoBackButton();
        setupSpatelClick();

        globalState.setMessageReceivedListener(this);
    }

    private void setupSpatelClick() {
        spatel.setOnClickListener(view -> {
            if(!batterAdded) {
                addBatter();
            } else {
                if(pancakeStage != 0) {
                    startCooking(imageDisplay);
                }
            }
        });
    }

    private void addBatter(){
        Log.d("mqtt", "addBatter runs");
        if (!batterAdded){
            Log.d("mqtt", "!clicked");
            // startCookingButton.setEnabled(true);
            pancakeStage = 1;
            imageDisplay.setVisibility(View.VISIBLE);
            imageDisplay.setImageResource(R.mipmap.pale_pancake_foreground);
            float volume = (float) audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                    / audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            soundPool.play(soundId, volume, volume, 1, 100, 1f);
            lastFlipTime = System.currentTimeMillis();
            // MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.cookingsound);
            // mediaPlayer.start();
            batterAdded = true;
            startPieCountDown();
            batterInstructionIcon.setColorFilter(Color.GRAY, PorterDuff.Mode.SRC_IN);
            fryingInstructionIcon.setColorFilter(null);
            setupFryingIcon();
        }
    }


    private void startPieCountDown() {
        new CountDownTimer(10000, 1000) { // 10 seconds total, 1 second tick interval
            int count = 1;

            @Override
            public void onTick(long millisUntilFinished) {
                pieCountdownView.setCurrentSlice(count++);
            }

            @Override
            public void onFinish() {
                pieCountdownView.setCurrentSlice(10); // Ensure the final slice is drawn
                // You can also perform additional actions when the timer finishes
            }
        }.start();
    }

    private void setupGoBackButton() {
        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                soundPool.stop(soundId);
                soundPool.release();
                mediaPlayer.stop();
                finish();

            }
        });
    }

    private void setupBatterIcon() {
        batterInstructionIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                videoView.setVisibility(View.VISIBLE);
                int instructionVideo = R.raw.batter_instructions;
                String videoPath = "android.resource://" + getPackageName() + "/" + instructionVideo;
                Uri videoUri = Uri.parse(videoPath);
                videoView.setVideoURI(videoUri);
                videoView.start();
            }
        });

        videoView.setOnClickListener(view -> videoView.setVisibility(View.INVISIBLE));

        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                // Hide the VideoView when playback is complete
                videoView.setVisibility(View.INVISIBLE);
            }
        });
    }

    private void setupFryingIcon() {
        fryingInstructionIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                videoView.setVisibility(View.VISIBLE);
                int instructionVideo = R.raw.frying_instructions;
                String videoPath = "android.resource://" + getPackageName() + "/" + instructionVideo;
                Uri videoUri = Uri.parse(videoPath);
                videoView.setVideoURI(videoUri);
                videoView.start();
            }
        });

        videoView.setOnClickListener(view -> videoView.setVisibility(View.INVISIBLE));

        batterInstructionIcon.setOnClickListener(null);
    }

    public void startCooking(ImageView imageDisplay) {
        long currentTime = System.currentTimeMillis();
        if ((currentTime - lastFlipTime) < 10000) {

            if (mediaPlayer2 == null || !mediaPlayer2.isPlaying()) {
                mediaPlayer2 = MediaPlayer.create(FryPancake.this, R.raw.notready);
                mediaPlayer2.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mp) {
                        mp.reset();
                    }
                });
                mediaPlayer2.start();
            }
            Toast.makeText(FryPancake.this, "The pancake is not ready to be flipped", Toast.LENGTH_SHORT).show();
        } else {

            if (countdownTimer != null) {
                countdownTimer.cancel();
            }
            countdownTimer = new CountDownTimer(10000, 1000) { // 10 seconds total, 1 second tick interval
                int count = 1;

                @Override
                public void onTick(long millisUntilFinished) {
                    pieCountdownView.setCurrentSlice(count++);
                }

                @Override
                public void onFinish() {
                    pieCountdownView.setCurrentSlice(10);

                    checkPancakeDone();
                }
            };
            if (batterAdded) {
                countdownTimer.start();
                animateSpatel(imageDisplay);
                lastFlipTime = currentTime;
            }
        }
    }

    private void checkPancakeDone() {
        if (pancakeStage >= 3) {
            Toast.makeText(FryPancake.this, "The pancake is done!", Toast.LENGTH_SHORT).show();
            soundPool.stop(soundId);
            mediaPlayer.stop();

            Intent intent = new Intent(this, FinishedFrying.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        }
    }

    private void animateSpatel(ImageView imageDisplay) {
        float moveDistance = 200f;
        spatel.animate()
                .translationYBy(-moveDistance)
                .setDuration(500)
                .withEndAction(() -> spatel.animate()
                        .translationYBy(moveDistance)
                        .setDuration(500)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                updatePancakeStage(imageDisplay);
                            }
                        }).start())
                .start();
    }

    private void updatePancakeStage(ImageView imageDisplay) {
        switch (pancakeStage) {
            case 1:
                imageDisplay.setImageResource(R.mipmap.medium_pancake_foreground);
                break;
            case 2:
                imageDisplay.setImageResource(R.mipmap.done_pancake_foreground);
                break;
        }
        if (pancakeStage < 3) {
            pancakeStage++;
        }
    }

    @Override
    public void onMessageReceived(String message) {
        Log.d("mqtt", "got a fry message");
        if (!batterAdded){
            addBatter();
            Log.d("mqtt", "added batter");
            globalState.publish(globalState.pub_topic, "fry game started", 1);
        } else {
            startCooking(imageDisplay);
        }
    }

    @Override
    protected void onDestroy() {
        //globalState.disconnectFromMQTT(); //this is ran when the whole app is terminated instead (check ourappglobstate)
        super.onDestroy();
        soundPool.release();
    }

}
