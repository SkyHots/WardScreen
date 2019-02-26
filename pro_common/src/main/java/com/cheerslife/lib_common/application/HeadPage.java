package com.cheerslife.lib_common.application;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.ColorInt;
import android.support.annotation.Nullable;
import android.text.TextPaint;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.R;
import com.cheerslife.lib_common.R2;
import com.cheerslife.lib_common.view.TitleBar;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * HeadPage, 使页面背景图片与 TitleBar 融为一体
 *
 * @author rent
 */
abstract public class HeadPage extends BaseFragment {

    public View getmRootView() {
        return mRootView;
    }

    public View getmContentView() {
        return mContentView;
    }

    protected View mContentView;

    protected TitleBar head_page_titlebar;
    protected FrameLayout head_page_pnlmain;


    protected LayoutInflater mInflater;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onCreateView " + this);
        }
        mInflater = inflater;
        mRootView = inflater.inflate(R.layout.libcom_head_page, container, false);
        if (!mRootView.isInEditMode()) {
            head_page_titlebar = mRootView.findViewById(R.id.head_page_titlebar);
            head_page_pnlmain = mRootView.findViewById(R.id.head_page_pnlmain);
        }
        mContentView = inflater.inflate(getLayoutId(), head_page_pnlmain, true);

        return mRootView;
    }

    /**
     * 标题栏默认设置
     */
    protected void initDefaultwidget() {
        setPageCurrentTime(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES), TimeUtils.getNowWeek(),
                TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));
        TextView textView = new TextView(mActivity);
        textView.setTextColor(getResources().getColor(R.color.libcom_theme_titlebartxt_cheers_skin, null));
        textView.setTextSize(10);
        textView.setIncludeFontPadding(false);
        textView.setText(Plat.OFFICENAME != null ? Plat.OFFICENAME : " ");
        setLeftFrame(textView);

        TextView textView1 = new TextView(mActivity);
        textView1.setTextColor(getResources().getColor(R.color.libcom_theme_titlebartxt_cheers_skin, null));
        textView1.setTextSize(15);
        textView1.setText(Plat.HOSNAME != null ? Plat.HOSNAME : " ");
        setCenterFrame(textView1);

    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        BaseActivity baseActivity = (BaseActivity) getContext();
        TitleDateViewModel viewModel = baseActivity.getnTitleDateViewModel();
        if (LogLevel.LOG2) {
            VLog.i(TAG, "页面 " + this.getClass().getName() + " 已加入对时间YearLD监控");
        }
        viewModel.getmYearLD().observe(this, mTimeLD -> {
            if (LogLevel.LOG2) {
                VLog.i(TAG, "页面 " + this.getClass().getCanonicalName() + " 时间yearLD更新通知 " + mTimeLD);
            }
            String[] split = mTimeLD.split(",");
            setPageCurrentTime(split[0], split[1],
                    split[2]);

        });
        final View.OnClickListener onClickListener = v -> {
            if (ButtonUtils.isButtonClickTimes(v, (short) 5, 5 * 1000)) {
                TextView textView = (TextView) v;
                if (textView.getTag() != null) {
                    textView.setText((Plat.OFFICENAME != null ? Plat.OFFICENAME : " ") + "__" + ((String) textView.getTag()));
                }
            }
        };
        viewModel.getRefreshNum().observe(this, mNum -> {
            TextView textView = new TextView(mActivity);
            textView.setTextColor(getResources().getColor(R.color.libcom_theme_titlebartxt_cheers_skin, null));
            textView.setTextSize(10);
            textView.setIncludeFontPadding(false);
            textView.setTag(mNum);
            textView.setOnClickListener(onClickListener);
            textView.setText(Plat.OFFICENAME != null ? Plat.OFFICENAME : " ");
            setLeftFrame(textView);

        });
    }

    public void setPageCurrentTime(String hourmin, String week, String date) {
        head_page_titlebar.updateRightFrameDate(hourmin,
                week, date);
    }

    public void setRightFrame(View view) {
        head_page_titlebar.setRightFrame(view);
    }

    protected void setLeftFrame(View view) {
        head_page_titlebar.setLeftFrame(view);
    }

    protected void setCenterFrame(View view) {
        head_page_titlebar.setCenterFrame(view);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        BaseActivity baseActivity = (BaseActivity) getContext();
        TitleDateViewModel viewModel = baseActivity.getnTitleDateViewModel();
        viewModel.getmYearLD().removeObservers(this);
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onDestroyView ");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onDestroy ");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onDetach ");
        }
    }
}
