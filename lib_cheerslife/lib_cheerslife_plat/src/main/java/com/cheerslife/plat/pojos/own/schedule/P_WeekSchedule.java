package com.cheerslife.plat.pojos.own.schedule;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import io.realm.RealmModel;

/**
 * Author:rent
 * date:2018/12/25
 * des:
 */
public class P_WeekSchedule implements Initialization, IJsonPojo, Serializable, Comparable {
    @Override
    public void init(Context cx, Object... params) {

    }

    @Override
    public int compareTo(Object o) {
        return 0;
    }

    @JsonProperty
    private String UserGroupID;//分组ID

    @JsonProperty
    private Date StartDateTime;//开始时间

    @JsonProperty
    private Date EndDateTime;//结束时间

    @JsonProperty
    private String OfficeID;//科室

    @JsonProperty
    private String ParentID;//父分组ID

    @JsonProperty
    private String GroupName;//分组名称

    @JsonProperty
    private short Order;//顺序

    @JsonProperty
    private short TotalMembers;//总数

    @JsonProperty
    private List<P_WeekSchedule> ChildGroups;//子分组

    @JsonProperty
    private List<P_GroupMembersVMs> GroupMembersVMs;//分组成员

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
        return GroupName;
    }

    public short getOrder() {
        return Order;
    }

    public short getTotalMembers() {
        return TotalMembers;
    }

    public List<P_WeekSchedule> getChildGroups() {
        return ChildGroups;
    }

    public List<P_GroupMembersVMs> getGroupMembersVMs() {
        return GroupMembersVMs;
    }

    class P_GroupMembersVMs {
        @JsonProperty
        private String GroupMembeID;//分组名称
        @JsonProperty
        private String OfficeID;//科室ID
        @JsonProperty
        private String UserGroupID;//分组ID
        @JsonProperty
        private String UserGroupName;//分组名称
        @JsonProperty
        private String UserID;//用户ID
        @JsonProperty
        private String UserName;//姓名
        @JsonProperty
        private String Gender;//女
        @JsonProperty
        private String Position;//职位
        @JsonProperty
        private short Age;//年龄
        @JsonProperty
        private List<P_SchedulingInfoRecordVMs> p_SchedulingInfoRecordVMs;

        public String getGroupMembeID() {
            return GroupMembeID;
        }

        public String getOfficeID() {
            return OfficeID;
        }

        public String getUserGroupID() {
            return UserGroupID;
        }

        public String getUserGroupName() {
            return UserGroupName;
        }

        public String getUserID() {
            return UserID;
        }

        public String getUserName() {
            return UserName;
        }

        public String getGender() {
            return Gender;
        }

        public String getPosition() {
            return Position;
        }

        public short getAge() {
            return Age;
        }

        public List<P_SchedulingInfoRecordVMs> getP_SchedulingInfoRecordVMs() {
            return p_SchedulingInfoRecordVMs;
        }
    }

    class P_SchedulingInfoRecordVMs {
        @JsonProperty
        private String OfficeID;
        @JsonProperty
        private Date ToWorkDate;
        @JsonProperty
        private String Type;//
        @JsonProperty
        private String LeaveType;//
        @JsonProperty
        private short WorkHours;//工作时间
        @JsonProperty
        private List<P_SchedulingModels> p_SchedulingModels;

        public String getOfficeID() {
            return OfficeID;
        }

        public Date getToWorkDate() {
            return ToWorkDate;
        }

        public String getType() {
            return Type;
        }

        public String getLeaveType() {
            return LeaveType;
        }

        public short getWorkHours() {
            return WorkHours;
        }

        public List<P_SchedulingModels> getP_SchedulingModels() {
            return p_SchedulingModels;
        }
    }

    class P_SchedulingModels {
        @JsonProperty
        private String SchedulingInfoRecordID;//ID
        @JsonProperty
        private String ScheTypeID;//
        @JsonProperty
        private String ColorValue;//颜色
        @JsonProperty
        private String Content;//班次名

        public String getSchedulingInfoRecordID() {
            return SchedulingInfoRecordID;
        }

        public String getScheTypeID() {
            return ScheTypeID;
        }

        public String getColorValue() {
            return ColorValue;
        }

        public String getContent() {
            return Content;
        }
    }


}
