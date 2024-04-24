package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.media.AudioManager;
import android.media.Image;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Bundle;

import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.constraintlayout.widget.ConstraintLayout;
import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.Timer;


public class TheGame extends AppCompatActivity {

    //MQTT
    //notera att det som används på mqtt brokern är broker.hivemq.com 8884
    final String MQTT_HOST = "tcp://mqtt-dashboard.com:1883";
    private static final String CLIENT_ID = "OurLittleChef";
    private MqttAndroidClient androidMqttClient;
    private IMqttToken token;
    final String sub_topic = "mamn01/LOKI/arduino";
    final String pub_topic = "mamn01/LOKI/android";

    //Clickables
    private Button goback;
    private ImageView soundicon;
    private Button startCookingButton;

    //Timer
    private CountDownTimer countdownTimer;
    private PieCountdownView pieCountdownView;

    //Sound
    private MediaPlayer mediaPlayer;
    private MediaPlayer mediaPlayer2;
    private SoundPool soundPool = new SoundPool.Builder().setMaxStreams(1).build();
    private AudioManager audioManager;
    int soundId;

    //Pancake variables
    private ImageView spatel;
    private ImageView imageDisplay;
    private int pancakeStage = 0;
    private long lastFlipTime = 0;

    //???
    private ConstraintLayout layout;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("Loki", "started the pancake activity");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_the_game);

        connectMQTT();
        Log.d("mqtt", "got past the connect");


        //Assigning up a lot of variables
        //Views
        goback = findViewById(R.id.goback);
        soundicon = findViewById(R.id.soundicon);
        pieCountdownView = findViewById(R.id.pieView);
        layout = findViewById(R.id.rootLayout);
        spatel = findViewById(R.id.spatel);
        startCookingButton = findViewById(R.id.startCookingButton);
        imageDisplay = findViewById(R.id.pale_pancake);

        //Others
        mediaPlayer = MediaPlayer.create(this, R.raw.sound);
        audioManager = (AudioManager) getSystemService(this.AUDIO_SERVICE);
        soundId = soundPool.load(this, R.raw.cookingsound, 1);
        // Example to set the pie to 5 slices filled
        pieCountdownView.setCurrentSlice(5);

        setupSoundIcon();
        setupGoBackButton();
        setupStartCookingButton();
        setupSpatelClick();
        setupMQTTCallback();

        /*spatel.setOnClickListener(view -> {
            float originalY = spatel.getY(); // Get the original X position
            float moveDistance = 200f; // Set the distance to move
            spatel.animate()
                    .translationYBy(-moveDistance) // Move to the left
                    .setDuration(500) // Duration for one half of the movement
                    .withEndAction(() -> {
                        // Move back to the original position after the first half of the animation
                        spatel.animate()
                                .translationYBy(moveDistance) // Move to the right (back to original position)
                                .setDuration(500) // Duration for the second half of the movement
                                .start();
                    })
                    .start();
        });*/


        /*startCookingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageDisplay.setVisibility(View.VISIBLE);
                imageDisplay.setImageResource(R.mipmap.pale_pancake_foreground);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        // Change the image to the pancake image after a delay
                        imageDisplay.setImageResource(R.mipmap.medium_pancake_foreground);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                // Change the image to the pancake image after a delay
                                imageDisplay.setImageResource(R.mipmap.done_pancake_foreground);
                            }
                        }, 5000);
                    }
                }, 5000);

            }
        });*/



    }

    private void setupMQTTCallback() {
        androidMqttClient.setCallback(new MqttCallback() {
            @Override
            public void connectionLost(Throwable cause) {
            }
            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                Log.d("mqtt", "message received about: " + topic + " it said: " + new String(message.getPayload()).toLowerCase());
                String fromArd = new String(message.getPayload()).toLowerCase();
                startCooking(imageDisplay);
            }

                 @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
            }
        });
    }

    private void setupSpatelClick() {
        spatel.setOnClickListener(view -> {
            startCooking(imageDisplay);
        });
    }

    private void setupStartCookingButton() {
        startCookingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                pancakeStage = 1;
                imageDisplay.setVisibility(View.VISIBLE);
                imageDisplay.setImageResource(R.mipmap.pale_pancake_foreground);
                float volume = (float) audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) / audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                soundPool.play(soundId, volume, volume, 1, 100, 1f);
                lastFlipTime = System.currentTimeMillis();
                //MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.cookingsound);
                //mediaPlayer.start();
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
        });
    }

    private void setupGoBackButton() {
        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(TheGame.this, MainActivity.class);
                startActivity(intent);
                soundPool.stop(soundId);
                soundPool.release();


            }
        });
    }

    private void setupSoundIcon() {
        soundicon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    mediaPlayer.seekTo(0);
                } else {
                    mediaPlayer.start();
                }
            }
        });
    }


    public void connectMQTT() {
        try {
            // Set up the persistence layer
            MemoryPersistence persistence = new MemoryPersistence();

            // Initialize the MQTT client
            androidMqttClient = new MqttAndroidClient(this.getApplicationContext(), MQTT_HOST, CLIENT_ID, new MemoryPersistence());

            // Set up the connection options
            MqttConnectOptions connectOptions = new MqttConnectOptions();
            connectOptions.setCleanSession(true);

            // Connect to the broker
            token = androidMqttClient.connect(connectOptions);
            token.setActionCallback(new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    subscribe(sub_topic);
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    Log.d("mqtt", "no connection");
                }
            });
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }


    public void subscribe(String topic) {
        try {
            androidMqttClient.subscribe(topic,0);
        } catch (MqttException e) {
            // Handle the exception, log, or notify the user
            e.printStackTrace();
        }
    }
    @Override
    protected void onDestroy() {
        disconnect();
        super.onDestroy();
        soundPool.release();

    }
    public void disconnect() {
        try {
            androidMqttClient.disconnect();
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    public void startCooking(ImageView imageDisplay) {
        long currentTime = System.currentTimeMillis();
        if ((currentTime - lastFlipTime) < 10000) {

            if (mediaPlayer2 == null || !mediaPlayer2.isPlaying()) {
                mediaPlayer2 = MediaPlayer.create(TheGame.this, R.raw.notready);
                mediaPlayer2.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mp) {
                        mp.release();
                    }
                });
                mediaPlayer2.start();
            }
            Toast.makeText(TheGame.this, "The pancake is not ready to be flipped", Toast.LENGTH_SHORT).show();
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
            countdownTimer.start();
            animateSpatel(imageDisplay);
            lastFlipTime = currentTime;
        }
    }

    private void checkPancakeDone() {
        if (pancakeStage >= 3) {
            Toast.makeText(TheGame.this, "The pancake is done!", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, FinishedGame.class);
            startActivity(i);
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
                        }).start()).start();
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

}
