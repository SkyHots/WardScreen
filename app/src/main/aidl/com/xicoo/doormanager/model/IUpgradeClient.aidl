// IUpgradeClient.aidl
package com.xicoo.doormanager.model;

// Declare any non-default types here with import statements

interface IUpgradeClient {
    int          onReadData(out byte[] bytes,int length);
    oneway void onProgressUpdate(int values);
    oneway void onPostStatus(int status,String msg);
    oneway void onBootLoaderSwVer(String swVer);
}
