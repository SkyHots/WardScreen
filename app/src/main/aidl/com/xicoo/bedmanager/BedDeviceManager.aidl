package com.xicoo.bedmanager;
import com.xicoo.bedmanager.model.CallStateChange;
import com.xicoo.bedmanager.model.IUpgradeClient;
interface BedDeviceManager {

    String getDevServiceSwVer();

    //指令接口
    int deviceConnect(CallStateChange clientCall);
    int deviceDisConnect(int handler);

    int callStart(int handler);
    int callStop(int handler);
    int getCallState(int handler);

    String getSTM32Version(int handler);//获取版本
    String getBootVersion(int handler);//获取版本
    int callSetAddrOn(int handler);//呼叫设置地址
    int callSetAddrOff(int handler);

    int testStart(int handler);//测试时使用
    int testStop(int handler);

    int  resetAndroidrPower(int handler);//给Android从新上电

    //固件升级
    int  upgradeOpen(IUpgradeClient client);    //打开升级，返回句柄。
    int  upgradeClose(int handle);
    int  upgradeStart(int handle,int type,int fileSize);
    int  upgradeStop(int handle);
}
