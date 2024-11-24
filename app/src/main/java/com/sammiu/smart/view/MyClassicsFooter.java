package com.sammiu.smart.view;

import android.content.Context;
import android.util.AttributeSet;

import com.scwang.smart.refresh.footer.ClassicsFooter;

public class MyClassicsFooter extends ClassicsFooter {

    public MyClassicsFooter(Context context) {
        super(context);
    }

    public MyClassicsFooter(Context context, AttributeSet attrs) {
        super(context, attrs);
    }


    @Override
    public boolean setNoMoreData(boolean noMoreData) {
        mTitleText.setVisibility(noMoreData ? GONE : VISIBLE);
        return super.setNoMoreData(noMoreData);
    }
}
