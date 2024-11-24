package com.sammiu.smart.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sammiu.smart.R;
import com.sammiu.smart.adapter.PanelKeyLogListAdapter;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.model.PanelKeyLogPageModel;
import com.sammiu.smart.utils.ToastTool;
import com.sammiu.smart.view.LoadingView;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class PanKeyLogActivity extends ToolBarBaseActivity {

    private SmartRefreshLayout swipeRefreshLayout;
    private BottomSheetDialog bottomSheetDialog;
    private LoadingView loadingView;

    private PanelKeyLogListAdapter adapter;

    private int devId;
    private int pageSize = 20;
    private int lastId;
    private int mYear;
    private int mMonth;
    private int mDay;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_panel_key_log);
        setFullscreen(true, false);
        initToolbar(getString(R.string.all_key_log));
        setStatusBarColor();
        initData();
        bindView();
        initSwipeRefreshLayout();
        loadingView.start();
        reloadKeyLog();
    }

    private void initData() {
        Intent intent = getIntent();
        if (intent != null) {
            devId = intent.getIntExtra("devId", 0);
        }
    }

    private void bindView() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);

        RecyclerView recyclerView = findViewById(R.id.list_recycler_view);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter = new PanelKeyLogListAdapter(this));
        loadingView = findViewById(R.id.loading_view);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.toolbar_list_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_redirect_btn) {
            showDatePicker();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void reloadKeyLog() {
        loadPanelKeyLogAsync(result -> {
            loadingView.stopAndHide();
            if (result.isSuccess()) {
                PanelKeyLogPageModel logDataResult = result.getData();
                adapter.setDataSource(logDataResult.getData(), logDataResult.isNoMoreData());
                lastId = logDataResult.getNextLastId();
                swipeRefreshLayout.setNoMoreData(logDataResult.isNoMoreData());
            }
        }, () -> {
            loadingView.stopAndHide();
            ToastTool.showToast(this, getString(R.string.request_network_error));
        });
    }

    private void showDatePicker() {
        if (bottomSheetDialog == null) {
            bottomSheetDialog = new BottomSheetDialog(this);
            View view = LayoutInflater.from(this).inflate(R.layout.bottom_date_picker, null, false);
            bottomSheetDialog.setContentView(view);

            DatePicker datePicker = view.findViewById(R.id.datePicker);
            datePicker.setOnDateChangedListener(new DatePicker.OnDateChangedListener() {
                @Override
                public void onDateChanged(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                    lastId = 0;
                    mYear = year;
                    mMonth = monthOfYear + 1;
                    mDay = dayOfMonth;
                    bottomSheetDialog.hide();
                    adapter.setDataSource(null, false);
                    loadingView.start();
                    reloadKeyLog();
                }
            });
            hideDateHeader(datePicker);
        }
        bottomSheetDialog.show();
    }

    private void hideDateHeader(DatePicker datePicker) {
        ViewGroup rootView = (ViewGroup) datePicker.getChildAt(0);
        if (rootView != null) {
            rootView.getChildAt(0).setVisibility(View.GONE);
        }
    }

    private void initSwipeRefreshLayout() {
        swipeRefreshLayout.setDragRate(0.7f);
        swipeRefreshLayout.setEnableRefresh(true);
        swipeRefreshLayout.setEnableLoadMore(true);
        swipeRefreshLayout.setEnableAutoLoadMore(true);
        swipeRefreshLayout.setDisableContentWhenRefresh(true);
        swipeRefreshLayout.setDisableContentWhenLoading(true);
        swipeRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mYear = mMonth = mDay = lastId = 0;
                loadPanelKeyLogAsync(result -> {
                    if (result.isSuccess()) {
                        PanelKeyLogPageModel logDataResult = result.getData();
                        swipeRefreshLayout.finishRefresh(500, true, logDataResult.isNoMoreData());
                        adapter.setDataSource(logDataResult.getData(), logDataResult.isNoMoreData());
                        lastId = logDataResult.getNextLastId();
                    } else {
                        swipeRefreshLayout.finishRefresh(false);
                    }
                }, () -> {
                    swipeRefreshLayout.finishRefresh(false);
                    ToastTool.showToast(PanKeyLogActivity.this, getString(R.string.request_network_error));
                });
            }
        });
        swipeRefreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                loadPanelKeyLogAsync(result -> {
                    if (result.isSuccess()) {
                        PanelKeyLogPageModel logDataResult = result.getData();
                        swipeRefreshLayout.finishLoadMore(500, true, logDataResult.isNoMoreData());
                        adapter.appendData(logDataResult.getData(), logDataResult.isNoMoreData());
                        lastId = logDataResult.getNextLastId();
                    } else {
                        swipeRefreshLayout.finishLoadMore(false);
                    }
                }, () -> {
                    swipeRefreshLayout.finishLoadMore(false);
                    ToastTool.showToast(PanKeyLogActivity.this, getString(R.string.request_network_error));
                });
            }
        });
    }

    private void loadPanelKeyLogAsync(Consumer<MqttRpcResponse<PanelKeyLogPageModel>> onRpcComplete, Runnable onRpcFailure) {
        new Thread(() -> {
            try {
                MqttRpc rpc = new MqttRpc();
                String topic = "request/math/panel/pagination/log";
                MqttRpcResponse<PanelKeyLogPageModel> result = rpc.requestWithObject(topic, JSON.toJSONString(getRequestParams()), PanelKeyLogPageModel.class);
                runOnUiThread(() -> onRpcComplete.accept(result));
            } catch (Exception ignore) {
                runOnUiThread(onRpcFailure);
            }
        }).start();
    }

    private Map<String, Object> getRequestParams() {
        Map<String, Object> reqParams = new HashMap<>();
        reqParams.put("deviceId", devId);
        reqParams.put("lastId", lastId);
        reqParams.put("pageSize", pageSize);
        if (mYear > 0 && mMonth > 0 && mDay > 0) {
            @SuppressLint("DefaultLocale")
            String limitDate = String.format("%d-%d-%d", mYear, mMonth, mDay);
            reqParams.put("limitDate", limitDate);
        }
        return reqParams;
    }
}
