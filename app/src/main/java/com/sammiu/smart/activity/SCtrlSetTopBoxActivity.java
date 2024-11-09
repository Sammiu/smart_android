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
import com.sammiu.smart.view.ControlPadView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SCtrlSetTopBoxActivity extends SCtrlBaseActivity {

    private final String TAG = SCtrlSetTopBoxActivity.class.getSimpleName();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_sctrl_set_top_box);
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
        findViewById(R.id.btn_power).setOnClickListener(this::onClick);
        findViewById(R.id.btn_mute).setOnClickListener(this::onClick);
        findViewById(R.id.btn_setting).setOnClickListener(this::onClick);
        findViewById(R.id.btn_return).setOnClickListener(this::onClick);
        findViewById(R.id.btn_menu).setOnClickListener(this::onClick);
        findViewById(R.id.btn_volume_minus).setOnClickListener(this::onClick);
        findViewById(R.id.btn_volume_plus).setOnClickListener(this::onClick);
        findViewById(R.id.btn_home).setOnClickListener(this::onClick);
        findViewById(R.id.btn_channel_prev).setOnClickListener(this::onClick);
        findViewById(R.id.btn_channel_next).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_1).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_2).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_3).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_4).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_5).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_6).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_7).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_8).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_9).setOnClickListener(this::onClick);
        findViewById(R.id.btn_key_0).setOnClickListener(this::onClick);

        ControlPadView padView = findViewById(R.id.ctrl_pad_view);
        padView.setOnControlPadClickListener(new ControlPadView.OnControlPadClickListener() {
            @Override
            public void onOkClick(int direction) {
                switch (direction) {
                    case ControlPadView.TOUCH_DIRECTION_LEFT:
                        ctlDeviceAsync("toggle", "left");
                        break;
                    case ControlPadView.TOUCH_DIRECTION_UP:
                        ctlDeviceAsync("toggle", "top");
                        break;
                    case ControlPadView.TOUCH_DIRECTION_RIGHT:
                        ctlDeviceAsync("toggle", "right");
                        break;
                    case ControlPadView.TOUCH_DIRECTION_DOWN:
                        ctlDeviceAsync("toggle", "bottom");
                        break;
                    case ControlPadView.TOUCH_DIRECTION_CENTER:
                        ctlDeviceAsync("toggle", "sure");
                        break;
                    default:
                        break;
                }
            }
        });
    }

    private void onClick(View view) {
        int viewId = view.getId();

        if (viewId == R.id.btn_power) {
            ctlDeviceAsync("switch", "button");
        } else if (viewId == R.id.btn_mute) {
            ctlDeviceAsync("volume", "mute");
        } else if (viewId == R.id.btn_setting) {
            ctlDeviceAsync("setting", "button");
        } else if (viewId == R.id.btn_return) {
            ctlDeviceAsync("return", "button");
        } else if (viewId == R.id.btn_menu) {
            ctlDeviceAsync("menu", "button");
        } else if (viewId == R.id.btn_volume_minus) {
            ctlDeviceAsync("volume", "decrease");
        } else if (viewId == R.id.btn_volume_plus) {
            ctlDeviceAsync("volume", "increase");
        } else if (viewId == R.id.btn_home) {
            ctlDeviceAsync("home", "button");
        } else if (viewId == R.id.btn_channel_prev) {
            ctlDeviceAsync("channel", "decrease");
        } else if (viewId == R.id.btn_channel_next) {
            ctlDeviceAsync("channel", "increase");
        } else if (viewId == R.id.btn_key_1) {
            ctlDeviceAsync("number", "button1");
        } else if (viewId == R.id.btn_key_2) {
            ctlDeviceAsync("number", "button2");
        } else if (viewId == R.id.btn_key_3) {
            ctlDeviceAsync("number", "button3");
        } else if (viewId == R.id.btn_key_4) {
            ctlDeviceAsync("number", "button4");
        } else if (viewId == R.id.btn_key_5) {
            ctlDeviceAsync("number", "button5");
        } else if (viewId == R.id.btn_key_6) {
            ctlDeviceAsync("number", "button6");
        } else if (viewId == R.id.btn_key_7) {
            ctlDeviceAsync("number", "button7");
        } else if (viewId == R.id.btn_key_8) {
            ctlDeviceAsync("number", "button8");
        } else if (viewId == R.id.btn_key_9) {
            ctlDeviceAsync("number", "button9");
        } else if (viewId == R.id.btn_key_0) {
            ctlDeviceAsync("number", "button0");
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
