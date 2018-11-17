package com.cheerslife.plat.pojos;

import android.content.Context;

import com.cheerslife.plat.R;
import com.cheerslife.plat.pojos.dictionary.ResultCode;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.api.ResourcesUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Preconditions;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class AppExtendDic implements IJsonPojo {


    @JsonProperty("resultCodes")
    public List<ResultCode> resultCodes;


    static public void init(Context cx) {

        AppExtendDic dic = null;
        String dicContent = ResourcesUtils.raw2String(R.raw.app_dic);
        Preconditions.checkNotNull(dicContent);

        try {
            dic = JsonUtils.json2Pojo(dicContent, AppExtendDic.class);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Preconditions.checkNotNull(dic, "加载 app dic 失败");
        // common
        ResultCodeManager.getInstance().batchAdd(dic.resultCodes);

    }

}
