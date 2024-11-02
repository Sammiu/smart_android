package com.sammiu.smart.model;

import java.util.Map;

public class SmartHomeCtlParams {
    private int devId;
    private String categoryKey;
    private Map<String, String> props;

    public SmartHomeCtlParams() {
    }

    public SmartHomeCtlParams(int devId, String categoryKey) {
        this.devId = devId;
        this.categoryKey = categoryKey;
    }

    public int getDevId() {
        return devId;
    }

    public void setDevId(int devId) {
        this.devId = devId;
    }

    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public Map<String, String> getProps() {
        return props;
    }

    public void setProps(Map<String, String> props) {
        this.props = props;
    }
}
