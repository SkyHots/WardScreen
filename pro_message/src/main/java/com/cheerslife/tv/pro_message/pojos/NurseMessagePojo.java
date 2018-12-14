package com.cheerslife.tv.pro_message.pojos;

import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.lib_common.adapter.MultiEntity;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class NurseMessagePojo extends MultiEntity {

    /**
     * DataState : Added
     * DetailID : string
     * PeriodID : string
     * ItemContent : string
     * ItemID : string
     * InhosId : string
     * InhosTimes : 1
     * NurseItemDetailList : [{"DetailId":"string","DetailContent":"string"}]
     */
    @JsonProperty
    private String DataState = "";
    @JsonProperty
    private String DetailID = "";
    @JsonProperty
    private String PeriodID = "";
    @JsonProperty
    private String ItemContent = "";
    @JsonProperty
    private String ItemID = "";
    @JsonProperty
    private String InhosId = "";
    @JsonProperty
    private int InhosTimes;
    @JsonProperty
    private List<NurseItemDetailListBean> NurseItemDetailList = new ArrayList<>();

    public String getDataState() {
        return DataState;
    }

    public void setDataState(String DataState) {
        this.DataState = DataState;
    }

    public String getDetailID() {
        return DetailID;
    }

    public void setDetailID(String DetailID) {
        this.DetailID = DetailID;
    }

    public String getPeriodID() {
        return PeriodID;
    }

    public void setPeriodID(String PeriodID) {
        this.PeriodID = PeriodID;
    }

    public String getItemContent() {
        return ItemContent;
    }

    public void setItemContent(String ItemContent) {
        this.ItemContent = ItemContent;
    }

    public String getItemID() {
        return ItemID;
    }

    public void setItemID(String ItemID) {
        this.ItemID = ItemID;
    }

    public String getInhosId() {
        return InhosId;
    }

    public void setInhosId(String InhosId) {
        this.InhosId = InhosId;
    }

    public int getInhosTimes() {
        return InhosTimes;
    }

    public void setInhosTimes(int InhosTimes) {
        this.InhosTimes = InhosTimes;
    }

    public List<NurseItemDetailListBean> getNurseItemDetailList() {
        return NurseItemDetailList;
    }

    public void setNurseItemDetailList(List<NurseItemDetailListBean> NurseItemDetailList) {
        this.NurseItemDetailList = NurseItemDetailList;
    }

    public static class NurseItemDetailListBean implements IJsonPojo {
        /**
         * DetailId : string
         * DetailContent : string
         */
        @JsonProperty
        private String DetailId = "";
        @JsonProperty
        private String DetailContent = "";

        public String getDetailId() {
            return DetailId;
        }

        public void setDetailId(String DetailId) {
            this.DetailId = DetailId;
        }

        public String getDetailContent() {
            return DetailContent;
        }

        public void setDetailContent(String DetailContent) {
            this.DetailContent = DetailContent;
        }
    }
}
