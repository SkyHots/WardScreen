package com.cheerslife.plat.service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Author:rent
 * date:2019/6/27
 * des:
 */
public class PlatExecutorService {

    private static ExecutorService singleThreadExecutor;

    public static ExecutorService newSingleThreadExecutor() {
        if (singleThreadExecutor == null) {
            synchronized (PlatExecutorService.class) {
                if (singleThreadExecutor == null) {
                    singleThreadExecutor = Executors.newSingleThreadExecutor();
                }
            }
        }
        return singleThreadExecutor;
    }

    public static void close() {
        if (singleThreadExecutor != null && !singleThreadExecutor.isShutdown()) {
            singleThreadExecutor.shutdown();
        }
    }

}
