package com.sammiu.smart.model;


import java.util.List;

public class PanelKeyLogPageModel {
    private boolean noMoreData;
    private int nextLastId;
    private List<PanelKeyLogModel> data;

    public List<PanelKeyLogModel> getData() {
        return data;
    }

    public void setData(List<PanelKeyLogModel> data) {
        this.data = data;
    }

    public int getNextLastId() {
        return nextLastId;
    }

    public void setNextLastId(int nextLastId) {
        this.nextLastId = nextLastId;
    }

    public boolean isNoMoreData() {
        return noMoreData;
    }

    public void setNoMoreData(boolean noMoreData) {
        this.noMoreData = noMoreData;
    }
}
