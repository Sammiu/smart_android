package com.sammiu.smart.model;


import java.util.List;

public class PageLogDataResult {
    private boolean hasMore;
    private int nextLastId;
    private List<SceneExecLogModel> data;

    public List<SceneExecLogModel> getData() {
        return data;
    }

    public void setData(List<SceneExecLogModel> data) {
        this.data = data;
    }

    public int getNextLastId() {
        return nextLastId;
    }

    public void setNextLastId(int nextLastId) {
        this.nextLastId = nextLastId;
    }

    public boolean getHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }
}
