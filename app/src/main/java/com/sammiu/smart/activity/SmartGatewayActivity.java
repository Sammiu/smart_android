package com.sammiu.smart.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.sammiu.smart.R;

public class SmartGatewayActivity extends SCtrlBaseActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_smart_gateway);
        setFullscreen(true, false);
        initToolbar(getIntent().getStringExtra("title"));
        setStatusBarColor();
        initView();
    }

    private void initView() {
        TextView txtSerialNumber = findViewById(R.id.txt_device_sn);
        TextView txtIPAddress = findViewById(R.id.txt_ipaddress);
        TextView txtVersion = findViewById(R.id.txt_version);

        Intent intent = getIntent();
        String serialNumber = intent.getStringExtra("serialNumber");
        String ipaddress = intent.getStringExtra("ipaddress");
        int version = intent.getIntExtra("version", 0);

        txtSerialNumber.setText(serialNumber);
        txtIPAddress.setText(ipaddress);
        txtVersion.setText(String.valueOf(version));
    }
}
