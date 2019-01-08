package com.cheerslife.lib_common.download;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.http.GET;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

public class DownloadManager implements IProgressListener {

    private static final String TAG = "DownloadManager";

    private static final String DEFAULT_PATH = Plat.app.getFilesDir().getPath();

    private Retrofit retrofit;
    private OnDownloadListener listener;

    private DownloadManager() {
        createRetrofit();
    }

    @Override
    public void onProgressUpdate(int progress) {
        if (listener != null) {
            listener.onProgressUpdated(progress);
        }
    }

    private static class Holder {
        static final DownloadManager INSTANCE = new DownloadManager();
    }

    public static DownloadManager getInstance() {
        return Holder.INSTANCE;
    }

    public void download(String url) {
        download(url, PathUtils.getFileNameFromFilePath(url), null);
    }

    public void download(String url, OnDownloadListener listener) {
        download(url, PathUtils.getFileNameFromFilePath(url), listener);
    }

    public void download(String url, String fileName, OnDownloadListener listener) {
        download(url, DEFAULT_PATH, fileName, listener);
    }

    public void download(String url, String path, String fileName, OnDownloadListener listener) {
        this.listener = listener;
        if (fileExists(path, fileName)) {
            listener.onSuccess(PathUtils.join(path, fileName));
            return;
        }
        retrofit.create(ApiService.class)
                .download(url)
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.io())
                .doOnNext(responseBody -> saveFile(responseBody, path, fileName))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                        if (listener != null) {
                            listener.onStart();
                        }
                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        if (LogLevel.LOG3)
                            VLog.i("20190106", "12312321312");
                    }

                    @Override
                    public void onError(Throwable e) {
                        if (listener != null) {
                            listener.onFailed(e.getMessage());
                            DownloadManager.this.listener = null;
                        }
                    }

                    @Override
                    public void onComplete() {
                        if (listener != null) {
                            listener.onSuccess(PathUtils.join(path, fileName));
                            DownloadManager.this.listener = null;
                        }
                    }
                });
    }

    private boolean fileExists(String path, String fileName) {
        File file = new File(path, fileName);
        return file.exists();
    }

    private void saveFile(ResponseBody responseBody, String path, String fileName) {
        InputStream is = responseBody.byteStream();
        byte[] buffer = new byte[2048];
        int length = 0;
        FileOutputStream fos = null;
        try {
            File dir = new File(path);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File file = new File(path, fileName);
            fos = new FileOutputStream(file);
            int size = is.available();
            if (LogLevel.LOG3)
                VLog.i("20190106", "下载size " + size);
            while ((length = is.read(buffer)) != -1) {
                if (LogLevel.LOG3)
                    VLog.i("20190106", "progress " + length);
                fos.write(buffer, 0, length);
            }
            fos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (fos != null) {
                    fos.close();
                }
                if (is != null) {
                    is.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void createRetrofit() {
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(new ProcessInterceptor(this))
                .connectTimeout(30, TimeUnit.SECONDS)
                .build();
        retrofit = new Retrofit.Builder()
                .client(client)
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .baseUrl("http://baidu.com")
                .build();
    }

    private interface ApiService {
        @GET
        @Streaming
        Observable<ResponseBody> download(@Url String url);
    }
}
