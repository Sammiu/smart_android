package com.sammiu.smart.model;

public class SmartHomeEvent<T> {

    private int version;
    private int messageId;
    private long timestamp;
    private String type;
    private T dataPayload;

    public SmartHomeEvent() {
        this.version = 1;
        this.timestamp = System.currentTimeMillis();
    }

    public SmartHomeEvent(String type) {
        this();

        this.type = type;
    }

    public SmartHomeEvent(String type, T dataPayload) {
        this();

        this.type = type;
        this.dataPayload = dataPayload;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public T getDataPayload() {
        return dataPayload;
    }

    public void setDataPayload(T dataPayload) {
        this.dataPayload = dataPayload;
    }
}
