package com.sammiu.smart.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.sammiu.smart.R;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.constants.Constants;
import com.sammiu.smart.model.DeviceModel;
import com.sammiu.smart.model.SmartHomeCtlParams;
import com.sammiu.smart.utils.MapUtil;
import com.sammiu.smart.utils.ToastTool;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SmartCtrlFanActivity extends SCtrlBaseActivity {

    private final String TAG = SmartCtrlFanActivity.class.getSimpleName();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_sctrl_fan);
        setFullscreen(true, false);
        initData();
        initToolbar(getIntent().getStringExtra("title"));
        setStatusBarColor();
        bindView();
    }

    private void initData() {
        Intent intent = getIntent();
        String specsStr = intent.getStringExtra("specs");
        if (TextUtils.isEmpty(specsStr)) return;

        devId = intent.getIntExtra("id", 0);
        specs = JSON.parseObject(specsStr, new TypeReference<Map<String, Map<String, String>>>() {
        });
    }

    private void bindView() {
        findViewById(R.id.btn_airflow).setOnClickListener(this::onClick);
        findViewById(R.id.btn_on_speed).setOnClickListener(this::onClick);
        findViewById(R.id.btn_idle).setOnClickListener(this::onClick);
        findViewById(R.id.btn_timer).setOnClickListener(this::onClick);
        findViewById(R.id.btn_shake).setOnClickListener(this::onClick);
    }

    private void onClick(View view) {
        int viewId = view.getId();

        if (viewId == R.id.btn_power) {
            ctlDeviceAsync("type", "on");
        } else if (viewId == R.id.btn_signal_source) {
            ctlDeviceAsync("switch", "on");
        } else if (viewId == R.id.btn_setting) {
            ctlDeviceAsync("switch", "off");
        } else if (viewId == R.id.btn_return) {
            ctlDeviceAsync("timer", "on");
        } else if (viewId == R.id.btn_home) {
            ctlDeviceAsync("shake", "on");
        }
    }

    private void ctlDeviceAsync(String service, String attr) {
        new Thread(() -> {
            try {
                SmartHomeCtlParams ctlParams = getCtlParams(service, attr);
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

    private SmartHomeCtlParams getCtlParams(String service, String attr) {
        SmartHomeCtlParams ctlParams = new SmartHomeCtlParams(devId, Constants.SMART_TELEVISION);
        Map<String, String> spec = specs.getOrDefault(service, emptyMap);
        Map<String, String> props = new HashMap<>();
        String val = MapUtil.getValue(Objects.requireNonNull(spec), attr, "1", String.class);
        props.put(service, val);
        ctlParams.setProps(props);
        return ctlParams;
    }
}
