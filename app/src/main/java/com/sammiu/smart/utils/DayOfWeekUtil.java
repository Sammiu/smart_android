package com.sammiu.smart.utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public class DayOfWeekUtil {

    public static String getDayOfWeek(LocalDate date) {
        // 获取星期几
        DayOfWeek dayOfWeek = date.getDayOfWeek();

        // 将 DayOfWeek 转换为对应的中文或本地语言名称
        return dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINA); // 使用中文
    }
}
