package com.cheerslife.plat.pojos.own;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
@RealmClass
public class P_NurseEdu implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(EducationID).hashCode();
    }

    private String EducationID;//教育编号
    private String Title;//标题
    private String OfficeID;//科室编号
    private String Classification;//文件类别
    private short BrowseTimes;//浏览次数
    private short PraiseTimes;//好评次数
    private short BadReviewTimes;//差评次数
    private boolean IsRecommend;//是否推荐
    private String FileName;//文件名称
    private String TextContent;//简要描述
    private String FileType;//文件类型
    private String Url;//文件路径
    private String Img;//缩略图片
    private String EducationScope;//教育范围


    public String getEducationID() {
        return EducationID;
    }

    public String getTitle() {
        return Title;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getClassification() {
        return Classification;
    }

    public short getBrowseTimes() {
        return BrowseTimes;
    }

    public short getPraiseTimes() {
        return PraiseTimes;
    }

    public short getBadReviewTimes() {
        return BadReviewTimes;
    }

    public boolean isRecommend() {
        return IsRecommend;
    }

    public String getFileName() {
        return FileName;
    }

    public String getTextContent() {
        return TextContent;
    }

    public String getFileType() {
        return FileType;
    }

    public String getUrl() {
        return Url;
    }

    public String getImg() {
        return Img;
    }

    public String getEducationScope() {
        return EducationScope;
    }
}
