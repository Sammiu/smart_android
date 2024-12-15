package com.sammiu.smart.manager;

import com.sammiu.smart.R;
import com.sammiu.smart.constants.Constants;

import java.util.HashMap;
import java.util.Map;

public class DeviceIconManager {

    private static final Map<String, Integer> deviceIconMap = new HashMap<>();

    static {
        deviceIconMap.put(Constants.SMART_AIR_CONDITIONER, R.mipmap.smart_air_conditioner);
        deviceIconMap.put(Constants.SMART_FAN, R.mipmap.smart_fan);
        deviceIconMap.put(Constants.SMART_GATEWAY, R.mipmap.smart_gateway);
        deviceIconMap.put(Constants.SMART_LIGHT, R.mipmap.smart_light);
        deviceIconMap.put(Constants.SMART_PANEL, R.mipmap.smart_panel);
        deviceIconMap.put(Constants.SMART_SET_TOP_BOX, R.mipmap.smart_set_top_box);
        deviceIconMap.put(Constants.SMART_TELEVISION, R.mipmap.smart_tv);
    }

    public static int getIconForDeviceType(String category) {
        return deviceIconMap.getOrDefault(category, 0);
    }
}
