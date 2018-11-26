package com.cheerslife.lib_common.pojos;

import com.cheerslife.pojos.AbsKeyPojo;

import java.io.Serializable;
import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class ComPojo extends AbsKeyPojo<String> implements Serializable {

    @Override
    public String getID() {
        return null;
    }

    @Override
    public String getName() {
        return null;
    }


    private short DisplayOrder;//显示顺序
    private String CreatedBy;//建人
    private Date Createtime;//创建时间
    private String ModifiedBy;//修改人
    private Date ModifyTime;//修改时间2
    private boolean IsDeleted;//是否删除

    public short getDisplayOrder() {
        return DisplayOrder;
    }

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
