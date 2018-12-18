package com.cheerslife.lib_common.download;

public interface OnDownloadListener {
    void onStart();

    void onProgressUpdated(int progress);

    void onSuccess(String filePath);

    void onFailed(String reason);

}
