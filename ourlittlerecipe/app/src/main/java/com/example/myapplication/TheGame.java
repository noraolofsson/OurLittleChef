package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.media.Image;
import android.media.MediaPlayer;
import android.os.Bundle;

import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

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


public class TheGame extends AppCompatActivity {

    final String MQTT_HOST = "tcp://mqtt-dashboard.com:1883";
    //notera att det som används på mqtt brokern är broker.hivemq.com 8884
    private static final String CLIENT_ID = "OurLittleChef";
    private MqttAndroidClient androidMqttClient;
    private IMqttToken token;

    private Button goback;
    final String sub_topic = "mamn01/LOKI/arduino";
    final String pub_topic = "mamn01/LOKI/android";
    private TextView ardMessage;

    private Button startCookingButton;
    private ImageView spatel;
    private TextView descMessage;
    private ConstraintLayout layout;
    private int pancakeStage = 0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("mqtt", "started the new activitiy");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_the_game);
        connect();
        Log.d("mqtt", "got past the connect");

        goback = findViewById(R.id.goback);

        spatel = findViewById(R.id.spatel);

        goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(TheGame.this, MainActivity.class);
                startActivity(intent);

            }
        });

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

        Button startCookingButton = findViewById(R.id.startCookingButton);
        ImageView imageDisplay = findViewById(R.id.pale_pancake);

        startCookingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Only show the initial pancake stage when the game starts
                pancakeStage = 1; // Set game to start at the first stage
                imageDisplay.setVisibility(View.VISIBLE);
                imageDisplay.setImageResource(R.mipmap.pale_pancake_foreground);
                playSound();
                //MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.cookingsound);
                //mediaPlayer.start();
            }
        });

        ImageView spatel = findViewById(R.id.spatel);
        spatel.setOnClickListener(view -> {
            float originalY = spatel.getY(); // Get the original Y position
            float moveDistance = 200f; // Set the distance to move

            // Animation for spatula movement
            spatel.animate()
                    .translationYBy(-moveDistance) // Move up
                    .setDuration(500) // Duration for one half of the movement
                    .withEndAction(() -> {
                        // Move back to the original position after the first half of the animation
                        spatel.animate()
                                .translationYBy(moveDistance) // Move down (back to original position)
                                .setDuration(500) // Duration for the second half of the movement
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        // Change the pancake image based on the stage after spatula movement
                                        switch (pancakeStage) {
                                            case 1:
                                                imageDisplay.setImageResource(R.mipmap.medium_pancake_foreground);
                                                pancakeStage++;
                                                break;
                                            case 2:
                                                imageDisplay.setImageResource(R.mipmap.done_pancake_foreground);
                                                pancakeStage++;
                                                break;
                                            default:
                                                // Optional: Do something when the game is over or reset
                                                break;
                                        }
                                    }
                                })
                                .start();
                    })
                    .start();
        });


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

        layout = findViewById(R.id.rootLayout);
        ardMessage = findViewById(R.id.ardText);
        //descMessage = findViewById(R.id.desc);

         androidMqttClient.setCallback(new MqttCallback() {
        @Override
        public void connectionLost(Throwable cause) {
        }
        @Override
        public void messageArrived(String topic, MqttMessage message) throws Exception {
            Log.d("mqtt", "message received about: " + topic + " it said: " + new String(message.getPayload()).toLowerCase());
            String fromArd = new String(message.getPayload()).toLowerCase();
            ardMessage.setText(fromArd);

        }

             @Override
        public void deliveryComplete(IMqttDeliveryToken token) {
        }
        });

    }


    public void connect() {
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

    public void publish(String topic, String payload){
        try {
            MqttMessage mqttMessage = new MqttMessage(payload.getBytes());
            androidMqttClient.publish(topic, mqttMessage);
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    public void playSound() {
        final MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.cookingsound);
        mediaPlayer.start();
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

    }
    public void disconnect() {
        try {
            androidMqttClient.disconnect();
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

}
