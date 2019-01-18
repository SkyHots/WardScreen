package com.cheerslife.plat.pojos.own.arrange;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/3
 * des:
 */
@RealmClass
public class P_UserGroup implements RealmModel, Initialization, IJsonPojo, Serializable {
    public int getUUID() {
        return UUID;
    }
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(UserGroupID).hashCode();
        queryDate = (String) params[0];
        if (GroupMembersList != null) {
            for (P_GroupMembers members : GroupMembersList) {
                members.init(null);
            }
        }
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String UserGroupID;//分组信息编号
    @JsonProperty
    private Date StartDateTime;//开始时间
    @JsonProperty
    private Date EndDateTime;//结束时间
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String ParentID;//父分组编号;
    @JsonProperty
    private String GroupName;//分组名称
    @JsonProperty
    private short Order;//排序编号

    private String queryDate;//网络查询的时间

    @JsonProperty
    @Ignore
    private List<P_GroupMembers> GroupMembersList;//

    public List<P_GroupMembers> getGroupMembersList() {
        return GroupMembersList;
    }

    public RealmList<P_GroupMembers> getMembers() {
        return GroupMembersList_;
    }

    //    @JsonProperty
    private RealmList<P_GroupMembers> GroupMembersList_;


    public String getUserGroupID() {
        return UserGroupID;
    }

    public Date getStartDateTime() {
        return StartDateTime;
    }

    public Date getEndDateTime() {
        return EndDateTime;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getParentID() {
        return ParentID;
    }

    public String getGroupName() {
        return GroupName != null ? GroupName : " ";
    }

    public short getOrder() {
        return Order;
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
