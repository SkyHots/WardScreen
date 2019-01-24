package com.cheerslife.tv.ui.form;

import android.app.AlarmManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.icu.util.TimeZone;
import android.os.Build;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.v7.app.AppCompatActivity;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.tv.R;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.cheerslife.utils.third.QRCodeUtil;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;

import am.widget.wraplayout.WrapLayout;
import io.realm.Realm;
import io.realm.RealmResults;

/**
 * Author:rent
 * date:2018/12/20
 * des:
 */
public class Manage {
    public static final String TAG = "Manage";

    public static void setStep0(AppCompatActivity activity) {
        activity.findViewById(R.id.welcome_last).setVisibility(View.GONE);
        activity.findViewById(R.id.welcome_viewstub_first).setVisibility(View.VISIBLE);
        activity.findViewById(R.id.welcome_above).setVisibility(View.GONE);
        if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
            activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
        }
        if (activity.findViewById(R.id.welcome_viewstub_three_content) != null) {
            activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.GONE);
        }
        if (activity.findViewById(R.id.welcome_viewstub_two_content) != null) {
            activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.GONE);
        }
        if (activity.findViewById(R.id.welcome_viewstub_three_content) != null) {
            activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.GONE);
        }
    }


    public static void setStep1(AppCompatActivity activity) {//服务验证
        activity.findViewById(R.id.welcome_last).setVisibility(View.VISIBLE);
        activity.findViewById(R.id.welcome_viewstub_first).setVisibility(View.GONE);
        activity.findViewById(R.id.welcome_above).setVisibility(View.VISIBLE);
        activity.findViewById(R.id.register_view_one).setBackgroundColor(Color.parseColor("#293450"));
        activity.findViewById(R.id.register_view_two).setBackgroundColor(Color.parseColor("#293450"));
        activity.findViewById(R.id.register_view_three).setBackgroundColor(Color.parseColor("#293450"));
        CircleTextView text = activity.findViewById(R.id.register_circle_one);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_two);
        text.setBackgroundColor(Color.parseColor("#293450"));
        text.setTextColor(Color.parseColor("#7F88A4"));
        text = activity.findViewById(R.id.register_circle_three);
        text.setBackgroundColor(Color.parseColor("#293450"));
        text.setTextColor(Color.parseColor("#7F88A4"));
        text = activity.findViewById(R.id.register_circle_four);
        text.setBackgroundColor(Color.parseColor("#293450"));
        text.setTextColor(Color.parseColor("#7F88A4"));
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextSize(13);
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextColor(Color.parseColor("#293450"));
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextColor(Color.parseColor("#293450"));
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextColor(Color.parseColor("#293450"));

        View view = activity.findViewById(R.id.welcome_viewstub_one_content);
        if (view == null) {
            ViewStub viewStub = activity.findViewById(R.id.welcome_viewstub_one);
            viewStub.inflate();
        } else {
            if (activity.findViewById(R.id.welcome_viewstub_two_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_three_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_four_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_four_content).setVisibility(View.GONE);
            }
            activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.VISIBLE);
        }
    }


    public static void setStep2(String hosName, AppCompatActivity activity) {//医院信息
        activity.findViewById(R.id.welcome_last).setVisibility(View.VISIBLE);
        activity.findViewById(R.id.welcome_viewstub_first).setVisibility(View.GONE);
        activity.findViewById(R.id.welcome_above).setVisibility(View.VISIBLE);

        activity.findViewById(R.id.register_view_one).setBackgroundColor(Color.parseColor("#255AAA"));
        activity.findViewById(R.id.register_view_two).setBackgroundColor(Color.parseColor("#293450"));
        activity.findViewById(R.id.register_view_three).setBackgroundColor(Color.parseColor("#293450"));
        CircleTextView text = activity.findViewById(R.id.register_circle_one);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_two);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_three);
        text.setBackgroundColor(Color.parseColor("#293450"));
        text.setTextColor(Color.parseColor("#7F88A4"));
        text = activity.findViewById(R.id.register_circle_four);
        text.setBackgroundColor(Color.parseColor("#293450"));
        text.setTextColor(Color.parseColor("#7F88A4"));
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextSize(13);
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextColor(Color.parseColor("#293450"));
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextColor(Color.parseColor("#293450"));


        View view = activity.findViewById(R.id.welcome_viewstub_two_content);
        if (view == null) {
            ViewStub viewStub = activity.findViewById(R.id.welcome_viewstub_two);
            viewStub.inflate();
            if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
            }
        } else {
            if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_three_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.GONE);
            }

            if (activity.findViewById(R.id.welcome_viewstub_four_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_four_content).setVisibility(View.GONE);
            }
            activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.VISIBLE);
        }
        ((TextView) activity.findViewById(R.id.step_two_hosname)).setText(hosName);
    }


    public static void setStep3(List<P_Hospital> data, View.OnClickListener listener, AppCompatActivity activity) {//科室
        activity.findViewById(R.id.welcome_last).setVisibility(View.VISIBLE);
        activity.findViewById(R.id.welcome_viewstub_first).setVisibility(View.GONE);
        activity.findViewById(R.id.welcome_above).setVisibility(View.VISIBLE);


        activity.findViewById(R.id.register_view_one).setBackgroundColor(Color.parseColor("#255AAA"));
        activity.findViewById(R.id.register_view_two).setBackgroundColor(Color.parseColor("#255AAA"));
        activity.findViewById(R.id.register_view_three).setBackgroundColor(Color.parseColor("#293450"));
        CircleTextView text = activity.findViewById(R.id.register_circle_one);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_two);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_three);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_four);
        text.setBackgroundColor(Color.parseColor("#293450"));
        text.setTextColor(Color.parseColor("#7F88A4"));
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextSize(13);
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextColor(Color.parseColor("#293450"));


        ((TextView) activity.findViewById(R.id.welcome_next)).setText("下一步");
        View view = activity.findViewById(R.id.welcome_viewstub_three_content);
        if (view == null) {
            ViewStub viewStub = activity.findViewById(R.id.welcome_viewstub_three);
            viewStub.inflate();
            if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_two_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.GONE);
            }
        } else {
            if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_two_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.GONE);
            }

            if (activity.findViewById(R.id.welcome_viewstub_four_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_four_content).setVisibility(View.GONE);
            }
            activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.VISIBLE);
        }
        WrapLayout autoWrapLineLayout = activity.findViewById(R.id.step_three_autowrapline);
        autoWrapLineLayout.removeAllViews();
        GradientDrawable gradientDrawable = new GradientDrawable();
        float px = dtp(3);
        gradientDrawable.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
        gradientDrawable.setColor(Color.parseColor("#92AFC1"));
        for (P_Hospital hospital : data) {
            TextView textView = new TextView(activity);
            textView.setTextColor(activity.getColor(R.color.libui_White));
            textView.setBackground(gradientDrawable);
            textView.setText(hospital.getOfficeName());
            textView.setTag(hospital.getOfficeID());
            textView.setTextSize(12);
            textView.setBackground(activity.getDrawable(R.drawable.selector_office_select));
            textView.setPadding(dtp(5), dtp(3), dtp(5), dtp(3));
            autoWrapLineLayout.addView(textView);
            textView.setOnClickListener(listener);
        }
    }


    public static void setStep4(String qbscan, AppCompatActivity activity) {//激活
        activity.findViewById(R.id.welcome_last).setVisibility(View.VISIBLE);
        activity.findViewById(R.id.welcome_viewstub_first).setVisibility(View.GONE);
        activity.findViewById(R.id.welcome_above).setVisibility(View.VISIBLE);

        activity.findViewById(R.id.register_view_one).setBackgroundColor(Color.parseColor("#255AAA"));
        activity.findViewById(R.id.register_view_two).setBackgroundColor(Color.parseColor("#255AAA"));
        activity.findViewById(R.id.register_view_three).setBackgroundColor(Color.parseColor("#255AAA"));
        CircleTextView text = activity.findViewById(R.id.register_circle_one);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_two);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_three);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        text = activity.findViewById(R.id.register_circle_four);
        text.setBackgroundColor(Color.parseColor("#255AAA"));
        text.setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_one)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_two)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextSize(10);
        ((TextView) activity.findViewById(R.id.register_text_three)).setTextColor(Color.parseColor("#FFFFFF"));
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextSize(13);
        ((TextView) activity.findViewById(R.id.register_text_four)).setTextColor(Color.parseColor("#FFFFFF"));


        ((TextView) activity.findViewById(R.id.welcome_next)).setText("完成");
        View view = activity.findViewById(R.id.welcome_viewstub_four_content);
        if (view == null) {
            ViewStub viewStub = activity.findViewById(R.id.welcome_viewstub_four);
            viewStub.inflate();
            if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_two_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_three_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.GONE);
            }
        } else {
            if (activity.findViewById(R.id.welcome_viewstub_one_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_one_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_two_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_two_content).setVisibility(View.GONE);
            }
            if (activity.findViewById(R.id.welcome_viewstub_three_content) != null) {
                activity.findViewById(R.id.welcome_viewstub_three_content).setVisibility(View.GONE);
            }
            activity.findViewById(R.id.welcome_viewstub_four_content).setVisibility(View.VISIBLE);
        }
        Bitmap bitmap = QRCodeUtil.createQRCodeBitmap(qbscan, dtp(100), dtp(100));
        Log.i("20181219", bitmap.getAllocationByteCount() + "  " + bitmap.getByteCount());
        ((ImageView) activity.findViewById(R.id.welcome_qrcode)).setImageBitmap(bitmap);
    }

    static short Old_Minute = -1;

    public static void doEvent(Event.DateTimeEvent event, long[] lastTimes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(TimeUtils.getNowTime());
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        if (Old_Minute == -1)
            Old_Minute = (short) minute;
        if (minute != Old_Minute) {
            EventUtils.postEvent(new Event.MinuteTimeEvent(event.time));
            Old_Minute = (short) minute;
            if (!Plat.IsScreenSave) {
                int second = calendar.get(Calendar.SECOND);
                if ((hour == 0 && minute == 0 && second <= 5)
                        || (hour == 12 && minute == 0 && second <= 5)) {
                    EventUtils.postEvent(new Event.ScreenLockEvent((short) 1));
                    return;
                }
            }
            if (!Plat.IsLockScreen) {
                long time = TimeUtils.getNowTime();
                if (lastTimes[0] != 0 && time - lastTimes[0] > Plat.BuildConfig.SCREEN_LOCK) {
                    EventUtils.postEvent(new Event.ScreenLockEvent((short) 0));
                    lastTimes[0] = time;
                    return;
                }
            }

//            new Thread(HttpRestCloudService.ModelHttp::refresh).start();
            updateRemindData();
            if (!Plat.IsLockScreen && !Plat.IsScreenSave
                    && Plat.IsAfterTouchDown) {
                Plat.getRealm().executeTransactionAsync(realm -> {
                    for (Class clazz : HttpRestCloudService.allRealmPojos) {
                        RealmResults realmResults = realm.where(clazz).equalTo("isNew", false).findAll();
                        if (realmResults != null && realmResults.size() > 0) {
                            realmResults.deleteAllFromRealm();
                        }
                    }
                }, () -> {
                    if (LogLevel.LOG3)
                        LogFile.saveLog("刷新前删除所有数据源成功 ",false);
                }, error -> {
                    LogFile.saveLog("刷新前删除所有数据源失败 " + (error != null ? error.getMessage() : ""),true);
                });
                HttpRestCloudService.ModelHttp.refresh();
//            new Thread(HttpRestCloudService.ModelHttp::refresh).start();
            }
        }


    }


    private static void updateRemindData() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date(TimeUtils.getNowTime()));
        calendar.add(Calendar.MINUTE, -1);
        RealmResults<P_RemindData> remindDatas = Plat.getRealm().where(P_RemindData.class).lessThanOrEqualTo("TimeRecord", new Date(TimeUtils.getNowTime()))
                .greaterThan("TimeRecord", calendar.getTime())
                .equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew", true).findAll();
        if (remindDatas != null && remindDatas.size() > 0) {
            for (P_RemindData remindData : remindDatas) {
                try {
                    P_NurseMessagePojo.Insert insert = new P_NurseMessagePojo.Insert();
                    P_Patient patient = Plat.getRealm().where(P_Patient.class)
                            .equalTo("InHosID", remindData.getInHosID())
                            .equalTo("InHosTimes", remindData.getInHosTimes())
                            .equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true).findFirst();
                    P_NurseItem item = Plat.getRealm().where(P_NurseItem.class).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("ItemID", remindData.getItemID()).equalTo("isNew", true)
                            .findFirst();
                    if (item == null)
                        continue;
                    insert.bedNo(patient.getBedNO());
                    boolean isImportant = item.isImportantShow();
                    String itemType = item.getItemType();
                    String iteName = item.getItemName();
                    if ("体温提示".equals(itemType)) {
                        P_NurseTempItem tempItem = Plat.getRealm().where(P_NurseTempItem.class).equalTo("OfficeID", Plat.OFFICEID)
                                .equalTo("ItemID", remindData.getItemID()).equalTo("isNew", true).findFirst();
                        String str = "";
                        if (tempItem == null)
                            continue;
                        str = tempItem.getFrequencyName();
                        insert.title(patient.getBedNO() + " " + patient.getPatientName() + " " + iteName + "  (" + str + ")");
                    } else {
                        P_NurseItemSub itemSub = Plat.getRealm().where(P_NurseItemSub.class).equalTo("OfficeID", Plat.OFFICEID)
                                .equalTo("ItemID", remindData.getItemID())
                                .equalTo("PeriodID", remindData.getPeriodID())
                                .equalTo("OfficeID", Plat.OFFICEID)
                                .equalTo("isNew", true)
                                .findFirst();
                        if (itemSub == null)
                            continue;
                        if (!isImportant) {
                            String bend = patient.getBedNO();
                            if (patient.getBedNO().lastIndexOf("床") == -1)
                                bend = patient.getBedNO() + "床";
                            insert.title(bend + " " + patient.getPatientName() + " " + itemSub.getPeriodName());
                        } else {
                            String bend = patient.getBedNO();
                            if (patient.getBedNO().lastIndexOf("床") == -1)
                                bend = patient.getBedNO() + "床";
                            insert.title(bend + " " + patient.getPatientName() + " " + iteName + "  (" + itemSub.getPeriodName() + ")");
                        }
                    }
                    insert.type(P_NurseMessagePojo.ALARM);
                    insert.insert();
                } catch (Exception e) {
                    ToastUtils.showShort(new String("错误日志收集1019"));
                }
            }
        }
    }

    static View layout;

    public static void addWelComeWindow() {
        LayoutInflater inflater = LayoutInflater.from(Plat.app);
        layout = inflater.inflate(R.layout.welcome_layout, null);
        WindowManager mWindowManager = (WindowManager) Plat.app.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        //设置LayoutParams(全局变量）相关参数
        WindowManager.LayoutParams wmParams = new WindowManager.LayoutParams();

        wmParams.type = WindowManager.LayoutParams.TYPE_PHONE;     // 系统提示类型,重要
        wmParams.format = 1;
        wmParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE; // 不能抢占聚焦点
        wmParams.flags = wmParams.flags | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
        wmParams.flags = wmParams.flags | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS; // 排版不受限制
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {//6.0
//            wmParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
//        } else {
//            wmParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
//        }
        wmParams.alpha = 1.0f;

        wmParams.gravity = Gravity.LEFT | Gravity.TOP;   //调整悬浮窗口至左上角
        //以屏幕左上角为原点，设置x、y初始值
        wmParams.x = 0;
        wmParams.y = 0;

        //设置悬浮窗口长宽数据
        wmParams.width = 1920;
        wmParams.height = 1080;

        //显示myFloatView图像
        mWindowManager.addView(layout, wmParams);

    }

    public static void delWelComeWindow() {
        WindowManager mWindowManager = (WindowManager) Plat.app.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        mWindowManager.removeView(layout);
    }
    static void requestPermission() throws InterruptedException, IOException {
        createSuProcess("chmod 666 /dev/alarm").waitFor();
    }

    static Process createSuProcess() throws IOException  {
        File rootUser = new File("/system/xbin/su");
        if(false&&rootUser.exists()) {
            return Runtime.getRuntime().exec(rootUser.getAbsolutePath());
        } else {
            return Runtime.getRuntime().exec("su");
        }
    }

    static Process createSuProcess(String cmd) throws IOException {

        DataOutputStream os = null;
        Process process = createSuProcess();

        try {
            os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(cmd + "\n");
            os.writeBytes("exit $?\n");
        } finally {
            if(os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                }
            }
        }

        return process;
    }
    public static void doTime(Context mContext) {
        if (true) {
            Date date = new Date();
            date.setTime(1548300222794L);
//            yyyy-MM-dd HH:mm:ss
            String string = TimeUtils.SDF_DEFAULT.format(date);
            String[] yyss = string.split(" ");
            String[] yy = yyss[0].split("-");
            String[] ss = yyss[1].split(":");
            Calendar c = Calendar.getInstance();
            c.set(Calendar.YEAR, Integer.parseInt(yy[0]));
            c.set(Calendar.MONTH, Integer.parseInt(yy[1])-1);
            c.set(Calendar.DAY_OF_MONTH, Integer.parseInt(yy[2]));
            c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(ss[0]));
            c.set(Calendar.MINUTE, Integer.parseInt(ss[1]));
            c.set(Calendar.SECOND, Integer.parseInt(ss[2]));
            long when = c.getTimeInMillis();
            if (when / 1000 < Integer.MAX_VALUE) {
                ((AlarmManager)mContext.getSystemService(Context.ALARM_SERVICE)).setTime(when);
            }
            long now = Calendar.getInstance().getTimeInMillis();
            if(now - when > 1000) {
                ToastUtils.showShort("设置时间失败");
            }
            return;
        }
        String sda = TimeZone.getDefault().getDisplayName();
        boolean is24Hour = DateFormat.is24HourFormat(mContext);
        if (!is24Hour)
            android.provider.Settings.System.putString(mContext.getContentResolver(),
                    android.provider.Settings.System.TIME_12_24, "24");
        try {
            boolean isAUTO_TIME_ZONE = android.provider.Settings.Global.getInt(mContext.getContentResolver(),
                    android.provider.Settings.Global.AUTO_TIME_ZONE) > 0;
            if (isAUTO_TIME_ZONE && false) {
                android.provider.Settings.Global.putInt(mContext.getContentResolver(),
                        android.provider.Settings.Global.AUTO_TIME_ZONE, 0);
            }
        } catch (Settings.SettingNotFoundException e) {
        }

        try {
            boolean AUTO_TIME = android.provider.Settings.Global.getInt(mContext.getContentResolver(),
                    android.provider.Settings.Global.AUTO_TIME) > 0;
            if (AUTO_TIME) {
                android.provider.Settings.Global.putInt(mContext.getContentResolver(),
                        android.provider.Settings.Global.AUTO_TIME, 0);
            }
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }

//        1548300222794
        long when = 1548300222794L;
        if (when / 1000 < Integer.MAX_VALUE) {
            ((AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE)).setTime(when);
        }
        SystemClock.setCurrentTimeMillis(when);
    }


    static int dtp(float dpValue) {
        return DisplayUtils.dip2px(Plat.app, dpValue);
    }
}
