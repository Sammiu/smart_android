package com.sammiu.smart.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.sammiu.smart.R;
import com.sammiu.smart.adapter.ScreenSliderPageAdapter;
import com.sammiu.smart.client.Mqtt;
import com.sammiu.smart.constants.Constants;
import com.sammiu.smart.fragment.DevFragment;
import com.sammiu.smart.fragment.ProfileFragment;
import com.sammiu.smart.fragment.SceneFragment;
import com.sammiu.smart.manager.NetworkManager;
import com.sammiu.smart.manager.UDPManager;
import com.sammiu.smart.model.PairDeviceModel;
import com.sammiu.smart.model.SmartHomeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MainActivity extends BaseActivity {

    private final String TAG = MainActivity.class.getSimpleName();

    private ViewPager2 viewPager;
    private BottomNavigationView navigationView;
    private List<Fragment> fragments;

    private Thread pairThread;
    private String mqttHostAddress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        setFullscreen(true, true);
        setAndroidNativeLightStatusBar(true);
        initView();
        registerItemSelectedListener();
        registerOnPageChangeCallback();
        setStatusBarTranslucent();

        UDPManager.getIns().init();
        UDPManager.getIns().registerCallback(this::onReceiveMessage);
        NetworkManager.getIns().registerCallback(this::onWifiCapabilityChanged);
    }

    private void setStatusBarTranslucent() {
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.TRANSPARENT);
    }

    private void initView() {
        viewPager = findViewById(R.id.view_pager);
        navigationView = findViewById(R.id.nav_view);

        fragments = new ArrayList<>();
        fragments.add(new DevFragment());
        fragments.add(new SceneFragment());
        fragments.add(new ProfileFragment());

        ScreenSliderPageAdapter pageAdapter = new ScreenSliderPageAdapter(this, fragments);
        viewPager.setAdapter(pageAdapter);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (viewPager.getCurrentItem() == 0) {
                    MainActivity.super.onBackPressed();
                } else {
                    viewPager.setCurrentItem(viewPager.getCurrentItem() - 1);
                }
            }
        });
    }

    private void registerItemSelectedListener() {
        navigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.item_tab_device) {
                    viewPager.setCurrentItem(0, false);
                } else if (itemId == R.id.item_tab_scene) {
                    viewPager.setCurrentItem(1, false);
                } else if (itemId == R.id.item_tab_profile) {
                    viewPager.setCurrentItem(2, false);
                }
                return true;
            }
        });
    }

    private void registerOnPageChangeCallback() {
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                switch (position) {
                    case 0:
                        navigationView.setSelectedItemId(R.id.item_tab_device);
                        break;
                    case 1:
                        navigationView.setSelectedItemId(R.id.item_tab_scene);
                        break;
                    case 2:
                        navigationView.setSelectedItemId(R.id.item_tab_profile);
                        break;
                }
            }
        });
    }

    private void repeatedlySendPairingRequests() {
        pairThread = new Thread(() -> {
            SmartHomeEvent<Object> pairEvent = new SmartHomeEvent<>(Constants.SMART_HOME_PAIRING_EVENT);
            String message = JSON.toJSONString(pairEvent);
            try {
                while (true) {
                    runOnUiThread(() -> Log.i(TAG, message));
                    UDPManager.getIns().sendUdpBroadcast(message);
                    Thread.sleep(4000);
                }
            } catch (Exception ignore) {
            }
        });
        pairThread.start();
    }

    private void onReceiveMessage(String message, String hostAddress) {
        SmartHomeEvent<PairDeviceModel> event = JSON.parseObject(message, new TypeReference<SmartHomeEvent<PairDeviceModel>>() {
        });
        PairDeviceModel pairDevice = event.getDataPayload();
        if (Constants.SMART_HOME_PAIRING_EVENT.equals(event.getType()) && pairDevice != null) {
            if (Constants.SMART_GATEWAY.equals(pairDevice.getCategory())) {
                mqttHostAddress = hostAddress;
                Mqtt.getIns().tryConnectMQTT(hostAddress);
                fragments.forEach(fragment -> {
                    if (fragment instanceof DevFragment) {
                        DevFragment devFragment = (DevFragment) fragment;
                        devFragment.onReceiveMessage(event, hostAddress);
                    }
                });
            }
        }
    }

    private void onWifiCapabilityChanged(boolean hasCapability) {
        if (hasCapability && !TextUtils.isEmpty(mqttHostAddress)) {
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    Mqtt.getIns().tryConnectMQTT(mqttHostAddress);
                } catch (InterruptedException exception) {
                    Log.i(TAG, Objects.requireNonNull(exception.getMessage()));
                }
            }).start();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onPause() {
        super.onPause();
        pairThread.interrupt();
    }

    @Override
    protected void onResume() {
        super.onResume();

        repeatedlySendPairingRequests();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        NetworkManager.getIns().unregisterCallback(this::onWifiCapabilityChanged);
        UDPManager.getIns().unregisterCallback(this::onReceiveMessage);
        UDPManager.getIns().release();
        if (pairThread != null && !pairThread.isInterrupted()) {
            pairThread.interrupt();
        }
    }
}
