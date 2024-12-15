package com.sammiu.smart.manager;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class UDPManager {

    private static volatile UDPManager instance;
    private final AtomicBoolean runningFlag;

    private List<Callback> callbacks;

    private UDPManager() {
        runningFlag = new AtomicBoolean(true);
    }

    public static UDPManager getIns() {
        if (instance == null) {
            synchronized (UDPManager.class) {
                if (instance == null) {
                    instance = new UDPManager();
                }
            }
        }
        return instance;
    }

    public void init() {
        new Thread(this::receiveUdpBroadcast).start();
    }

    public void release() {
        if (runningFlag.get()) {
            runningFlag.set(false);
        }
    }

    public void sendUdpBroadcast(String message) {
        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket();
            socket.setBroadcast(true);

            byte[] sendData = message.getBytes();

            InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
            int SERVER_PORT = 13033;
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, broadcastAddress, SERVER_PORT);
            socket.send(sendPacket);
        } catch (Exception ignore) {
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }

    private void receiveUdpBroadcast() {
        DatagramSocket socket = null;
        try {
            int PORT = 13022;
            socket = new DatagramSocket(PORT);

            byte[] receiveData = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);

            while (runningFlag.get()) {
                socket.receive(receivePacket);
                String message = new String(receivePacket.getData(), 0, receivePacket.getLength(), StandardCharsets.UTF_8);
                InetAddress senderAddress = receivePacket.getAddress();
                dispatchReceiveMessage(message, senderAddress.getHostAddress());
            }
        } catch (Exception ignore) {

        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }

    private void dispatchReceiveMessage(String message, String hostAddress) {
        if (callbacks != null) {
            for (Callback callback : callbacks) {
                callback.onReceiveMessage(message, hostAddress);
            }
        }
    }

    public void registerCallback(Callback callback) {
        if (callbacks == null) {
            callbacks = new ArrayList<>();
        }

        if (!callbacks.contains(callback)) {
            callbacks.add(callback);
        }
    }

    public void unregisterCallback(Callback callback) {
        if (callback != null) {
            callbacks.remove(callback);
        }
    }

    public interface Callback {
        void onReceiveMessage(String message, String hostAddress);
    }
}
