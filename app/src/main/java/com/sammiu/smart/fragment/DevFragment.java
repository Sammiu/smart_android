package com.sammiu.smart.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.alibaba.fastjson.TypeReference;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.sammiu.smart.R;
import com.sammiu.smart.activity.BaseActivity;
import com.sammiu.smart.activity.SCtrlAirConditionerActivity;
import com.sammiu.smart.activity.SCtrlSetTopBoxActivity;
import com.sammiu.smart.activity.SCtrlTelevisionActivity;
import com.sammiu.smart.activity.SmartCtrlFanActivity;
import com.sammiu.smart.activity.SmartGatewayActivity;
import com.sammiu.smart.activity.SmartPanelActivity;
import com.sammiu.smart.adapter.DeviceListAdapter;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.constants.Constants;
import com.sammiu.smart.manager.NetworkManager;
import com.sammiu.smart.manager.UDPManager;
import com.sammiu.smart.model.DeviceModel;
import com.sammiu.smart.model.PairDeviceModel;
import com.sammiu.smart.model.PanelKeyLogPageModel;
import com.sammiu.smart.model.SmartHomeEvent;
import com.sammiu.smart.utils.NetworkUtil;
import com.sammiu.smart.utils.ToastTool;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DevFragment extends Fragment {

    private final String TAG = DevFragment.class.getSimpleName();
    private View mRootView;
    private RecyclerView recyclerView;
    private SmartRefreshLayout swipeRefreshLayout;
    private View networkTips;

    private List<DeviceModel> localDevices;
    private DeviceListAdapter deviceListAdapter;

    private boolean foundGateway;
    private Handler mainHandler;
    private Thread loadThread;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mRootView = inflater.inflate(R.layout.fragment_dev, container);
        initView();
        initRecyclerView();
        adjustFullScreenPaddingTop();
        initSwipeRefreshLayout();
        mainHandler = new Handler(Looper.getMainLooper());
        return mRootView;
    }

    @Override
    public void onStart() {
        super.onStart();

        NetworkManager.getIns().registerCallback(this::onWifiCapabilityChanged);
    }

    private void initView() {
        localDevices = new ArrayList<>();

        networkTips = mRootView.findViewById(R.id.network_tips);
        swipeRefreshLayout = mRootView.findViewById(R.id.swipeRefreshLayout);
    }

    private void initRecyclerView() {
        RecyclerView recyclerView = mRootView.findViewById(R.id.list_recycler_view);
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getContext());
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setJustifyContent(JustifyContent.FLEX_START);
        recyclerView.setLayoutManager(layoutManager);

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) recyclerView.getLayoutParams();
        deviceListAdapter = new DeviceListAdapter(getContext(), params.getMarginEnd(), null);
        recyclerView.setAdapter(deviceListAdapter);
        deviceListAdapter.setOnClickListener(new DeviceListAdapter.OnClickListener() {
            @Override
            public void onClickCardItem(DeviceModel item, int position) {
                try {
                    if (Constants.SMART_GATEWAY.equals(item.getCategoryKey())) {
                        Intent intent = new Intent(requireContext(), SmartGatewayActivity.class);
                        intent.putExtra("title", item.getName());
                        intent.putExtra("serialNumber", item.getSerialNumber());
                        intent.putExtra("ipaddress", item.getIpaddress());
                        intent.putExtra("version", item.getVersion());
                        startActivity(intent);
                    } else {
                        Class<?> clz = getTargetActivityClz(item.getCategoryKey());
                        Intent intent = new Intent(requireContext(), clz);
                        intent.putExtra("id", item.getId());
                        intent.putExtra("title", item.getName());
                        intent.putExtra("specs", JSON.toJSONString(item.getSpecs()));
                        startActivity(intent);
                    }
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
                if (NetworkUtil.isWifiAvailable(requireContext()) && foundGateway) {
                    loadDeviceAsync();
                } else {
                    swipeRefreshLayout.finishRefresh(false);
                }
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

    private void pushLocalDevice(String serialNumber, String categoryKey, String ipaddress, int version) {
        for (DeviceModel currentDev : localDevices) {
            if (currentDev.isLocalDevice() && Objects.equals(serialNumber, currentDev.getSerialNumber())) {
                return;
            }
        }
        foundGateway = true;
        DeviceModel device = new DeviceModel();
        device.setLocalDevice(true);
        device.setSerialNumber(serialNumber);
        device.setName(getString(R.string.gateway));
        device.setCategoryKey(categoryKey);
        device.setIpaddress(ipaddress);
        device.setVersion(version);
        localDevices.add(device);
        deviceListAdapter.updateDataSource(localDevices);
        tryLoadDevice();
    }

    public static List<DeviceModel> mergeLists(List<DeviceModel> localDevices, List<DeviceModel> subDevices) {
        return Stream.concat(
                Objects.nonNull(localDevices) ? localDevices.stream() : Stream.empty(),
                Objects.nonNull(subDevices) ? subDevices.stream() : Stream.empty()
        ).collect(Collectors.toList());
    }

    private void tryLoadDevice() {
        loadDeviceAsync(this::tryLoadDevice);
    }

    private void loadDeviceAsync() {
        loadDeviceAsync(() -> {
        });
    }

    private void loadDeviceAsync(Runnable onRpcFailure) {
        if (loadThread != null && !loadThread.isInterrupted()) {
            loadThread.interrupt();
        }
        loadThread = new Thread(() -> {
            try {
                MqttRpc rpc = new MqttRpc();
                MqttRpcResponse<List<DeviceModel>> result = rpc.requestWithArray("request/math/device/list", false, DeviceModel.class);
                if (isAdded()) {
                    mainHandler.post(() -> {
                        if (result.isSuccess()) {
                            swipeRefreshLayout.finishRefresh(500, true, false);
                            List<DeviceModel> devices = mergeLists(localDevices, result.getData());
                            deviceListAdapter.updateDataSource(devices);
                        } else {
                            onRpcFailure.run();
                            swipeRefreshLayout.finishRefresh(500, false, false);
                        }
                    });
                }
            } catch (Exception exception) {
                if (isAdded()) {
                    swipeRefreshLayout.finishRefresh(500, false, false);
                    onRpcFailure.run();
                }
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
            }
        });
        loadThread.start();
    }

    public void onReceiveMessage(SmartHomeEvent<PairDeviceModel> event, String ipaddress) {
        PairDeviceModel pairDevice = event.getDataPayload();
        if (Constants.SMART_HOME_PAIRING_EVENT.equals(event.getType()) && pairDevice != null) {
            mainHandler.post(() -> pushLocalDevice(pairDevice.getDeviceId(), pairDevice.getCategory(), ipaddress, pairDevice.getVersion()));
        }
    }

    private void onWifiCapabilityChanged(boolean hasCapability) {
        if (hasCapability) {
            mainHandler.post(() -> networkTips.setVisibility(View.GONE));
            if (foundGateway) {
                loadDeviceAsync();
            }
        } else {
            mainHandler.post(() -> {
                localDevices.clear();
                deviceListAdapter.clear();
                networkTips.setVisibility(View.VISIBLE);
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (NetworkUtil.isWifiAvailable(requireContext())) {
            networkTips.setVisibility(View.GONE);
            if (foundGateway) {
                loadDeviceAsync();
            }
        } else {
            deviceListAdapter.clear();
            networkTips.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        NetworkManager.getIns().unregisterCallback(this::onWifiCapabilityChanged);
    }
}
