package com.sammiu.smart.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.sammiu.smart.R;

public class ProfileFragment extends Fragment {

    private final String TAG = ProfileFragment.class.getSimpleName();

    private View mRootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mRootView = inflater.inflate(R.layout.fragment_profile, container, false);
        bindView();
        adjustFullScreenPaddingTop();
        return mRootView;
    }

    private void bindView() {

    }

    private void adjustFullScreenPaddingTop() {
        ConstraintLayout view = mRootView.findViewById(R.id.root);
        view.post(new Runnable() {
            @Override
            public void run() {
                int statusBarHeight = view.getRootWindowInsets().getSystemWindowInsetTop();
                view.setPadding(view.getPaddingLeft(), statusBarHeight, view.getPaddingRight(), view.getPaddingBottom());
            }
        });
    }
}
