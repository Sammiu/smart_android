package com.sammiu.smart.client;

import android.util.Log;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;

import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class MqttRpc {

    private static final String TAG = MqttRpc.class.getSimpleName();
    private static final long TIMEOUT_S = 10; // 超时时间
    private static String RESPONSE_TOPIC = null;

    private static final Map<String, CompletableFuture<String>> futures = new HashMap<>();

    public static void onMessageArrived(String topic, MqttMessage message) {
        if (topic.equals(RESPONSE_TOPIC)) {
            MqttProperties properties = message.getProperties();
            String requestId = new String(properties.getCorrelationData());
            CompletableFuture<String> future = futures.get(requestId);
            if (future != null && !future.isDone()) {
                future.complete(message.toString());
            }
            futures.remove(requestId);
        }
    }

    public static void subscribe(MqttAsyncClient client) {
        try {
            String clientId = client.getClientId();
            RESPONSE_TOPIC = generateResponseTopic(clientId);
            client.subscribe(RESPONSE_TOPIC, 1);

            Log.i(TAG, "MQTT subscribe rpc topic");

        } catch (Exception exception) {
            Log.e(TAG, String.valueOf(exception));
        }
    }

    public static void unsubscribe() {
        MqttAsyncClient client = Mqtt.getIns().getAsyncClientImmediate();
        if (client.isConnected()) {
            String topic = generateResponseTopic(client.getClientId());
            try {
                client.unsubscribe(topic);
            } catch (MqttException exception) {
                Log.e(TAG, exception.toString());
            }
        }
    }


    public String request(String topic, String message, boolean immediate) throws Exception {
        MqttAsyncClient client;
        if (immediate) {
            client = Mqtt.getIns().getAsyncClientImmediate();
        } else {
            client = Mqtt.getIns().getAsyncClient();
        }

        MqttMessage pubMsg = new MqttMessage();
        pubMsg.setQos(1);

        String requestId = UUID.randomUUID().toString();
        MqttProperties properties = new MqttProperties();
        properties.setResponseTopic(RESPONSE_TOPIC);
        properties.setCorrelationData(requestId.getBytes());
        pubMsg.setPayload(message.getBytes());
        pubMsg.setProperties(properties);

        CompletableFuture<String> responseFuture = new CompletableFuture<>();
        futures.put(requestId, responseFuture);

        client.publish(topic, pubMsg);

        String response = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            response = responseFuture.orTimeout(TIMEOUT_S, TimeUnit.SECONDS).join();
        } else {
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
            scheduler.schedule(() -> {
                if (!responseFuture.isDone()) {
                    futures.remove(requestId);
                    responseFuture.completeExceptionally(new TimeoutException("Operation timed out after 30 seconds"));
                }
            }, TIMEOUT_S, TimeUnit.SECONDS);
        }
        return response;
    }

    public <T> MqttRpcResponse<T> requestWithObject(String topic) throws Exception {
        return requestWithObject(topic, "", true);
    }

    public <T> MqttRpcResponse<T> requestWithObject(String topic, boolean immediate) throws Exception {
        return requestWithObject(topic, "", immediate);
    }

    public <T> MqttRpcResponse<T> requestWithObject(String topic, String message) throws Exception {
        String response = request(topic, message, true);
        return JSON.parseObject(response, new TypeReference<MqttRpcResponse<T>>() {
        });
    }


    public <T> MqttRpcResponse<T> requestWithObject(String topic, String message, boolean immediate) throws Exception {
        String response = request(topic, message, immediate);
        return JSON.parseObject(response, new TypeReference<MqttRpcResponse<T>>() {
        });
    }

    public <T> MqttRpcResponse<T> requestWithObject(String topic, String message, Class<T> clazz) throws Exception {
        String response = request(topic, message, true);
        return JSON.parseObject(response, new TypeReference<MqttRpcResponse<T>>(clazz) {
        });
    }

    public <T> MqttRpcResponse<T> requestWithObject(String topic, String message, boolean immediate, Class<T> clazz) throws Exception {
        String response = request(topic, message, immediate);
        return JSON.parseObject(response, new TypeReference<MqttRpcResponse<T>>(clazz) {
        });
    }

    public <T> MqttRpcResponse<List<T>> requestWithArray(String topic, Class<T> clazz) throws Exception {
        return requestWithArray(topic, "", true, clazz);
    }

    public <T> MqttRpcResponse<List<T>> requestWithArray(String topic, boolean immediate, Class<T> clazz) throws Exception {
        return requestWithArray(topic, "", immediate, clazz);
    }

    public <T> MqttRpcResponse<List<T>> requestWithArray(String topic, String message, Class<T> clazz) throws Exception {
        return requestWithArray(topic, message, true, clazz);
    }

    public <T> MqttRpcResponse<List<T>> requestWithArray(String topic, String message, boolean immediate, Class<T> clazz) throws Exception {
        String response = request(topic, message, immediate);

        // 构建具体的 List<T> 类型引用
        return JSON.parseObject(response, new TypeReference<MqttRpcResponse<List<T>>>(clazz) {
        });
    }

    private static String generateResponseTopic(String clientId) {
        return String.format("replies/%s/math", clientId);
    }
}
