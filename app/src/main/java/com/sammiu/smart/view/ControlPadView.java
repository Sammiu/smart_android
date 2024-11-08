package com.sammiu.smart.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import com.sammiu.smart.R;

public class ControlPadView extends View {

    private final String TAG = ControlPadView.class.getSimpleName();

    public static final int TOUCH_DIRECTION_OUTSIDE = -1;
    public static final int TOUCH_DIRECTION_NONE = 0;
    public static final int TOUCH_DIRECTION_CENTER = 1;
    public static final int TOUCH_DIRECTION_LEFT = 2;
    public static final int TOUCH_DIRECTION_UP = 3;
    public static final int TOUCH_DIRECTION_RIGHT = 4;
    public static final int TOUCH_DIRECTION_DOWN = 5;

    private Paint leftInnerPaint;
    private Paint leftOuterPaint;
    private Paint topInnerPaint;
    private Paint topOuterPaint;
    private Paint rightInnerPaint;
    private Paint rightOuterPaint;
    private Paint bottomInnerPaint;
    private Paint bottomOuterPaint;
    private Paint okPaint;

    private float centerX;
    private float centerY;
    private final float sweepAngle = 90.1f;


    private float innerStrokeWidth = 120f;
    private float outerStrokeWidth = 124f;
    private int innerColor = Color.parseColor("#fcfcfc");
    private int innerActiveColor = innerColor;
    private int outerColor = Color.parseColor("#bae8e8e8");
    private int outerActiveColor = outerColor;

    private float radius;
    private float circleRadius;
    private float arcLength;
    private float halfStrokeWidth;
    private float halfDividerAngle;
    private float dividerAngle;
    private RectF arcRectF;
    private RectF circleRectF;

    private Bitmap leftBitMap;
    private Bitmap upBitMap;
    private Bitmap rightBitMap;
    private Bitmap downBitMap;
    private Bitmap centerBitMap;

    private OnControlPadClickListener listener;

    private boolean initDrawDataFlag = true;
    private int touchDirection = TOUCH_DIRECTION_NONE;

    public ControlPadView(Context context) {
        super(context);
        initAttr(context, null);
        init();
    }

    public ControlPadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initAttr(context, attrs);
        init();
    }

    private void initAttr(Context context, AttributeSet attrs) {
        if (attrs != null) {
            TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.ControlPadView);
            innerColor = typedArray.getColor(R.styleable.ControlPadView_innerColor, innerColor);
            innerActiveColor = typedArray.getColor(R.styleable.ControlPadView_innerActiveColor, innerColor);
            innerStrokeWidth = typedArray.getDimension(R.styleable.ControlPadView_innerStrokeWidth, 20);
            outerColor = typedArray.getColor(R.styleable.ControlPadView_outerColor, outerColor);
            outerActiveColor = typedArray.getColor(R.styleable.ControlPadView_outerActiveColor, outerColor);
            outerStrokeWidth = typedArray.getDimension(R.styleable.ControlPadView_outerStrokeWidth, 22);

            int centerIconResId = typedArray.getResourceId(R.styleable.ControlPadView_centerIcon, R.mipmap.ctrl_pad_ok);
            centerBitMap = BitmapFactory.decodeResource(getResources(), centerIconResId);

            int upIconResId = typedArray.getResourceId(R.styleable.ControlPadView_upIcon, R.mipmap.ctrl_pad_up);
            upBitMap = BitmapFactory.decodeResource(getResources(), upIconResId);

            int rightIconResId = typedArray.getResourceId(R.styleable.ControlPadView_rightIcon, R.mipmap.ctrl_pad_right);
            rightBitMap = BitmapFactory.decodeResource(getResources(), rightIconResId);

            int downIconResId = typedArray.getResourceId(R.styleable.ControlPadView_downIcon, R.mipmap.ctrl_pad_down);
            downBitMap = BitmapFactory.decodeResource(getResources(), downIconResId);

            int leftIconResId = typedArray.getResourceId(R.styleable.ControlPadView_leftIcon, R.mipmap.ctrl_pad_left);
            leftBitMap = BitmapFactory.decodeResource(getResources(), leftIconResId);

            typedArray.recycle();
        }
    }

    private void init() {
        leftInnerPaint = createPaint(innerColor, innerStrokeWidth);
        leftOuterPaint = createPaint(outerColor, outerStrokeWidth);
        topInnerPaint = createPaint(innerColor, innerStrokeWidth);
        topOuterPaint = createPaint(outerColor, outerStrokeWidth);
        rightInnerPaint = createPaint(innerColor, innerStrokeWidth);
        rightOuterPaint = createPaint(outerColor, outerStrokeWidth);
        bottomInnerPaint = createPaint(innerColor, innerStrokeWidth);
        bottomOuterPaint = createPaint(outerColor, outerStrokeWidth);

        okPaint = createFillPaint(innerColor);
    }

    private Paint createPaint(int color, float strokeWidth) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE); // 设置样式为空心
        paint.setStrokeWidth(strokeWidth);       // 圆环宽度为 20dp
        paint.setAntiAlias(true);        // 开启抗锯齿
        return paint;
    }

    private Paint createFillPaint(int color) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL); // 设置样式为空心
        paint.setAntiAlias(true);        // 开启抗锯齿
        return paint;
    }

    private void initDrawData(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();

        arcLength = outerStrokeWidth - innerStrokeWidth;
        centerX = width / 2f;
        centerY = height / 2f;
        radius = (Math.min(width, height)) / 2f;
        dividerAngle = (float) ((arcLength / radius) * (360 / (2f * Math.PI)));
        halfDividerAngle = dividerAngle / 2f;
        halfStrokeWidth = outerStrokeWidth / 2f;

        arcRectF = new RectF(halfStrokeWidth, halfStrokeWidth, width - halfStrokeWidth, height - halfStrokeWidth);


        circleRadius = radius - innerStrokeWidth - arcLength;

        circleRectF = new RectF(centerX - circleRadius, centerY - circleRadius, centerX + circleRadius, circleRadius + centerY);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        if (initDrawDataFlag) {
            initDrawData(canvas);
            initDrawDataFlag = false;
        }

        bottomInnerPaint.setColor(touchDirection == TOUCH_DIRECTION_DOWN ? innerActiveColor : innerColor);
        leftInnerPaint.setColor(touchDirection == TOUCH_DIRECTION_LEFT ? innerActiveColor : innerColor);
        topInnerPaint.setColor(touchDirection == TOUCH_DIRECTION_UP ? innerActiveColor : innerColor);
        rightInnerPaint.setColor(touchDirection == TOUCH_DIRECTION_RIGHT ? innerActiveColor : innerColor);
        okPaint.setColor(touchDirection == TOUCH_DIRECTION_CENTER ? innerActiveColor : innerColor);

        bottomOuterPaint.setColor(touchDirection == TOUCH_DIRECTION_DOWN ? outerActiveColor : outerColor);
        leftOuterPaint.setColor(touchDirection == TOUCH_DIRECTION_LEFT ? outerActiveColor : outerColor);
        topOuterPaint.setColor(touchDirection == TOUCH_DIRECTION_UP ? outerActiveColor : outerColor);
        rightOuterPaint.setColor(touchDirection == TOUCH_DIRECTION_RIGHT ? outerActiveColor : outerColor);

        canvas.drawArc(arcRectF, 45, sweepAngle, false, bottomOuterPaint);
        canvas.drawArc(arcRectF, 45, sweepAngle, false, bottomInnerPaint);

        canvas.drawArc(arcRectF, 135, sweepAngle, false, leftOuterPaint);
        canvas.drawArc(arcRectF, 135 + halfDividerAngle, sweepAngle - dividerAngle, false, leftInnerPaint);

        canvas.drawArc(arcRectF, 225, sweepAngle, false, topOuterPaint);
        canvas.drawArc(arcRectF, 225 + halfDividerAngle, sweepAngle - dividerAngle, false, topInnerPaint);

        canvas.drawArc(arcRectF, 315, sweepAngle, false, rightOuterPaint);
        canvas.drawArc(arcRectF, 315 + halfDividerAngle, sweepAngle - dividerAngle, false, rightInnerPaint);

        canvas.drawArc(circleRectF, 0, 360f, true, okPaint);

        canvas.drawBitmap(leftBitMap, (outerStrokeWidth - leftBitMap.getWidth()) / 2f, centerY - leftBitMap.getHeight() / 2f, null);
        canvas.drawBitmap(upBitMap, centerX - upBitMap.getWidth() / 2f, (outerStrokeWidth - upBitMap.getHeight()) / 2f, null);
        canvas.drawBitmap(rightBitMap, getWidth() - (outerStrokeWidth + rightBitMap.getWidth()) / 2f, centerY - rightBitMap.getHeight() / 2f, null);
        canvas.drawBitmap(downBitMap, centerX - downBitMap.getWidth() / 2f, getHeight() - (outerStrokeWidth + rightBitMap.getHeight()) / 2f, null);
        canvas.drawBitmap(centerBitMap, centerX - centerBitMap.getWidth() / 2f, centerY - centerBitMap.getHeight() / 2f, null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getAction();
        float x = event.getX();
        float y = event.getY();

        if (action == MotionEvent.ACTION_DOWN) {
            double distance = getDistanceFormTwoSpot(centerX, centerY, x, y);
            if (distance <= circleRadius) {
                touchDirection = TOUCH_DIRECTION_CENTER;
            } else if (distance <= radius) {
                double angle = getRotationBetweenLines(centerX, centerY, x, y);
                touchDirection = getDirection(angle);
            } else {
                touchDirection = TOUCH_DIRECTION_NONE;
            }

            invalidate();
            return true;
        } else if (action == MotionEvent.ACTION_MOVE) {
            int direction = TOUCH_DIRECTION_NONE;
            double distance = getDistanceFormTwoSpot(centerX, centerY, x, y);
            if (distance <= circleRadius) {
                direction = TOUCH_DIRECTION_CENTER;
            } else if (distance <= radius) {
                double angle = getRotationBetweenLines(centerX, centerY, x, y);
                direction = getDirection(angle);
            }

            if (direction != touchDirection) {
                touchDirection = TOUCH_DIRECTION_OUTSIDE;
                invalidate();
            }
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (listener != null) {
                listener.onOkClick(touchDirection);
            }

            touchDirection = TOUCH_DIRECTION_NONE;
            invalidate();
        }
        return super.onTouchEvent(event);
    }

    private int getDirection(double angle) {
        if (angle < 45 || angle > 315) {
            return TOUCH_DIRECTION_RIGHT;
        } else if (angle >= 45 && angle < 135) {
            return TOUCH_DIRECTION_DOWN;
        } else if (angle >= 135 && angle < 225) {
            return TOUCH_DIRECTION_LEFT;
        } else {
            return TOUCH_DIRECTION_UP;
        }
    }

    private double getDistanceFormTwoSpot(float x1, float y1, float x2, float y2) {
        float disX = x2 - x1;
        float disY = y2 - y1;

        return Math.sqrt(Math.pow(disX, 2) + Math.pow(disY, 2));
    }


    private double getRotationBetweenLines(float cx, float xy, float xInView, float yInView) {
        double dx = xInView - centerX;
        double dy = yInView - centerY;

        double angleRadians = Math.atan2(dy, dx);
        double angleDegrees = Math.toDegrees(angleRadians);

        if (angleDegrees < 0) {
            angleDegrees += 360;
        }
        return angleDegrees;
    }

    public void setOnControlPadClickListener(OnControlPadClickListener listener) {
        this.listener = listener;
    }

    public interface OnControlPadClickListener {
        void onOkClick(int direction);
    }
}
