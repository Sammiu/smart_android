package com.sammiu.smart.model;

public class LogItem<T> {

    private int itemType;
    private String date;
    private T data;

    public LogItem() {
    }

    public LogItem(int itemType) {
        this.itemType = itemType;
    }

    public LogItem(int itemType, String date) {
        this.itemType = itemType;
        this.date = date;
    }

    public LogItem(int itemType, T data) {
        this.itemType = itemType;
        this.data = data;
    }

    public int getItemType() {
        return itemType;
    }

    public String getDate() {
        return date;
    }

    public T getData() {
        return data;
    }
}
