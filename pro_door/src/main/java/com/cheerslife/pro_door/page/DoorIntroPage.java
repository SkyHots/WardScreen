package com.cheerslife.pro_door.page;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

import com.cheerslife.pro_basemodel.viewmodel.basepage.Doorheadpage;
import com.cheerslife.pro_door.R;
import com.cheerslife.pro_door.view.WebProgressBarView;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.ExtWebView;
import com.cheerslife.utils.api.TimeUtils;

/**
 * Author:rent
 * date:2019/3/21
 * des:
 */
public class DoorIntroPage extends Doorheadpage {

    private static final String TAG = "DoorIntroPage";
    boolean isContinue;
    private WebProgressBarView mProgressBarView;

    @Override
    protected void initWidget() {
        initDefaultwidget();
        Bundle bundle = getArguments();
        String url = bundle.getString("URL");
        //        ToastUtils.show(url, Toast.LENGTH_SHORT);
        ExtWebView webView = mRootView.findViewById(R.id.intro_webview);

        mProgressBarView = (WebProgressBarView) mRootView.findViewById(R.id.webprogress);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);

                //如果进度条隐藏则让它显示
                if (View.GONE == mProgressBarView.getVisibility()) {
                    mProgressBarView.setVisibility(View.VISIBLE);
                }

                if (newProgress >= 100) {
                    if (isContinue) {
                        return;
                    }
                    isContinue = true;
                    mProgressBarView.setCurProgress(1000, new WebProgressBarView.EventEndListener() {
                        @Override
                        public void onEndEvent() {
                            isContinue = false;
                            if (mProgressBarView.getVisibility() == View.VISIBLE) {
                                hideProgress();
                            }
                        }
                    });
                } else {
                    mProgressBarView.setNormalProgress(newProgress);
                }
            }
        });
        webView.loadUrl(url/*"http://www.baidu.com/"*/);
    }

    private void hideProgress() {
        AnimationSet animation = getDismissAnim(getActivity());
        if (animation == null)
            return;
        animation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                mProgressBarView.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });
        mProgressBarView.startAnimation(animation);
    }

    private AnimationSet getDismissAnim(Context context) {
        try {
            AnimationSet dismiss = new AnimationSet(context, null);
            AlphaAnimation alpha = new AlphaAnimation(1.0f, 0.0f);
            alpha.setDuration(1000);
            dismiss.addAnimation(alpha);
            return dismiss;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_item_intro;
    }


    protected void initDefaultwidget() {
        setPageCurrentTime(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES), TimeUtils.getNowWeek(),
                TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));

        /*IconTextView textView = new IconTextView(getContext());
        textView.setText(getResources().getString(R.string.libui_return1));
        textView.setTextColor(Color.WHITE);
        textView.setPadding(0, 5, 0, 0);
        textView.setTextSize(getResources().getDimension(R.dimen.dimen_28_px));
        textView.setOnClickListener(ll -> {
            UIService.getInstance().returnHome();
        });
        setLeftFrame(textView);*/

        mRootView.findViewById(R.id.fl_back).setOnClickListener(v -> UIService.getInstance().popBack());
    }
}
