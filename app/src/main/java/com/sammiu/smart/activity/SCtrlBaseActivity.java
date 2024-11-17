package com.sammiu.smart.activity;

import android.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SCtrlBaseActivity extends ToolBarBaseActivity {

    protected final Map<String, String> emptyMap = Map.of();

    protected Map<String, Map<String, String>> specs;
    protected int devId;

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
