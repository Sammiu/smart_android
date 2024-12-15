package com.sammiu.smart.fragment;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.PopupWindow;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.sammiu.smart.R;
import com.sammiu.smart.activity.SceneExecLogActivity;
import com.sammiu.smart.adapter.SceneListAdapter;
import com.sammiu.smart.client.MqttRpc;
import com.sammiu.smart.client.MqttRpcResponse;
import com.sammiu.smart.model.SceneModel;
import com.sammiu.smart.utils.NetworkUtil;
import com.sammiu.smart.utils.ToastTool;
import com.sammiu.smart.view.LoadingView;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.layout.api.RefreshLayout;
import com.scwang.smart.refresh.layout.listener.OnRefreshListener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public class SceneFragment extends Fragment {

    private final String TAG = SceneFragment.class.getSimpleName();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final int SORT_DEFAULT = 1;
    private final int SORT_RECENTLY_ADDED = 2;
    private final int SORT_RECENTLY_EXECUTED = 3;

    private int sortType = SORT_DEFAULT;
    private View mRootView;
    private View mToolBar;
    private View mNetworkTips;
    private Button btnCancel;
    private Button btnFilter;
    private EditText editTextSearch;
    private View mOverlayView;
    private LoadingView loadingView;
    private PopupWindow sceneSortPopupWindow;
    private SmartRefreshLayout swipeRefreshLayout;
    private List<Button> sortItems;
    private List<SceneModel> scenes;
    private SceneListAdapter adapter;
    private Thread loadThread;

    private boolean loaded;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mRootView = inflater.inflate(R.layout.fragment_scene, container);
        initView();
        initSearchEditText();
        initSwipeRefreshLayout();
        initRecyclerView();
        adjustFullScreenPaddingTop();
        return mRootView;
    }

    private void initView() {
        mRootView.findViewById(R.id.btn_menu).setOnClickListener(this::onclick);
        mRootView.findViewById(R.id.search_icon).setOnClickListener(this::onclick);
        mRootView.findViewById(R.id.btn_sort).setOnClickListener(this::onclick);
        mToolBar = mRootView.findViewById(R.id.toolbar);
        mNetworkTips = mRootView.findViewById(R.id.network_tips);
        btnCancel = mRootView.findViewById(R.id.btn_cancel);
        btnCancel.setOnClickListener(this::onclick);
        btnFilter = mRootView.findViewById(R.id.btn_filter);
        swipeRefreshLayout = mRootView.findViewById(R.id.swipeRefreshLayout);

        editTextSearch = mRootView.findViewById(R.id.edit_text_search);
        mOverlayView = mRootView.findViewById(R.id.overlay_view);
        mOverlayView.setOnClickListener(this::onclick);
        loadingView = mRootView.findViewById(R.id.loading_view);
        btnFilter.setText(getString(R.string.scene_all_count, 0));

        loadingView.start();
    }

    private void initSearchEditText() {
        editTextSearch.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (v.getId() == R.id.edit_text_search) {
                    if (hasFocus) {
                        editTextSearch.setHint(R.string.please_input_scene_name);
                        btnCancel.setVisibility(View.VISIBLE);
                        mToolBar.setVisibility(View.GONE);
                    } else {
                        editTextSearch.setHint(R.string.search_my_scene);
                        btnCancel.setVisibility(View.GONE);
                        mToolBar.setVisibility(View.VISIBLE);
                    }
                }
            }
        });
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (scenes == null) return;

                String text = s.toString();
                if (TextUtils.isEmpty(text)) {
                    adapter.updateDataSource(scenes);
                } else {
                    List<SceneModel> result = sceneFilter(text);
                    adapter.updateDataSource(result);
                }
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
                loadDataAsync(result -> {
                    swipeRefreshLayout.finishRefresh(result.isSuccess());
                    if (result.isSuccess()) {
                        scenes = result.getData();
                        onLoadDataSuccess();
                    }
                }, () -> swipeRefreshLayout.finishRefresh(false));
            }
        });
    }

    private void initRecyclerView() {
        RecyclerView recyclerView = mRootView.findViewById(R.id.list_recycler_view);
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getContext());
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setJustifyContent(JustifyContent.FLEX_START);
        recyclerView.setLayoutManager(layoutManager);

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) btnCancel.getLayoutParams();
        adapter = new SceneListAdapter(getContext(), params.getMarginEnd(), scenes);
        adapter.setItemListener(new SceneListAdapter.OnListItemListener() {
            @Override
            public void onItemClick(SceneModel item) {
                if (NetworkUtil.isWifiAvailable(requireContext())) {
                    executeSceneAsync(item.getId());
                } else {
                    ToastTool.showToast(requireContext(), R.string.network_no_connected);
                }
            }

            @Override
            public void onToggleStatus(SceneModel item, SwitchCompat switchCompat, CompoundButton.OnCheckedChangeListener listener) {
                if (NetworkUtil.isWifiAvailable(requireContext())) {
                    toggleStatusAsync(item, switchCompat, listener);
                } else {
                    ToastTool.showToast(requireContext(), R.string.network_no_connected);
                }
            }
        });
        recyclerView.setAdapter(adapter);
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

    private void showSortPopupWindow(View anchor) {
        if (sceneSortPopupWindow == null) {
            sortItems = new ArrayList<>();
            View sortRootView = LayoutInflater.from(getContext()).inflate(R.layout.popup_scene_sort, null, false);
            sortRootView.findViewById(R.id.root).setClipToOutline(true);
            sceneSortPopupWindow = new PopupWindow(getContext());
            sceneSortPopupWindow.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
            sceneSortPopupWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
            sceneSortPopupWindow.setContentView(sortRootView);
            sceneSortPopupWindow.setOutsideTouchable(false);
            sceneSortPopupWindow.setBackgroundDrawable(new ColorDrawable(0x000000));
            sceneSortPopupWindow.setClippingEnabled(true);
            sceneSortPopupWindow.setOnDismissListener(new PopupWindow.OnDismissListener() {
                @Override
                public void onDismiss() {
                    mOverlayView.setVisibility(View.GONE);
                }
            });
            sortRootView.setClipToOutline(true);
            sortRootView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);

            sortItems.add(sortRootView.findViewById(R.id.sort_default_menu));
            sortItems.add(sortRootView.findViewById(R.id.sort_recently_added_menu));
            sortItems.add(sortRootView.findViewById(R.id.sort_recently_executed_menu));
            sortItems.forEach(itemView -> itemView.setOnClickListener(this::onSortMenuItemClick));

            sortItems.get(0).setSelected(true);
        }
        float anchorWidth = anchor.getMeasuredWidth();
        float contentWidth = sceneSortPopupWindow.getContentView().getMeasuredWidth();

        sceneSortPopupWindow.showAsDropDown(anchor, (int) (anchorWidth - contentWidth), 20);
    }

    private void onLoadDataSuccess() {
        sort(sortType, scenes);
        adapter.updateDataSource(scenes);
        mRootView.findViewById(R.id.search_container).setVisibility(View.VISIBLE);
        mToolBar.setVisibility(View.VISIBLE);
        mNetworkTips.setVisibility(View.GONE);
        updateSceneCount();
        loaded = true;
    }

    private void updateSceneCount() {
        btnFilter.setText(getString(R.string.scene_all_count, scenes == null ? 0 : scenes.size()));
    }

    private void loadDataAsync(Consumer<MqttRpcResponse<List<SceneModel>>> onRpcComplete, Runnable onRpcFailure) {
        loadThread = new Thread(new Runnable() {
            @Override
            public void run() {
                MqttRpc rpc = new MqttRpc();
                try {
                    MqttRpcResponse<List<SceneModel>> result = rpc.requestWithArray("request/math/scene/list", false, SceneModel.class);
                    requireActivity().runOnUiThread(() -> onRpcComplete.accept(result));
                } catch (Exception exception) {
                    requireActivity().runOnUiThread(onRpcFailure);
                    Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
                }
            }
        });
        loadThread.start();
    }

    private void executeSceneAsync(int sceneId) {
        new Thread(() -> {
            MqttRpc rpc = new MqttRpc();
            try {
                MqttRpcResponse<Boolean> result = rpc.requestWithObject("request/math/scene/execute", String.valueOf(sceneId));
                if (!result.isSuccess()) {
                    showToastOnUiThread(result.getMessage());
                }
            } catch (Exception exception) {
                showToastOnUiThread(R.string.request_network_error);
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
            }
        }).start();
    }

    private void toggleStatusAsync(SceneModel item, SwitchCompat switchCompat, CompoundButton.OnCheckedChangeListener listener) {
        new Thread(() -> {
            MqttRpc rpc = new MqttRpc();
            try {
                Map<String, Object> params = new HashMap<String, Object>() {{
                    put("sceneId", item.getId());
                    put("status", switchCompat.isChecked());
                }};
                String message = JSON.toJSONString(params);
                MqttRpcResponse<Boolean> result = rpc.requestWithObject("request/math/scene/toggle", message);
                if (!result.isSuccess()) {
                    failedToToggleStatus(item, switchCompat, listener, result.getMessage());
                }
            } catch (Exception exception) {
                String errMsg = getString(R.string.request_network_error);
                failedToToggleStatus(item, switchCompat, listener, errMsg);
                Log.e(TAG, Objects.requireNonNull(exception.getMessage()));
            }
        }).start();
    }

    private void failedToToggleStatus(SceneModel item, SwitchCompat switchCompat, CompoundButton.OnCheckedChangeListener listener, String errMsg) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> {
                boolean status = !switchCompat.isChecked();
                ToastTool.showToast(getContext(), errMsg);
                item.setEnable(status);
                switchCompat.setOnCheckedChangeListener(null);
                switchCompat.setChecked(status);
                switchCompat.setOnCheckedChangeListener(listener);
            });
        }
    }

    private void showToastOnUiThread(int resId) {
        showToastOnUiThread(getString(resId));
    }

    private void showToastOnUiThread(String message) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> ToastTool.showToast(getContext(), message));
        }
    }

    private void onSortMenuItemClick(View view) {
        sceneSortPopupWindow.dismiss();
        sortItems.forEach(item -> item.setSelected(item.getId() == view.getId()));

        int sourceId = view.getId();
        if (sourceId == R.id.sort_default_menu) {
            sortType = SORT_DEFAULT;
        } else if (sourceId == R.id.sort_recently_added_menu) {
            sortType = SORT_RECENTLY_ADDED;
        } else if (sourceId == R.id.sort_recently_executed_menu) {
            sortType = SORT_RECENTLY_EXECUTED;
        }
        sort(sortType, scenes);
        adapter.updateDataSource(scenes);
    }

    private void onclick(View view) {
        int sourceId = view.getId();
        if (sourceId == R.id.search_icon) {
            editTextSearch.requestFocus();
            showSoftInput(requireContext(), editTextSearch);
        } else if (sourceId == R.id.btn_cancel) {
            editTextSearch.clearFocus();
            editTextSearch.setText(null);
        } else if (sourceId == R.id.btn_sort) {
            mOverlayView.setVisibility(View.VISIBLE);
            showSortPopupWindow(view);
        } else if (sourceId == R.id.overlay_view && sceneSortPopupWindow != null) {
            sceneSortPopupWindow.dismiss();
        } else if (sourceId == R.id.btn_menu) {
            if (NetworkUtil.isWifiAvailable(requireContext())) {
                startActivity(new Intent(getContext(), SceneExecLogActivity.class));
            } else {
                ToastTool.showToast(requireContext(), R.string.network_no_connected);
            }
        }
    }

    private List<SceneModel> sceneFilter(String name) {
        List<SceneModel> data = new ArrayList<>();
        scenes.forEach(item -> {
            if (item.getName().contains(name)) {
                data.add(item);
            }
        });
        return data;
    }

    private void sort(int sortType, List<SceneModel> scenes) {
        if (sortType == SORT_DEFAULT) {
            sortBySortAsc(scenes);
        } else if (sortType == SORT_RECENTLY_ADDED) {
            sortByCreateTimeDesc(scenes);
        } else if (sortType == SORT_RECENTLY_EXECUTED) {
            sortByLastExecutionTimeDesc(scenes);
        }
    }

    private void sortBySortAsc(List<SceneModel> sceneList) {
        sceneList.sort(Comparator.comparingInt(SceneModel::getSort));
    }

    private void sortByLastExecutionTimeDesc(List<SceneModel> sceneList) {
        sceneList.sort((s1, s2) -> compareTime(s1.getLastExecutionTime(), s2.getLastExecutionTime()));
    }

    private void sortByCreateTimeDesc(List<SceneModel> sceneList) {
        sceneList.sort((s1, s2) -> compareTime(s1.getCreateTime(), s2.getCreateTime()));
    }

    private int compareTime(String s1, String s2) {
        if (TextUtils.isEmpty(s1) && TextUtils.isEmpty(s2)) {
            return 0;
        } else if (TextUtils.isEmpty(s1)) {
            return 1; // null 视为最小值，排在后面
        } else if (TextUtils.isEmpty(s2)) {
            return -1; // null 视为最小值
        } else {
            LocalDateTime time1 = LocalDateTime.parse(s1, formatter);
            LocalDateTime time2 = LocalDateTime.parse(s2, formatter);
            return time2.compareTo(time1);
        }
    }

    private void abortLoadThread() {
        if (loadThread != null && loadThread.isInterrupted()) {
            loadThread.interrupt();
            loadThread = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        Context context = requireContext();
        if (NetworkUtil.isWifiAvailable(context)) {
            loadDataAsync(result -> {
                loadingView.stopAndHide();
                if (result.isSuccess()) {
                    scenes = result.getData();
                    onLoadDataSuccess();
                }
            }, loadingView::stopAndHide);
        } else {
            loadingView.stopAndHide();
            if (loaded) {
                ToastTool.showToast(context, R.string.network_no_connected);
            } else {
                mNetworkTips.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        abortLoadThread();
    }

    public static void showSoftInput(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (view != null && imm != null) {
            imm.showSoftInput(view, 0);
        }
    }
}
