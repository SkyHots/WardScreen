package com.cheerslife.ui.view;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.google.common.base.Strings;

import java.util.Locale;

/**
 * Created by rent on 15/6/4.
 */
public class ExtWebView extends WebView {

    public interface Callback {

        void onReceivedTitle(WebView view, String title);

        void onReceivedError(WebView view, int errorCode,
                             String description, String failingUrl);
    }

    protected Callback callback;

    public ExtWebView(Context context) {
        super(context);
        setWebView(this);
    }

    public ExtWebView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWebView(this);
    }

    public ExtWebView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        setWebView(this);
    }


    public void setCallback(Callback callback) {
        this.callback = callback;
    }


    @Override
    public void loadUrl(String url) {

        if (Strings.isNullOrEmpty(url))
            return;

        if (!url.toLowerCase(Locale.getDefault()).contains("http")) {
            url = "http://" + url;
        }

        super.loadUrl(url);
    }


    void setWebView(final WebView webView) {
        if (webView.isInEditMode())
            return;

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);//添加js监听 这样html就能调用客户端
        webSettings.setGeolocationEnabled(true);
        //支持屏幕缩放
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        /**
         * LOAD_CACHE_ONLY: 不使用网络，只读取本地缓存数据
         * LOAD_DEFAULT: （默认）根据cache-control决定是否从网络上取数据。
         * LOAD_NO_CACHE: 不使用缓存，只从网络获取数据.
         * LOAD_CACHE_ELSE_NETWORK，只要本地有，无论是否过期，或者no-cache，都使用缓存中的数据。
         */
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);//不使用缓存，只从网络获取数据.

       /* // 启用数据库
        webSettings.setDatabaseEnabled(true);
        String dir = webView.getContext().getDir("database", Context.MODE_PRIVATE).getPath();
        webSettings.setDatabasePath(dir);*/

        // 使用localStorage则必须打开
        //  webSettings.setDomStorageEnabled(false);

        // 处理网页后退时的('weview.goBack()') net:ERR_CACHE_MISS 问题
       /* if (Build.VERSION.SDK_INT >= 19) {
            webSettings.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        }*/

        webView.setHorizontalScrollBarEnabled(false);
        webView.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
        webView.setHorizontalScrollbarOverlay(true);

        webView.setWebChromeClient(webChromeClient);
        webView.setWebViewClient(webViewClient);
    }


    //WebChromeClient主要辅助WebView处理Javascript的对话框、网站图标、网站title、加载进度等
    private WebChromeClient webChromeClient = new WebChromeClient() {
        //不支持js的alert弹窗，需要自己监听然后通过dialog弹窗
        @Override
        public boolean onJsAlert(WebView webView, String url, String message, JsResult result) {
            AlertDialog.Builder localBuilder = new AlertDialog.Builder(webView.getContext());
            localBuilder.setMessage(message).setPositiveButton("确定", null);
            localBuilder.setCancelable(false);
            localBuilder.create().show();

            //注意:
            //必须要这一句代码:result.confirm()表示:
            //处理结果为确定状态同时唤醒WebCore线程
            //否则不能继续点击按钮
            result.confirm();
            return true;
        }

        //获取网页标题
        @Override
        public void onReceivedTitle(WebView view, String title) {
            super.onReceivedTitle(view, title);
            if (callback != null) {
                callback.onReceivedTitle(view, title);
            }
        }

        //加载进度回调
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
        }
    };


    //WebViewClient主要帮助WebView处理各种通知、请求事件
    private WebViewClient webViewClient = new WebViewClient() {
        @Override
        public void onPageFinished(WebView view, String url) {//页面加载完成
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {//页面开始加载
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (true) {
                ExtWebView.this.loadUrl(url);
                return true;
            }
            return super.shouldOverrideUrlLoading(view, url);
        }

        @Override
        public void onReceivedError(WebView view, int errorCode,
                                    String description, String failingUrl) {
            if (callback != null) {
                callback.onReceivedError(view, errorCode, description, failingUrl);
            }
        }

    };


    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (this.canGoBack() && keyCode == KeyEvent.KEYCODE_BACK) {//点击返回按钮的时候判断有没有上一页
            this.goBack(); // goBack()表示返回webView的上一页面
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    /**
     * JS调用android的方法
     *
     * @param str
     * @return
     */
    @JavascriptInterface //仍然必不可少
    public void getClient(String str) {
        Log.i("ansen", "html调用客户端:" + str);
    }

}
