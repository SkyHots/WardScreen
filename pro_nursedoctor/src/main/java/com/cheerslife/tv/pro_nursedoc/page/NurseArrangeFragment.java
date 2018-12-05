package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.Context;
import android.database.DataSetObserver;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.GridLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.TableLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.tv.pro_nursedoc.NuDocPageKey;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.pojos.ArrangePlan;
import com.cheerslife.tv.pro_nursedoc.viewmodel.NuDocViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Author:rent
 * date:2018/11/23
 * des:
 */
public class NurseArrangeFragment extends BaseFragment {
    Unbinder mBinder;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mBinder != null)
            mBinder.unbind();
    }

    @Override
    protected void initWidget() {
//        Bundle bundle = getArguments();
//        String docid = bundle.getString("nurseID");
        mBinder = ButterKnife.bind(this, mRootView);
        initViewModel();
    }

    int UUID;

    protected void initViewModel() {
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.getThreeMonthPlan(UUID, new Callback<List<P_ThreePlanSchedule>>() {
            @Override
            public void onSuccess(List<P_ThreePlanSchedule> p_threePlanSchedules) {
                arrangePlans = ArrangePlan.setPatientPlan(p_threePlanSchedules);
                updateRecycle();
            }

            @Override
            public void onFailure(Throwable t) {
                arrangePlans = Lists.newArrayList();
                updateRecycle();
            }
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.nudoc_arrange_fragment;
    }


    @BindView(R2.id.arrange_fragment_statistical)
    TextView arrange_fragment_statistical;
    @BindView(R2.id.arrange_fragment_recycleview)
    GridView arrange_fragment_recycleview;

    /****排版数据***/
    @NonNull
    private List<ArrangePlan> arrangePlans = Lists.newArrayList();
    //    List<ArrangePlan.DayPlan> dayPlans = Lists.newArrayList();
    LinkedHashMap<Integer, ArrangePlan.DayPlan> dayMap = Maps.newLinkedHashMap();
    int size = 0;
    LinkedHashSet<Integer> month_pos = Sets.newLinkedHashSet();

    private void updateRecycle() {
        dayMap.clear();
        if (arrangePlans.isEmpty())
            return;
        int row = 0;
        for (int i = 0; i < arrangePlans.size(); i++) {
            int start = 0;
            int j = 0;
            for (ArrangePlan.DayPlan day : arrangePlans.get(i).dayPlans) {
                if (start == 0) {
                    if (i == 0) {
                        int week = TimeUtils.getWeekFronDay(day.schedule.getAppDate());
                        start = 7 + week - 1 - 1;
                    } else {
                        int totalRow = 0;
                        for (int index = 0; index < i; index++)
                            totalRow += getRowByMonth(arrangePlans.get(index));
                        start = 7 + TimeUtils.getWeekFronDay(day.schedule.getAppDate()) + totalRow * 7 - 1 - 1;
                        row = totalRow;
                    }
                }

                int current = ++j + start;
                if (j == 1) {
                    month_pos.add(current - 7);
                    dayMap.put(current - 7, new ArrangePlan().new DayPlan(day.month));
                }
                day.pos = current;
                dayMap.put(current, day);
            }
        }
        row += getRowByMonth(arrangePlans.get(arrangePlans.size() - 1));
        size = row * 7;
        arrange_fragment_recycleview.setNumColumns(7);
        if (adapter == null || arrange_fragment_recycleview.getAdapter() == null) {
            arrange_fragment_recycleview.setAdapter(adapter);
        } else
            adapter.notifyDataSetChanged();

//        for (ArrangePlan plans : arrangePlans) {
//            for (ArrangePlan.DayPlan day : plans.dayPlans) {
//                setDayValue(day);
//            }
//        }
    }

    BaseAdapter adapter = new BaseAdapter() {

        @Override
        public int getCount() {
            return size;
        }

        @Override
        public Object getItem(int position) {
            return dayMap.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ArrangePlan.DayPlan dayPlan = dayMap.get(position);
            if (month_pos.contains(position)) {
                GridView.LayoutParams params = new GridView.LayoutParams(GridView.LayoutParams.MATCH_PARENT,
                        GridView.LayoutParams.WRAP_CONTENT);
                TextView textView = new TextView(getContext());
                textView.setGravity(Gravity.CENTER_HORIZONTAL);
                textView.setLayoutParams(params);
                textView.setText(dayPlan.month + "月");
                textView.setTextSize(13);
                textView.setTextColor(Color.parseColor("#333333"));
                textView.setPadding(0, dtp(20), 0, 0);
                return textView;
            } else {
                LinearLayout linearLayout = (LinearLayout) mInflater.inflate(R.layout.nudoc_arrange_item, parent, false);
                if (dayPlan == null) {
                    linearLayout.getChildAt(0).setVisibility(View.INVISIBLE);
                    return linearLayout;
                } else {
                    setDayValue(dayPlan, linearLayout, position);
                }
                return linearLayout;
            }
        }
    };


    private void setDayValue(ArrangePlan.DayPlan day, LinearLayout linearLayout, int pos) {
        TextView dayText = (TextView) linearLayout.getChildAt(1);
        dayText.setText(String.valueOf(day.day));
        TextView arrange = (TextView) linearLayout.getChildAt(2);
        StringBuilder strBuilder = new StringBuilder();
        String[] colors = new String[2];
        StringBuffer stringBuffer = new StringBuffer();
        short end = 0;
        int i = 0;
        for (String key : day.plans.keySet()) {
            colors[i] = day.plans.get(key);
            i++;
            stringBuffer.append(" " + key + " ");
            if (end == 0)
                end = (short) stringBuffer.length();
        }
        SpannableString spannableString = new SpannableString(stringBuffer.toString());
        spannableString.setSpan(new ForegroundColorSpan(Color.parseColor(colors[0])),
                0, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        if (StringUtils.isNotBlank(colors[1]))
            spannableString.setSpan(new ForegroundColorSpan(Color.parseColor(colors[1])),
                    end, stringBuffer.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        arrange.setText(spannableString);
        View line = linearLayout.getChildAt(0);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) line.getLayoutParams();
        if (pos % 7 == 0 || day.day == 1) {
            params.setMargins(dtp(20), 0, 0, 0);
        }
        if (pos % 7 == 6) {
            params.setMargins(0, 0, dtp(20), 0);
        }
    }

    private int getRowByMonth(ArrangePlan plan) {
        int total = plan.dayPlans.size();
        int week = TimeUtils.getWeekFronDay(plan.dayPlans.get(0).schedule.getAppDate());
        int offset = total - 7 + week - 1;
        int row = (offset - 1) / 7 + 1 + 1 + 1;
        return row;
    }

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(getContext(), dpValue);
    }
}
