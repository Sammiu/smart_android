package com.sammiu.smart.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.sammiu.smart.R;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.model.PanelKeyLogModel;
import com.sammiu.smart.utils.DayOfWeekUtil;
import com.sammiu.smart.view.LoadingView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SmartPanelActivity extends SCtrlBaseActivity {

    private final String TAG = SmartPanelActivity.class.getSimpleName();

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private LinearLayout recordContainer;
    private LoadingView loadingView;
    private Map<String, List<PanelKeyLogModel>> dataSource;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_smart_panel);
        setFullscreen(true, false);
        initData();
        initToolbar(getIntent().getStringExtra("title"));
        setStatusBarColor();
        bindView();
        initView();
        fetchRecentKeyEventsAsync();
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
        recordContainer = findViewById(R.id.record_container);
        loadingView = findViewById(R.id.loading_view);
        findViewById(R.id.btn_more).setOnClickListener(this::onClick);
    }

    private void initView() {
        loadingView.start();
    }

    private void renderKeyLog() {
        if (dataSource != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            dataSource.forEach((date, logs) -> {
                View view = inflater.inflate(R.layout.key_log_date_item, recordContainer, false);
                bindDateViewHolder(view, date);
                recordContainer.addView(view);

                final PanelKeyLogModel tailItem = logs.get(logs.size() - 1);
                logs.forEach(log -> {
                    View itemView = inflater.inflate(R.layout.key_log_data_item, recordContainer, false);
                    bindDataViewHolder(itemView, log);

                    if (log != tailItem) {
                        itemView.setBackgroundResource(R.drawable.list_item_divider_background);
                    }

                    recordContainer.addView(itemView);
                });
            });
        }
    }

    private void bindDateViewHolder(View itemView, String dateString) {
        LocalDate inputDate = LocalDate.parse(dateString, dateFormatter);

        TextView txtDate = itemView.findViewById(R.id.txt_date);
        TextView txtWeek = itemView.findViewById(R.id.txt_week);
        txtDate.setText(compareDate(inputDate, dateString));
        txtWeek.setText(DayOfWeekUtil.getDayOfWeek(inputDate));
    }

    private void bindDataViewHolder(View itemView, PanelKeyLogModel keyLog) {
        String time = getTime(keyLog.getDateTime());
        TextView txtTime = itemView.findViewById(R.id.txt_time);
        TextView txtTarget = itemView.findViewById(R.id.txt_target);
        txtTime.setText(time);
        txtTarget.setText(getString(R.string.trigger_target_key, keyLog.getNumber()));
    }

    private void finishLoad() {
        loadingView.stopAndHide();
        recordContainer.setVisibility(View.VISIBLE);
    }

    private void groupData(List<PanelKeyLogModel> logs) {
        if (logs != null) {
            dataSource = new LinkedHashMap<>();
            logs.forEach(log -> {
                String date = getDate(log.getDateTime());
                if (dataSource.containsKey(date)) {
                    dataSource.get(date).add(log);
                } else {
                    dataSource.put(date, new ArrayList<PanelKeyLogModel>() {{
                        add(log);
                    }});
                }
            });
        }
    }

    private void onClick(View view) {
        if (R.id.btn_more == view.getId()) {
            Intent intent = new Intent(this, PanKeyLogActivity.class);
            intent.putExtra("devId", devId);
            startActivity(intent);
        }
    }

    public String compareDate(LocalDate inputDate, String strDate) {
        LocalDate today = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(inputDate, today);

        if (daysBetween == 0) {
            return getString(R.string.today);
        } else if (daysBetween == 1) {
            return getString(R.string.yesterday);
        } else if (daysBetween == 2) {
            return getString(R.string.the_day_before_yesterday);
        } else {
            return strDate;
        }
    }

    private String getDate(String dateTimeString) {
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, dateTimeFormatter);
        return dateTime.format(dateFormatter);
    }

    private String getTime(String dateTimeString) {
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, dateTimeFormatter);
        return dateTime.format(timeFormatter);
    }

    private void fetchRecentKeyEventsAsync() {
        new Thread(() -> {
            try {
                MqttRpc rpc = new MqttRpc();
                String topic = "request/math/panel/latest/log";
                MqttRpcResponse<List<PanelKeyLogModel>> result = rpc.requestWithArray(topic, String.valueOf(devId), PanelKeyLogModel.class);
                runOnUiThread(() -> {
                    if (result.isSuccess()) {
                        groupData(result.getData());
                        renderKeyLog();
                    }
                    finishLoad();
                });
            } catch (Exception exception) {
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
                runOnUiThread(SmartPanelActivity.this::finishLoad);
            }
        }).start();
    }
}
