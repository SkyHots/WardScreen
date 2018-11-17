package com.cheerslife;

/**
 * Author:rent
 * date:2018/11/2
 * des:
 */
public enum APPTAG {
    ROOTTAG("***cheers_");

    public String getTag() {
        return tag;
    }

    String tag;

     APPTAG(String strtag) {
         tag = strtag;
    }
}
