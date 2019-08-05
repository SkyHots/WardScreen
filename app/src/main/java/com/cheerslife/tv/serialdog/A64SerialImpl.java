package com.cheerslife.tv.serialdog;

import android.text.TextUtils;
import android.util.Log;

import com.cheerslife.plat.Plat;
import com.cheerslife.tv.serialdog.serialutil.LogPlus;
import com.cheerslife.tv.serialdog.serialutil.PrefUtils;
import com.cheerslife.tv.serialdog.serialutil.Toolkit;

import java.io.IOException;
import java.io.OutputStream;


/**
 * A64串口
 * Created by shine-gp on 18-3-22.
 */

public class A64SerialImpl implements ARMSerial {

    private String temp = "";

    private SerialManager serialManager;

    private String dogVersion = "";

    public A64SerialImpl(SerialManager serialManager) {
        this.serialManager = serialManager;
        String dogVersion = PrefUtils.getString(Plat.app, "dogVersion", "");
        if (!TextUtils.isEmpty(dogVersion)) {
            A64SerialImpl.this.dogVersion = dogVersion;
        }
    }

    @Override
    public void openLight(OutputStream outputStream) throws IOException {

    }

    @Override
    public void closeLight(OutputStream outputStream) throws IOException {

    }

    @Override
    public void openDog(OutputStream outputStream) throws IOException {
        Log.i("feeddog","openDog");
        LogPlus.i("开狗");
        outputStream.write(Toolkit.hex2Bytes("7E10020000026EAA"));
    }

    @Override
    public void closeDog(OutputStream outputStream) throws IOException {
        Log.i("feeddog","closeDog");
        LogPlus.i("closeDog.");
        outputStream.write(Toolkit.hex2Bytes("7E10020000016DAA"));
    }

    @Override
    public void checkDog(OutputStream outputStream) throws IOException {
        Log.i("feeddog","checkDog");
        LogPlus.i("checkDog.");
        outputStream.write(Toolkit.hex2Bytes("7E10040000006AAA"));
    }

    @Override
    public void checkHeart(OutputStream outputStream) throws IOException {
        Log.i("feeddog","checkHeart");
        LogPlus.i("checkHeart.");
        outputStream.write(Toolkit.hex2Bytes("7E10050000016AAA"));
    }

    @Override
    public void onDataReceive(String string, OutputStream outputStream) {
        LogPlus.i("string:" + string);
        try {
            temp += string;
            if (temp.length() == 16) {
                temp = temp.replace("\r\n", "");
                if (temp.startsWith("7E") && temp.endsWith("AA")) {
                    receive(temp, outputStream);
                }
                temp = "";
            } else if (temp.length() > 16) {
                String result = temp.substring(0, 16);
                result = result.replace("\r\n", "");
                if (result.startsWith("7E") && result.endsWith("AA")) {
                    receive(result, outputStream);
                }
                result = temp.substring(16, temp.length());
                temp = "";
                onDataReceive(result, outputStream);
            }
        } catch (Exception e) {
            LogPlus.i("接收出错");
            e.printStackTrace();
        }
    }

    @Override
    public void doClose(OutputStream outputStream) throws IOException {
        LogPlus.i("doClose.");
        outputStream.write(Toolkit.hex2Bytes("7E100800001472AA"));
    }

    private void receive(String temp, OutputStream outputStream) {

        LogPlus.i("result:" + temp);

        String from = temp.substring(2, 4);
        String action = temp.substring(4, 6);
        int result = Integer.parseInt(temp.substring(12, 14), 16);
        String version = temp.substring(10, 12);
        String press = temp.substring(8, 10);
        int checkResult = Integer.parseInt("7E", 16) ^
                Integer.parseInt(from, 16) ^
                Integer.parseInt(action, 16) ^
                Integer.parseInt(temp.substring(6, 8), 16) ^
                Integer.parseInt(temp.substring(8, 10), 16) ^
                Integer.parseInt(temp.substring(10, 12), 16);
        if (result != checkResult) {
            return;
        }
        if (from.equals("01")) {
            switch (action) {
                case "06":
                    String statue = temp.substring(8, 10);
                    if (!version.equals(dogVersion)) {
                        dogVersion = version;
                        LogPlus.i("dogVersion:",version);
                        PrefUtils.setString(Plat.app, "dogVersion", version);
                    }
                    if (statue.equals("02")) {
                        serialManager.serialHandler.
                                removeCallbacks(serialManager.restartSerial);
                        serialManager.serialHandler.
                                postDelayed(serialManager.restartSerial, 20 * 1000);
                    }
                    break;
            }
        }
    }
}
