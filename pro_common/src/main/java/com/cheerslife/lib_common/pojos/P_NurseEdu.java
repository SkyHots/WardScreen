package com.cheerslife.lib_common.pojos;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class P_NurseEdu extends ComPojo {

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

    @Override
    public String getID() {
        return getEducationID();
    }

    @Override
    public String getName() {
        return getTitle();
    }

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
