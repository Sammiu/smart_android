package com.sammiu.smart.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class LoadingView extends View {

    private RectF rectF;
    private Paint paint;
    private final int radius = 40; //半径
    private int count = 0;
    private boolean run = false; //动画控制

    public LoadingView(Context context) {
        super(context);
        init();
    }

    public LoadingView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    @Override

    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        setMeasuredDimension(radius * 2, radius * 2);
    }

    private void init() {

        paint = new Paint();

        paint.setAntiAlias(true);

        paint.setColor(Color.parseColor("#aaaaaa"));

        //可根据自己需求调整loading大小
        rectF = new RectF(radius - 3, 0, radius + 3, radius * 0.6f);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        canvas.rotate(count * 45, radius, radius);
        for (int i = 0; i < 8; i++) {

            paint.setAlpha(255 - i * 20);
            canvas.drawRoundRect(rectF, 20, 20, paint);
            canvas.rotate(45, radius, radius);
        }
        count++;
        if (count > 7) {
            count = 0;
        }
        if (run) {
            postInvalidateDelayed(50);
        }
    }

    public void start() {
        if (!run) {
            if (getVisibility() == GONE) {
                setVisibility(VISIBLE);
            }
            postInvalidateDelayed(50);
            run = true;
        }
    }

    public void stop() {
        run = false;
    }

    public void stopAndHide() {
        stop();
        this.setVisibility(GONE);
    }
}
