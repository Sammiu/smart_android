package com.sammiu.smart.activity;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.Toolbar;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.android.material.slider.Slider;
import com.sammiu.smart.R;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.constants.Constants;
import com.sammiu.smart.model.DeviceModel;
import com.sammiu.smart.model.SmartHomeCtlParams;
import com.sammiu.smart.utils.MapUtil;
import com.sammiu.smart.utils.ToastTool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SCAirConditionerActivity extends BaseActivity {

    private final String TAG = SCAirConditionerActivity.class.getSimpleName();
    private final String POWER = "switch";
    private final String MODE = "mode";
    private final String FAN = "fanSpeed";
    private final String TEMPERATURE = "temperature";

    private Map<String, Integer> modeNameMap;
    private Map<String, Integer> fanSpeedNameMap;
    private Map<String, Map<String, String>> specs;
    private int devId;
    private int minTemperature;
    private int maxTemperature;
    private int temperature;
    private int modeIndex;
    private int fanSpeedIndex;

    private final Map<String, String> emptyMap = Map.of();
    private List<Pair<String, String>> modes;
    private List<Pair<String, String>> fanSpeeds;

    private View btnSwitch;
    private TextView txtPower;
    private TextView txtMode;
    private TextView txtFanSpeed;
    private Slider temperatureSlider;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_sc_air_conditioner);
        setFullscreen(true, false);
        initData();
        initToolbar();
        setStatusBarColor();
        initSliderView();
        bindView();
        updateTextViewState();
        updateMode();
        updateFanSpeed();
    }

    private void initData() {
        Intent intent = getIntent();
        if (intent == null) return;

        modeNameMap = new HashMap<>();
        modeNameMap.put("auto", R.string.mode_auto);
        modeNameMap.put("cooling", R.string.mode_cooling);
        modeNameMap.put("dehumidify", R.string.mode_dehumidify);
        modeNameMap.put("heating", R.string.mode_heating);
        modeNameMap.put("fan", R.string.mode_fan);

        fanSpeedNameMap = new HashMap<>();
        fanSpeedNameMap.put("auto", R.string.fan_speed_auto);
        fanSpeedNameMap.put("low", R.string.fan_speed_low);
        fanSpeedNameMap.put("middle", R.string.fan_speed_middle);
        fanSpeedNameMap.put("high", R.string.fan_speed_high);

        String specsStr = intent.getStringExtra("specs");
        if (TextUtils.isEmpty(specsStr)) return;

        devId = intent.getIntExtra("id", 0);
        specs = JSON.parseObject(specsStr, new TypeReference<Map<String, Map<String, String>>>() {
        });
        Map<String, String> temperatureSpec = specs.getOrDefault(TEMPERATURE, emptyMap);
        minTemperature = MapUtil.getValue(Objects.requireNonNull(temperatureSpec), "min", 16, Integer.class);
        maxTemperature = MapUtil.getValue(Objects.requireNonNull(temperatureSpec), "max", 32, Integer.class);
        temperature = minTemperature;

        Map<String, String> modeSpec = specs.getOrDefault(MODE, emptyMap);
        Map<String, String> fanSpeedSpec = specs.getOrDefault(FAN, emptyMap);
        modes = mapToPair(modeSpec);
        fanSpeeds = mapToPair(fanSpeedSpec);
    }

    private void setStatusBarColor() {
        Window window = getWindow();

        // 清除半透明状态栏的标志，确保状态栏颜色可自定义
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getResources().getColor(R.color.primaryColor));

        // 设置白色状态栏文字
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);

        // Android 14 特殊处理
        if (Build.VERSION.SDK_INT >= 34) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);  // 避免背景叠加问题
            window.setDecorFitsSystemWindows(true);  // 确保内容适配窗口
        }
    }

    private void initToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();
        Objects.requireNonNull(actionBar).setDisplayShowTitleEnabled(false);

        int dimen = getResources().getDimensionPixelSize(R.dimen.text_large_size);
        TextView title = findViewById(R.id.toolbar_title);
        title.setTextColor(getColor(R.color.white));
        title.setText(getIntent().getStringExtra("title"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX, dimen);

        Drawable upArrow = AppCompatResources.getDrawable(this, androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        upArrow.setColorFilter(getColor(R.color.white), PorterDuff.Mode.SRC_ATOP);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeAsUpIndicator(upArrow);  // 应用图标和颜色

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void initSliderView() {
        temperatureSlider = findViewById(R.id.slider_view);
        temperatureSlider.setValueTo(maxTemperature);
        temperatureSlider.setValueFrom(minTemperature);
        temperatureSlider.setValue(temperature);
        temperatureSlider.setStepSize(1);
        temperatureSlider.addOnChangeListener(new Slider.OnChangeListener() {
            @Override
            public void onValueChange(@NonNull Slider slider, float value, boolean fromUser) {
                if (fromUser && btnSwitch.isSelected()) {
                  temperature = (int) value;
                    ctlDeviceAsync(getCtlParams(true));
                }
            }
        });
    }

    private void bindView() {
        btnSwitch = findViewById(R.id.btn_switch);
        txtPower = findViewById(R.id.txt_power);
        txtMode = findViewById(R.id.txt_mode);
        txtFanSpeed = findViewById(R.id.txt_fan_speed);

        findViewById(R.id.btn_power).setOnClickListener(this::onClick);
        findViewById(R.id.btn_mode).setOnClickListener(this::onClick);
        findViewById(R.id.btn_fan_speed).setOnClickListener(this::onClick);
    }

    private void updateTextViewState() {
        if (btnSwitch.isSelected()) {
            txtPower.setText(R.string.power_on); // 选中状态的文本
        } else {
            txtPower.setText(R.string.power_off); // 默认状态的文本
        }
    }

    private void updateMode() {
        if (modes.isEmpty()) return;

        Pair<String, String> item = modes.get(modeIndex);
        int resId = modeNameMap.getOrDefault(item.first, 0);
        txtMode.setText(resId);
    }

    private void updateFanSpeed() {
        if (fanSpeeds.isEmpty()) return;

        Pair<String, String> item = fanSpeeds.get(fanSpeedIndex);
        int resId = fanSpeedNameMap.getOrDefault(item.first, 0);
        txtFanSpeed.setText(resId);
    }

    private void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.btn_power) {
            boolean selected = !btnSwitch.isSelected();
            btnSwitch.setSelected(selected);
            updateTextViewState();
            ctlDeviceAsync(getCtlParams(selected));
        } else if (btnSwitch.isSelected() && !modes.isEmpty() && viewId == R.id.btn_mode) {
            modeIndex = modeIndex == (modes.size() - 1) ? 0 : modeIndex + 1;
            ctlDeviceAsync(getCtlParams(true));
            updateMode();
        } else if (btnSwitch.isSelected() && !fanSpeeds.isEmpty() && viewId == R.id.btn_fan_speed) {
            fanSpeedIndex = fanSpeedIndex == (fanSpeeds.size() - 1) ? 0 : fanSpeedIndex + 1;
            ctlDeviceAsync(getCtlParams(true));
            updateFanSpeed();
        }
    }

    private void ctlDeviceAsync(SmartHomeCtlParams ctlParams) {
        new Thread(() -> {
            try {
                MqttRpc rpc = new MqttRpc();
                MqttRpcResponse<List<DeviceModel>> result = rpc.requestWithObject("request/math/device/execute", JSON.toJSONString(ctlParams));
            } catch (Exception exception) {
                if (!isDestroyed()) {
                    runOnUiThread(() -> ToastTool.showToast(this, getString(R.string.request_network_error)));
                }
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
            }
        }).start();
    }

    private SmartHomeCtlParams getCtlParams(boolean on) {
        SmartHomeCtlParams ctlParams = new SmartHomeCtlParams(devId, Constants.SMART_AIR_CONDITIONER);
        Map<String, String> props = new HashMap<>();
        Map<String, String> spec = specs.getOrDefault(POWER, emptyMap);
        if (on) {
            String val = MapUtil.getValue(Objects.requireNonNull(spec), "on", "1", String.class);
            props.put("switch", val);
            props.put(TEMPERATURE, String.valueOf(temperature));

            if (!modes.isEmpty()) {
                Pair<String, String> pair = modes.get(modeIndex);
                props.put(MODE, pair.second);
            }

            if (!fanSpeeds.isEmpty()) {
                Pair<String, String> pair = fanSpeeds.get(fanSpeedIndex);
                props.put(FAN, pair.second);
            }
        } else {
            String val = MapUtil.getValue(Objects.requireNonNull(spec), "off", "0", String.class);
            props.put("switch", val);
        }
        ctlParams.setProps(props);
        return ctlParams;
    }

    private List<Pair<String, String>> mapToPair(Map<String, String> modeMap) {
        List<Pair<String, String>> pairs = new ArrayList<>();
        if (modeMap != null) {
            for (Map.Entry<String, String> entry : modeMap.entrySet()) {
                pairs.add(Pair.create(entry.getKey(), entry.getValue()));
            }
        }
        return pairs;
    }
}
