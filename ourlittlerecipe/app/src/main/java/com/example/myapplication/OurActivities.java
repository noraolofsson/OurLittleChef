package com.example.myapplication;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class OurActivities extends AppCompatActivity {

    protected OurApplicationsGlobalState globalState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        globalState = ((OurApplicationsGlobalState) getApplication());
    }

    @Override
    protected void onDestroy() {
        globalState.publish(globalState.pub_topic, "game ended");
        globalState.setMessageReceivedListener(null);
        super.onDestroy();
    }

}
