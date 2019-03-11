package com.cheerslife.tv.pro_nursing.view;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempInfoRes;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.tv.pro_nursing.NursePageKey;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.tv.pro_nursing.view.hellocharts.gesture.ZoomType;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.Axis;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.AxisValue;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.Line;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.LineChartData;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.PointValue;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.ValueShape;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.Viewport;
import com.cheerslife.tv.pro_nursing.view.hellocharts.view.LineChartView;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import io.realm.RealmResults;
import io.realm.Sort;

/**
 * Author:rent
 * date:2018/12/26
 * des:
 */
public class MainPopueWindow {

    public static MainPopueWindow show(Context ctx, View view, int UUID, NurseItem.NurseItemInterface itemContent, NurseItemViewModel viewModel) {
        return new MainPopueWindow(ctx, view, UUID, itemContent, viewModel);
    }

    private Context mCtx;

    PopupWindow popupWindow;
    View destView;
    NurseItem.NurseItemInterface itemContent;
    LayoutInflater inflater;
    NurseItemViewModel viewModel;
    Resources res;
    boolean showTemp;//是否显示温度曲线

    MainPopueWindow(Context ctx, View dest, int UUID, NurseItem.NurseItemInterface item, NurseItemViewModel viewModel) {
        EventUtils.regist(this);
        if (item instanceof NurseItem.NurseTempItemContent)
            showTemp = true;
        this.viewModel = viewModel;
        mCtx = ctx;
        res = mCtx.getResources();
        inflater = LayoutInflater.from(mCtx);
        destView = dest;
        itemContent = item;
        popupWindow = new PopupWindow(initView(mCtx),
                (int) ctx.getResources().getDimension(R.dimen.dimen_185_px),
                LinearLayout.LayoutParams.WRAP_CONTENT, true);
//        popupWindow.showAsDropDown(destView);
        popupWindow.setOnDismissListener(() -> EventUtils.unregist(MainPopueWindow.this));
        EventUtils.postEvent(new Event.PatientDetailRequest(UUID));
    }

    private View initView(Context context) {
        View contentView = LayoutInflater.from(context).inflate(
                R.layout.nurse_popuewindow, null);
        lineChart = contentView.findViewById(R.id.line_chart);
        popue_line = contentView.findViewById(R.id.popue_line);
        popue_desc = contentView.findViewById(R.id.popue_desc);
        popue_ruke = contentView.findViewById(R.id.popue_ruke);
        popue_nursedesc = contentView.findViewById(R.id.popue_nursedesc);
        popue_costtype = contentView.findViewById(R.id.popue_costtype);
        popue_doc = contentView.findViewById(R.id.popue_doc);
        popue_showdetail = contentView.findViewById(R.id.popue_showdetail);
        popue_nurselinear = contentView.findViewById(R.id.popue_nurselinear);
        popue_gradlayout = contentView.findViewById(R.id.popue_gradlayout);
        nurse_detail_gridcontent = contentView.findViewById(R.id.nurse_detail_gridcontent);
        popue_gtimer = contentView.findViewById(R.id.popue_gtimer);
        wheelview_hour = contentView.findViewById(R.id.wheelview_hour);
        wheelview_hour.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        wheelview_min = contentView.findViewById(R.id.wheelview_min);
        wheelview_min.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        nurse_detail_gridcontent_event_name = contentView.findViewById(R.id.nurse_detail_gridcontent_event_name);
        add = contentView.findViewById(R.id.add);
        del = contentView.findViewById(R.id.del);
        return contentView;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.PatientDetailRespone event) {
        this.patient = event.patient;
        String str = patient.getDescription();
        this.cost = event.cost;
        this.patientItem = event.patientItem;
        if (showTemp) {
            popue_nursedesc.setVisibility(View.GONE);
            initChartView();
        }
        update();
    }

    P_Patient patient;
    P_PatientCost cost;
    C_Patient patientItem;

    TextView popue_line, popue_desc, popue_ruke, popue_nursedesc, popue_costtype, popue_doc, popue_showdetail, add, del, nurse_detail_gridcontent_event_name;
    LinearLayout popue_nurselinear;
    GridLayout popue_gradlayout, nurse_detail_gridcontent;
    LinearLayout popue_gtimer;
    NumberPicker wheelview_hour, wheelview_min;
    LineChartView lineChart;

    private void update() {

        StringBuffer str = new StringBuffer();
        str.append(patient.getBedNO());
        int n1 = str.length();
        if (str.lastIndexOf("床") == str.length() - 1) {
            str.append("  ");
            n1--;
        } else
            str.append("床  ");

        int n2 = str.length();
        str.append(patient.getPatientName());
        int n3 = str.length();
        str.append("  " + patient.getAge() + "  " + patient.getGender() + "  " + patient.getInHosID());
        SpannableString spannableString = new SpannableString(str);
        spannableString.setSpan(new RelativeSizeSpan(1.4f), 0, n1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new ForegroundColorSpan(res.getColor(R.color.libui_102, null)), 0, n1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new RelativeSizeSpan(1.4f), n2, n3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new ForegroundColorSpan(res.getColor(R.color.libui_102, null)), n2, n3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        popue_line.setText(spannableString);
        popue_desc.setText(P_FindOfficeConfig.FindOfficeConfigString(P_FindOfficeConfig.OFFICECONFIG.FIRSTPAGEPOPUE,
                patient.getDiagnosis()));
        try {
            popue_ruke.setText("入科时间: " + TimeUtils.SDF_DATE.format(patient.getInHosDate()));
        } catch (Exception e) {
            popue_ruke.setText("入科时间: ");
        }
        StringBuffer descContent = new StringBuffer();
        String perId = itemContent.getSubId();
        C_Patient.PlanPatientItem cur_item = null;
        C_Patient.PlanPatietTempItem cur_tempItem = null;
        if (perId != null) {
            if (!showTemp) {
                for (C_Patient.PlanPatientItem item : patientItem.items) {
                    if (perId.equals(item.itemRecord.getPeriodID())) {
                        cur_item = item;
                        for (P_NurseItemRecordDetail detail : item.itemRecordDetail) {
                            if (StringUtils.isNotBlank(detail.getDetailContent())) {
                                descContent.append(detail.getDetailContent().replace("\n", "") + "\n");
                            }
                        }
                        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                        params.setMargins(15, 0, 0, 0);
                        for (P_RemindData remindData : item.itemExeRecord) {
                            TextView textView = new TextView(mCtx);
                            textView.setTextColor(res.getColor(R.color.libui_text003, null));
                            textView.setTextSize(16);
                            textView.setText(remindData.getTimeRange());
                            textView.setLayoutParams(params);
                        }
                        break;
                    }
                }
            } else {
                for (C_Patient.PlanPatietTempItem item : patientItem.itemTemp) {
                    if (perId.equals(item.tempItem.getFrequencyID())) {
                        cur_tempItem = item;
                        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                        params.setMargins(15, 0, 0, 0);
                        for (P_RemindData remindData : item.itemExeRecord) {
                            TextView textView = new TextView(mCtx);
                            textView.setTextColor(res.getColor(R.color.libui_text003, null));
                            textView.setTextSize(16);
                            textView.setText(remindData.getTimeRange());
                            textView.setLayoutParams(params);
                        }
                        break;
                    }
                }
            }
        }
        nurse_detail_gridcontent.removeAllViews();
        RealmResults<P_PatientEvent> events = setmIcons(patient);
        for (P_PatientEvent event : events) {
            IconTextView iconTextView = (IconTextView) inflater.inflate(R.layout.nurse_popuewindow_event, nurse_detail_gridcontent, false);
            iconTextView.setText(event.getIcon());
            iconTextView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    for (int i = 0; i < nurse_detail_gridcontent.getChildCount(); i++) {
                        IconTextView iconTextView1 = (IconTextView) nurse_detail_gridcontent.getChildAt(i);
                        if (iconTextView1 != v) {
                            iconTextView1.setTextColor(Color.parseColor("#636363"));
                        } else {
                            nurse_detail_gridcontent_event_name.setText(event.getEventContent());
                            iconTextView1.setTextColor(Color.parseColor("#ffe74c3c"));
                        }
                    }
                }
            });
            nurse_detail_gridcontent.addView(iconTextView);
        }
        if (!showTemp && descContent.length() > 0)
            popue_nursedesc.setText(descContent.substring(0, descContent.length() - 1));
        if (cost != null)
            popue_costtype.setText(cost.getMedicalInsuranceType());
        List<P_Nurse> nurses = patient.getNurse();
        StringBuilder ss = new StringBuilder();
        for (P_Nurse nurse : nurses) {
            ss.append(nurse.getName() + ",");
        }
        if (ss.length() > 0 && ss.lastIndexOf(",") == ss.length() - 1)
            popue_doc.setText("责任医生:" + patient.getDoctor() + "  责任护士:" + ss.substring(0, ss.length() - 1));
        else
            popue_doc.setText("责任医生:" + patient.getDoctor() + "  责任护士:" + ss.toString());

        popue_showdetail.setOnClickListener(v -> {
            popupWindow.dismiss();
            Bundle bundle = new Bundle();
            bundle.putInt("patientID", patient.getUUID());
            UIService.getInstance().postPage(NursePageKey.PatientDetailPage, bundle);

        });
        popue_nurselinear.setOnClickListener(v -> {
            popue_gtimer.setVisibility(View.VISIBLE);
            popue_nurselinear.setVisibility(View.GONE);
            popue_gradlayout.setVisibility(View.GONE);
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(TimeUtils.getNowTime());
            int cur_hour = calendar.get(Calendar.HOUR_OF_DAY);
            int cur_min = calendar.get(Calendar.MINUTE);
            wheelview_hour.setMinValue(cur_hour);
            wheelview_hour.setMaxValue(23);
            wheelview_min.setMinValue(0);
            wheelview_min.setMaxValue(59);

        });
        setNumberPickerTextColor(wheelview_min, res.getColor(R.color.libui_text002, null));
        setNumberPickerTextColor(wheelview_hour, res.getColor(R.color.libui_text002, null));
        if (!showTemp) {
            if (cur_item != null && cur_item.itemExeRecord != null) {
                updateRemindData(cur_item.itemExeRecord);
            }
        } else {
            if (cur_tempItem != null && cur_tempItem.itemExeRecord != null) {
                updateRemindData(cur_tempItem.itemExeRecord);
            }
        }


        add.setOnClickListener(v -> {
            int hour = wheelview_hour.getValue();
            int min = wheelview_min.getValue();
            Calendar calendar = Calendar.getInstance();
            if (hour <= calendar.get(Calendar.HOUR_OF_DAY)
                    && min - calendar.get(Calendar.MINUTE) < 2) {
                ToastUtils.showShort(new String("请选择大于当前时间一分钟"));
                return;
            }
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, min);
            calendar.set(Calendar.SECOND, 0);

            viewModel.addRemindData(patient.getInHosID(), patient.getInHosTimes()
                    , itemContent.getItemId(), itemContent.getSubId(), calendar.getTime(),
                    TimeUtils.SDF_HOUR_MINITES.format(calendar.getTime()), new Callback<List<P_RemindData>>() {

                        @Override
                        public void onSuccess(List<P_RemindData> p_remindData) {
                            updateRemindData(p_remindData);
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            ToastUtils.showShort(new String("添加失败"));
                        }
                    });
        });

        del.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popue_gtimer.setVisibility(View.GONE);
                popue_nurselinear.setVisibility(View.VISIBLE);
                popue_gradlayout.setVisibility(View.VISIBLE);
            }
        });


        popupWindow.showAsDropDown(destView);
    }
    //寻找控件

    private RealmResults<P_PatientEvent> setmIcons(P_Patient patient) {
        RealmResults<P_PatientEvent> patientEvents = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosTimes", patient.getInHosTimes())
                .equalTo("isNew", true)
                .equalTo("OfficeID", Plat.OFFICEID)
                .notEqualTo("icon", "-1")
                .distinct("content")
                .sort("order", Sort.ASCENDING).findAll();
        return patientEvents;
    }

    private View.OnLongClickListener delLongListeren = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View v) {
            String excId = (String) v.getTag();
            //添加"Yes"按钮
            AlertDialog alertDialog2 = new AlertDialog.Builder(mCtx, AlertDialog.THEME_TRADITIONAL)
                    .setMessage("是否删除？")
                    .setPositiveButton("确定", (dialogInterface, i) -> viewModel.deleteRemindData(excId, patient.getInHosID(), patient.getInHosTimes()
                            , itemContent.getItemId(), itemContent.getSubId(), new Callback<List<P_RemindData>>() {
                                @Override
                                public void onSuccess(List<P_RemindData> o) {
                                    updateRemindData(o);
                                }

                                @Override
                                public void onFailure(Throwable t) {
                                    ToastUtils.showShort("删除失败");
                                }
                            }))

                    .setNegativeButton("取消", null).create();
            alertDialog2.show();
            return false;
        }
    };

    private void updateRemindData(List<P_RemindData> p_remindData) {

        popue_gtimer.setVisibility(View.GONE);
        popue_nurselinear.setVisibility(View.VISIBLE);
        popue_gradlayout.setVisibility(View.VISIBLE);
        popue_gradlayout.removeAllViews();
        for (P_RemindData remindData : p_remindData) {
            TextView textView = new TextView(mCtx);
            textView.setText(remindData.getTimeRange());
            textView.setTag(remindData.getExeID());
            textView.setPadding(10, 10, 15, 0);
            textView.setTextColor(res.getColor(R.color.libui_104, null));
            textView.setOnLongClickListener(delLongListeren);
            popue_gradlayout.addView(textView);
        }
    }


    public static boolean setNumberPickerTextColor(NumberPicker numberPicker, int color) {
        boolean result = false;
        final int count = numberPicker.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = numberPicker.getChildAt(i);
            if (child instanceof EditText) {
                try {
                    Field selectorWheelPaintField = numberPicker.getClass()
                            .getDeclaredField("mSelectorWheelPaint");
                    selectorWheelPaintField.setAccessible(true);
                    ((Paint) selectorWheelPaintField.get(numberPicker)).setColor(color);
                    ((EditText) child).setTextColor(color);
                    numberPicker.invalidate();
                    result = true;
                } catch (NoSuchFieldException e) {
                    e.printStackTrace();
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                } catch (IllegalArgumentException e) {
                    e.printStackTrace();
                }
            }
        }
        return result;
    }

    private void initChartView() {
        lineChart.setVisibility(View.VISIBLE);
        HttpRestCloudService.FindSignsDetailRecordRes(patient.getInHosID(), patient.getInHosTimes(), new Callback<List<P_NurseTempInfoRes>>() {
            @Override
            public void onSuccess(List<P_NurseTempInfoRes> p_nurseTempInfoRes) {
                if (p_nurseTempInfoRes != null && p_nurseTempInfoRes.size() > 0) {
                    getAxisXLables(p_nurseTempInfoRes);
                    getAxisPoints(p_nurseTempInfoRes);
                } else
                    lineChart.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Throwable t) {
                lineChart.setVisibility(View.GONE);
            }
        });

    }

    private void getAxisXLables(List<P_NurseTempInfoRes> p_nurseTempInfoRes) {
        String ymd = null;
        for (int i = 0; i < p_nurseTempInfoRes.size(); i++) {
            String label = "";
            try {
                String yy = p_nurseTempInfoRes.get(i).getRecordTime().split("T")[0];
                String hs = p_nurseTempInfoRes.get(i).getRecordTime().split("T")[1];
                if (i == 0) {
                    ymd = yy;
                    label = ymd + "\n" + hs;
                } else {
                    if (yy.equals(ymd)) {
                        label = hs;
                    } else {
                        ymd = yy;
                        label = ymd + "\n" + hs;
                    }
                }
            } catch (Exception e) {
                label = "";
            }
            mAxisXValues.add(new AxisValue(i).setLabel(label));
        }
    }

    private void getAxisPoints(List<P_NurseTempInfoRes> p_nurseTempInfoRes) {
        float value = 0;
        for (int i = 0; i < p_nurseTempInfoRes.size(); i++) {
            float signvalue = 0;
            try {
                signvalue = Float.parseFloat(p_nurseTempInfoRes.get(i).getSignsValue());
                if (i == 0)
                    value = signvalue;
                else {
                    if (value != signvalue) {
                        value = -1;
                    }
                }
            } catch (Exception e) {
                signvalue = 0;
            }
            PointValue pointValue = new PointValue(i, signvalue);
            pointValue.setLabel(signvalue + "");
            mPointValues.add(pointValue);
        }
        if (value != -1) {
            float signvalue = Float.parseFloat(p_nurseTempInfoRes.get(0).getSignsValue());
            PointValue pointValue = new PointValue(1, signvalue + 5);
            pointValue.setLabel("");
            mPointValues.add(pointValue);
            initLineChart(true);
        } else
            initLineChart(false);

    }

    private List<PointValue> mPointValues = new ArrayList<PointValue>();
    private List<AxisValue> mAxisXValues = new ArrayList<AxisValue>();

    private void initLineChart(boolean isSin) {
        Line line = new Line(mPointValues).setColor(Color.parseColor("#ff0086cd"));
        List<Line> lines = new ArrayList<Line>();
        line.setShape(ValueShape.CIRCLE);    //折线图上每个数据点的形状，这里是圆形
        line.setCubic(false);
        line.setFilled(false);
        line.setHasLabels(true);
        if (isSin)
            line.setHasLines(false);
        else
            line.setHasLines(true);
        line.setHasPoints(true);
        line.setStrokeWidth(2);
        line.setPointRadius(3);
        lines.add(line);
        LineChartData data = new LineChartData();
        data.setLines(lines);

        //坐标轴
        Axis axisX = new Axis();
        axisX.setHasTiltedLabels(false);
        axisX.setTextColor(Color.parseColor("#404040"));//设置字体颜色
        axisX.setTextSize(7);//设置字体大小
        axisX.setMaxLabelChars(8);//最多几个X轴坐标
        axisX.setValues(mAxisXValues);
        data.setAxisXBottom(axisX);
        axisX.setHasLines(true);


        Axis axisY = new Axis();
        axisY.setName("温度(℃)");
        axisY.setTextSize(9);
        axisY.setHasLines(true);
        data.setAxisYLeft(axisY);
        //设置行为属性，缩放、滑动、平移
        lineChart.setInteractive(true);
        lineChart.setZoomType(ZoomType.HORIZONTAL);
        lineChart.setMaxZoom((float) 3);
        lineChart.setLineChartData(data);
        lineChart.setVisibility(View.VISIBLE);
        //设置X轴数据的显示个数（x轴0-7个数据）
        Viewport v = new Viewport(lineChart.getMaximumViewport());
        v.left = 0;
        v.right = 7;
        lineChart.setCurrentViewport(v);
    }
}
