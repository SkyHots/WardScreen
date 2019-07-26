package com.cheerslife.plat.service;

import android.util.Log;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.plat.ContextIniter;
import com.cheerslife.services.AbsService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.third.EventUtils;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class RestfulService extends AbsService {
    public String TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJMaWZlU2NyZWVuX0FkbWluXzAyNTciLCJqdGkiOiI0MDY3MDVkOC0wNzAyLTQ2OGItOGFkNS03MDhkMzhjY2Q5N2MiLCJpYXQiOjE1MzQ4NDUwNjIsIm5iZiI6MTUzNDg0MTQ2MiwiZXhwIjoxNTM0ODQ1MDYyLCJpc3MiOiJDaGVlcnNMaWZlIiwiYXVkIjoiTGlmZVNjcmVlbiJ9.JeB3BkHI5woDMQcO3mt-Av988sZKkICnHDaXhxPfMH4";

    static private RestfulService instance = new RestfulService();

    static public RestfulService getInstance() {
        return instance;
    }

    OkHttpClient client;
    public final static int CONNECT_TIMEOUT = 10;
    public final static int READ_TIMEOUT = 10;
    public final static int WRITE_TIMEOUT = 10;
    public static Map<String, Boolean> Init_Request_Url = Maps.newConcurrentMap();

    private RestfulService() {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .retryOnConnectionFailure(true)
                .connectTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    Request request = original.newBuilder().addHeader("Token", TOKEN)
                            .addHeader("accept", "application/json")
                            .build();
                    if (Init_Request_Url.containsKey("isALL") && !Init_Request_Url.get("isALL")) {
                        if (LogLevel.LOG2)
                            VLog.i("RestfulService request url", request.url().toString() + "++++++++++++++");
                        Init_Request_Url.put(request.url().toString(), false);
                    }
                    return chain.proceed(request);
                })
                .addInterceptor(loggingInterceptor);
        client = builder.build();

        // 设置okHttp 超时时间，add by liyuebiao 2016-12-14
        if (false) {
            enableSSL(client);
        }
    }

    String defaultHost;

    public void setDefaultHost(String host) {
        defaultHost = host;
        getAdapter(host);
    }
    public void setHost(String host) {
        getAdapter(host);
    }

    public <T> T createApi(Class<T> clazz) {
        return createApi(defaultHost, clazz);
    }

    private  <T> T createApi(String host, Class<T> clazz) {
        Retrofit adapter = getAdapter(host);
        return adapter.create(clazz);
    }

    Map<String, Retrofit> map = Maps.newHashMap();

    synchronized private Retrofit getAdapter(String host) {
        if (LogLevel.LOG2) {
            VLog.i(TAG, host);
        }
        if (map.containsKey(host)) {
            return map.get(host);
        } else {
            MyCookieManager ccm = new MyCookieManager(host);
            CookieHandler.setDefault(ccm);
//            ccm.setCookies(null);

            Retrofit.Builder builder = new Retrofit.Builder();

            ObjectMapper objMapper = new ObjectMapper();
            objMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            objMapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
            builder.addConverterFactory(JacksonConverterFactory.create(objMapper));

            builder.client(client);
            builder.baseUrl(host);

            Retrofit adapter = builder.build();

            map.put(host, adapter);
            return adapter;
        }
    }


    private void enableSSL(OkHttpClient client) {
        SSLContext sslContext;
        try {
            sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, null, null);
//            client.sslSocketFactory()
//            client.setSslSocketFactory(sslContext.getSocketFactory());
        } catch (Exception e) {
            // The system has no TLS. Just give up.
            e.printStackTrace();
        }
    }

    static final private String TAG = APPTAG.ROOTTAG + "RestfulService";

    static public void printError(Throwable e) {
        if (ContextIniter.cx != null && !AppUtils.isDebug(ContextIniter.cx))
            return;

        String err = String.format("error:%s",
                e.getMessage());
        if (LogLevel.LOG1)
            Log.w(TAG, err);
    }

    class MyCookieManager extends CookieManager {

        private final String SET_COOKIE_KEY = "Set-Cookie";
        private final String SESSION_KEY = "JSESSIONID";

        String host;

        /**
         * Creates a new instance of this cookie manager accepting all cookies.
         */
        public MyCookieManager(String host) {
            super.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
            this.host = host;
        }

        @Override
        public void put(URI uri, Map<String, List<String>> stringListMap)
                throws IOException {
            super.put(uri, stringListMap);
            if (stringListMap.get(SET_COOKIE_KEY) != null)
                for (String string : stringListMap.get(SET_COOKIE_KEY)) {
                    if (string.contains(SESSION_KEY)) {
                        setCookies(string);
                    }
                }
        }

        public void setCookies(String cookies) {
            PreferenceUtils.setString(getID(), cookies);
        }

        public String getCookies() {
            return PreferenceUtils.getString(getID(), null);
        }


        private String getID() {
            return String.format("%s:%s", host, "COOKIE");
        }
    }

}
