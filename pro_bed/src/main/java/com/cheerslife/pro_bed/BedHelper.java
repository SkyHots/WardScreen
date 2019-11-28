package com.cheerslife.pro_bed;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.ToastUtils;

/**
 * Author:rent
 * date:2019/7/18
 * des:
 */
public class BedHelper {
    static public void setStateListeren(Context context, LinearLayout layout, PopupWindow popupWindow,
                                        IconTextView info_bed_state) {
        View.OnClickListener listener = v -> {

            P_DoorBed doorBed = Plat.getRealm().where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO)
                    .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID)
                    .findFirst();
            String inHosId = doorBed.getPatientInfo().getInHosID();
            short inHosTime = (short) doorBed.getPatientInfo().getInHosTimes();
            short state = 0;
            if (v.getId() == R.id.popue_state_sleep) {
                state = 0;
            } else if (v.getId() == R.id.popue_state_opt) {
                state = 1;
            } else if (v.getId() == R.id.popue_state_vacate) {
                state = 2;
            }
            short finalState = state;
            HttpRestCloudService.AddOrUpdatePatientStatus(inHosId, inHosTime, state, new Callback() {
                @Override
                public void onSuccess(Object o) {
                    popupWindow.dismiss();
                    switch (finalState) {
                        case 0:
                            info_bed_state.setText(context.getResources().getString(R.string.libui_patient_bed));
                            break;
                        case 1:
                            info_bed_state.setText(context.getResources().getString(R.string.libui_jiandao));
                            break;
                        case 2:
                            info_bed_state.setText(context.getResources().getString(R.string.libui_qingjia));
                            break;
                        default:
                            info_bed_state.setText(context.getResources().getString(R.string.libui_patient_bed));
                            break;
                    }

                }

                @Override
                public void onFailure(Throwable t) {
                    ToastUtils.showShort("修改状态失败");
                    popupWindow.dismiss();
                }
            });
        };
        layout.findViewById(R.id.popue_state_sleep).setOnClickListener(listener);
        layout.findViewById(R.id.popue_state_opt).setOnClickListener(listener);
        layout.findViewById(R.id.popue_state_vacate).setOnClickListener(listener);
    }
}
