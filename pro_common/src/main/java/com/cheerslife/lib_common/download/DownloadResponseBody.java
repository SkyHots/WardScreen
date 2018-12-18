package com.cheerslife.lib_common.download;

import java.io.IOException;

import javax.annotation.Nullable;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;
import okio.ForwardingSource;
import okio.Okio;
import okio.Source;

public class DownloadResponseBody extends ResponseBody {
    private ResponseBody requestBody;
    private IProgressListener listener;
    private BufferedSource bufferedSource;

    public DownloadResponseBody(ResponseBody requestBody, IProgressListener listener) {
        this.requestBody = requestBody;
        this.listener = listener;
    }

    @Nullable
    @Override
    public MediaType contentType() {
        return requestBody.contentType();
    }

    @Override
    public long contentLength() {
        return requestBody.contentLength();
    }

    @Override
    public BufferedSource source() {
        if (bufferedSource == null) {
            bufferedSource = Okio.buffer(source(requestBody.source()));
        }
        return bufferedSource;
    }

    private Source source(Source source) {
        return new ForwardingSource(source) {
            long bytesReaded = 0;

            @Override
            public long read(Buffer sink, long byteCount) throws IOException {
                long bytesRead = super.read(sink, byteCount);
                bytesReaded += (bytesRead == -1 ? 0 : bytesRead);
                if (listener != null) {
                    listener.onProgressUpdate((int) ((bytesReaded / (float) contentLength()) * 100));
                }
                return bytesRead;
            }
        };
    }

}
