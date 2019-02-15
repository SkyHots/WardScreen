package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import com.cheerslife.utils.api.TimeUtils;

import java.util.Date;

/**
 * Author:rent
 * date:2018/12/13
 * des:
 */
public class LineCircleView extends View {
    public LineCircleView(Context context, Object[] data) {
        super(context);

        width = data.length * 30;
        mPaint = new Paint();
        mPaint.setColor(Color.parseColor("#A2A2A2"));
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setAntiAlias(true);
        mPaint.setTextSize(timeSize);
        this.data = data;

        mPaint_Gray = new Paint(mPaint);
        mPaint_Gray.setTextSize(18);
        mPaint_Gray.setColor(Color.parseColor("#C6CBDE"));


        mPaint_Dark = new Paint(mPaint);
        mPaint_Dark.setTextSize(12);
        mPaint_Dark.setColor(Color.parseColor("#898D9D"));

    }

    Paint mPaint, mPaint_Gray, mPaint_Dark;

    private int width;
    private int height = 20;
    private Object[] data;

//    @Override
//    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
//        super.onSizeChanged(w, h, oldw, oldh);
//        measure(View.MeasureSpec.makeMeasureSpec(10, View.MeasureSpec.EXACTLY)
//                , View.MeasureSpec.makeMeasureSpec(10, View.MeasureSpec.EXACTLY));
//    }

//    @Override
//    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
//        super.onMeasure();
////        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
//        setMeasuredDimension(width, height);
//    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        width = getWidth();
        height = getHeight();
    }

    short timeSize = 10, timeDis = 30, circleRadius = 8;
    float heightrate = (float) 0.75;

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.translate(-dis, 0);
        for (int i = 0; i < data.length; i++) {
            int start = i * timeDis;
            canvas.drawText((String) data[i], start, (float) (height * heightrate), mPaint);
            height = getHeight();
            String[] current = TimeUtils.SDF_HOUR_MINITES.format(new Date(TimeUtils.getNowTime())).split(":");
            String[] strings = ((String) data[i]).split(":");
            mPaint_Gray.setColor(Color.parseColor("#C6CBDE"));
            mPaint_Dark.setColor(Color.parseColor("#898D9D"));
            if (Integer.parseInt(current[0]) < Integer.parseInt(strings[0])) {
                mPaint_Gray.setColor(Color.parseColor("#898D9D"));
                mPaint_Dark.setColor(Color.parseColor("#C6CBDE"));
            } else if (Integer.parseInt(current[0]) == Integer.parseInt(strings[0])) {
                if (Integer.parseInt(current[1]) <= Integer.parseInt(strings[1])) {
                    mPaint_Gray.setColor(Color.parseColor("#898D9D"));
                    mPaint_Dark.setColor(Color.parseColor("#C6CBDE"));
                }
            }

            canvas.drawCircle(start + (timeDis / 2), (float) (height * heightrate - circleRadius * 2 - 3), circleRadius, mPaint_Gray);
            canvas.drawText(String.valueOf(i + 1), start + (timeDis / 2) - 3, (float) (height * heightrate - circleRadius * 2) + 1, mPaint_Dark);

        }
        if (data.length > 1) {
            canvas.drawLine(timeDis / 2, (float) (height * heightrate - circleRadius * 2 - 3),
                    (data.length - 1) * timeDis + (timeDis / 2),
                    (float) (height * heightrate - circleRadius * 2 - 3), mPaint_Gray);
            lastx = data.length * timeDis;
        }
    }

    int lastx = 0;
    float point_x = 0;
    float dis = 0;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (true || lastx <= width) {
            return super.onTouchEvent(event);
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            point_x = event.getX();
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            dis = point_x - event.getX();
            if (dis > 0 && dis <= lastx - width) {
                invalidate();
            }
        }
        return super.onTouchEvent(event);
    }
}
