package com.sammiu.smart.manager;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class NetworkManager {

    private final String TAG = NetworkManager.class.getSimpleName();

    private static volatile NetworkManager instance;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private List<NetWorkCallback> callbacks;

    private NetworkManager() {
    }

    public static NetworkManager getIns() {
        if (instance == null) {
            synchronized (NetworkManager.class) {
                if (instance == null) {
                    instance = new NetworkManager();
                }
            }
        }
        return instance;
    }

    public void init(Context context) {
        connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                super.onAvailable(network);
                dispatchCallbacks(isWiFiAvailable(network));
            }

            @Override
            public void onLost(@NonNull Network network) {
                super.onLost(network);
                dispatchCallbacks(false);
            }

            @Override
            public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities networkCapabilities) {
                super.onCapabilitiesChanged(network, networkCapabilities);
            }
        };

        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();

        connectivityManager.registerNetworkCallback(request, networkCallback);
    }

    public void registerCallback(NetWorkCallback callback) {
        if (callbacks == null) {
            callbacks = new ArrayList<>();
        }

        if (!callbacks.contains(callback)) {
            callbacks.add(callback);
        }
    }

    public void unregisterCallback(NetWorkCallback callback) {
        if (callbacks != null) {
            int position = callbacks.indexOf(callback);
            if (position > -1) {
                callbacks.remove(callback);
            }
        }
    }

    private void dispatchCallbacks(boolean hasCapability) {
        if (callbacks != null) {
            for (NetWorkCallback callback : callbacks) {
                callback.onWifiCapabilityChanged(hasCapability);
            }
        }
    }

    public void release() {
        connectivityManager.unregisterNetworkCallback(networkCallback);
        connectivityManager = null;
        networkCallback = null;

        if (callbacks != null) {
            callbacks.clear();
            callbacks = null;
        }
    }

    private boolean isWiFiAvailable(Network network) {
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        if (capabilities == null) {
            return false;
        }
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    public interface NetWorkCallback {
        void onWifiCapabilityChanged(boolean hasCapability);
    }
}
