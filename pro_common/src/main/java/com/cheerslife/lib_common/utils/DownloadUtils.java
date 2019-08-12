package com.cheerslife.lib_common.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.support.annotation.RequiresApi;
import android.support.v4.app.Fragment;
import android.util.Log;

import com.cheerslife.plat.Plat;
import com.cheerslife.utils.FileUtils;

import java.io.File;
import java.util.Objects;

public class DownloadUtils {

    public static DownloadManager downloadManager;
    private Fragment mFragment;
    private Activity mActivity;
    private long downloadId;
    private static final String mFilePath =
            Environment.getExternalStorageDirectory().getAbsolutePath().concat(File.separator).concat("CheersLifeApk");

    public DownloadUtils(Fragment context) {
        this.mFragment = context;
        mActivity = mFragment.getActivity();
    }

    //下载apk
    public void downloadAPK(String url, String name) {
        FileUtils.deleteFile(mFilePath);
        Log.e("Tag", "downloadAPK: 开始下载");
        //创建下载任务
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        //移动网络情况下是否允许漫游
        request.setAllowedOverRoaming(false);

        //在通知栏中显示，默认就是显示的
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE);
        request.setTitle("新版本Apk");
        request.setDescription("正在下载安装包...");
        request.setVisibleInDownloadsUi(true);

        //设置下载的路径
        request.setDestinationInExternalPublicDir(mFilePath, name);

        //获取DownloadManager
        downloadManager = (DownloadManager) Plat.app.getSystemService(Context.DOWNLOAD_SERVICE);
        //将下载请求加入下载队列，加入下载队列后会给该任务返回一个long型的id，通过该id可以取消任务，重启任务、获取下载的文件等等
        downloadId = downloadManager.enqueue(request);

        //注册广播接收者，监听下载状态
        IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        filter.addAction(DownloadManager.ACTION_NOTIFICATION_CLICKED);
        Plat.app.registerReceiver(receiver, filter);

        /*Uri uri = Uri.parse("content://downloads/all_downloads/" + downloadId);
        mFragment.getContentResolver().registerContentObserver(uri, true, new DownloadContentObserver());*/
    }

    //广播监听下载的各个状态
    private BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Objects.equals(intent.getAction(), DownloadManager.ACTION_NOTIFICATION_CLICKED)) {
                Log.e("Tag", "onReceive: Clicked");
            } else {
                checkStatus();
            }
        }
    };

    private Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == 0) {
                Log.e("Tag", "当前进度: " + ((int) (msg.arg1 * 100f / msg.arg2)) + "%" + "status: " + msg.obj);
            }
        }
    };

    class DownloadContentObserver extends ContentObserver {
        DownloadContentObserver() {
            super(handler);
        }

        @Override
        public void onChange(boolean selfChange) {
            updateView();
        }

    }

    private void updateView() {
        int[] bytesAndStatus = getBytesAndStatus(downloadId);
        int currentSize = bytesAndStatus[0];//当前大小
        int totalSize = bytesAndStatus[1];//总大小
        int status = bytesAndStatus[2];//下载状态
        Message.obtain(handler, 0, currentSize, totalSize, status).sendToTarget();
    }

    private int[] getBytesAndStatus(long downloadId) {
        int[] bytesAndStatus = new int[]{-1, -1, 0};
        DownloadManager.Query query = new DownloadManager.Query().setFilterById(downloadId);
        Cursor c = null;
        try {
            c = downloadManager.query(query);
            if (c != null && c.moveToFirst()) {
                bytesAndStatus[0] = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                bytesAndStatus[1] = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                bytesAndStatus[2] = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
            }
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return bytesAndStatus;
    }


    //检查下载状态
    private void checkStatus() {
        DownloadManager.Query query = new DownloadManager.Query();
        //通过下载的id查找
        query.setFilterById(downloadId);
        Cursor c = downloadManager.query(query);
        if (c.moveToFirst()) {
            int status = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
            switch (status) {
                //下载暂停
                case DownloadManager.STATUS_PAUSED:
                    Log.e("Tag", "checkStatus: 下载暂停");
                    break;
                //下载延迟
                case DownloadManager.STATUS_PENDING:
                    Log.e("Tag", "checkStatus: 下载延迟");
                    break;
                //正在下载
                case DownloadManager.STATUS_RUNNING:
                    Log.e("Tag", "checkStatus: 下载中");
                    break;
                //下载完成
                case DownloadManager.STATUS_SUCCESSFUL:
                    Log.e("Tag", "checkStatus: 下载完成");
                    installAPK();
                    //                    checkPermissionAndInstall();
                    break;
                //下载失败
                case DownloadManager.STATUS_FAILED:
                    Log.e("Tag", "checkStatus: 下载失败");
                    break;
            }
        }
        c.close();
    }

    //下载到本地后执行安装
    public void installAPK() {
        Log.e("Tag", "installAPK: 安装阶段");
        //获取下载文件的Uri
        Uri downloadFileUri = downloadManager.getUriForDownloadedFile(downloadId);
        if (downloadFileUri != null) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(downloadFileUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            mFragment.startActivity(intent);
            Plat.app.unregisterReceiver(receiver);
        }
    }

    //下载到本地后执行安装
    public void installAPK(long downloadId) {
        Log.e("Tag", "installAPK: 安装阶段");
        //获取下载文件的Uri
        Uri downloadFileUri = downloadManager.getUriForDownloadedFile(downloadId);
        if (downloadFileUri != null) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(downloadFileUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            mFragment.startActivity(intent);
            Plat.app.unregisterReceiver(receiver);
        }
    }

    public static int UNKNOWN_CODE = 2018;

    private void checkPermissionAndInstall() {
        boolean isGranted;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            isGranted = Plat.app.getPackageManager().canRequestPackageInstalls();
        } else {
            isGranted = true;
        }
        if (isGranted)
            installAPK();
        else
            new AlertDialog.Builder(mActivity)
                    .setCancelable(false)
                    .setTitle("安装应用需要打开未知来源权限，请去设置中开启权限")
                    .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                        @RequiresApi(api = Build.VERSION_CODES.O)
                        public void onClick(DialogInterface d, int w) {
                            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            mFragment.startActivityForResult(intent, UNKNOWN_CODE);
                        }
                    })
                    .show();
    }

}