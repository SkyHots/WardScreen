package com.cheerslife.tv.pro_internet_things.adapter;

import android.content.res.Resources;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.lib_common.adapter.RealmRecyclerViewAdapter;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.plat.pojos.own.internet_things.P_ElectronicClinicalThermometer;
import com.cheerslife.plat.pojos.own.internet_things.P_InfusionMonitoring;
import com.cheerslife.plat.pojos.own.internet_things.P_IntelligentMattress;
import com.cheerslife.plat.pojos.own.internet_things.P_VitalSignsCollector;
import com.cheerslife.tv.pro_internet_things.R;
import com.cheerslife.ui.view.FontIconView;

import java.util.ArrayList;
import java.util.List;

import io.realm.OrderedRealmCollection;

import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class BindPatientAdapter extends RecyclerView.Adapter {
    private static final String TAG = "BindPatientAdapter";
    List<P_BindPatient> data;

    public BindPatientAdapter(@Nullable List<P_BindPatient> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.things_patient_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
        P_BindPatient item = data.get(i);
        if (item == null) {
            Log.w(TAG, "onBindViewHolder: the item is null, return");
            return;
        }
        ((ViewHolder)viewHolder).bindData(item);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private TextView bedNum;
        private TextView patientName;

        private ViewGroup thingsGroup;

        private ViewGroup temperatureGroup;
        private ViewGroup mattressGroup;
        private ViewGroup infusionGroup;
        private ViewGroup vitalSignsGroup;

        private FontIconView temperatureIcon;
        private FontIconView temperatureBatteryIcon;
        private TextView temperatureContent;

        private FontIconView mattressIcon;
        private FontIconView mattressBatteryIcon;
        private TextView mattressContent;

        private FontIconView infusionIcon;
        private FontIconView infusionBatteryIcon;
        private TextView infusionContent;

        private FontIconView vitalSignsIcon;
        private TextView vitalSignsTime;
        private TextView vitalSignsContent;

        void bindData(P_BindPatient patient) {
            itemView.setBackgroundColor(getResources().getColor(R.color.libui_Transparent));
            String bendNo = patient.getBedNo();
            int bedLast = bendNo.lastIndexOf("床");
            if (bedLast > 0) {
                bedNum.setText(bendNo.substring(0, bendNo.length() - 1));
            } else {
                bedNum.setText(bendNo);
            }
            patientName.setText(patient.getPatientName());

            P_ElectronicClinicalThermometer temperatureEntity = patient.getElectronicClinicalThermometer();
            setTemperature(patient.getFilterType(), temperatureEntity);
            P_IntelligentMattress mattressEntity = patient.getIntelligentMattress();
            setMattress(patient.getFilterType(), mattressEntity);
            P_InfusionMonitoring infusionMonitoring = patient.getInfusionMonitoringInstrument();
            setInfusionMonitor(patient.getFilterType(), infusionMonitoring);
            P_VitalSignsCollector multiSign = patient.getMultiSignAcquisitionInstrument();
            setMultiSigns(patient.getFilterType(), multiSign);
            setThingsItemBackground();
        }

        private void setThingsItemBackground() {
            List<View> children = new ArrayList<>();
            for (int i = 0; i < thingsGroup.getChildCount(); i++) {
                View child = thingsGroup.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE) {
                    children.add(child);
                }
            }
            for (int i = 0; i < children.size(); i++) {
                View view = children.get(i);
                if (i % 2 == 0) {
                    view.setBackgroundColor(getResources().getColor(R.color.libui_White));
                } else {
                    view.setBackgroundColor(getResources().getColor(R.color.things_f8_grey));
                }
            }
        }

        private void setInfusionMonitor(int filterType, P_InfusionMonitoring infusionMonitoring) {
            if (infusionMonitoring == null || (filterType != P_BindPatient.FILTER_INFUSION && filterType != P_BindPatient.FILTER_ALL)) {
                infusionGroup.setVisibility(View.GONE);
            } else {
                infusionGroup.setVisibility(View.VISIBLE);
                infusionIcon.setIcon(infusionMonitoring.getShowIcon());
                infusionContent.setText(infusionMonitoring.getMessage());
                setBatteryInfo(infusionBatteryIcon, getBatteryDrawable(infusionMonitoring.getBatteryPercentage()));
            }
        }

        private void setMattress(int filterType, P_IntelligentMattress mattressEntity) {
            if (mattressEntity == null || (filterType != P_BindPatient.FILTER_MATTRESS && filterType != P_BindPatient.FILTER_ALL)) {
                mattressGroup.setVisibility(View.GONE);
            } else {
                mattressGroup.setVisibility(View.VISIBLE);
                mattressIcon.setIcon(mattressEntity.getShowIcon());
                mattressContent.setText(mattressEntity.getMessage());
                setBatteryInfo(mattressBatteryIcon, getBatteryDrawable(mattressEntity.getBatteryPercentage()));
            }
        }

        private void setTemperature(int filterType, P_ElectronicClinicalThermometer temperatureEntity) {
            if (temperatureEntity == null || (filterType != P_BindPatient.FILTER_TEMPERATURE && filterType != P_BindPatient.FILTER_ALL)) {
                temperatureGroup.setVisibility(View.GONE);
            } else {
                temperatureGroup.setVisibility(View.VISIBLE);
                temperatureIcon.setIcon(temperatureEntity.getShowIcon());
                temperatureContent.setText(temperatureEntity.getMessage());
                setBatteryInfo(temperatureBatteryIcon, getBatteryDrawable(temperatureEntity.getBatteryPercentage()));
            }
        }

        private void setMultiSigns(int filterType, P_VitalSignsCollector entity) {
            if (entity == null || (filterType != P_BindPatient.FILTER_VITAL_SIGNS && filterType != P_BindPatient.FILTER_ALL)) {
                vitalSignsGroup.setVisibility(View.GONE);
            } else {
                vitalSignsGroup.setVisibility(View.VISIBLE);
                vitalSignsIcon.setIcon(entity.getShowIcon());
                vitalSignsContent.setText(entity.getMessage());
                vitalSignsTime.setText(dateFormat(entity.getRecordTime(), "HH:mm MM-dd"));
            }
        }

        private void setBatteryInfo(FontIconView view, BatteryInfo info) {
            view.setIcon(info.icon);
            view.setIconColor(info.color);
        }

        private BatteryInfo getBatteryDrawable(int batteryInfo) {
            BatteryInfo battery = new BatteryInfo();
            int level = batteryInfo / 34 + 1;
            switch (level) {
                case 1:
                    battery.icon = getResources().getString(R.string.things_icon_battery_low);
                    battery.color = getResources().getColor(R.color.things_internet_things_battery_low);
                    break;
                case 2:
                    battery.icon = getResources().getString(R.string.things_icon_battery_middle);
                    battery.color = getResources().getColor(R.color.things_internet_things_battery_normal);
                    break;
                case 3:
                    battery.icon = getResources().getString(R.string.things_icon_battery_full);
                    battery.color = getResources().getColor(R.color.things_internet_things_battery_normal);
                    break;
                default:
                    battery.icon = getResources().getString(R.string.things_icon_battery_full);
                    battery.color = getResources().getColor(R.color.things_internet_things_battery_normal);
                    break;
            }
            return battery;
        }

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            bedNum = itemView.findViewById(R.id.bed_num);
            patientName = itemView.findViewById(R.id.patient_name);

            thingsGroup = itemView.findViewById(R.id.things_group);

            temperatureGroup = itemView.findViewById(R.id.temperature_group);
            temperatureIcon = itemView.findViewById(R.id.temperature_icon);
            temperatureBatteryIcon = itemView.findViewById(R.id.temperature_battery_info);
            temperatureContent = itemView.findViewById(R.id.temperature_content);

            mattressGroup = itemView.findViewById(R.id.mattress_group);
            mattressIcon = itemView.findViewById(R.id.mattress_icon);
            mattressBatteryIcon = itemView.findViewById(R.id.mattress_battery_info);
            mattressContent = itemView.findViewById(R.id.mattress_content);

            infusionGroup = itemView.findViewById(R.id.infusion_group);
            infusionIcon = itemView.findViewById(R.id.infusion_icon);
            infusionBatteryIcon = itemView.findViewById(R.id.infusion_battery_info);
            infusionContent = itemView.findViewById(R.id.infusion_content);

            vitalSignsGroup = itemView.findViewById(R.id.vital_signs_group);
            vitalSignsIcon = itemView.findViewById(R.id.vital_signs_icon);
            vitalSignsTime = itemView.findViewById(R.id.vital_signs_time);
            vitalSignsContent = itemView.findViewById(R.id.vital_signs_content);
        }

        private Resources getResources() {
            return itemView.getResources();
        }

        class BatteryInfo {
            String icon;
            int color;
        }
    }
}
