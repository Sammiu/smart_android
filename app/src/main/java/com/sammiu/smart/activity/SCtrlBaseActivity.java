package com.sammiu.smart.activity;

import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Pair;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.Toolbar;

import com.sammiu.smart.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SCtrlBaseActivity extends BaseActivity {

    protected final Map<String, String> emptyMap = Map.of();

    protected Map<String, Map<String, String>> specs;
    protected int devId;

    protected void setStatusBarColor() {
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

    protected void initToolbar(String title) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();
        Objects.requireNonNull(actionBar).setDisplayShowTitleEnabled(false);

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

        setToolbarTitle(title);
    }

    private void setToolbarTitle(String title) {
        int dimen = getResources().getDimensionPixelSize(R.dimen.text_large_size);
        TextView txtTitle = findViewById(R.id.toolbar_title);
        txtTitle.setTextColor(getColor(R.color.white));
        txtTitle.setText(title);
        txtTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, dimen);
    }

    protected List<Pair<String, String>> mapToPair(Map<String, String> modeMap) {
        List<Pair<String, String>> pairs = new ArrayList<>();
        if (modeMap != null) {
            for (Map.Entry<String, String> entry : modeMap.entrySet()) {
                pairs.add(Pair.create(entry.getKey(), entry.getValue()));
            }
        }
        return pairs;
    }
}
