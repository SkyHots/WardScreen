package com.cheerslife.tv.pro_scheduling.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Environment;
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
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.R2;
import com.cheerslife.lib_common.adapter.RealmRecyclerViewAdapter;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.cheerslife.plat.pojos.own.schedule.P_SchedulingInfo;
import com.cheerslife.plat.pojos.own.schedule.P_WeekSchedule;
import com.cheerslife.tv.pro_scheduling.R;
import com.cheerslife.tv.pro_scheduling.SchedulePageKey;
import com.cheerslife.tv.pro_scheduling.pojos.DaySchedule;
import com.cheerslife.tv.pro_scheduling.viewmodel.ScheduleViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;

import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.w3c.dom.Entity;
import org.w3c.dom.Text;

import java.io.File;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import cn.wolfspider.autowraplinelayout.AutoWrapLineLayout;
import io.realm.RealmObject;
import io.realm.RealmResults;

public class SchedulingPage extends HeadPage {
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.HttpRefreshEvent event) {
        if (mSignal == 1) {
            Update(null);
        } else if (mSignal == 2) {
            UpdateWeek((short) 2, null, null);
        }
    }

    int mSignal = 0;

    @Override
    protected int getLayoutId() {
        return R.layout.sch_homepage;
    }

    int Day = 0;
    int Weeknum = 0;
    ScheduleViewModel scheduleViewModel;
    private static DateFormat formatter = new SimpleDateFormat(
            "yyyy-MM-dd-HH-mm-ss", Locale.getDefault());

    @Override
    protected void initWidget() {
        if (true) {
            mRootView.findViewById(R.id.sch_baiban).setOnClickListener(v -> {
                if (ButtonUtils.isButtonClickTimes(v, (short) 10, 5 * 1000)) {
                    HttpRestCloudService.findSchedilingInfoRecordByDateOfficed(new RCRequest(Plat.OFFICEID), ScheduleViewModel.daate_, new Callback<List<P_SchedulingInfo>>() {
                        @Override
                        public void onSuccess(List<P_SchedulingInfo> p_schedulingInfos) {
                            Map<String, List<P_SchedulingInfo>> map = new HashMap<>();
                            map.put("List<P_SchedulingInfo>", p_schedulingInfos);
                            final String PATH = Environment.getExternalStorageDirectory()
                                    .getPath().concat(File.separator).concat("_data")
                                    .concat(File.separator);
                            String time = formatter.format(new Date());
                            String fileName = "data-" + time + ".txt";
                            FileUtils.writeFile(PATH + fileName,JsonUtils.mapToJson(map)+"/n",true);

                            RealmResults scheduleType = Plat.getRealm().where(P_ScheduleType.class)
                                    .equalTo("isNew", true)
                                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAll();
                            Map<String, List<P_ScheduleType>> map1 = new HashMap<>();
                            map1.put("List<P_ScheduleType>",  Plat.getRealm().copyFromRealm(scheduleType));
                            FileUtils.writeFile(PATH + fileName,JsonUtils.mapToJson(map1)+"/n",true);


                            RealmResults p_nurse= Plat.getRealm().where(P_Nurse.class)
                                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAll();

                            Map<String, List<P_ScheduleType>> map2 = new HashMap<>();
                            map2.put("List<p_nurse>", Plat.getRealm().copyFromRealm(p_nurse));
                            FileUtils.writeFile(PATH + fileName,JsonUtils.mapToJson(map2)+"/n",true);
                            ToastUtils.showShort("已生成数据文件 "+PATH + fileName);
                        }

                        @Override
                        public void onFailure(Throwable t) {
                        }

                    });
                }
            });
        }
        initDefaultwidget();
        scheduleViewModel = ViewModelProviders.of(getActivity()).get(ScheduleViewModel.class);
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
                if (!ButtonUtils.isButtonLock(2000)) {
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

            }
        });
        //后一天 
        LinearLayout NextDay = (LinearLayout) mRootView.findViewById(R.id.sch_DaySch_NextDay);
        NextDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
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

            }
        });
        //今天 
        TextView NowDay = (TextView) mRootView.findViewById(R.id.sch_DaySch_NowDay);
        NowDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(new Date(TimeUtils.getNowTime()));
                    Update(null);
                    NextDay.setTag(null);
                    LastDay.setTag(null);
                    Date.setText(TimeUtils.SDF_DATE.format(new Date()));
                    Week.setText(TimeUtils.getWeek(calendar));
                    Day = 0;
                }

            }
        });
        //一周排班
        TextView weeksch = (TextView) mRootView.findViewById(R.id.sch_DaySch_WeekSch);
        weeksch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
                    FrameLayout frameLayout = (FrameLayout) mRootView.findViewById(R.id.sch_home_page);
                    frameLayout.getChildAt(0).setVisibility(View.GONE);
                    frameLayout.getChildAt(1).setVisibility(View.VISIBLE);
                    Weeknum = 0;
                    Calendar calendar = Calendar.getInstance(); //得到日历
                    calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历
                    Date time = calendar.getTime();
                    String weektime = getTimeInterval(time);
                    String array[] = weektime.split(",");
                    String start_time = array[0];//本周第一天
                    String end_time = array[1];
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        SetWeekTitleMouth(sdf.parse(start_time), sdf.parse(end_time));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    TextView WeekDate = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Date);
                    WeekDate.setText(start_time + " - " + end_time);
                    UpdateWeek((short) 2, null, null);
                }

            }
        });
        //每日排班
        TextView daysch = (TextView) mRootView.findViewById(R.id.sch_WeekSch_DaySch);
        daysch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
                    FrameLayout frameLayout = (FrameLayout) mRootView.findViewById(R.id.sch_home_page);
                    frameLayout.getChildAt(0).setVisibility(View.VISIBLE);
                    frameLayout.getChildAt(1).setVisibility(View.GONE);
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(new Date(TimeUtils.getNowTime()));
                    Update(null);
                    NextDay.setTag(null);
                    LastDay.setTag(null);
                    Date.setText(TimeUtils.SDF_DATE.format(new Date()));
                    Week.setText(TimeUtils.getWeek(calendar));
                    Day = 0;
                }
            }
        });
        //上一周
        LinearLayout LastWeek = (LinearLayout) mRootView.findViewById(R.id.sch_WeekSch_LastWeek);
        LastWeek.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
                    Weeknum -= 7;
                    Calendar calendar = Calendar.getInstance(); //得到日历
                    calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历
                    calendar.add(Calendar.DAY_OF_MONTH, Weeknum);
                    Date time = calendar.getTime();
                    String weektime = getTimeInterval(time);
                    String array[] = weektime.split(",");
                    String start_time = array[0];//本周第一天
                    String end_time = array[1];  //本周最后一天//周排班的时间范围
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        SetWeekTitleMouth(sdf.parse(start_time), sdf.parse(end_time));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    TextView WeekDate = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Date);
                    WeekDate.setText(start_time + " - " + end_time);
                    UpdateWeek((short) 1, start_time, end_time);
                }
            }
        });
        //下一周
        LinearLayout NextWeek = (LinearLayout) mRootView.findViewById(R.id.sch_WeekSch_NextWeek);
        NextWeek.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
                    Calendar calendar = Calendar.getInstance(); //得到日历
                    calendar.setTime(new Date(TimeUtils.getNowTime()));//把当前时间赋给日历
                    Weeknum = 7;
                    calendar.add(Calendar.DAY_OF_MONTH, Weeknum);
                    Date time = calendar.getTime();
                    String weektime = getTimeInterval(time);
                    String array[] = weektime.split(",");
                    String start_time = array[0];//本周第一天
                    String end_time = array[1];  //本周最后一天
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        SetWeekTitleMouth(sdf.parse(start_time), sdf.parse(end_time));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    //周排班的时间范围
                    TextView WeekDate = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Date);
                    WeekDate.setText(start_time + " - " + end_time);
                    UpdateWeek((short) 3, null, null);
                }
            }
        });
        //本周
        TextView NowWeek = (TextView) mRootView.findViewById(R.id.sch_WeekSch_NowWeek);
        NowWeek.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ButtonUtils.isButtonLock(2000)) {
                    Weeknum = 0;
                    String weektime = getTimeInterval(new Date());
                    String array[] = weektime.split(",");
                    String start_time = array[0];//本周第一天
                    String end_time = array[1];  //本周最后一天
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    try {
                        SetWeekTitleMouth(sdf.parse(start_time), sdf.parse(end_time));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    TextView WeekDate = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Date);
                    WeekDate.setText(start_time + " - " + end_time);
                    UpdateWeek((short) 2, null, null);
                }
            }
        });
        Update(null);
    }

    private void SetWeekTitleMouth(Date dBegin, Date dEnd) {
        List<Date> mouths = findDates(dBegin, dEnd);
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        TextView Monday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Monday);
        Monday.setText(sdf.format(mouths.get(0)));
        TextView Tuesday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Tuesday);
        Tuesday.setText(sdf.format(mouths.get(1)));
        TextView Wednesday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Wednesday);
        Wednesday.setText(sdf.format(mouths.get(2)));
        TextView Thursday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Thursday);
        Thursday.setText(sdf.format(mouths.get(3)));
        TextView Friday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Friday);
        Friday.setText(sdf.format(mouths.get(4)));
        TextView Saturday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Saturday);
        Saturday.setText(sdf.format(mouths.get(5)));
        TextView Sunday = (TextView) mRootView.findViewById(R.id.sch_WeekSch_Mouth_Sunday);
        Sunday.setText(sdf.format(mouths.get(6)));
    }
    //根据周一和周末获取一周的日期
    public static List<Date> findDates(Date dBegin, Date dEnd) {
        List lDate = new ArrayList();
        lDate.add(dBegin);
        Calendar calBegin = Calendar.getInstance();
        // 使用给定的 Date 设置此 Calendar 的时间
        calBegin.setTime(dBegin);
        Calendar calEnd = Calendar.getInstance();
        // 使用给定的 Date 设置此 Calendar 的时间
        calEnd.setTime(dEnd);
        // 测试此日期是否在指定日期之后
        while (dEnd.after(calBegin.getTime())) {
            // 根据日历的规则，为给定的日历字段添加或减去指定的时间量
            calBegin.add(Calendar.DAY_OF_MONTH, 1);
            lDate.add(calBegin.getTime());
        }
        return lDate;
    }
    //根据指定的日期故去周一和周末
    public String getTimeInterval(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        // 判断要计算的日期是否是周日，如果是则减一天计算周六的，否则会出问题，计算到下一周去了
        int dayWeek = cal.get(Calendar.DAY_OF_WEEK);// 获得当前日期是一个星期的第几天
        if (1 == dayWeek) {
            cal.add(Calendar.DAY_OF_MONTH, -1);
        }
        // System.out.println("要计算日期为:" + sdf.format(cal.getTime())); // 输出要计算日期
        // 设置一个星期的第一天，按中国的习惯一个星期的第一天是星期一
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        // 获得当前日期是一个星期的第几天
        int day = cal.get(Calendar.DAY_OF_WEEK);
        // 根据日历的规则，给当前日期减去星期几与一个星期第一天的差值
        cal.add(Calendar.DATE, cal.getFirstDayOfWeek() - day);
        String imptimeBegin = sdf.format(cal.getTime());
        // System.out.println("所在周星期一的日期：" + imptimeBegin);
        cal.add(Calendar.DATE, 6);
        String imptimeEnd = sdf.format(cal.getTime());
        // System.out.println("所在周星期日的日期：" + imptimeEnd);
        return imptimeBegin + "," + imptimeEnd;
    }

    //周排班数据
    private void UpdateWeek(@NonNull short date, @NonNull String startDateTime, @NonNull String endDateTime) {
        if (date == 2)
            mSignal = 2;
        else
            mSignal = 0;
        ScheduleViewModel scheduleViewModel = ViewModelProviders.of(getActivity()).get(ScheduleViewModel.class);
        scheduleViewModel.getWeekLiveData(date, startDateTime, endDateTime, new Callback<List<P_WeekSchedule>>() {
            @Override
            public void onSuccess(List<P_WeekSchedule> p_weekSchedules) {
                weekSchedule = p_weekSchedules;
                updateweeklayout();
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
    }

    //周排班布局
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
                //大组
                LinearLayout weekgroup = (LinearLayout) FindView(R.layout.sch_scheding_week_groupname, sch_WeekSch_Group);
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
                        TextView childgroupname = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, childgroup);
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
            LinearLayout nurse = (LinearLayout) FindView(R.layout.sch_scheding_week_nursehead, gridLayout);
            String ID = GroupMembersVMs.get(i).getUserID();
            String head = GroupMembersVMs.get(i).getWorkPhoto();
            String name = GroupMembersVMs.get(i).getUserName();
            String pos = GroupMembersVMs.get(i).getPosition();

            RoundImageView nursehead = (RoundImageView) nurse.findViewById(R.id.sch_week_nurse_image);
            Glide.with(SchedulingPage.this).load(GroupMembersVMs.get(i).getWorkPhoto())
                    .apply(new RequestOptions()
                            .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                    .into(nursehead);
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
            TextView nurseline = (TextView) LayoutInflater.from(this.getContext()).inflate(R.layout.sch_scheding_week_onescheding, gridLayout, false);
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
                        GridLayout schname = (GridLayout) FindView(R.layout.sch_scheding_week_schedingname, gridLayout);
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
                        TextView Scheduling = (TextView) FindView(R.layout.sch_scheding_week_onescheding, gridLayout);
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
                    TextView Scheduling = (TextView) FindView(R.layout.sch_scheding_week_childgroup_name, gridLayout);
                    //nurseline.setText(GroupMembersVMs.get(i).getLine());
                    gridLayout.addView(Scheduling, schedulparams);
                }
            }

        }
    }

    //天排班数据
    private void Update(String date) {
        if (date == null) {
            mSignal = 1;
        } else
            mSignal = 0;
        scheduleViewModel.getDayLiveData(date, new Callback<DaySchedule>() {
            @Override
            public void onSuccess(DaySchedule daySchedule) {
                daySchedules = daySchedule;
                daySchedulesDayBanList.clear();
                daySchedulesDayBanList.addAll(new LinkedList<>(daySchedules.banCiTreeMap.values()));
                updatelayout();
            }

            @Override
            public void onFailure(Throwable t) {
            }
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
                Glide.with(SchedulingPage.this).load(nurse.getWorkPhoto())
                        .apply(new RequestOptions()
                                .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nruseimage);
                view.setOnClickListener(v -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("uuid", nurse.getUUID());
                    bundle.putString("head", nurse.getWorkPhoto());
                    bundle.putString("name", nurse.getName());
                    bundle.putString("pos", nurse.getPosition());
                    bundle.putInt("showindex", 2);
                    UIService.getInstance().postPage(SchedulePageKey.NurseDitailPage, bundle);
                });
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
            IconTextView smalltitle = mRootView.findViewById(R.id.sch_yeban_small_title_icon);
            if (daySchedules.smallBanCi.beds.size() == 0)
                smalltitle.setVisibility(View.GONE);
            else
                smalltitle.setVisibility(View.VISIBLE);
            for (P_Bed bed : daySchedules.smallBanCi.beds) {
                View view = FindView(R.layout.sch_group_nurse_bed, null);
                TextView bedno = (TextView) view.findViewById(R.id.sch_group_bed_no);
                bedno.setText(bed.getBedNo());
                String color = bed.getPatientLevelColor();
                if (color == null)
                    bedno.setBackground(GetBackgroundDrwwable());
                else
                    bedno.setBackground(GetBackgroundDrwwable(color));
                smallbed.setVisibility(View.VISIBLE);
                smallbed.setFillMode(AutoWrapLineLayout.MODE_WRAP_CONTENT);
                smallbed.addView(view);
            }
            smalltitle.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Down_Icon));
            smalltitle.setTag("false");
            smalltitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    LinearLayout rulesmall = (LinearLayout) mRootView.findViewById(R.id.sch_yeban_small_rule);
                    IconTextView view = (IconTextView) v;
                    if (view.getTag().equals("false")) {
                        rulesmall.setVisibility(View.VISIBLE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Up_Icon));
                        view.setTag("true");
                    } else {
                        rulesmall.setVisibility(View.GONE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Down_Icon));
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
                Glide.with(SchedulingPage.this).load(nurse.getWorkPhoto())
                        .apply(new RequestOptions()
                                .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nruseimage);
                view.setOnClickListener(v -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("uuid", nurse.getUUID());
                    bundle.putString("head", nurse.getWorkPhoto());
                    bundle.putString("name", nurse.getName());
                    bundle.putString("pos", nurse.getPosition());
                    bundle.putInt("showindex", 2);
                    UIService.getInstance().postPage(SchedulePageKey.NurseDitailPage, bundle);
                });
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
            IconTextView bigtitle = mRootView.findViewById(R.id.sch_yeban_big_title_icon);
            if (daySchedules.bigBanCi.beds.size() == 0)
                bigtitle.setVisibility(View.GONE);
            else
                bigtitle.setVisibility(View.VISIBLE);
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
            bigtitle.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Down_Icon));
            bigtitle.setTag("false");
            bigtitle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    IconTextView view = (IconTextView) v;
                    LinearLayout rule = (LinearLayout) mRootView.findViewById(R.id.sch_yeban_big_rule);
                    if (view.getTag().equals("false")) {
                        rule.setVisibility(View.VISIBLE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Up_Icon));
                        view.setTag("true");
                    } else {
                        rule.setVisibility(View.GONE);
                        view.setText(getResources().getString(R.string.sch_DaySch_Nurse_Group_Down_Icon));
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
            return layoutInflater.inflate(id, viewGroup, false);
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
                Glide.with(SchedulingPage.this).load(nurse.getWorkPhoto())
                        .apply(new RequestOptions()
                                .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nruseimage);
                view.setOnClickListener(v -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("uuid", nurse.getUUID());
                    bundle.putString("head", nurse.getWorkPhoto());
                    bundle.putString("name", nurse.getName());
                    bundle.putString("pos", nurse.getPosition());
                    bundle.putInt("showindex", 2);
                    UIService.getInstance().postPage(SchedulePageKey.NurseDitailPage, bundle);
                });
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
            if (daySchedule.beds.size() == 0)
                holder.sch_group_title_icon.setVisibility(View.GONE);
            else
                holder.sch_group_title_icon.setVisibility(View.VISIBLE);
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
            holder.sch_group_title_icon.setText(R.string.sch_DaySch_Nurse_Group_Down_Icon);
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
                        view.setText(R.string.sch_DaySch_Nurse_Group_Down_Icon);
                    } else {
                        holder.sch_group_bed_rule.setVisibility(View.VISIBLE);
                        view.setTag("true");
                        view.setText(R.string.sch_DaySch_Nurse_Group_Up_Icon);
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