package com.sammiu.smart.model;

import java.util.Map;

public class DeviceModel {
    private int id;
    private int productId;
    private int spaceId;
    private int categoryId;
    private String categoryKey;
    private String sName;
    private String name;
    private int protocol;
    private String serialNumber;
    private boolean isLocalDevice;
    private Map<String, Map<String, String>> specs;
    private String mac;
    private String createTime;
    private String ipaddress;
    private int version;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryKey() {
        return categoryKey;
    }

    public void setCategoryKey(String categoryKey) {
        this.categoryKey = categoryKey;
    }

    public int getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(int spaceId) {
        this.spaceId = spaceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getsName() {
        return sName;
    }

    public void setsName(String sName) {
        this.sName = sName;
    }

    public int getProtocol() {
        return protocol;
    }

    public void setProtocol(int protocol) {
        this.protocol = protocol;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public boolean isLocalDevice() {
        return isLocalDevice;
    }

    public void setLocalDevice(boolean localDevice) {
        isLocalDevice = localDevice;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Map<String, Map<String, String>> getSpecs() {
        return specs;
    }

    public void setSpecs(Map<String, Map<String, String>> specs) {
        this.specs = specs;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getIpaddress() {
        return ipaddress;
    }

    public void setIpaddress(String ipaddress) {
        this.ipaddress = ipaddress;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }
}
