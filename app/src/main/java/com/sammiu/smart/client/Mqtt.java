package com.sammiu.smart.client;

import android.util.Log;

import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.client.MqttCallback;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.MqttDisconnectResponse;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class Mqtt {

    private final Object lock = new Object();

    private final String TAG = Mqtt.class.getSimpleName();
    private final int MQTT_INIT_STATE = 1;
    private final int MQTT_CONNECTING_STATE = 2;
    private final int MQTT_READY_STATE = 3;

    final String BROKER = "tcp://192.168.3.31:1883";
    final String USER_NAME = "sammiu";
    final String PASSWORD = "123456Peng";
    private final MemoryPersistence persistence = new MemoryPersistence();
    private MqttAsyncClient asyncClient;

    private final AtomicInteger state;

    private Mqtt() {
        state = new AtomicInteger();
        state.set(MQTT_INIT_STATE);
    }

    private static final class InstanceHolder {
        static final Mqtt instance = new Mqtt();
    }

    public static Mqtt getIns() {
        return InstanceHolder.instance;
    }

    public void init() {
        try {
            state.set(MQTT_CONNECTING_STATE);
            MqttConnectionOptions connOpts = new MqttConnectionOptions();
            connOpts.setCleanStart(false);
            connOpts.setAutomaticReconnect(true);
            connOpts.setConnectionTimeout(10);
            connOpts.setUserName(USER_NAME);
            connOpts.setPassword(PASSWORD.getBytes());

            asyncClient = new MqttAsyncClient(BROKER, "", persistence);
            asyncClient.setCallback(new MqttCallback() {
                @Override
                public void disconnected(MqttDisconnectResponse disconnectResponse) {

                }

                @Override
                public void mqttErrorOccurred(MqttException exception) {

                }

                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    MqttRpc.onMessageArrived(topic, message);
                }

                @Override
                public void deliveryComplete(IMqttToken token) {

                }

                @Override
                public void connectComplete(boolean reconnect, String serverURI) {
                    if (state.get() == MQTT_CONNECTING_STATE) {
                        synchronized (lock) {
                            MqttRpc.subscribe(asyncClient);
                            state.set(MQTT_READY_STATE);
                            lock.notifyAll();
                        }
                    }
                }

                @Override
                public void authPacketArrived(int reasonCode, MqttProperties properties) {

                }
            });
            IMqttToken token = asyncClient.connect(connOpts);
            token.waitForCompletion();
            Log.i(TAG, "mqtt connect successfully");
        } catch (MqttException exception) {
            exception.printStackTrace();
            Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
        }
    }

    public MqttAsyncClient getAsyncClient() throws NullPointerException {
        if (asyncClient == null || state.get() == MQTT_INIT_STATE) {
            throw new NullPointerException("MqttAsyncClient is not initialized");
        }

        if (state.get() == MQTT_CONNECTING_STATE) {
            synchronized (lock) {
                try {
                    if (state.get() == MQTT_CONNECTING_STATE) {
                        lock.wait();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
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
