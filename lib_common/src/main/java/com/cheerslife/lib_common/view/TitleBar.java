package com.cheerslife.lib_common.view;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.R;
import com.cheerslife.lib_common.R2;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
import com.cheerslife.utils.api.DisplayUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

public class TitleBar extends FrameLayout {

    @BindView(R2.id.titlebar_left_frame)
    FrameLayout titlebar_left_frame;
    @BindView(R2.id.titlebar_right_frame)
    FrameLayout titlebar_right_frame;
    @BindView(R2.id.titlebar_center_frame)
    FrameLayout titlebar_center_frame;

    public TitleBar(Context context) {
        super(context);
        init(context, null);
    }

    public TitleBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public TitleBar(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context, attrs);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    Unbinder mUnBinder;

    private void init(Context cx, AttributeSet attrs) {

        View titleView = LayoutInflater.from(cx).inflate(
                R.layout.libcom_titlebar, this, true);
        if (!titleView.isInEditMode()) {
            mUnBinder = ButterKnife.bind(this, titleView);
        }
    }

    public void updateRightFrameDate(String hour, String week, String year) {
        if (titlebar_right_frame.findViewById(R.id.titlebar_righttime) == null) {
            titlebar_right_frame.removeAllViews();
            LayoutInflater.from(getContext())
                    .inflate(R.layout.libcom_headpage_titlebar_righttime, titlebar_right_frame, true);
        }
        TextView textView = titlebar_right_frame.findViewById(R.id.titlebar_righttime_hour);
        textView.setText(hour);
        textView = titlebar_right_frame.findViewById(R.id.titlebar_righttime_week);
        textView.setText(week);
        textView = titlebar_right_frame.findViewById(R.id.titlebar_righttime_year);
        textView.setText(year);


    }

    public void setRightFrame(View view) {
        titlebar_right_frame.removeAllViews();
        titlebar_right_frame.addView(view);
    }

    public void setCenterFrame(View view) {
        titlebar_center_frame.removeAllViews();
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.gravity = Gravity.CENTER_VERTICAL;
        titlebar_center_frame.addView(view,layoutParams);
    }

    public void setLeftFrame(View view) {
        titlebar_left_frame.removeAllViews();
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        layoutParams.gravity = Gravity.CENTER_VERTICAL;
        layoutParams.setMarginStart(DisplayUtils.dip2px(getContext(), 10));
        titlebar_left_frame.addView(view,layoutParams);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mUnBinder.unbind();
    }
}
