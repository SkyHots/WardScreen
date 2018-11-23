package com.cheerslife.tv.pro_nursedoc.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.cheerslife.lib_common.view.MenuCustomLinear;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.pojos.Patient;
import com.cheerslife.utils.api.DisplayUtils;

import org.w3c.dom.Text;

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
        gradientDrawable.setColor(getResources().getColor(com.cheerslife.ui.R.color.libui_105, null));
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
                if (mPatient == null || mPatient.items == null)
                    return 0;
                return mPatient.items.size();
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
                Patient.Item item = mPatient.items.get(position);
                if (position == 0) {
                    View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item1, mListView, false);
                    ((TextView) view.findViewById(R.id.item1_itemname)).setText(getResources().getString(R.string.nudoc_beddoctor) + " " + mPatient.doctor);
                    return view;
                }
                if (item.category == 0) {
                    return getView3(item);
                } else if (item.category == 1) {
                    return getView2(item);
                } else {
                    return getView1(item);
                }
            }

        };
        mListView.setAdapter(mListAdapter);
    }

    MyListView mListView;
    BaseAdapter mListAdapter;
    Patient mPatient;

    public void setValue(Patient patient) {
        if (patient == null)
            return;
        mPatient = patient;
        ((TextView) findViewById(R.id.menu_patient_bednum)).setText(patient.bed + "");
        ((TextView) findViewById(R.id.menu_patient_nam)).setText(patient.patientName);
        ((TextView) findViewById(R.id.menu_patient_sexage)).setText(patient.sex + " " + patient.age);

        mListAdapter.notifyDataSetChanged();
        mListView.setListViewHeightBasedOnChildren();
    }


    private View getView1(Patient.Item item) {
        View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item1, mListView, false);
        ((TextView) view.findViewById(R.id.item1_itemname)).setText(item.itemname);
        ((TextView) view.findViewById(R.id.item1_itmcontent)).setText(item.contents[0]);
        ((TextView) view.findViewById(R.id.item1_itemname)).setTextColor(getResources().getColor(com.cheerslife.ui.R.color.libui_text002));
        return view;
    }

    private View getView2(Patient.Item item) {
        View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item2, mListView, false);
        ((TextView) view.findViewById(R.id.item2_itemname)).setText(item.itemname);
        if (item.contents != null) {
            StringBuilder stringBuilder = new StringBuilder();
            for (String content : item.contents) {
                stringBuilder.append(content + " ");
            }
            ((TextView) view.findViewById(R.id.item2_content)).setText(stringBuilder);
        }

        return view;
    }

    private View getView3(Patient.Item item) {
        View view = mInflate.inflate(R.layout.nudoc_patient_lilstview_item3, mListView, false);
        ((TextView) view.findViewById(R.id.item3_itemname)).setText(item.itemname);
        return view;
    }


    float dtp(int dp) {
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


}
