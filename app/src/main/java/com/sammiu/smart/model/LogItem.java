package com.sammiu.smart.model;

public class LogItem {
    public static final int TYPE_DATE = 0;
    public static final int TYPE_DATA = 1;

    private int itemType;
    private String date;
    private SceneExecLogModel data;

    public LogItem() {
    }

    public LogItem(String date) {
        this.itemType = TYPE_DATE;
        this.date = date;
    }

    public LogItem(SceneExecLogModel data) {
        this.itemType = TYPE_DATA;
        this.data = data;
    }

    public int getItemType() {
        return itemType;
    }

    public String getDate() {
        return date;
    }

    public SceneExecLogModel getData() {
        return data;
    }
}
