package com.sammiu.smart.utils;

import java.util.Map;

public class MapUtil {

    // 通用的方法，用于根据键获取值并转换成指定的类型
    public static <T> T getValue(Map<String, String> map, String key, T defVal, Class<T> clazz) {
        String value = map.get(key);
        if (value == null) {
            return defVal;
        }

        if (clazz == String.class) {
            return clazz.cast(value);
        } else if (clazz == Integer.class) {
            return clazz.cast(Integer.valueOf(value));
        } else if (clazz == Double.class) {
            return clazz.cast(Double.valueOf(value));
        } else if (clazz == Boolean.class) {
            return clazz.cast(Boolean.valueOf(value));
        }
        // 你可以根据需要添加更多的类型转换

        throw new IllegalArgumentException("Unsupported type: " + clazz);
    }
}
