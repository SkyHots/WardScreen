package com.cheerslife.plat.pojos.own;

import android.content.Context;
import android.util.Log;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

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
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(EducationID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String EducationID;//教育编号
    @JsonProperty
    private String Title;//标题
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String Classification;//文件类别
    @JsonProperty
    private short BrowseTimes;//浏览次数
    @JsonProperty
    private short PraiseTimes;//好评次数
    @JsonProperty
    private short BadReviewTimes;//差评次数
    @JsonProperty
    private boolean IsRecommend;//是否推荐
    @JsonProperty
    private String FileName;//文件名称
    @JsonProperty
    private String TextContent;//简要描述
    @JsonProperty
    private String FileType;//文件类型
    @JsonProperty
    private String Url;//文件路径
    @JsonProperty
    private String pdfUrl;//文件转后的PDF路径
    @JsonProperty
    private String Img;//缩略图片
    @JsonProperty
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
        String path=Url != null ? (String.format("http://%s:%s", Plat.DEFAULT_HOST, Plat.RES_DEFAULT_PORT)
                + Url) : " ";
        Log.i("20190125","getUrl  "+path);
        return path;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getRandomName() {
        if (StringUtils.isBlank(getPdfUrl()))
            return null;
        try {
            String[] ss = getPdfUrl().split("/");
            return ss[ss.length - 1];
        } catch (Exception e) {
            return null;
        }

    }

    public String getImg() {
        return Img != null ? (String.format("http://%s:%s", Plat.DEFAULT_HOST, Plat.RES_DEFAULT_PORT)
                + Img) : " ";
    }

    public String getEducationScope() {
        return EducationScope;
    }


    @JsonProperty
    private String CreatedBy;//建人
    @JsonProperty
    private Date CreateTime;//创建时间
    @JsonProperty
    private String ModifiedBy;//修改人
    @JsonProperty
    private Date ModifyTime;//修改时间2
    @JsonProperty
    private boolean IsDeleted;//是否删除

    public String getCreatedBy() {
        return CreatedBy;
    }

    public Date getCreatetime() {
        return CreateTime;
    }

    public String getModifiedBy() {
        return ModifiedBy;
    }

    public Date getModifyTime() {
        return ModifyTime;
    }

    public boolean isDeleted() {
        return IsDeleted;
    }
}
