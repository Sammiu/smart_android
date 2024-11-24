package com.sammiu.smart.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.sammiu.smart.R;
import com.sammiu.smart.activity.BaseActivity;
import com.sammiu.smart.activity.SCtrlAirConditionerActivity;
import com.sammiu.smart.activity.SCtrlSetTopBoxActivity;
import com.sammiu.smart.activity.SCtrlTelevisionActivity;
import com.sammiu.smart.activity.SmartCtrlFanActivity;
import com.sammiu.smart.activity.SmartPanelActivity;
import com.sammiu.smart.adapter.DeviceListAdapter;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.constants.Constants;
import com.sammiu.smart.model.DeviceModel;
import com.sammiu.smart.utils.ToastTool;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.util.List;
import java.util.Objects;

public class DevFragment extends Fragment {

    private final String TAG = DevFragment.class.getSimpleName();
    private View mRootView;
    private RecyclerView recyclerView;
    private SmartRefreshLayout swipeRefreshLayout;
    private List<DeviceModel> devices;

    private DeviceListAdapter deviceListAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mRootView = inflater.inflate(R.layout.fragment_dev, container);
        initView();
        initRecyclerView();
        adjustFullScreenPaddingTop();
        initSwipeRefreshLayout();
        loadDeviceAsync();
        return mRootView;
    }

    private void initView() {
        swipeRefreshLayout = mRootView.findViewById(R.id.swipeRefreshLayout);
    }

    private void initRecyclerView() {
        RecyclerView recyclerView = mRootView.findViewById(R.id.list_recycler_view);
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getContext());
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setJustifyContent(JustifyContent.FLEX_START);
        recyclerView.setLayoutManager(layoutManager);

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) recyclerView.getLayoutParams();
        deviceListAdapter = new DeviceListAdapter(getContext(), params.getMarginEnd(), devices);
        recyclerView.setAdapter(deviceListAdapter);
        deviceListAdapter.setOnClickListener(new DeviceListAdapter.OnClickListener() {
            @Override
            public void onClickCardItem(DeviceModel item, int position) {
                try {
                    Class<?> clz = getTargetActivityClz(item.getCategoryKey());
                    Intent intent = new Intent(requireContext(), clz);
                    intent.putExtra("id", item.getId());
                    intent.putExtra("title", item.getName());
                    intent.putExtra("specs", JSON.toJSONString(item.getSpecs()));
                    startActivity(intent);
                } catch (ClassNotFoundException notFoundException) {
                    Log.e(TAG, Objects.requireNonNull(notFoundException.getMessage()));
                }
            }
        });
    }

    private void adjustFullScreenPaddingTop() {
        ConstraintLayout view = mRootView.findViewById(R.id.root);
        view.post(new Runnable() {
            @Override
            public void run() {
                int statusBarHeight = view.getRootWindowInsets().getSystemWindowInsetTop();
                view.setPadding(view.getPaddingLeft(), statusBarHeight, view.getPaddingRight(), view.getPaddingBottom());
            }
        });
    }

    private void initSwipeRefreshLayout() {
        swipeRefreshLayout.setDragRate(0.7f);
        swipeRefreshLayout.setEnableRefresh(true);
        swipeRefreshLayout.setEnableLoadMore(false);
        swipeRefreshLayout.setEnableAutoLoadMore(false);
        swipeRefreshLayout.setDisableContentWhenRefresh(true);
        swipeRefreshLayout.setDisableContentWhenLoading(true);
        swipeRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                loadDeviceAsync();
            }
        });
    }

    private Class<?> getTargetActivityClz(String categoryKey) throws ClassNotFoundException {
        switch (categoryKey) {
            case Constants.SMART_AIR_CONDITIONER:
                return SCtrlAirConditionerActivity.class;
            case Constants.SMART_TELEVISION:
                return SCtrlTelevisionActivity.class;
            case Constants.SMART_SET_TOP_BOX:
                return SCtrlSetTopBoxActivity.class;
            case Constants.SMART_FAN:
                return SmartCtrlFanActivity.class;
            case Constants.SMART_PANEL:
                return SmartPanelActivity.class;
            default:
                throw new ClassNotFoundException("Can not found activity class.");
        }
    }

    private void loadDeviceAsync() {
        new Thread(() -> {
            try {
                MqttRpc rpc = new MqttRpc();
                MqttRpcResponse<List<DeviceModel>> result = rpc.requestWithArray("request/math/device/list", DeviceModel.class);
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> {
                        if (result.isSuccess()) {
                            swipeRefreshLayout.finishRefresh(500, true, false);
                            devices = result.getData();
                            deviceListAdapter.updateDataSource(devices);
                        } else {
                            swipeRefreshLayout.finishRefresh(500, false, false);
                            ToastTool.showToast(getContext(), result.getMessage());
                        }
                    });
                }
            } catch (Exception exception) {
                if (isAdded()) {
                    String errMsg = getString(R.string.request_network_error);
                    requireActivity().runOnUiThread(() -> ToastTool.showToast(getContext(), errMsg));
                    swipeRefreshLayout.finishRefresh(500, false, false);
                }
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
            }
        }).start();
    }

    private void showToastOnUiThread(int resId) {
        showToastOnUiThread(getString(resId));
    }

    private void showToastOnUiThread(String message) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> ToastTool.showToast(getContext(), message));
        }
    }
}
