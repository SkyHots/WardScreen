package com.cheerslife.lib_common.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.widget.TextView;

import com.cheerslife.lib_common.R;

/**
 * Author:rent
 * date:2018/12/6
 * des:圆形textview
 */
public class CircleTextView extends android.support.v7.widget.AppCompatTextView {
    private Paint mBgPaint = new Paint();
    PaintFlagsDrawFilter pfd = new PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);


    public CircleTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs, 0, 0);
    }

    public CircleTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs, 0, 0);
    }


    public CircleTextView(Context context) {
        super(context);
        mBgPaint.setColor(Color.WHITE);
        mBgPaint.setAntiAlias(true);
        mBgPaint.setDither(true);//防抖动
        mBgPaint.setStyle(Paint.Style.FILL);
    }

    private void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        mBgPaint.setColor(Color.WHITE);
        mBgPaint.setAntiAlias(true);
        mBgPaint.setDither(true);//防抖动
        mBgPaint.setStyle(Paint.Style.FILL);
        TypedArray typedArray = getContext().getTheme().obtainStyledAttributes(attrs, R.styleable.LibComCircleTextView, defStyleAttr, defStyleRes);
        int color = typedArray.getColor(R.styleable.LibComCircleTextView_libcom_bgcolor, 0);
        if (color != 0)
            mBgPaint.setColor(color);
        typedArray.recycle();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int measuredWidth = getMeasuredWidth();
        int measuredHeight = getMeasuredHeight();
        int max = Math.max(measuredWidth, measuredHeight);
        setMeasuredDimension(max, max);
    }

    @Override
    public void setBackgroundColor(int color) {
        mBgPaint.setColor(color);
    }


    @Override
    public void draw(Canvas canvas) {
        canvas.setDrawFilter(pfd);//给Canvas加上抗锯齿标志
        canvas.drawCircle(getWidth() / 2, getHeight() / 2, Math.max(getWidth(), getHeight()) / 2, mBgPaint);
        super.draw(canvas);
    }
}
