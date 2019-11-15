package com.cheerslife.lib_common.view;

import android.content.Context;
import android.os.Environment;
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
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.ToastUtils;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Handler;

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
            hideFun();
        }
        TextView textView = titlebar_right_frame.findViewById(R.id.titlebar_righttime_hour);
        textView.setText(hour);
        textView = titlebar_right_frame.findViewById(R.id.titlebar_righttime_year);
        textView.setText(year);


    }

    public void setRightFrame(View view) {
        titlebar_right_frame.removeAllViews();
        titlebar_right_frame.addView(view);
    }

    public void setCenterFrame(View view) {
        titlebar_center_frame.removeAllViews();
        titlebar_center_frame.addView(view);
    }

    public void setLeftFrame(View view) {
        titlebar_left_frame.removeAllViews();
        titlebar_left_frame.addView(view);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mUnBinder.unbind();
    }

    short mClick = 0;

    private void hideFun() {

        titlebar_right_frame.findViewById(R.id.titlebar_righttime_year).setOnClickListener(v -> {
            if (mClick == 0) {
                new Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        mClick = 0;
                    }
                }, 10 * 1000);
            }
            mClick++;
            if (mClick > 30) {
                mClick = 0;
                createDumpFile(Plat.app);
            }
        });
    }

    public static boolean createDumpFile(Context context) {
        String LOG_PATH = "/_dump.gc/";
        boolean bool = false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ssss");
        String createTime = sdf.format(new Date(System.currentTimeMillis()));
        String state = android.os.Environment.getExternalStorageState();
        // 判断SdCard是否存在并且是可用的
        if (android.os.Environment.MEDIA_MOUNTED.equals(state)) {
            File file = new File(Environment.getExternalStorageDirectory().getPath() + LOG_PATH);
            if (!file.exists()) {
                file.mkdirs();
            }
            String hprofPath = file.getAbsolutePath();
            if (!hprofPath.endsWith("/")) {
                hprofPath += "/";
            }

            hprofPath += createTime + ".hprof";
            try {
                android.os.Debug.dumpHprofData(hprofPath);
                bool = true;
                Log.e("ANDROID_LAB", "create dumpfile done!");
            } catch (IOException e) {
                e.printStackTrace();
            }
            ToastUtils.showShort("已经抓取内存分析文件");
        } else {
            bool = false;
            Log.e("ANDROID_LAB", "nosdcard!");
        }

        return bool;
    }
}
