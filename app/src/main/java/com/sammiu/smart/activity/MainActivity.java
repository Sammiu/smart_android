package com.sammiu.smart.activity;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.sammiu.smart.R;
import com.sammiu.smart.adapter.ScreenSliderPageAdapter;
import com.sammiu.smart.client.Mqtt;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.fragment.DevFragment;
import com.sammiu.smart.fragment.ProfileFragment;
import com.sammiu.smart.fragment.SceneFragment;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {

    private final String TAG = MainActivity.class.getSimpleName();

    private ViewPager2 viewPager;
    private BottomNavigationView navigationView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        setFullscreen(true, true);
        setAndroidNativeLightStatusBar(true);
        initView();
        registerItemSelectedListener();
        registerOnPageChangeCallback();
        asyncRunMqttInit();

        setStatusBarTranslucent();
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

        List<Fragment> fragments = new ArrayList<>();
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

    private void asyncRunMqttInit() {
        new Thread(() -> {
            Mqtt.getIns().init();
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        MqttRpc.unsubscribe();
        Mqtt.getIns().release();
    }
}
