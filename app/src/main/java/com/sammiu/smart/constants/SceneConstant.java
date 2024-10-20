package com.sammiu.smart.constants;

import com.sammiu.smart.R;

import java.util.HashMap;
import java.util.Map;

public class SceneConstant {

    public static final String TRIGGER_MANUAL_CLICK_TYPE = "manual_click_trigger";
    public static final String TRIGGER_SMART_DEVICE_TYPE = "smart_device_trigger";

    public static Map<String, Integer> getSceneIcons() {
        Map<String, Integer> icons = new HashMap<>();
        icons.put("scene_dining", R.mipmap.scene_dining);
        icons.put("scene_garden", R.mipmap.scene_garden);
        icons.put("scene_go_home", R.mipmap.scene_go_home);
        icons.put("scene_illumination", R.mipmap.scene_illumination);
        icons.put("scene_leave_home", R.mipmap.scene_leave_home);
        icons.put("scene_meeting", R.mipmap.scene_meeting);
        icons.put("scene_morning_light", R.mipmap.scene_morning_light);
        icons.put("scene_movie", R.mipmap.scene_movie);
        icons.put("scene_off_work", R.mipmap.scene_off_work);
        icons.put("scene_sleep", R.mipmap.scene_sleep);
        icons.put("scene_work", R.mipmap.scene_work);
        return icons;
    }
}
