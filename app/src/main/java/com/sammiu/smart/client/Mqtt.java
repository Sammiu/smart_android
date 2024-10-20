package com.sammiu.smart.client;

import android.util.Log;

import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.MqttException;

import java.util.Objects;

public class Mqtt {

    private final String TAG = Mqtt.class.getSimpleName();

    final String BROKER = "tcp://192.168.3.31:1883";
    final String USER_NAME = "sammiu";
    final String PASSWORD = "123456Peng";
    private final MemoryPersistence persistence = new MemoryPersistence();
    private MqttAsyncClient asyncClient;

    private Mqtt() {

    }

    private static final class InstanceHolder {
        static final Mqtt instance = new Mqtt();
    }

    public static Mqtt getIns() {
        return InstanceHolder.instance;
    }

    public void init() {
        try {
            MqttConnectionOptions connOpts = new MqttConnectionOptions();
            connOpts.setCleanStart(false);
            connOpts.setAutomaticReconnect(true);
            connOpts.setConnectionTimeout(10);
            connOpts.setUserName(USER_NAME);
            connOpts.setPassword(PASSWORD.getBytes());

            asyncClient = new MqttAsyncClient(BROKER, "", persistence);
            IMqttToken token = asyncClient.connect(connOpts);
            token.waitForCompletion();
            asyncClient.setCallback(new ExMqttCallback());
            Log.i(TAG, "mqtt connect successfully");
        } catch (MqttException exception) {
            exception.printStackTrace();
            Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
        }
    }

    public MqttAsyncClient getAsyncClient() throws NullPointerException {
        if (asyncClient == null) {
            throw new NullPointerException("MqttAsyncClient is not initialized");
        }

        return asyncClient;
    }

    public void release() {
        try {
            if (asyncClient.isConnected()) {
                asyncClient.disconnect();
            }
        } catch (MqttException ex) {
            Log.e(TAG, ex.toString());
        }
    }
}
