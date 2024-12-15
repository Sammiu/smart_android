package com.sammiu.smart.app;

import android.app.Application;

import com.sammiu.smart.client.Mqtt;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.manager.NetworkManager;

public class ExApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        NetworkManager.getIns().init(this);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();

        MqttRpc.unsubscribe();
        Mqtt.getIns().release();
        NetworkManager.getIns().release();
    }
}
