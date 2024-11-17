package com.sammiu.smart.activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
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
import com.sammiu.smart.adapter.SceneExecLogListAdapter;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.model.PageLogDataResult;
import com.sammiu.smart.utils.ToastTool;
import com.sammiu.smart.view.LoadingView;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SceneExecLogActivity extends ToolBarBaseActivity {

    private final String TAG = SceneExecLogActivity.class.getSimpleName();

    private SceneExecLogListAdapter adapter;
    private SmartRefreshLayout swipeRefreshLayout;
    private BottomSheetDialog bottomSheetDialog;
    private LoadingView loadingView;

    private final int pageSize = 20;
    private int lastId = 0;
    private int mYear = 0;
    private int mMonth = 0;
    private int mDay = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_scene_exec_log);
        setFullscreen(true, false);
        initToolbar(getString(R.string.scene_exec_log));
        setStatusBarColor();
        bindView();
        initSwipeRefreshLayout();
        loadingView.start();
        loadExecuteLogsAsync();
    }

    private void bindView() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.VERTICAL);

        RecyclerView recyclerView = findViewById(R.id.list_recycler_view);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter = new SceneExecLogListAdapter(this));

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

    private void showDatePicker() {
        if (bottomSheetDialog == null) {
            bottomSheetDialog = new BottomSheetDialog(this);
            View view = LayoutInflater.from(this).inflate(R.layout.bottom_date_picker, null);
            bottomSheetDialog.setContentView(view);

            DatePicker datePicker = view.findViewById(R.id.datePicker);
            datePicker.updateDate(mYear, mMonth, mDay);
            datePicker.setOnDateChangedListener(new DatePicker.OnDateChangedListener() {
                @Override
                public void onDateChanged(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                    mYear = year;
                    mMonth = monthOfYear;
                    mDay = dayOfMonth;
                    bottomSheetDialog.hide();
                    adapter.setDataSource(null);
                    loadingView.start();
                    loadExecuteLogsAsync();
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
                mYear = 0;
                mMonth = 0;
                mDay = 0;
                lastId = 0;
                loadExecuteLogsAsync();
            }
        });
        swipeRefreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                loadMoreExecLogsAsync();
            }
        });
    }

    private void loadExecuteLogsAsync() {
        new Thread(() -> {
            try {
                MqttRpcResponse<PageLogDataResult> result = createMqttRpc();
                PageLogDataResult logDataResult = result.getData();
                runOnUiThread(() -> {
                    loadingView.stopAndHide();
                    if (result.isSuccess()) {
                        if (lastId == 0) {
                            adapter.setDataSource(logDataResult.getData());
                        } else {
                            adapter.appendData(logDataResult.getData());
                        }
                        lastId = logDataResult.getNextLastId();
                    } else {
                        ToastTool.showToast(this, result.getMessage());
                    }
                    swipeRefreshLayout.finishRefresh();
                    swipeRefreshLayout.setNoMoreData(!logDataResult.getHasMore());
                });
            } catch (Exception exception) {
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
                runOnUiThread(() -> {
                    loadingView.stopAndHide();
                    ToastTool.showToast(this, getString(R.string.request_network_error));
                    swipeRefreshLayout.finishRefresh();
                });
            }
        }).start();
    }

    private void loadMoreExecLogsAsync() {
        new Thread(() -> {
            try {
                MqttRpcResponse<PageLogDataResult> result = createMqttRpc();
                PageLogDataResult logDataResult = result.getData();
                runOnUiThread(() -> {
                    if (result.isSuccess()) {
                        adapter.appendData(logDataResult.getData());
                        lastId = logDataResult.getNextLastId();
                        if (logDataResult.getHasMore())
                            swipeRefreshLayout.finishLoadMore(true);
                        else {
                            swipeRefreshLayout.finishLoadMoreWithNoMoreData();
                        }
                    } else {
                        ToastTool.showToast(this, result.getMessage());
                        swipeRefreshLayout.finishLoadMore(true);
                    }
                });
            } catch (Exception exception) {
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
                runOnUiThread(() -> {
                    ToastTool.showToast(this, getString(R.string.request_network_error));
                    swipeRefreshLayout.finishLoadMore();
                });
            }
        }).start();
    }

    private MqttRpcResponse<PageLogDataResult> createMqttRpc() throws Exception {
        MqttRpc rpc = new MqttRpc();
        Map<String, Object> requestParams = getRequestParams();
        String topic = "request/math/scene/execute/logs";
        return rpc.requestWithObject(topic, JSON.toJSONString(requestParams), PageLogDataResult.class);
    }

    private Map<String, Object> getRequestParams() {
        Map<String, Object> reqParams = new HashMap<>();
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
