package com.cheerslife.tv.pro_nursedoc.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.lib_common.view.LineCircleView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;


import java.util.List;
import java.util.TreeSet;

import io.realm.Sort;
import io.realm.RealmResults;

/**
 * Author:rent
 * date:2018/11/22
 * des:
 */
public class PatientMenuLinear extends LinearLayout {
    public PatientMenuLinear(Context context) {
        super(context);
        init();
    }

    public PatientMenuLinear(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PatientMenuLinear(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public PatientMenuLinear(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    LayoutInflater mInflate;

    private void init() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(new float[]{dtp(3), dtp(3), 0, 0, 0, 0, 0, 0});
        gradientDrawable.setColor(getResources().getColor(com.cheerslife.ui.R.color.libui_102, null));
        mInflate = LayoutInflater.from(getContext());
        mInflate.inflate(R.layout.nudoc_menu_patient_header, this, true);
        TextView bedNum = findViewById(R.id.menu_patient_bednum);
        bedNum.setBackground(gradientDrawable);

        mListView = new MyListView(getContext());
        mListView.setBackground(getResources().getDrawable(R.drawable.nudoc_shape_menu_contentbg, null));
        mListView.setOverScrollMode(OVER_SCROLL_NEVER);
        ColorDrawable colorDrawable = new ColorDrawable();
        colorDrawable.setColor(Color.parseColor("#ffeaeff5"));
        mListView.setDivider(colorDrawable);
        mListView.setDividerHeight((int) dtp(1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        addView(mListView, params);

        mListAdapter = new BaseAdapter() {
            @Override
            public int getCount() {
                if (mPatient == null)
                    return 0;
                return mPatient.items.size() + mPatient.itemTemp.size() + 1;
            }

            @Override
            public Object getItem(int position) {
                return mPatient.items.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
//                Patient.Item item = mPatient.items.get(position);
                if (position == 0) {
                    View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item0, mListView, false);
                    ((TextView) view.findViewById(R.id.item1_itemname)).setText(getResources().getString(R.string.nudoc_beddoctor) + " " + mPatient.p_patient.getDoctor());
                    if (StringUtils.isNotBlank(mPatient.patientStatus)) {
                        TextView weizhong = ((TextView) view.findViewById(R.id.patientitem_statue));
                        weizhong.setVisibility(VISIBLE);
                        weizhong.setText(mPatient.patientStatus);
                        if (mPatient.patientStatus.equals("病危"))
                            weizhong.setTextColor(getResources().getColor(R.color.nudoc_patient_plant_statue_wei, null));
                        else if (mPatient.patientStatus.equals("病重"))
                            weizhong.setTextColor(getResources().getColor(R.color.nudoc_patient_plant_statue_zhong, null));
                    }
                    return view;
                }
                --position;
                if (position < mPatient.items.size()) {
                    return getView1(mPatient.items.get(position));
                } else {
                    return getView2(mPatient.itemTemp.get(position - mPatient.items.size()));
                }
            }
        };
        mListView.setAdapter(mListAdapter);
    }

    MyListView mListView;
    BaseAdapter mListAdapter;
    C_Patient mPatient;

    public void setValue(C_Patient patient) {
        if (patient == null)
            return;
        mPatient = patient;
        if (mPatient.p_patient != null) {
            ((TextView) findViewById(R.id.menu_patient_bednum)).setText(mPatient.p_patient.getBedNO() + "");
            if (StringUtils.containsChinese(mPatient.p_patient.getBedNO()))
                ((TextView) findViewById(R.id.menu_patient_bednum)).setTextSize(10);
            ((TextView) findViewById(R.id.menu_patient_nam)).setText(mPatient.p_patient.getPatientName());
            ((TextView) findViewById(R.id.menu_patient_sexage)).setText(mPatient.p_patient.getGender() + " "
                    + mPatient.p_patient.getAge());
            LinearLayout icons = (LinearLayout) findViewById(R.id.menu_patient_icon);
            icons.removeAllViews();
            for (P_PatientEvent event :
                    setmIcons(mPatient.p_patient)) {
                IconTextView iconTextView = ((IconTextView) FindView(R.layout.nudoc_patient_disease_icon, icons));
                iconTextView.setText(event.getIcon());
                icons.addView(iconTextView);

            }
            String color = mPatient.p_patient.getLevelColor();
            if (color != null) {
                int col = 0;
                try {
                    col = Color.parseColor(color);
                    GradientDrawable gradientDrawable = new GradientDrawable();
                    gradientDrawable.setCornerRadii(new float[]{dtp(3), dtp(3), 0, 0, 0, 0, 0, 0});
                    gradientDrawable.setColor(col);
                    ((TextView) findViewById(R.id.menu_patient_bednum)).setBackground(gradientDrawable);
                } catch (Exception e) {
                }
            }
        }

        mListAdapter.notifyDataSetChanged();
        mListView.setListViewHeightBasedOnChildren();
    }

    //寻找控件
    private View FindView(int id, LinearLayout linearLayout) {
        LayoutInflater layoutInflater = LayoutInflater.from(this.getContext());
        return layoutInflater.inflate(id, linearLayout, false);
    }

    private View getView1(C_Patient.PlanPatientItem item) {
        View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item1, mListView, false);
        boolean isImportant = item.itemSub.getOwners().get(0).isImportantShow();
        String itemname = "";
        if (isImportant)
            itemname = item.itemSub.getOwners().get(0).getItemName() + "(" + item.itemSub.getPeriodName() + ")";
        else
            itemname = item.itemSub.getPeriodName();
        ((TextView) view.findViewById(R.id.item1_itemname)).setText(itemname);
//        ((TextView) view.findViewById(R.id.item1_itmcontent)).setText(item.contents[0]);
        ((TextView) view.findViewById(R.id.item1_itemname)).setTextColor(getResources().getColor(com.cheerslife.ui.R.color.libui_text002, null));

        TextView detail = view.findViewById(R.id.item1_itmcontent);
        StringBuffer descContent = new StringBuffer();
        if (item.itemRecordDetail != null) {
//            String detailContent = item.itemRecordDetail.getDetailContent();
//            detail.setText(detailContent);
//            mInflate.inflate(R.layout.nudoc_patient_lilstview_item3, )
            for (P_NurseItemRecordDetail itemRecordDetail : item.itemRecordDetail) {
                if (StringUtils.isNotBlank(itemRecordDetail.getDetailContent())) {
                    descContent.append(itemRecordDetail.getDetailContent().replace("\n", "") + "\n");
                }
            }
        }
        try {
            detail.setText(descContent.substring(0, descContent.length() - 1));
        } catch (Exception e) {
        }
        LinearLayout layout = view.findViewById(R.id.item1_itmcontent_linear);
//        View view1 = mInflate.inflate(R.layout.nudoc_patient_lilstview_item3, null, false);
//        layout.addView(view1, 1);
        if (item.itemExeRecord != null && item.itemExeRecord.size() > 0) {
            List<String> array = Lists.newArrayList();
            for (P_RemindData itemExeRecord : item.itemExeRecord) {
                if (itemExeRecord.getTimeRecord() != null)
                    if (DateUtils.isToday(itemExeRecord.getTimeRecord().getTime()))
                        array.add(TimeUtils.SDF_HOUR_MINITES.format(itemExeRecord.getTimeRecord()));
            }
            Object[] strings = array.toArray();
            if (strings != null && strings.length > 0) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(strings.length * 60, 50);
                LineCircleView circleTextView = new LineCircleView(getContext(), strings);
                params.setMargins(0, 10, 0, 10);
                params.gravity = Gravity.END;
                circleTextView.setLayoutParams(params);
                layout.addView(circleTextView, 0);
            }
        }


        return view;
    }

    private View getView2(C_Patient.PlanPatietTempItem item) {
        View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item2, mListView, false);
        String name = item.tempItem.getFrequencyName();
        ((TextView) view.findViewById(R.id.item2_itemname)).setText(name != null ? name : " ");

        if (item.tempItemCondition != null) {
            String eventStatus = item.tempItemCondition.getEventStatus();
            if (eventStatus != null) {
                String[] strings = eventStatus.split("|");
                TreeSet<String> set = Sets.newTreeSet();
                for (String status : strings) {
                    if (status != null) {
                        if (status.contains("入科") || status.contains("入院")) {
                            set.add("入");
                        } else if (status.contains("手术")) {
                            set.add("术");
                        } else if (status.contains("高温")) {
                            set.add("温");
                        } else {
                            set.add("医");
                        }
                    }
                }
                LinearLayout layout = view.findViewById(R.id.item2_linear);
                for (String key : set) {
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(25,
                            25);
                    params.setMargins(dtp(5), 0, dtp(10), 0);
                    CircleTextView circleTextView = new CircleTextView(getContext());
                    circleTextView.setTextSize(9);
                    circleTextView.setTextColor(Color.WHITE);
                    circleTextView.setText(key);
                    circleTextView.setGravity(Gravity.CENTER);
                    circleTextView.setBackgroundColor(Color.parseColor("#8A8D9E"));
                    layout.addView(circleTextView, params);
                }
            }
            LinearLayout layout = view.findViewById(R.id.item2_itmcontent_linear);
            if (item.itemExeRecord != null && item.itemExeRecord.size() > 0) {
                List<String> array = Lists.newArrayList();
                for (P_RemindData itemExeRecord : item.itemExeRecord) {
                    if (itemExeRecord.getTimeRecord() != null)
                        if (DateUtils.isToday(itemExeRecord.getTimeRecord().getTime()))
                            array.add(TimeUtils.SDF_HOUR_MINITES.format(itemExeRecord.getTimeRecord()));
                }
                Object[] strings = array.toArray();
                if (strings != null && strings.length > 0) {
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(strings.length * 60, 50);
                    LineCircleView circleTextView = new LineCircleView(getContext(), strings);
                    params.setMargins(0, 10, 0, 10);
                    params.gravity = Gravity.END;
                    circleTextView.setLayoutParams(params);
                    layout.addView(circleTextView, 0);
                }
            }
        }

        return view;
    }


    int dtp(int dp) {
        return DisplayUtils.dip2px(getContext(), dp);
    }


    class MyListView extends ListView {

        public MyListView(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            //测量的大小由一个32位的数字表示，前两位表示测量模式，后30位表示大小，这里需要右移两位才能拿到测量的大小
            int heightSpec = MeasureSpec.makeMeasureSpec(Integer.MAX_VALUE >> 2, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, heightSpec);
        }

        //解决自适应问题
        public void setListViewHeightBasedOnChildren() {
            ListAdapter listAdapter = this.getAdapter();
            if (listAdapter == null) {
                return;
            }

            int totalHeight = 0;
            for (int i = 0; i < listAdapter.getCount(); i++) { // listAdapter.getCount()返回数据项的数目
                View listItem = listAdapter.getView(i, null, this);
                listItem.measure(0, 0); // 计算子项View 的宽高
                totalHeight += listItem.getMeasuredHeight(); // 统计所有子项的总高度
            }
            ViewGroup.LayoutParams params = this.getLayoutParams();
            params.height = totalHeight
                    + (this.getDividerHeight() * (listAdapter.getCount() - 1));
            // listView.getDividerHeight()获取子项间分隔符占用的高度
            // params.height最后得到整个ListView完整显示需要的高度
            this.setLayoutParams(params);
        }
    }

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
}
