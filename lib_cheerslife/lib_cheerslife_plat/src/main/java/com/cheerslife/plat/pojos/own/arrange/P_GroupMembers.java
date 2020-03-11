package com.cheerslife.plat.pojos.own.arrange;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * Author:rent
 * date:2018/12/3
 * des:
 */
public class P_GroupMembers implements Serializable {
    private int UUID;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();

    @JsonProperty
    private String GroupMembeID;//分组人员编号

    @JsonProperty
    private String UserID;//人员编号

    @JsonProperty
    private String UserGroupID;//分组编号

    @JsonProperty
    private String OfficeID;//科室编号

    @JsonProperty
    private short OrderIndex;//排序编号

    @JsonProperty
    private boolean IsGroupLeader;//是否为组长

    private final List<P_UserGroup> owners = null;


    public String getGroupMembeID() {
        return GroupMembeID;
    }

    public String getUserID() {
        return UserID;
    }

    public String getUserGroupID() {
        return UserGroupID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public short getOrderIndex() {
        return OrderIndex;
    }

    public boolean isGroupLeader() {
        return IsGroupLeader;
    }


    @JsonProperty
    private String CreatedBy;//建人
    @JsonProperty
    private Date Createtime;//创建时间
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
        return Createtime;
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
