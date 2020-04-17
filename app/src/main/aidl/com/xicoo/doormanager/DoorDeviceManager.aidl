package com.xicoo.doormanager;
import com.xicoo.doormanager.model.ClientCallBack;
import com.xicoo.doormanager.model.IUpgradeClient;
interface DoorDeviceManager {

    String getDevServiceSwVer();
    //指令接口
    int deviceConnect(ClientCallBack clientCall);
    int deviceDisConnect(int handler);

    int ledControl(int handler,int command);

    int bleBroadcastStart(int handler,int DeptID,int hostNum, int NurseID, int Prefix,int bedOrRoomNum,int BedOrRoom, int Suffix);
    int bleBroadcastStop(int handler);
    int bleSetTime(int handler,int hostNum, int year, int month,int day,int hour, int minute,int second);

    String getSTM32Version(int handler);//获取版本
    String getBootVersion(int handler);//获取版本
    String getBleVersion(int handler);//获取版本
    String getBleMac(int handler);

    int  resetAndroidrPower(int handler);//给Android从新上电
    int  setUsbForHost(int handler,boolean enableHost );
    int  getInputVoltage(int handler );
   int   setInputVoltageUpload(int handler,boolean isEnable );

    //固件升级
    int  upgradeOpen(IUpgradeClient client);    //打开升级，返回句柄。
    int  upgradeClose(int handle);
    int  upgradeStart(int handle,int type,int fileSize);
    int  upgradeStop(int handle);
}
