package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.Context;
import android.content.res.Resources;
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
import android.text.style.RelativeSizeSpan;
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
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.plat.Plat;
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
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import retrofit2.Call;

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
        for (Call<RCRespone.NursePlanThreeSchedule> call : calls) {
            if (call != null && !call.isCanceled() && call.isExecuted())
                call.cancel();
        }
    }

    @Override
    protected void initWidget() {
//        Bundle bundle = getArguments();
//        String docid = bundle.getString("nurseID");
        mBinder = ButterKnife.bind(this, mRootView);
        initViewModel();
    }

    int UUID;
    List<Call<RCRespone.NursePlanThreeSchedule>> calls = Lists.newArrayList();

    protected void initViewModel() {
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        Call<RCRespone.NursePlanThreeSchedule> call = viewModel.getThreeMonthPlan(UUID, new Callback<List<P_ThreePlanSchedule>>() {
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
        calls.add(call);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        Call<RCRespone.NursePlanThreeSchedule> call = viewModel.getThreeMonthPlan(UUID, new Callback<List<P_ThreePlanSchedule>>() {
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
        calls.add(call);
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

//        arrange_fragment_statistical
        ArrangePlan plan = null;
        String month = TimeUtils.SDF_MM.format(TimeUtils.getNowTime());
        for (ArrangePlan p : arrangePlans) {
            if (Integer.parseInt(p.month) == Integer.parseInt(month)) {
                plan = p;
                break;
            }
        }
//        ArrangePlan plan  = arrangePlans.get(arrangePlans.size() - 1);

        List<ArrangePlan.DayPlan> dayPlans = null;
        if (plan != null)
            dayPlans = plan.dayPlans;
        if (dayPlans == null)
            arrange_fragment_statistical.setText(month+ "月");
        else {
            TreeMap<String, Double> treeMap = Maps.newTreeMap();
            for (ArrangePlan.DayPlan dayPlan : dayPlans) {
                Set<String> keySet = dayPlan.plans.keySet();
                for (String string : keySet) {
                    if (!treeMap.containsKey(string))
                        treeMap.put(string, (double) 0);
                    double value = treeMap.get(string);
                    treeMap.put(string, keySet.size() > 1 ? 0.5 + value : 1 + value);
                }
            }
            StringBuilder stringBuilder = new StringBuilder();
            int start1 = stringBuilder.append(plan.month + "月  ").length();
            int[] item = new int[treeMap.keySet().size() * 2];
            int j = 0;
            for (Map.Entry<String, Double> entry : treeMap.entrySet()) {
                item[j] = stringBuilder.append(entry.getKey() + ": ").length();
                item[j + 1] = stringBuilder.append(entry.getValue()).length();
                stringBuilder.append("天       ");
                j = j + 2;
            }
            Resources resources = getResources();
            SpannableString spannableString = new SpannableString(stringBuilder.toString());
            spannableString.setSpan(new RelativeSizeSpan(1.4f), 0, start1, SpannableString.SPAN_INCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new ForegroundColorSpan(resources.getColor(R.color.libui_text003, null)),
                    0, start1, SpannableString.SPAN_INCLUSIVE_EXCLUSIVE);
            for (int i = 0; i < item.length; i = i + 2) {
                spannableString.setSpan(new RelativeSizeSpan(1.5f), item[i], item[i + 1], SpannableString.SPAN_INCLUSIVE_EXCLUSIVE);
                spannableString.setSpan(new ForegroundColorSpan(resources.getColor(R.color.libui_102, null)),
                        item[i], item[i + 1], SpannableString.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            arrange_fragment_statistical.setText(spannableString);
        }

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
        int month = Integer.parseInt(TimeUtils.SDF_MM.format(TimeUtils.getNowTime()));
        int dayTime = Integer.parseInt(TimeUtils.SDF_dd.format(TimeUtils.getNowTime()));
        if (month == day.month && dayTime == day.day) {
            dayText.setTextColor(getResources().getColor(R.color.libui_White, null));
            dayText.setBackground(getResources().getDrawable(R.drawable.nudoc_shape_circle_red, null));
        }
        dayText.setText(String.valueOf(day.day));
        if (StringUtils.isNotBlank(day.schedule.getScheduling())) {
            TextView arrange = (TextView) linearLayout.getChildAt(2);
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
        }

        View line = linearLayout.getChildAt(0);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) line.getLayoutParams();
        if (pos % 7 == 0 || day.day == 1) {
            params.setMargins(dtp(18), 0, 0, 0);
        }
        if (pos % 7 == 6) {
            params.setMargins(0, 0, dtp(18), 0);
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
