package com.cheerslife.utils;

import android.util.Log;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;

/**
 * 日志分析工具
 * Created by rent on 2018/10/26.
 */

public class VLog {
    private static final String NOWLTAG = APPTAG.ROOTTAG + "LOG_TV";
    private static boolean isOpenI = true;// Log.isLoggable(NOWLTAG, Log.ERROR);


    public static void i(String msg, String log) {
        if (isOpenI) {
            StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
            StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                    .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                    .append(traceElement.getMethodName()).append("()").append("]");
            String TAG = toStringBuffer.toString();
            Log.i(msg, TAG + log /* + _TIME_() */);
        }
    }

    public static void i(String log) {
        if (isOpenI) {
            StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
            StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                    .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                    .append(traceElement.getMethodName()).append("()").append("]");
            String TAG = toStringBuffer.toString();
            Log.i(NOWLTAG, TAG + log /* + _TIME_() */);
        }
    }

    public static void e(String log) {
        if (isOpenI) {
            StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
            StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                    .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                    .append(traceElement.getMethodName()).append("()").append("]");
            String TAG = toStringBuffer.toString();
            Log.e(NOWLTAG, TAG + log /* + _TIME_() */);
        }
    }


    public static void e(String msg, String log) {
        if (isOpenI) {
            StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
            StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                    .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                    .append(traceElement.getMethodName()).append("()").append("]");
            String TAG = toStringBuffer.toString();
            Log.e(msg, TAG + log /* + _TIME_() */);
        }
    }

    public static void w(String log) {
        if (isOpenI) {
            StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
            StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                    .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                    .append(traceElement.getMethodName()).append("()").append("]");
            String TAG = toStringBuffer.toString();
            Log.w(NOWLTAG, TAG + log /* + _TIME_() */);
        }
    }

    public static String printg() {
        StackTraceElement[] stackTraceElements = (new Exception()).getStackTrace();
        StringBuffer stringBuffer = new StringBuffer();
        if (stackTraceElements != null) {
            for (int i = 1; i < stackTraceElements.length; i++) {
                StringBuffer toStringBuffer = new StringBuffer("[").append(stackTraceElements[i].getFileName())
                        .append(" | ").append(stackTraceElements[i].getLineNumber()).append(" | ")
                        .append(stackTraceElements[i].getMethodName()).append("()").append("]");
                stringBuffer.append("\n" + toStringBuffer);
            }
        }
        return stringBuffer.toString();
    }


    /**
     * 临时打印
     */
    public static void test(String content) {
        if (LogLevel.LOG3 && StringUtils.isNotBlank(content))
            Log.i("123456", content);
    }

}
