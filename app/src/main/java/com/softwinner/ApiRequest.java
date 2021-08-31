package com.softwinner;

import android.util.Log;

import com.cheerslife.plat.Plat;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ApiRequest {

    private static final String APP_KEY = "1563956902786";
    private static final String MESSAFE_FORMAT = "json";
    private static final String API_VERSION = "1.0";
    private static final String APP_SECRET = "709060A685DF9C1F92A6E734C41A46B3";
    //NETWORK_GET表示发送GET请求
    private static final String NETWORK_GET = "NETWORK_GET";
    //NETWORK_POST_KEY_VALUE表示用POST发送键值对数据
    private static final String NETWORK_POST_KEY_VALUE = "NETWORK_POST_KEY_VALUE";
    //NETWORK_POST_XML表示用POST发送XML数据
    private static final String NETWORK_POST_XML = "NETWORK_POST_XML";
    //NETWORK_POST_JSON表示用POST发送JSON数据
    private static final String NETWORK_POST_JSON = "NETWORK_POST_JSON";

    public static Object get(String apiName, Map<String, Object> param, ApiCallBack apiCallBack) {
        Runnable runnable = new Runnable() {

            @Override
            public void run() {
                String now = new Date().getTime() + "";
                Map<String, String> allSignParam = new HashMap<String, String>();
                allSignParam.put("appKey", APP_KEY);
                allSignParam.put("messageFormat", MESSAFE_FORMAT);
                allSignParam.put("v", API_VERSION);
                allSignParam.put("method", apiName);
                allSignParam.put("t", now);
                StringBuffer sb = new StringBuffer();

                sb.append("appKey=" + APP_KEY + "&messageFormat=" + MESSAFE_FORMAT + "&v=" + API_VERSION + "&method=" + apiName + "&t=" + now);
                for (Map.Entry<String, Object> entry : param.entrySet()) {
                    sb.append("&" + entry.getKey() + "=" + entry.getValue());
                    allSignParam.put(entry.getKey(), entry.getValue().toString());
                }
                String sign = sign(allSignParam, APP_SECRET);
                sb.append("&sign=" + sign);
                Log.d("======", sign);
                Map<String, Object> result = new HashMap<>();
                URL url = null;//请求的URL地址
                HttpURLConnection conn = null;
                String requestHeader = null;//请求头
                byte[] requestBody = null;//请求体
                String responseHeader = null;//响应头
                byte[] responseBody = null;//响应体
                try {
                    //            if (NETWORK_GET.equals(action)) {
                    //发送GET请求
                    String baseUrl = "http://" + Plat.YOIO_HOST + ":8020/router";
                    Log.e("NNN", "run: " + baseUrl);
                    url = new URL(baseUrl + "?" + sb.toString());
                    conn = (HttpURLConnection) url.openConnection();
                    //HttpURLConnection默认就是用GET发送请求，所以下面的setRequestMethod可以省略
                    conn.setRequestMethod("GET");
                    //HttpURLConnection默认也支持从服务端读取结果流，所以下面的setDoInput也可以省略
                    conn.setDoInput(true);
                    //用setRequestProperty方法设置一个自定义的请求头:action，由于后端判断
                    conn.setRequestProperty("action", NETWORK_GET);
                    //禁用网络缓存
                    conn.setUseCaches(false);
                    //获取请求头
                    requestHeader = getReqeustHeader(conn);
                    //在对各种参数配置完成后，通过调用connect方法建立TCP连接，但是并未真正获取数据
                    //conn.connect()方法不必显式调用，当调用conn.getInputStream()方法时内部也会自动调用connect方法
                    conn.connect();
                    //调用getInputStream方法后，服务端才会收到请求，并阻塞式地接收服务端返回的数据
                    InputStream is = conn.getInputStream();
                    //将InputStream转换成byte数组,getBytesByInputStream会关闭输入流
                    responseBody = getBytesByInputStream(is);
                    //获取响应头
                    responseHeader = getResponseHeader(conn);
                    apiCallBack.onCallBack(new String(responseBody, StandardCharsets.UTF_8));
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //最后将conn断开连接
                    if (conn != null) {
                        conn.disconnect();
                    }
                }

            }
        };
        new Thread(runnable).start();
        return null;

    }


    public static Object post(String apiName, Map<String, Object> param, ApiCallBack apiCallBack) {
        Runnable runnable = new Runnable() {

            @Override
            public void run() {
                String now = new Date().getTime() + "";
                Map<String, String> allSignParam = new HashMap<String, String>();
                allSignParam.put("appKey", APP_KEY);
                allSignParam.put("messageFormat", MESSAFE_FORMAT);
                allSignParam.put("v", API_VERSION);
                allSignParam.put("method", apiName);
                allSignParam.put("t", now);
                StringBuffer sb = new StringBuffer();

                sb.append("appKey=" + APP_KEY + "&messageFormat=" + MESSAFE_FORMAT + "&v=" + API_VERSION + "&method=" + apiName + "&t=" + now);
                for (Map.Entry<String, Object> entry : param.entrySet()) {
                    sb.append("&" + entry.getKey() + "=" + entry.getValue());
                    allSignParam.put(entry.getKey(), entry.getValue().toString());
                }
                String sign = sign(allSignParam, APP_SECRET);
                sb.append("&sign=" + sign);
                Log.d("======", sign);
                Map<String, Object> result = new HashMap<>();
                URL url = null;//请求的URL地址
                HttpURLConnection conn = null;
                String requestHeader = null;//请求头
                byte[] requestBody = null;//请求体
                String responseHeader = null;//响应头
                byte[] responseBody = null;//响应体

                try {
                    //用POST发送键值对数据
                    String baseUrl = "http://" + Plat.YOIO_HOST + ":8020/router";
                    url = new URL(baseUrl);
                    conn = (HttpURLConnection) url.openConnection();
                    //通过setRequestMethod将conn设置成POST方法
                    conn.setRequestMethod("POST");
                    //调用conn.setDoOutput()方法以显式开启请求体
                    conn.setDoOutput(true);
                    //用setRequestProperty方法设置一个自定义的请求头:action，由于后端判断
                    conn.setRequestProperty("action", NETWORK_POST_KEY_VALUE);
                    //获取请求头
                    requestHeader = getReqeustHeader(conn);
                    //获取conn的输出流
                    OutputStream os = conn.getOutputStream();
                    //获取两个键值对name=孙群和age=27的字节数组，将该字节数组作为请求体
                    requestBody = new String(sb.toString()).getBytes("UTF-8");
                    //将请求体写入到conn的输出流中
                    os.write(requestBody);
                    //记得调用输出流的flush方法
                    os.flush();
                    //关闭输出流
                    os.close();
                    //当调用getInputStream方法时才真正将请求体数据上传至服务器
                    InputStream is = conn.getInputStream();
                    //获得响应体的字节数组
                    responseBody = getBytesByInputStream(is);
                    apiCallBack.onCallBack(new String(responseBody, "utf8"));
                    //获得响应头
                    responseHeader = getResponseHeader(conn);
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    //最后将conn断开连接
                    if (conn != null) {
                        conn.disconnect();
                    }
                }

                result.put("url", url.toString());
                result.put("requestHeader", requestHeader);
                result.put("requestBody", requestBody);
                result.put("responseHeader", responseHeader);
                result.put("responseBody", responseBody);

            }
        };
        new Thread(runnable).start();
        return null;

    }

    //读取请求头
    private static String getReqeustHeader(HttpURLConnection conn) {
        //https://github.com/square/okhttp/blob/master/okhttp-urlconnection/src/main/java/okhttp3/internal/huc
        // /HttpURLConnectionImpl.java#L236
        Map<String, List<String>> requestHeaderMap = conn.getRequestProperties();
        Iterator<String> requestHeaderIterator = requestHeaderMap.keySet().iterator();
        StringBuilder sbRequestHeader = new StringBuilder();
        while (requestHeaderIterator.hasNext()) {
            String requestHeaderKey = requestHeaderIterator.next();
            String requestHeaderValue = conn.getRequestProperty(requestHeaderKey);
            sbRequestHeader.append(requestHeaderKey);
            sbRequestHeader.append(":");
            sbRequestHeader.append(requestHeaderValue);
            sbRequestHeader.append("\n");
        }
        return sbRequestHeader.toString();
    }

    //读取响应头
    private static String getResponseHeader(HttpURLConnection conn) {
        Map<String, List<String>> responseHeaderMap = conn.getHeaderFields();
        int size = responseHeaderMap.size();
        StringBuilder sbResponseHeader = new StringBuilder();
        for (int i = 0; i < size; i++) {
            String responseHeaderKey = conn.getHeaderFieldKey(i);
            String responseHeaderValue = conn.getHeaderField(i);
            sbResponseHeader.append(responseHeaderKey);
            sbResponseHeader.append(":");
            sbResponseHeader.append(responseHeaderValue);
            sbResponseHeader.append("\n");
        }
        return sbResponseHeader.toString();
    }

    //根据字节数组构建UTF-8字符串
    private String getStringByBytes(byte[] bytes) {
        String str = "";
        try {
            str = new String(bytes, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return str;
    }

    //从InputStream中读取数据，转换成byte数组，最后关闭InputStream
    private static byte[] getBytesByInputStream(InputStream is) {
        byte[] bytes = null;
        BufferedInputStream bis = new BufferedInputStream(is);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BufferedOutputStream bos = new BufferedOutputStream(baos);
        byte[] buffer = new byte[1024 * 8];
        int length = 0;
        try {
            while ((length = bis.read(buffer)) > 0) {
                bos.write(buffer, 0, length);
            }
            bos.flush();
            bytes = baos.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                bos.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                bis.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return bytes;
    }


    /**
     * 对paramValues进行签名，其中ignoreParamNames这些参数不参与签名
     *
     * @param paramValues
     * @param secret
     * @return
     */
    public static String sign(Map<String, String> paramValues, String secret) {
        try {
            StringBuilder sb = new StringBuilder();
            List<String> paramNames = new ArrayList<String>(paramValues.size());
            paramNames.addAll(paramValues.keySet());
            Collections.sort(paramNames);

            sb.append(secret);
            for (String paramName : paramNames) {
                sb.append(paramName).append(paramValues.get(paramName));
            }
            sb.append(secret);
            byte[] sha1Digest = getSHA1Digest(sb.toString());
            return byte2hex(sha1Digest);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }

    }

    private static byte[] getSHA1Digest(String data) throws IOException {
        byte[] bytes = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            bytes = md.digest(data.getBytes("UTF-8"));
        } catch (GeneralSecurityException gse) {
            throw new IOException(gse.getMessage());
        }
        return bytes;
    }

    /**
     * 二进制转十六进制字符串
     *
     * @param bytes
     * @return
     */
    private static String byte2hex(byte[] bytes) {
        StringBuilder sign = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            String hex = Integer.toHexString(bytes[i] & 0xFF);
            if (hex.length() == 1) {
                sign.append("0");
            }
            sign.append(hex.toUpperCase());
        }
        return sign.toString();
    }

}