package com.cheerslife.lib_common.model.nursedoc;

import android.content.Context;

import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;
import com.cheerslife.utils.third.EventUtils;

/**
 * Author:rent
 * date:2018/12/12
 * des:护士中心分享数据
 */
public class NurseShareData implements Initialization, IDispose {
    private static NurseShareData instance;

    public static NurseShareData getInstance() {
        if (instance == null) {
            synchronized (NurseShareData.class) {
                if (instance == null) {
                    instance = new NurseShareData();
                    instance.init(null);
                }
            }
        }
        return instance;
    }

    @Override
    public void init(Context cx, Object... params) {
        EventUtils.regist(this);
    }


    @Override
    public void dispose() {

    }
}
