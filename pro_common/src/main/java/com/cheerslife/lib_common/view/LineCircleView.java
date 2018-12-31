package com.cheerslife.lib_common.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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

        width = data.length * 60;
        mPaint = new Paint();
        mPaint.setColor(Color.parseColor("#A2A2A2"));
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setAntiAlias(true);
        mPaint.setTextSize(20);
        this.data = data;

        mPaint_Gray = new Paint(mPaint);
        mPaint_Gray.setTextSize(18);
        mPaint_Gray.setColor(Color.parseColor("#C6CBDE"));


        mPaint_Dark = new Paint(mPaint);
        mPaint_Dark.setColor(Color.parseColor("#898D9D"));

    }

    Paint mPaint, mPaint_Gray, mPaint_Dark;

    private int width;
    private int height = 50;
    private Object[] data;

//    @Override
//    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
//        super.onSizeChanged(w, h, oldw, oldh);
//        measure(View.MeasureSpec.makeMeasureSpec(10, View.MeasureSpec.EXACTLY)
//                , View.MeasureSpec.makeMeasureSpec(10, View.MeasureSpec.EXACTLY));
//    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
//        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawLine(0 + 20, height / 2 - 10, width - 25, height / 2 - 10, mPaint_Gray);
        for (int i = 0; i < data.length; i++) {
            int start = i * 60;
            canvas.drawText((String) data[i], start, height, mPaint);

            String[] current = TimeUtils.SDF_HOUR_MINITES.format(new Date(TimeUtils.getNowTime())).split(":");
            String[] strings = ((String)data[i]).split(":");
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

            canvas.drawCircle(start + 25, height - 36, 13, mPaint_Gray);
            canvas.drawText(String.valueOf(i + 1), start + 20, height - 30, mPaint_Dark);
        }


    }
}
