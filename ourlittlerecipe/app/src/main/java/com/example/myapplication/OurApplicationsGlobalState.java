package com.example.myapplication;

import android.app.Application;
import android.util.Log;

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
import java.util.TimerTask;

public class OurApplicationsGlobalState extends Application {
    private MessageReceivedListener listener;

    // MQTT
    // notera att det som används på mqtt brokern är broker.hivemq.com 8884
    final String MQTT_HOST = "tcp://broker.emqx.io:1883";
    //final String MQTT_HOST = "tcp://mqtt-dashboard.com:1883";
    private static final String CLIENT_ID = "OurLittleChef";
    private MqttAndroidClient androidMqttClient;
    private IMqttToken token;
    final String sub_topic = "lokiArduino";
    final String pub_topic = "lokiAndroid";

    // Define interface for message received callback
    public interface MessageReceivedListener {
        void onMessageReceived(String message);
    }

    public void setMessageReceivedListener(MessageReceivedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        connectMQTT();
        Log.d("mqtt", "got past the connect");
        setupMQTTCallback();
        startPingTimer();

    }

    // Method to start a timer for sending ping messages periodically
    private void startPingTimer() {
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                sendKeepAlive();
            }
        }, 0, 10000);
    }

    // Method to send a ping message to the broker
    private void sendKeepAlive() {
        try {
            if (androidMqttClient != null && androidMqttClient.isConnected()) {
                // Publish an empty message to the keep-alive topic
                androidMqttClient.publish("stay alive", new MqttMessage());
            }
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    public void connectMQTT() {
        try {
            // Set up the persistence layer
            MemoryPersistence persistence = new MemoryPersistence();

            // Initialize the MQTT client
            androidMqttClient = new MqttAndroidClient(this.getApplicationContext(), MQTT_HOST, CLIENT_ID,
                    new MemoryPersistence());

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

    private void setupMQTTCallback() {
        androidMqttClient.setCallback(new MqttCallback() {
            @Override
            public void connectionLost(Throwable cause) {
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) throws Exception {
                Log.d("mqtt", "message received about: " + topic + " it said: "
                        + new String(message.getPayload()).toLowerCase());
                String fromArd = new String(message.getPayload()).toLowerCase();
                // Handle message arrival
                if (listener != null) {
                    Log.d("mqtt", "listener works");
                    listener.onMessageReceived(fromArd);
                }
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
            }
        });
    }

    public void subscribe(String topic) {
        try {
            androidMqttClient.subscribe(topic, 0);
        } catch (MqttException e) {
            // Handle the exception, log, or notify the user
            e.printStackTrace();
        }
    }

    public void publish(String topic, String payload) {
        try {
            MqttMessage mqttMessage = new MqttMessage(payload.getBytes());
            androidMqttClient.publish(topic, mqttMessage);
            Log.d("mqtt", "sent:" + mqttMessage);

        } catch (MqttException e) {
            e.printStackTrace();
        }
    }


    public void publish(String topic, String payload, int qos) {
        try {
            MqttMessage mqttMessage = new MqttMessage(payload.getBytes());
            androidMqttClient.publish(topic, payload.getBytes(), qos, false);
            Log.d("mqtt", "sent:" + mqttMessage);

        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    public void disconnectFromMQTT() {
        try {
            androidMqttClient.disconnect();
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    public void onTerminate() {
        super.onTerminate();
        disconnectFromMQTT(); // decided to run this when whole app is terminated
    }

}
