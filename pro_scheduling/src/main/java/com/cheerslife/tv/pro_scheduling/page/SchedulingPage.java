package com.cheerslife.tv.pro_scheduling.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.support.annotation.NonNull;
import android.support.v7.widget.DividerItemDecoration;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.R2;
import com.cheerslife.lib_common.adapter.RealmRecyclerViewAdapter;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.schedule.P_WeekSchedule;
import com.cheerslife.tv.pro_scheduling.R;
import com.cheerslife.tv.pro_scheduling.SchedulePageKey;
import com.cheerslife.tv.pro_scheduling.pojos.DaySchedule;
import com.cheerslife.tv.pro_scheduling.viewmodel.ScheduleViewModel;
import com.cheerslife.ui.view.IconTextView;

import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;

import org.w3c.dom.Entity;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.wolfspider.autowraplinelayout.AutoWrapLineLayout;

public class SchedulingPage extends HeadPage {

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ScheduleViewModel scheduleViewModel = ViewModelProviders.of(getActivity()).get(ScheduleViewModel.class);
        if (scheduleViewModel != null) {
            scheduleViewModel.getDayLiveData(null).removeObservers(this);
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.sch_homepage;
    }

    int Day = 0;

    @Override
    protected void initWidget() {
        initDefaultwidget();
        TextView Date = (TextView) mRootView.findViewById(R.id.sch_DaySch_Date);
        TextView Week = (TextView) mRootView.findViewById(R.id.sch_DaySch_Week);
        Date.setText(TimeUtils.SDF_DATE.format(new Date()));

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历
        Week.setText(TimeUtils.getWeek(calendar));
        //前一天 
        LinearLayout LastDay = (LinearLayout) mRootView.findViewById(R.id.sch_DaySch_LastDay);
        LastDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance(); //得到日历
                calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历 
                int day = Day;
                if (v.getTag() == null) {
                    day--;
                    calendar.add(Calendar.DAY_OF_MONTH, day); //设置为前一天
                    Date time = calendar.getTime();
                    if (time == new Date()) {
                        Update(null);
                    } else {
                        Update(TimeUtils.SDF_DATE.format(time));
                    }
                    Date.setText(TimeUtils.SDF_DATE.format(time));
                    Week.setText(TimeUtils.getWeek(calendar));
                    v.setTag(day);

                } else {
                    //day=Integer.parseInt(v.getTag().toString());
                    day--;
                    calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历
                    calendar.add(Calendar.DAY_OF_MONTH, day); //设置为前一天
                    Date time = calendar.getTime();
                    Update(TimeUtils.SDF_DATE.format(time));
                    Date.setText(TimeUtils.SDF_DATE.format(time));
                    Week.setText(TimeUtils.getWeek(calendar));
                    v.setTag(day);
                }
                Day = day;
            }
        });
        //后一天 
        LinearLayout NextDay = (LinearLayout) mRootView.findViewById(R.id.sch_DaySch_NextDay);
        NextDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance(); //得到日历
                calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历 
                int day = Day;
                if (v.getTag() == null) {
                    day++;
                    calendar.add(Calendar.DAY_OF_MONTH, day); //设置为后一天
                    Date time = calendar.getTime();
                    if (time == new Date()) {
                        Update(null);
                    } else {
                        Update(TimeUtils.SDF_DATE.format(time));
                    }
                    Date.setText(TimeUtils.SDF_DATE.format(time));
                    Week.setText(TimeUtils.getWeek(calendar));
                    v.setTag(day);

                } else {
                    //day=Integer.parseInt(v.getTag().toString());
                    day++;
                    calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历
                    calendar.add(Calendar.DAY_OF_MONTH, day); //设置为后一天
                    Date time = calendar.getTime();
                    Update(TimeUtils.SDF_DATE.format(time));
                    Date.setText(TimeUtils.SDF_DATE.format(time));
                    Week.setText(TimeUtils.getWeek(calendar));
                    v.setTag(day);
                }
                Day = day;
            }
        });
        //今天 
        TextView NowDay = (TextView) mRootView.findViewById(R.id.sch_DaySch_NowDay);
        NowDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(new Date(TimeUtils.getNowTime()));
                NextDay.setTag(null);
                LastDay.setTag(null);
                Date.setText(TimeUtils.SDF_DATE.format(new Date()));
                Week.setText(TimeUtils.getWeek(calendar));
                Day = 0;
                Update(null);
            }
        });
        //一周排班
        TextView weeksch = (TextView) mRootView.findViewById(R.id.sch_DaySch_WeekSch);
        weeksch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FrameLayout frameLayout = (FrameLayout) mRootView.findViewById(R.id.sch_home_page);
                frameLayout.getChildAt(0).setVisibility(View.GONE);
                frameLayout.getChildAt(1).setVisibility(View.VISIBLE);
                UpdateWeek((short) 2);
            }
        });
        //每日排班
        TextView daysch = (TextView) mRootView.findViewById(R.id.sch_WeekSch_DaySch);
        daysch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FrameLayout frameLayout = (FrameLayout) mRootView.findViewById(R.id.sch_home_page);
                frameLayout.getChildAt(0).setVisibility(View.VISIBLE);
                frameLayout.getChildAt(1).setVisibility(View.GONE);
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(new Date(TimeUtils.getNowTime()));
                NextDay.setTag(null);
                LastDay.setTag(null);
                Date.setText(TimeUtils.SDF_DATE.format(new Date()));
                Week.setText(TimeUtils.getWeek(calendar));
                Day = 0;
                Update(null);
            }
        });
        LinearLayout LastWeek = (LinearLayout) mRootView.findViewById(R.id.sch_WeekSch_LastWeek);
        LastWeek.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UpdateWeek((short) 1);
            }
        });
        LinearLayout NextWeek = (LinearLayout) mRootView.findViewById(R.id.sch_WeekSch_NextWeek);
        NextWeek.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UpdateWeek((short) 3);
            }
        });
        TextView NowWeek = (TextView) mRootView.findViewById(R.id.sch_WeekSch_NowWeek);
        NowWeek.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UpdateWeek((short) 2);
            }
        });
        Update(null);
    }

    //周排班数据
    private void UpdateWeek(@NonNull short date) {
        ScheduleViewModel scheduleViewModel = ViewModelProviders.of(getActivity()).get(ScheduleViewModel.class);
        scheduleViewModel.getWeekLiveData(date).observe(this, weekscheduling -> {
            weekSchedule = weekscheduling;
            updateweeklayout();
        });
    }

    private void updateweeklayout() {
        if (weekSchedule != null) {
            LinearLayout sch_WeekSch_Group = (LinearLayout) mRootView.findViewById(R.id.sch_WeekSch_Group);
            //清除上次的数据
            if (sch_WeekSch_Group.getChildCount() > 0) {
                for (int i = sch_WeekSch_Group.getChildCount() - 1; i >= 0; i--) {
                    sch_WeekSch_Group.removeViewAt(i);
                }
            }
            for (P_WeekSchedule weekschedule : weekSchedule) {
                //周排班的时间范围
                TextView WeekDate = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Date);
                WeekDate.setText(TimeUtils.SDF_DATE.format(weekschedule.getStartDateTime()) + " - " + TimeUtils.SDF_DATE.format(weekschedule.getEndDateTime()));

                //大组
                LinearLayout weekgroup = (LinearLayout) FindView(R.layout.sch_scheding_week_groupname, null);
                //组名
                TextView groupname = (TextView) weekgroup.findViewById(R.id.sch_WeekSch_GroupName);
                groupname.setText(weekschedule.getGroupName());
                //清除之前的小组名
                LinearLayout childgroup = (LinearLayout) weekgroup.findViewById(R.id.sch_WeekSch_ChildGroup);
                if (childgroup.getChildCount() > 0) {
                    for (int i = childgroup.getChildCount() - 1; i >= 0; i--) {
                        childgroup.removeViewAt(i);
                    }
                }
                //排班信息
                GridLayout gridLayout = (GridLayout) weekgroup.findViewById(R.id.sch_WeekSch_Grid);
                //是否有小组
                if (weekschedule.getChildGroups().size() > 0) {
                    int rowcount = 0;
                    //添加小组
                    for (P_WeekSchedule child : weekschedule.getChildGroups()) {
                        TextView childgroupname = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, null);
                        childgroupname.setText(child.getGroupName());
                        childgroupname.setHeight(52 * child.getGroupMembersVMs().size());
                        //gridLayout.setRowCount(rowcount);
                        //添加护士及排班信息
                        UpdateNurseSchedlingData(child.getGroupMembersVMs(), gridLayout, rowcount, true);
                        rowcount += weekschedule.getChildGroups().size();
                        childgroup.addView(childgroupname);
                    }

                } else {
                    UpdateNurseSchedlingData(weekschedule.getGroupMembersVMs(), gridLayout, 0, false);
                }
                sch_WeekSch_Group.addView(weekgroup);
            }
        }
    }
    //添加护士及排班信息
    private void UpdateNurseSchedlingData(List<P_WeekSchedule.P_GroupMembersVMs> GroupMembersVMs, GridLayout gridLayout, @NonNull int rowcountstart, boolean ischild) {

        for (int i = 0; i < GroupMembersVMs.size(); i++) {
            //添加护士名
            GridLayout nurse = (GridLayout) FindView(R.layout.sch_scheding_week_nursehead, null);
            TextView nursename = (TextView) nurse.findViewById(R.id.sch_week_nurse_name);
            nursename.setText(GroupMembersVMs.get(i).getUserName());
            GridLayout.LayoutParams paramsname;
            GridLayout.Spec rowSpec;
            GridLayout.Spec columnSpecname;
            if (ischild) {
                if (rowcountstart > 0)
                    rowcountstart++;
                rowSpec = GridLayout.spec(rowcountstart++, 1.0f);
                columnSpecname = GridLayout.spec(0, 1.0f);
            } else {
                rowSpec = GridLayout.spec(i, 1.0f);
                columnSpecname = GridLayout.spec(0, 1.0f);
            }
            paramsname = new GridLayout.LayoutParams(rowSpec, columnSpecname);
            paramsname.height = getContext().getResources().getDimensionPixelSize(R.dimen.dimen_26_px);
            gridLayout.addView(nurse, paramsname);
//                            Glide.with(SchedulingPage.this).load(groupMembersVMs.get)
//                                    .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
//                                    .into(nurimg);
            //添加护士线级
            TextView nurseline = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, null);
            nurseline.setText(GroupMembersVMs.get(i).getLine());
            GridLayout.Spec columnSpecline = GridLayout.spec(1, 1.0f);
            GridLayout.LayoutParams paramsline = new GridLayout.LayoutParams(rowSpec, columnSpecline);
            gridLayout.addView(nurseline, paramsline);
            if (GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs() != null) {

                for (int j = 0; j < GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().size(); j++) {
                    GridLayout.Spec columnSpecSchedul = GridLayout.spec(j + 2, 1.0f);
                    GridLayout.LayoutParams schedulparams = new GridLayout.LayoutParams(rowSpec, columnSpecSchedul);
                    if (GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().size() > 1) {
                        //两条排班数据
                        LinearLayout schname = (LinearLayout) FindView(R.layout.sch_scheding_week_schedingname, null);
                        TextView name1 = (TextView) schname.findViewById(R.id.sch_WeekSch_Schedling_Name1);
                        TextView name2 = (TextView) schname.findViewById(R.id.sch_WeekSch_Schedling_Name2);
                        name1.setText(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().get(0).getContent());
                        name1.setTextColor(Color.parseColor(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().get(0).getColorValue()));
                        name2.setText(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().get(1).getContent());
                        name2.setTextColor(Color.parseColor(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().get(1).getColorValue()));
//                        for (P_WeekSchedule.P_SchedulingModels SchedulingModel : GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels()) {
//                            TextView Scheduling = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, null);
//                            Scheduling.setText(SchedulingModel.getContent());
//                            Scheduling.setTextColor(Color.parseColor(SchedulingModel.getColorValue()));
//                            schname.addView(Scheduling);
//                        }
                        gridLayout.addView(schname, schedulparams);
                    } else {
                        //只有一条排班数据
                        TextView Scheduling = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, null);
                        if (GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().size() > 0) {
                            Scheduling.setText(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().get(0).getContent());
                            Scheduling.setTextColor(Color.parseColor(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getP_SchedulingModels().get(0).getColorValue()));
                        } else {
                            Scheduling.setText(GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getLeaveType() + GroupMembersVMs.get(i).getP_SchedulingInfoRecordVMs().get(j).getLeaveNumbersOfDay());
                            Scheduling.setTextColor(Color.parseColor("#FF00FF"));
                        }
                        gridLayout.addView(Scheduling, schedulparams);
                    }

                }
            } else {
                for (int j = 0; j < 7; j++) {
                    GridLayout.Spec columnSpecSchedul = GridLayout.spec(j + 2, 1.0f);
                    GridLayout.LayoutParams schedulparams = new GridLayout.LayoutParams(rowSpec, columnSpecSchedul);
                    TextView Scheduling = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, null);
                    //nurseline.setText(GroupMembersVMs.get(i).getLine());
                    gridLayout.addView(Scheduling, schedulparams);
                }
            }

        }
    }

    //天排班数据
    private void Update(@NonNull String date) {
        ScheduleViewModel scheduleViewModel = ViewModelProviders.of(getActivity()).get(ScheduleViewModel.class);

        scheduleViewModel.getDayLiveData(date).observe(this, dayscheduling -> {
            daySchedules = dayscheduling;
            daySchedulesDayBanList.clear();
            daySchedulesDayBanList.addAll(new LinkedList<>(daySchedules.banCiTreeMap.values()));
            updatelayout();
        });
    }

    LinkedList<DaySchedule.BanCi> daySchedulesDayBanList = Lists.newLinkedList();

    DaySchedule daySchedules;
    List<P_WeekSchedule> weekSchedule;

    RecycleItemAdapter recycleItemAdapter;

    private void updatelayout() {
//        白班
        if (daySchedules != null) {
            RecyclerView recyclerView = (RecyclerView) mRootView.findViewById(R.id.sch_baiban_recycler);

            if (recycleItemAdapter == null || recyclerView.getAdapter() == null) {
                StaggeredGridLayoutManager recyclerViewLayoutManager =
                        new StaggeredGridLayoutManager(4, StaggeredGridLayoutManager.VERTICAL);
                recyclerViewLayoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);
                recyclerView.setLayoutManager(recyclerViewLayoutManager);
                recycleItemAdapter = new RecycleItemAdapter();
                recyclerView.setAdapter(recycleItemAdapter);
            } else {
                recycleItemAdapter.notifyDataSetChanged();
            }

//        夜班-小夜
            AutoWrapLineLayout smallBan = (AutoWrapLineLayout) mRootView.findViewById(R.id.sch_yeban_small);
            if (smallBan.getChildCount() > 0) {
                for (int i = smallBan.getChildCount() - 1; i >= 0; i--) {
                    smallBan.removeViewAt(i);
                }
            }
            for (P_Nurse nurse : daySchedules.smallBanCi.nurses) {
                View view = FindView(R.layout.sch_group_nurse_info, null);
                RoundImageView nruseimage = (RoundImageView) view.findViewById(R.id.sch_group_nurse_image);
                Glide.with(SchedulingPage.this).load(nurse.getThumbnail())
                        .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nruseimage);
                //是否是护士长
                if (nurse.getPosition() != null) {
                    IconTextView nurseposion = (IconTextView) view.findViewById(R.id.sch_group_nurse_head);
                    nurseposion.setVisibility(nurse.getPosition().equals("护士长") ? View.VISIBLE : View.GONE);
                }
                //护士名
                TextView nursename = (TextView) view.findViewById(R.id.sch_group_nurse_name);
                nursename.setText(nurse.getName());

                //是否是实习
                if (nurse.getPost() != null) {
                    TextView post = (TextView) view.findViewById(R.id.sch_group_nurse_statue);
                    post.setVisibility(nurse.getPost().contains("实习") ? View.VISIBLE : View.GONE);
                }
                smallBan.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                smallBan.addView(view);
            }

            //床号
            AutoWrapLineLayout smallbed = (AutoWrapLineLayout) mRootView.findViewById(R.id.sch_yeban_small_bed);
            if (smallbed.getChildCount() > 0) {
                for (int i = smallbed.getChildCount() - 1; i >= 0; i--) {
                    smallbed.removeViewAt(i);
                }
            }
            for (P_Bed bed : daySchedules.smallBanCi.beds) {
                View view = FindView(R.layout.sch_group_nurse_bed, null);
                TextView bedno = (TextView) view.findViewById(R.id.sch_group_bed_no);
                bedno.setText(bed.getBedNo());
                String color = bed.getPatientLevelColor();
                if (color == null)
                    bedno.setBackground(GetBackgroundDrwwable());
                else
                    bedno.setBackground(GetBackgroundDrwwable(color));
                view.setVisibility(View.VISIBLE);
                smallbed.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                smallbed.addView(view);
            }
            IconTextView smalltitle = mRootView.findViewById(R.id.sch_yeban_small_title_icon);

            smalltitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    LinearLayout rulesmall = (LinearLayout) mRootView.findViewById(R.id.sch_yeban_small_rule);
                    IconTextView view = (IconTextView) v;
                    if (view.getTag().equals("false")) {
                        rulesmall.setVisibility(View.VISIBLE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Down_Icon));
                        view.setTag("true");
                    } else {
                        rulesmall.setVisibility(View.GONE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Up_Icon));
                        view.setTag("false");
                    }
                }
            });
//        夜班-大夜
            AutoWrapLineLayout bigBan = (AutoWrapLineLayout) mRootView.findViewById(R.id.sch_yeban_big);
            if (bigBan.getChildCount() > 0) {
                for (int i = bigBan.getChildCount() - 1; i >= 0; i--) {
                    bigBan.removeViewAt(i);
                }
            }
            for (P_Nurse nurse : daySchedules.bigBanCi.nurses) {
                View view = FindView(R.layout.sch_group_nurse_info, null);
                RoundImageView nruseimage = (RoundImageView) view.findViewById(R.id.sch_group_nurse_image);
                Glide.with(SchedulingPage.this).load(nurse.getThumbnail())
                        .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nruseimage);
                //是否是护士长
                if (nurse.getPosition() != null) {
                    IconTextView nurseposion = (IconTextView) view.findViewById(R.id.sch_group_nurse_head);
                    nurseposion.setVisibility(nurse.getPosition().equals("护士长") ? View.VISIBLE : View.GONE);
                }
                //护士名
                TextView nursename = (TextView) view.findViewById(R.id.sch_group_nurse_name);
                nursename.setText(nurse.getName());

                //是否是实习
                if (nurse.getPost() != null) {
                    TextView post = (TextView) view.findViewById(R.id.sch_group_nurse_statue);
                    post.setVisibility(nurse.getPost().contains("实习") ? View.VISIBLE : View.GONE);
                }
                bigBan.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                bigBan.addView(view);
            }

            //床号
            AutoWrapLineLayout bigbed = (AutoWrapLineLayout) mRootView.findViewById(R.id.sch_yeban_small_bed);
            if (bigbed.getChildCount() > 0) {
                for (int i = bigbed.getChildCount() - 1; i >= 0; i--) {
                    bigbed.removeViewAt(i);
                }
            }

            for (P_Bed bed : daySchedules.bigBanCi.beds) {
                View view = FindView(R.layout.sch_group_nurse_bed, null);
                TextView bedno = (TextView) view.findViewById(R.id.sch_group_bed_no);
                bedno.setText(bed.getBedNo());
                String color = bed.getPatientLevelColor();
                if (color == null)
                    bedno.setBackground(GetBackgroundDrwwable());
                else
                    bedno.setBackground(GetBackgroundDrwwable(color));
                view.setVisibility(View.VISIBLE);
                smallbed.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                smallbed.addView(view);
            }
            IconTextView bigtitle = mRootView.findViewById(R.id.sch_yeban_big_title_icon);
            bigtitle.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Up_Icon));
            bigtitle.setTag("false");
            bigtitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    IconTextView view = (IconTextView) v;
                    LinearLayout rule = (LinearLayout) mRootView.findViewById(R.id.sch_yeban_big_rule);
                    if (view.getTag().equals("false")) {
                        rule.setVisibility(View.VISIBLE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Down_Icon));
                        view.setTag("true");
                    } else {
                        rule.setVisibility(View.GONE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Up_Icon));
                        view.setTag("false");
                    }
                }
            });
        }

    }

    //寻找控件
    private View FindView(int id, @NonNull ViewGroup viewGroup) {
        LayoutInflater layoutInflater = LayoutInflater.from(this.getContext());
        if (viewGroup == null) {
            return layoutInflater.inflate(id, null, false);
        } else {
            return layoutInflater.inflate(id, null);
        }
    }

    //护士分组的数据适配器
    class RecycleItemAdapter extends RecyclerView.Adapter {
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView sch_group_title;
            IconTextView sch_group_title_icon;
            LinearLayout sch_group_bed_rule;
            AutoWrapLineLayout sch_group_nurse, sch_group_bed;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                sch_group_title = itemView.findViewById(R.id.sch_group_title);
                sch_group_title_icon = itemView.findViewById(R.id.sch_group_title_icon);
                sch_group_bed_rule = itemView.findViewById(R.id.sch_group_bed_rule);
                sch_group_nurse = itemView.findViewById(R.id.sch_group_nurse);
                sch_group_bed = itemView.findViewById(R.id.sch_group_bed);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.sch_nurse_scheding_group, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            //daySchedulesDayBanList.get(i);
            viewHolder.setIsRecyclable(false);
            ViewHolder holder = (ViewHolder) viewHolder;
            DaySchedule.BanCi daySchedule = daySchedulesDayBanList.get(i);

//          班次名
            holder.sch_group_title.setText(daySchedule.schedulingInfo.getScheName());
            //清除数据 
            if (holder.sch_group_nurse != null && holder.sch_group_nurse.getChildCount() > 0) {
                for (int j = holder.sch_group_nurse.getChildCount() - 1; j >= 0; j--) {
                    holder.sch_group_nurse.removeViewAt(j);
                }
            }
//          添加护士集合
            for (P_Nurse nurse : daySchedule.nurses) {
                View view = FindView(R.layout.sch_group_nurse_info, null);
                RoundImageView nruseimage = (RoundImageView) view.findViewById(R.id.sch_group_nurse_image);
                Glide.with(SchedulingPage.this).load(nurse.getThumbnail())
                        .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nruseimage);
                //是否是护士长
                if (nurse.getPosition() != null) {
                    IconTextView nurseposion = (IconTextView) view.findViewById(R.id.sch_group_nurse_head);
                    nurseposion.setVisibility(nurse.getPosition().equals("护士长") ? View.VISIBLE : View.GONE);
                }
                //护士名
                TextView nursename = (TextView) view.findViewById(R.id.sch_group_nurse_name);
                nursename.setText(nurse.getName());

                //是否是实习
                if (nurse.getPost() != null) {
                    TextView post = (TextView) view.findViewById(R.id.sch_group_nurse_statue);
                    post.setVisibility(nurse.getPost().contains("实习") ? View.VISIBLE : View.GONE);
                }
                holder.sch_group_nurse.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                holder.sch_group_nurse.addView(view);
            }
            //清除床号
            if (holder.sch_group_bed.getChildCount() > 0) {
                for (int j = holder.sch_group_bed.getChildCount() - 1; j >= 0; j--) {
                    holder.sch_group_bed.removeViewAt(j);
                }
            }
            for (P_Bed bed : daySchedule.beds) {
                View view = FindView(R.layout.sch_group_nurse_bed, null);
                TextView bedno = (TextView) view.findViewById(R.id.sch_group_bed_no);
                bedno.setText(bed.getBedNo());
                String color = bed.getPatientLevelColor();
                if (color == null)
                    bedno.setBackground(GetBackgroundDrwwable());
                else
                    bedno.setBackground(GetBackgroundDrwwable(color));
                view.setVisibility(View.VISIBLE);
                holder.sch_group_bed.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                holder.sch_group_bed.addView(view);
            }
            //默认不显示床号
            holder.sch_group_title_icon.setText(R.string.sch_DaySch_Nurse_Group_Up_Icon);
            holder.sch_group_bed_rule.setVisibility(View.GONE);
            holder.sch_group_title_icon.setTag("false");
            //是否显示床号
            holder.sch_group_title_icon.setOnClickListener(new View.OnClickListener() {
                //显示或隐藏床号
                @Override
                public void onClick(View v) {
                    IconTextView view = (IconTextView) v;
                    if (view.getTag().equals("true")) {
                        holder.sch_group_bed_rule.setVisibility(View.GONE);
                        view.setTag("false");
                        view.setText(R.string.sch_DaySch_Nurse_Group_Up_Icon);
                    } else {
                        holder.sch_group_bed_rule.setVisibility(View.VISIBLE);
                        view.setTag("true");
                        view.setText(R.string.sch_DaySch_Nurse_Group_Down_Icon);
                    }
                }
            });
            return;
        }

        @Override
        public int getItemCount() {
            return daySchedulesDayBanList.size();
        }


    }

    //生成床号的背景色和圆角
    private GradientDrawable GetBackgroundDrwwable() {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(new float[]{5, 5, 5, 5, 5, 5, 5, 5});
        gradientDrawable.setColor(getResources().getColor(R.color.libui_102));
        return gradientDrawable;
    }

    private GradientDrawable GetBackgroundDrwwable(String color) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(new float[]{5, 5, 5, 5, 5, 5, 5, 5});
        gradientDrawable.setColor(Color.parseColor(color));
        return gradientDrawable;
    }
}