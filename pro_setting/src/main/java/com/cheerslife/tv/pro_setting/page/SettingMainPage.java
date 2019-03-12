package com.cheerslife.tv.pro_setting.page;


import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.CheckedTextView;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;


import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.events.ConnectionModeChangedEvent;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.dialog.WindowDialog;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.tv.pro_setting.R;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.BitmapUtils;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;
import org.w3c.dom.Text;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class SettingMainPage extends HeadPage {
    //获取访问assets文件的对象
    AssetManager assets = null;
    //菜单
    CheckedTextView ScreenProtectButton;
    CheckedTextView ScreenLockButton;
    //提示文字
    TextView Promaptext;
    //屏保图片
    RoundImageView image1;
    RoundImageView image2;
    RoundImageView image3;
    RoundImageView image4;
    RoundImageView image5;
    RoundImageView image6;
    RoundImageView image7;
    RoundImageView image8;
    RoundImageView image9;
    RoundImageView image10;
    RoundImageView image11;
    RoundImageView image12;

    //开关布局
    FrameLayout FLContent;
    //密码布局
    LinearLayout PassLay;
    //是否显示
    IconTextView IsShow;
    //设置锁屏密码
    TextView pass1;
    TextView pass2;
    TextView pass3;
    TextView pass4;
    //锁屏的密码
    TextView lockpass1;
    TextView lockpass2;
    TextView lockpass3;
    TextView lockpass4;
    //锁屏开关
    View but;
    TextView Up;
    TextView Down;
    //界面布局
    LinearLayout LuckScreen;
    GridLayout ScreenSave;
    LinearLayout ImagePreview;
    //锁屏默认密码
    private String[] Password = {"0", "1", "2", "3"};
    //屏保默认不选中图片
    private String ChooseScreenSaveImage = new String();
    //弹框
    Dialog dialog;
    //屏保图片
    RoundImageView preimage;
    //生日祝福语
    private static final String[] Blessing =
            {
                    "青春的树越长越葱茏,生命的花越开越艳丽,在你生日的这一天,请接受我对你的深深祝福",
                    "声声的祝福，深深的情谊，请这条小溪捎带着这一切，路过你的家门时送给你。祝福你的生日",
                    "这是人生旅程的又一个起点，愿你能够坚持不懈地跑下去，迎接你的必将是那美好的充满无穷魅力的未来!生日快乐!",
                    "生日快乐，亲爱的朋友，愿你天天快乐，年年好运，一生幸福!",
                    "祈望你心灵深处芳草永绿，青春常驻，笑口常开。祝你生日快乐，健康幸福，家庭和睦!",
                    "我从不怀疑你生存的价值，我的生命因你而变得美好，无论，这世界将变成怎样，希望每年的今天你都快乐非常!",
                    "愿一切的快乐，一切的幸福，一切的温馨，一切的好运永远围绕在你身边！生日快乐",
                    "愿祝福萦绕着你，在你缤纷的人生之路，在你永远与春天接壤的梦幻里。祝你:心想事成！幸福快乐！生日快乐！",
                    "特别的日子，特别的祝福，送给神日的你：希望长大一岁的你更成熟，更顺利，更成功，祝你生日快乐！",
                    "莹莹的背景灯照耀着你的脸颊，虽然微弱，却可以延伸很远，看完这天消息，许个心愿，让漫天的兴都为你祝福！"
            };
    //节日祝福语
    private static final String[] Festival = new String[]
            {
                    "像白云一样纯洁无瑕，像百合一样充满芳香，像哈达一样圣神。向最纯洁、高雅、美丽的护士道一声，护士节快乐！",
                    "是最冷酷的人，拿着明晃晃的针头，吓得你胆战心惊；是最可爱的人，绽放甜丝丝的笑容，带着你远离病痛。护士节快乐！",
                    "世界上最重要的人是你们：我们的出生，我们的终结是你们伴随。你是最平凡而又最伟大的，祝你--白衣天使护士节快乐！",
                    "一身白衣，一片冰心，一抹微笑，带来安心。512，护士节，谢谢白衣天使的关心，对病人的上心，对生命的尊重。祝你们节日快乐！",
                    "护理病人不怕脏，士气高昂不怕苦，节日加班不怕累，快速反应不怕忙，乐观处理不怕乱。祝白衣天使护士节快乐！",
                    "你们是天使的化身，降落凡间，带来福祉。笑容带给人温暖和力量，工作带给人幸福和健康。像白衣天使致敬，祝护士节快乐。",
                    "是最美的笑容，让生命能追梦。是最美的面孔，让希望不落空。是最美的称呼，让天地无病痛。5月12日护士节，祝白衣天使们快乐！",
                    "怀一颗仁心，带满脸微笑，病人满意是天职，患者称心最为高。护士节到了，祝你：服务周到令病人称道！工作顺利让容颜不老！",
                    "微笑是你的名片，周到是你的诺言，分明素装丽人，俨然白衣天仙。当代的南丁格尔们：护士节到了，祝你们节日快乐！",
                    "给患者以信心，给家属以宽心，给工作以恒心，给同事以热心，给亲人以欢心，给朋友以真心。5.12国际护士节，愿你开心！"
            };
    //是否开启锁屏 
    private boolean IsOpenLockScreen = false;
    //是否预览状态
    private boolean IsPreview = false;

    @Override
    protected int getLayoutId() {
        return R.layout.set_menu_page;
    }

    ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            getmContentView().getViewTreeObserver().removeOnGlobalLayoutListener(mGlobalLayoutListener);
            //创建屏保图片
            CreateScreenSaveImage(true);
            //屏保图片的点击事件
            image1.setOnClickListener(new SettingChooseImageListener());
            image2.setOnClickListener(new SettingChooseImageListener());
            image3.setOnClickListener(new SettingChooseImageListener());
            image4.setOnClickListener(new SettingChooseImageListener());
            image5.setOnClickListener(new SettingChooseImageListener());
            image6.setOnClickListener(new SettingChooseImageListener());
            image7.setOnClickListener(new SettingChooseImageListener());
            image8.setOnClickListener(new SettingChooseImageListener());
            image9.setOnClickListener(new SettingChooseImageListener());
            image10.setOnClickListener(new SettingChooseImageListener());
            image11.setOnClickListener(new SettingChooseImageListener());
            image12.setOnClickListener(new SettingChooseImageListener());
        }
    };

    @Override
    protected void initWidget() {
        getmContentView().getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);
        initDefaultwidget();
        //菜单
        ScreenProtectButton = (CheckedTextView) mRootView.findViewById(R.id.ScreenProtectButton);
        ScreenLockButton = (CheckedTextView) mRootView.findViewById(R.id.ScreenLockButton);
        Promaptext = (TextView) mRootView.findViewById(R.id.set_tv_prompt);
        FLContent = (FrameLayout) mRootView.findViewById(R.id.set_fl_content);
        dialog = new WindowDialog(SettingMainPage.this.getActivity(), R.style.set_dialog_fullscreen);


        //界面布局
        PassLay = (LinearLayout) mRootView.findViewById(R.id.set_ll_setingpass);
        LuckScreen = (LinearLayout) mRootView.findViewById(R.id.set_lockscreen_page);
        ScreenSave = (GridLayout) mRootView.findViewById(R.id.set_screensave_page);
        //锁屏开关
        but = (View) mRootView.findViewById(R.id.set_bt_switch);
        Up = (TextView) mRootView.findViewById(R.id.set_tv_open);
        Down = (TextView) mRootView.findViewById(R.id.set_tv_close);

        //是否开启锁屏 
        IsOpenLockScreen = Boolean.parseBoolean(PreferenceUtils.getString("IsShowLuckScreen", null));
        if (IsOpenLockScreen) {
            Up.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_shade, null));
            Down.setBackground(null);
            PassLay.setVisibility(View.VISIBLE);
            but.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_radius, null));
        }
        //获取保存的密码
        GetSavePassWord();
        //密码框
        pass1 = (TextView) mRootView.findViewById(R.id.set_LS_PW_Text1);
        pass2 = (TextView) mRootView.findViewById(R.id.set_LS_PW_Text2);
        pass3 = (TextView) mRootView.findViewById(R.id.set_LS_PW_Text3);
        pass4 = (TextView) mRootView.findViewById(R.id.set_LS_PW_Text4);

        pass1.setText("*");
        pass2.setText("*");
        pass3.setText("*");
        pass4.setText("*");

        //密码键盘
        IconTextView itv1 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv1);
        IconTextView itv2 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv2);
        IconTextView itv3 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv3);
        IconTextView itv4 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv4);
        IconTextView itv5 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv5);
        IconTextView itv6 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv6);
        IconTextView itv7 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv7);
        IconTextView itv8 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv8);
        IconTextView itv9 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv9);
        IconTextView itv0 = (IconTextView) mRootView.findViewById(R.id.set_itv_tv0);

        //保存
        IconTextView FinishText = (IconTextView) mRootView.findViewById(R.id.set_itv_finish);
        //删除
        IconTextView DeleteText = (IconTextView) mRootView.findViewById(R.id.set_itv_delete);

        //是否显示密码
        IsShow = (IconTextView) mRootView.findViewById(R.id.set_itv_isshow);

        //点击事件
        itv1.setOnClickListener(new SettingPassWordListener());
        itv2.setOnClickListener(new SettingPassWordListener());
        itv3.setOnClickListener(new SettingPassWordListener());
        itv4.setOnClickListener(new SettingPassWordListener());
        itv5.setOnClickListener(new SettingPassWordListener());
        itv6.setOnClickListener(new SettingPassWordListener());
        itv7.setOnClickListener(new SettingPassWordListener());
        itv8.setOnClickListener(new SettingPassWordListener());
        itv9.setOnClickListener(new SettingPassWordListener());
        itv0.setOnClickListener(new SettingPassWordListener());
        //保存
        FinishText.setOnClickListener(new SettingFinishListener());
        //删除
        DeleteText.setOnClickListener(new SettingDeleteListener());
        //是否显示
        IsShow.setOnClickListener(new SettingIsShowListener());
        //锁屏开关
        but.setOnClickListener(new SettingSwitchListener());

        //菜单按钮
        ScreenProtectButton.setOnClickListener(new SettingMainListener());
        ScreenLockButton.setOnClickListener(new SettingMainListener());
    }

    //获取保存的密码
    private void GetSavePassWord(){
        String getPass = PreferenceUtils.getString("SettingPassWordDataString", null);
        if (!(getPass == null) && getPass.length() == 7) {
            for (int i = 0; i < 4; i++) {
                Password[i] = getPass.split(",")[i];
            }
        }
    }

    //显示屏保图片 
    private void ShowScreenSaveImage() {
        if (ChooseScreenSaveImage != null && ChooseScreenSaveImage.length() > 0) {
            ScreenSaveImageIndex = 0;
            Plat.IsScreenSave = true;
            //对选中的图片编号进行从小到大的排序   冒泡排序
            if (ChooseScreenSaveImage.length() > 1) {
                String flag = "";
                String[] arrstr = ChooseScreenSaveImage.split(",");
                for (int i = 0; i < arrstr.length; i++) {
                    for (int j = i + 1; j < arrstr.length; j++) {
                        if (Integer.parseInt(arrstr[i]) > Integer.parseInt(arrstr[j])) {
                            flag = arrstr[i];
                            arrstr[i] = arrstr[j];
                            arrstr[j] = flag;
                        }
                    }
                }

                StringBuilder stringBuilder = new StringBuilder();
                int i = 0;
                for (String str : arrstr) {
                    i++;
                    stringBuilder.append(i == 1 ? str : "," + str);
                }
                ChooseScreenSaveImage = stringBuilder.toString();
            }
            dialog.setContentView(R.layout.set_screensave_image_page);
            RoundImageView imageView = (RoundImageView) dialog.findViewById(R.id.set_riv_ShowScreenSaveImage);
            //FrameLayout imagelayout = (FrameLayout) dialog.findViewById(R.id.set_fl_screensave_image);
            imageView.setOnClickListener(new SettingQuitScreenSave());
            GetSaveImageDate();
            CreateImage(imageView, "set_image" + ChooseScreenSaveImage.split(",")[ScreenSaveImageIndex] + ".png",true);
            LinearLayout nurseLinear = (LinearLayout) dialog.findViewById(R.id.set_ll_nurse_info);
            //标题
            TextView title = (TextView) dialog.findViewById(R.id.set_tv_title);
            title.setText("");
            //祝词
            TextView content = (TextView) dialog.findViewById(R.id.set_tv_content);
            content.setText("");
            Random rand = new Random();
            //判断之前是否有护士信息，有则清除
            if (nurseLinear.getChildCount() > 0) {
                for (int i = nurseLinear.getChildCount() - 1; i >= 0; i--) {
                    nurseLinear.removeViewAt(i);
                }
            }
            if (nurseList != null) {
                boolean isBirthday = false;
                for (P_Nurse p_nurse : nurseList) {
                    //是否是护士生日
                    if (p_nurse.getBirthday() == new Date()) {
                        View nurinfo = (View) getResources().getLayout(R.layout.set_screensave_image_nurseinfo);
                        RoundImageView nurimg = (RoundImageView) nurinfo.findViewById(R.id.set_riv_nurse_img);

                        Glide.with(SettingMainPage.this).load(p_nurse.getThumbnail())
                                .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                                .into(nurimg);

                        TextView nurname = (TextView) nurinfo.findViewById(R.id.set_riv_nurse_name);
                        nurname.setText(p_nurse.getName());
                        TextView nurposition = (TextView) nurinfo.findViewById(R.id.set_riv_nurse_position);
                        nurposition.setText(p_nurse.getPosition());
                        nurseLinear.addView(nurinfo);
                        isBirthday = true;
                    }

                }
                if (isBirthday) {
                    title.setText(getResources().getString(R.string.set_ScreenSave_Birthday_Text));
                    content.setText(Blessing[rand.nextInt(10)]);
                }


            } else {
                nurseLinear.setVisibility(View.GONE);
            }
            //是否是护士节
            Date today = new Date();
            if (today.getMonth() == 5 && today.getDay() == 12) {
                title.setText(getResources().getString(R.string.set_ScreenSave_Festival_Text));
                content.setText(Festival[rand.nextInt(10)]);
            }
            dialog.show();
        }
    }

    //显示锁屏 
    private void ShowLockScreen() {
        if (IsOpenLockScreen) {
            Plat.IsLockScreen = true;
            dialog.setContentView(R.layout.set_lockscreen_lock);
            lockpass1 = (TextView) dialog.findViewById(R.id.set_LS_PW_Lock_Text1);
            lockpass2 = (TextView) dialog.findViewById(R.id.set_LS_PW_Lock_Text2);
            lockpass3 = (TextView) dialog.findViewById(R.id.set_LS_PW_Lock_Text3);
            lockpass4 = (TextView) dialog.findViewById(R.id.set_LS_PW_Lock_Text4);

            SetLockPassEntity();
            IconTextView locktv1 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv1);
            IconTextView locktv2 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv2);
            IconTextView locktv3 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv3);
            IconTextView locktv4 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv4);
            IconTextView locktv5 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv5);
            IconTextView locktv6 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv6);
            IconTextView locktv7 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv7);
            IconTextView locktv8 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv8);
            IconTextView locktv9 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv9);
            IconTextView locktv0 = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_tv0);
            IconTextView locktvdelete = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_delete);
            IconTextView locktvfinish = (IconTextView) dialog.findViewById(R.id.set_itv_Lock_finish);

            locktv1.setOnClickListener(new SettingUnLockPassWordListener());
            locktv2.setOnClickListener(new SettingUnLockPassWordListener());
            locktv3.setOnClickListener(new SettingUnLockPassWordListener());
            locktv4.setOnClickListener(new SettingUnLockPassWordListener());
            locktv5.setOnClickListener(new SettingUnLockPassWordListener());
            locktv6.setOnClickListener(new SettingUnLockPassWordListener());
            locktv7.setOnClickListener(new SettingUnLockPassWordListener());
            locktv8.setOnClickListener(new SettingUnLockPassWordListener());
            locktv9.setOnClickListener(new SettingUnLockPassWordListener());
            locktv0.setOnClickListener(new SettingUnLockPassWordListener());
            //删除
            locktvdelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!lockpass1.getText().toString().isEmpty()) {
                        if (!lockpass4.getText().toString().isEmpty()) {
                            lockpass4.setText("");
                            lockpass4.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                        } else if (!lockpass3.getText().toString().isEmpty()) {
                            lockpass3.setText("");
                            lockpass3.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                        } else if (!lockpass2.getText().toString().isEmpty()) {
                            lockpass2.setText("");
                            lockpass2.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                        } else if (!lockpass1.getText().toString().isEmpty()) {
                            lockpass1.setText("");
                            lockpass1.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                        }
                    }
                }
            });
            //确认密码
            locktvfinish.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (!lockpass1.getText().toString().isEmpty() && !lockpass2.getText().toString().isEmpty() && !lockpass3.getText().toString().isEmpty() && !lockpass4.getText().toString().isEmpty()) {
                        if (Password[0].equals(lockpass1.getText().toString()) && Password[1].equals(lockpass2.getText().toString()) && Password[2].equals(lockpass3.getText().toString()) && Password[3].equals(lockpass4.getText().toString())) {
                            Plat.IsLockScreen = false;
                            if (IsPreview) {
                                IsPreview = false;
                                CreateScreenSaveImage(false);
                                PreferenceUtils.setString("ScreenSaveImageData", ChooseScreenSaveImage);
                            }
                            dialog.dismiss();
                        } else {
                            SetLockPassEntity();
                            ToastUtils.showShort(R.string.set_LockScreen_UnLock_Fail);
                        }

                    } else {
                        SetLockPassEntity();
                        ToastUtils.showShort(R.string.set_LockScreen_UnLock_PassEntity);
                    }
                }
            });
            dialog.show();
        }
    }

    //设置密码为空
    private void SetLockPassEntity() {
        lockpass1.setText("");
        lockpass2.setText("");
        lockpass3.setText("");
        lockpass4.setText("");
        lockpass1.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
        lockpass2.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
        lockpass3.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
        lockpass4.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
    }

    //输入密码
    class SettingUnLockPassWordListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {

            IconTextView iconTextView = (IconTextView) v;
            if (lockpass1.getText().toString().isEmpty()) {
                lockpass1.setText(iconTextView.getText());
                lockpass1.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));

            } else if (lockpass2.getText().toString().isEmpty()) {
                lockpass2.setText(iconTextView.getText());
                lockpass2.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));

            } else if (lockpass3.getText().toString().isEmpty()) {
                lockpass3.setText(iconTextView.getText());
                lockpass3.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));

            } else if (lockpass4.getText().toString().isEmpty()) {
                lockpass4.setText(iconTextView.getText());
                lockpass4.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
            }
        }
    }

    //退出屏保

    class SettingQuitScreenSave implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            ClossDialog();
        }
    }

    //关闭弹框时
    private void ClossDialog() {
        ScreenSaveImageTime = 0;
        if (!IsPreview) {
            if (Plat.IsScreenSave) {
                Plat.IsScreenSave = false;
                if (Plat.IsLockScreen) {
                    ShowLockScreen();
                    return;
                }
                dialog.dismiss();
            }
        } else if (Plat.IsScreenSave) {
            Plat.IsScreenSave = false;
            if (Plat.IsLockScreen) {
                ShowLockScreen();
                return;
            } else if (IsPreview) {
                IsPreview = false;
                CreateScreenSaveImage(false);
                PreferenceUtils.setString("ScreenSaveImageData", ChooseScreenSaveImage);
            }
            dialog.dismiss();
        }
    }

    // Bitmap RGB_565压缩
    private Bitmap compressRGB565(int id) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        return BitmapFactory.decodeResource(getResources(), id, options);
    }

    //创建屏保图片并获取保存的图片索引
    private void CreateScreenSaveImage(Boolean isCreate) {
        //获取上次保存的图片
        if (isCreate) {
            ChooseScreenSaveImage = PreferenceUtils.getString("ScreenSaveImageData", null);

            if (ChooseScreenSaveImage == null) {
                ChooseScreenSaveImage = new String();
            }
            image1 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image1);
            CreateImage(image1, "set_image1.png",false);
            image1.setTag("1");

            image2 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image2);
            CreateImage(image2, "set_image2.png",false);
            image2.setTag("2");

            image3 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image3);
            CreateImage(image3, "set_image3.png",false);
            image3.setTag("3");

            image4 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image4);
            CreateImage(image4, "set_image4.png",false);
            image4.setTag("4");

            image5 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image5);
            CreateImage(image5, "set_image5.png",false);
            image5.setTag("5");

            image6 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image6);
            CreateImage(image6, "set_image6.png",false);
            image6.setTag("6");

            image7 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image7);
            CreateImage(image7, "set_image7.png",false);
            image7.setTag("7");

            image8 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image8);
            CreateImage(image8, "set_image8.png",false);
            image8.setTag("8");

            image9 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image9);
            CreateImage(image9, "set_image9.png",false);
            image9.setTag("9");

            image10 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image10);
            CreateImage(image10, "set_image10.png",false);
            image10.setTag("10");

            image11 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image11);
            CreateImage(image11, "set_image11.png",false);
            image11.setTag("11");

            image12 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image12);
            CreateImage(image12, "set_image12.png",false);
            image12.setTag("12");
        }
//        if (ChooseScreenSaveImage == null)//2018/12/7 报空指针 rent添加
//            return;
        GetSaveScreenSaveImage(image1, IsExistenceIndex(image1));

        GetSaveScreenSaveImage(image2, IsExistenceIndex(image2));

        GetSaveScreenSaveImage(image3, IsExistenceIndex(image3));

        GetSaveScreenSaveImage(image4, IsExistenceIndex(image4));

        GetSaveScreenSaveImage(image5, IsExistenceIndex(image5));

        GetSaveScreenSaveImage(image6, IsExistenceIndex(image6));

        GetSaveScreenSaveImage(image7, IsExistenceIndex(image7));

        GetSaveScreenSaveImage(image8, IsExistenceIndex(image8));

        GetSaveScreenSaveImage(image9, IsExistenceIndex(image9));

        GetSaveScreenSaveImage(image10, IsExistenceIndex(image10));

        GetSaveScreenSaveImage(image11, IsExistenceIndex(image11));

        GetSaveScreenSaveImage(image12, IsExistenceIndex(image12));

    }


    //获取保存的屏保图片
    private void GetSaveScreenSaveImage(View v, boolean isChoose) {
        LinearLayout linearLayout;
        if (v.getParent() instanceof FrameLayout) {
            FrameLayout frame = (FrameLayout) v.getParent();
            linearLayout = (LinearLayout) frame.getChildAt(1);
        } else {
            linearLayout = (LinearLayout) v.getParent();
        }
        //
        if (!isChoose) {
            linearLayout.setVisibility(View.INVISIBLE);
        } else {
            linearLayout.setVisibility(View.VISIBLE);
        }
        IconTextView preview = (IconTextView) linearLayout.getChildAt(0);
        preview.setOnClickListener(new SettingPreviewListener());
    }

    //是否存在图片编号
    private boolean IsExistenceIndex(View v) {
        boolean isexistence = false;
        for (String str : ChooseScreenSaveImage.split(",")
                ) {
            if (str.isEmpty())
                continue;
            if (str.equals(v.getTag().toString())) {
                isexistence = true;
                break;
            }
        }
        return isexistence;
    }

    //获取屏保时间
    private void GetSaveImageDate() {
        TextView time = (TextView) dialog.findViewById(R.id.set_tv_image_time);
        //时间
        time.setText(TimeUtils.getNowTimeToString(new SimpleDateFormat("HH:mm")));
        TextView date = (TextView) dialog.findViewById(R.id.set_tv_image_date);
        //日期
        date.setText(TimeUtils.getNowTimeToString(new SimpleDateFormat("yyyy.MM.dd")));
        //星期
        switch (TimeUtils.getNowTimeToString(new SimpleDateFormat("EEEE"))) {
            case "Monday":
                date.setText(date.getText() + " 星期一");
                break;
            case "Tuesday":
                date.setText(date.getText() + " 星期二");
                break;
            case "Wednesday":
                date.setText(date.getText() + " 星期三");
                break;
            case "Thursday":
                date.setText(date.getText() + " 星期四");
                break;
            case "Friday":
                date.setText(date.getText() + " 星期五");
                break;
            case "Saturday":
                date.setText(date.getText() + " 星期六");
                break;
            case "Sunday":
                date.setText(date.getText() + " 星期日");
                break;
        }
    }

    //显示屏保预览
    class SettingPreviewListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            IsPreview = true;
            FrameLayout frameLayout = (FrameLayout) v.getParent().getParent();
            RoundImageView roundImageView = (RoundImageView) frameLayout.getChildAt(0);

            dialog.setContentView(R.layout.set_screensave_preview_page);
            preimage = (RoundImageView) dialog.findViewById(R.id.set_riv_ShowScreenSaveImage);
            preimage.setTag(roundImageView.getTag());
            CreateImage(preimage, "set_image" + roundImageView.getTag().toString() + ".png",true);
            preimage.setTag(roundImageView.getTag());
            GetSaveImageDate();
            //护士信息

            LinearLayout nurseLinear = (LinearLayout) dialog.findViewById(R.id.set_ll_nurse_info);
            LinearLayout nurseparent = (LinearLayout) nurseLinear.getParent();
            //标题 
            TextView title = (TextView) dialog.findViewById(R.id.set_tv_title);
            title.setText("");
            //祝词 
            TextView content = (TextView) dialog.findViewById(R.id.set_tv_content);
            content.setText("");
            Random rand = new Random();
            //判断之前是否有护士信息，有则清除

            if (nurseLinear.getChildCount() > 0) {
                for (int i = nurseLinear.getChildCount() - 1; i >= 0; i--) {
                    nurseLinear.removeViewAt(i);
                }
            }

            if (nurseList != null) {
                boolean isBirthday = false;
                for (P_Nurse p_nurse : nurseList) {
                    //是否是护士生日
                    if (p_nurse.getBirthday() == new Date()) {
                        View nurinfo = (View) getResources().getLayout(R.layout.set_screensave_image_nurseinfo);
                        RoundImageView nurimg = (RoundImageView) nurinfo.findViewById(R.id.set_riv_nurse_img);

                        Glide.with(SettingMainPage.this).load(p_nurse.getThumbnail())
                                .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                                .into(nurimg);

                        TextView nurname = (TextView) nurinfo.findViewById(R.id.set_riv_nurse_name);
                        nurname.setText(p_nurse.getName());
                        TextView nurposition = (TextView) nurinfo.findViewById(R.id.set_riv_nurse_position);
                        nurposition.setText(p_nurse.getPosition());
                        nurseLinear.addView(nurinfo);
                        isBirthday = true;
                    }
                }
                if (isBirthday) {
                    title.setText(getResources().getString(R.string.set_ScreenSave_Birthday_Text));
                    content.setText(Blessing[rand.nextInt(10)]);
                }
            } else {
                nurseLinear.setVisibility(View.GONE);
            }
            //是否是护士节 
            Date today = new Date();
            if (today.getMonth() == 5 && today.getDay() == 12) {
                title.setText(getResources().getString(R.string.set_ScreenSave_Festival_Text));
                content.setText(Festival[rand.nextInt(10)]);
            }

            ImagePreview = (LinearLayout) dialog.findViewById(R.id.set_ll_previewlay);
            //左
            IconTextView preview_left = (IconTextView) dialog.findViewById(R.id.set_itv_preview_left);
            preview_left.setOnClickListener(new SettingImagePreviewLeft());
            //右
            IconTextView preview_right = (IconTextView) dialog.findViewById(R.id.set_itv_preview_right);
            preview_right.setOnClickListener(new SettingImagePreviewRight());
            //判断图片左右两边是否有图片
            if (Integer.parseInt(roundImageView.getTag().toString()) == 1) {
                preview_left.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_notimage, null));
                preview_right.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
            } else if (Integer.parseInt(roundImageView.getTag().toString()) == 12) {
                preview_left.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                preview_right.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_notimage, null));
            } else {
                preview_left.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                preview_right.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
            }
            //取消
            IconTextView cancel = (IconTextView) dialog.findViewById(R.id.set_itv_preview_cancel);
            cancel.setOnClickListener(new SettingCancelImagePreview());
            //选中
            IconTextView choose = (IconTextView) dialog.findViewById(R.id.set_itv_preview_choose);

            choose.setOnClickListener(new SettingImagePreviewChoose());
            //视图显示
            ImagePreview.setVisibility(View.VISIBLE);
            PreviewIsChoose();
//            ShowScreenSaveImage();
            dialog.show();
        }
    }

    //图片向左切换
    class SettingImagePreviewLeft implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            int index = Integer.parseInt(preimage.getTag().toString()) - 1;
            IconTextView iconTextView = (IconTextView) v;
            LinearLayout linearLayout = (LinearLayout) v.getParent();
            IconTextView right = (IconTextView) linearLayout.getChildAt(2);
            //图片向左移动
            if (index <= 12 && index >= 1) {
                iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                right.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                CreateImage(preimage, "set_image" + index + ".png",true);
                preimage.setTag(index);
                if (index <= 1) {
                    iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_notimage, null));
                }
            }
            PreviewIsChoose();
        }
    }

    //判断当前的图片是否被选中
    private void PreviewIsChoose() {
        IconTextView chooseitv = (IconTextView) dialog.findViewById(R.id.set_itv_preview_choose);

        if (IsExistenceIndex(preimage)) {
            chooseitv.setBackground(getResources().getDrawable(R.drawable.set_shape_view_screensave_preview_choose, null));
            chooseitv.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
        } else {
            chooseitv.setBackground(getResources().getDrawable(R.drawable.set_shape_view_screensavepreview_chooseorcanel, null));
            chooseitv.setTextColor(getResources().getColor(R.color.set_menu_uncheck, null));
        }
    }

    //图片向右切换
    class SettingImagePreviewRight implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            int index = Integer.parseInt(preimage.getTag().toString()) + 1;
            IconTextView iconTextView = (IconTextView) v;
            LinearLayout linearLayout = (LinearLayout) v.getParent();
            IconTextView left = (IconTextView) linearLayout.getChildAt(0);
            //图片向右移动
            if (index <= 12 && index >= 1) {
                iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                left.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                CreateImage(preimage, "set_image" + index + ".png",true);
                preimage.setTag(index);
                if (index >= 12) {
                    iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_notimage, null));
                }
            }
            PreviewIsChoose();
        }
    }

    //选中或取消显示选中 预览的屏保图片
    class SettingImagePreviewChoose implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            StringBuilder stringBuilder = new StringBuilder();
            if (IsExistenceIndex(preimage)) {
                if (ChooseScreenSaveImage.length() <= 1) {
                    ChooseScreenSaveImage = new String();
                } else {
                    int i = 0;
                    for (String str : ChooseScreenSaveImage.split(",")) {
                        if (str.isEmpty()) {
                            continue;
                        }
                        i++;
                        if (str.equals(preimage.getTag().toString())) {
                            continue;
                        }
                        stringBuilder.append(i == 1 ? str : "," + str);
                    }
                    ChooseScreenSaveImage = stringBuilder.toString();
                }
            } else {
                if (ChooseScreenSaveImage.length() == 0) {
                    stringBuilder.append(preimage.getTag());
                    ChooseScreenSaveImage = stringBuilder.toString();
                } else {
                    if (!IsExistenceIndex(preimage)) {
                        stringBuilder.append(ChooseScreenSaveImage.length() == 0 ? preimage.getTag() : "," + preimage.getTag());
                        ChooseScreenSaveImage += stringBuilder.toString();
                    }
                }
            }
            PreferenceUtils.setString("ScreenSaveImageData", ChooseScreenSaveImage);
            PreviewIsChoose();
        }
    }

    //取消预览显示
    class SettingCancelImagePreview implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            dialog.dismiss();
            IsPreview = false;
            CreateScreenSaveImage(false);
            PreferenceUtils.setString("ScreenSaveImageData", ChooseScreenSaveImage);
        }
    }

    //创建图片   isLarge 是否预览 或者全屏显示
    private void CreateImage(RoundImageView image, String filename, boolean isLarge) {
        InputStream inputStream = null;
        //获取访问assets下文件的对象
        assets = this.getActivity().getAssets();

        try {
            inputStream = assets.open(filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
        ViewGroup.LayoutParams params = image.getLayoutParams();
        BitmapFactory.Options options = BitmapUtils.readBitmapFromInputStream(inputStream, params.width, params.height);
        options.inTargetDensity = getResources().getDisplayMetrics().densityDpi;
        options.inDensity = DisplayMetrics.DENSITY_360;
        if (!isLarge)
            options.inPreferredConfig = Bitmap.Config.RGB_565;
        else {
            options.inDensity = DisplayMetrics.DENSITY_HIGH;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        }
        //回收图片
        BitmapDrawable bitmapDrawable = (BitmapDrawable) image.getDrawable();
        if (bitmapDrawable != null && !bitmapDrawable.getBitmap().isRecycled()) {
            bitmapDrawable.getBitmap().recycle();
        }
        if (!isLarge) {
            options.inJustDecodeBounds = true;
            BitmapUtils.createBitmapFromStream(inputStream, options);
            try {
                inputStream.reset();
            } catch (IOException e) {
            }
            options.inJustDecodeBounds = false;
            int whSq = image.getWidth() * image.getHeight();
            int inSampleSize = BitmapUtils.computeSampleSize(options, -1,
                    whSq);
            options.inSampleSize = inSampleSize;
            //显示图片
            image.setImageBitmap(BitmapUtils.createBitmapFromStream(inputStream, options));
        } else
            image.setImageBitmap(BitmapUtils.createBitmapFromStream(inputStream, options));

        //关闭输入流
        if (inputStream != null) {
            try {
                inputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    //选中和取消屏保图片
    class SettingChooseImageListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            LinearLayout linearLayout;
            if (v.getParent() instanceof FrameLayout) {
                FrameLayout frame = (FrameLayout) v.getParent();
                linearLayout = (LinearLayout) frame.getChildAt(1);
            } else {
                linearLayout = (LinearLayout) v.getParent();
            }

            StringBuilder stringBuilder = new StringBuilder();
            //保存选中的图片
            if (linearLayout.getVisibility() == View.INVISIBLE) {
                linearLayout.setVisibility(View.VISIBLE);
                if (ChooseScreenSaveImage.length() == 0) {
                    stringBuilder.append(v.getTag());
                    ChooseScreenSaveImage = stringBuilder.toString();
                } else {
                    if (!IsExistenceIndex(v)) {
                        stringBuilder.append("," + v.getTag());
                        ChooseScreenSaveImage += stringBuilder.toString();
                    }
                }
            } else {
                linearLayout.setVisibility(View.INVISIBLE);
                if (ChooseScreenSaveImage.length() < 1) {
                    ChooseScreenSaveImage = new String();
                } else {
                    int i = 0;
                    for (String str : ChooseScreenSaveImage.split(",")) {
                        i++;
                        if (str.equals(v.getTag().toString())) {
                            continue;
                        }
                        stringBuilder.append(i == 1 ? str : "," + str);
                    }
                    ChooseScreenSaveImage = stringBuilder.toString();
                }
            }
            PreferenceUtils.setString("ScreenSaveImageData", ChooseScreenSaveImage);
        }
    }

    //是否显示密码
    class SettingIsShowListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (IsShow.getText() == getResources().getText(R.string.set_LockScreen_Eye)) {
                pass4.setText(Password[3]);
                pass3.setText(Password[2]);
                pass2.setText(Password[1]);
                pass1.setText(Password[0]);
                IsShow.setText(getResources().getText(R.string.set_LockScreen_Eye_Show));
            } else {
                Password[0] = pass1.getText().toString();
                Password[1] = pass2.getText().toString();
                Password[2] = pass3.getText().toString();
                Password[3] = pass4.getText().toString();
                pass1.setText(Password[0] == "" ? "" : "*");
                pass2.setText(Password[1] == "" ? "" : "*");
                pass3.setText(Password[2] == "" ? "" : "*");
                pass4.setText(Password[3] == "" ? "" : "*");
                IsShow.setText(getResources().getText(R.string.set_LockScreen_Eye));
            }
        }
    }

    //删除密码
    class SettingDeleteListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (!StringUtils.isBlank(pass4.getText().toString())) {
                pass4.setText("");
                pass4.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                Password[3] = "";
                return;
            } else if (!StringUtils.isBlank(pass3.getText().toString())) {
                pass3.setText("");
                pass3.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                Password[2] = "";
                return;
            } else if (!StringUtils.isBlank(pass2.getText().toString())) {
                pass2.setText("");
                pass2.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                Password[1] = "";
                return;
            } else if (!StringUtils.isBlank(pass1.getText().toString())) {
                pass1.setText("");
                pass1.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_password, null));
                Password[0] = "";
                return;
            } else {
                return;
            }
        }
    }

    //保存密码
    class SettingFinishListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (!StringUtils.isBlank(pass1.getText().toString()) && !StringUtils.isBlank(pass2.getText().toString()) && !StringUtils.isBlank(pass3.getText().toString()) && !StringUtils.isBlank(pass4.getText().toString())) {
                StringBuilder stringBuilder = new StringBuilder();
                if (IsShow.getText() != getResources().getText(R.string.set_LockScreen_Eye)) {
                    Password[0] = pass1.getText().toString();
                    Password[1] = pass2.getText().toString();
                    Password[2] = pass3.getText().toString();
                    Password[3] = pass4.getText().toString();
                }
                stringBuilder.append(Password[0] + ',').append(Password[1] + ',').append(Password[2] + ',').append(Password[3]);
                PreferenceUtils.setString("SettingPassWordDataString", stringBuilder.toString());
                ToastUtils.showShort(R.string.set_LockScreen_SaveSuccess);
            } else {
                ToastUtils.showShort(R.string.set_LockScreen_SaveFile);
                //获取保存的密码
                GetSavePassWord();
                //输入保存的密码
                if(IsShow.getText() == getResources().getText(R.string.set_LockScreen_Eye))
                {
                    pass4.setText("*");
                    pass3.setText("*");
                    pass2.setText(Password[1]);
                    pass1.setText(Password[0]);
                }
                else
                {
                    pass4.setText(Password[3]);
                    pass3.setText(Password[2]);
                    pass2.setText(Password[1]);
                    pass1.setText(Password[0]);
                }
            }

        }
    }

    //密码赋值
    class SettingPassWordListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            IconTextView ict = (IconTextView) v;
            if (IsShow.getText() == getResources().getText(R.string.set_LockScreen_Eye)) {
                if (StringUtils.isBlank(pass1.getText().toString())) {
                    pass1.setText("*");
                    pass1.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    Password[0] = ict.getText().toString();
                    return;
                } else if (StringUtils.isBlank(pass2.getText().toString())) {
                    pass2.setText("*");
                    pass2.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    Password[1] = ict.getText().toString();
                    return;
                } else if (StringUtils.isBlank(pass3.getText().toString())) {
                    pass3.setText("*");
                    pass3.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    Password[2] = ict.getText().toString();
                    return;
                } else if (StringUtils.isBlank(pass4.getText().toString())) {
                    pass4.setText("*");
                    pass4.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    Password[3] = ict.getText().toString();
                    return;
                }
            } else {
                if (StringUtils.isBlank(pass1.getText().toString())) {
                    pass1.setText(ict.getText());
                    pass1.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    return;
                } else if (StringUtils.isBlank(pass2.getText().toString())) {
                    pass2.setText(ict.getText());
                    pass2.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    return;
                } else if (StringUtils.isBlank(pass3.getText().toString())) {
                    pass3.setText(ict.getText());
                    pass3.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    return;
                } else if (StringUtils.isBlank(pass4.getText().toString())) {
                    pass4.setText(ict.getText());
                    pass4.setBackground(getResources().getDrawable(R.color.libui_Transparent, null));
                    return;
                }
            }

        }
    }

    //锁屏开关
    class SettingSwitchListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            if (Up.getBackground() == null) {
                Up.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_shade, null));
                Down.setBackground(null);
                PassLay.setVisibility(View.VISIBLE);
                IsOpenLockScreen = true;
                PreferenceUtils.setString("IsShowLuckScreen", "true");
                but.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_radius, null));

            } else {
                Up.setBackground(null);
                PassLay.setVisibility(View.INVISIBLE);
                IsOpenLockScreen = false;
                PreferenceUtils.setString("IsShowLuckScreen", "false");
                Down.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_shade, null));
                but.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_down, null));
            }
        }
    }

    //实现CheckedTextView点击事件的监听器(切换界面)ScreenLockEvent
    class SettingMainListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            CheckedTextView check = (CheckedTextView) mRootView.findViewById(v.getId());
            if (check.equals(ScreenProtectButton)) {
                ScreenLockButton.setChecked(false);
                LuckScreen.setVisibility(View.GONE);
                ScreenSave.setVisibility(View.VISIBLE);
                ScreenLockButton.setTextColor(getResources().getColor(R.color.set_menu_uncheck, null));
                ScreenLockButton.setBackground(null);
                Promaptext.setText(R.string.set_ScreenProtect_Text);
            } else {
                ScreenSave.setVisibility(View.GONE);
                LuckScreen.setVisibility(View.VISIBLE);
                ScreenProtectButton.setChecked(false);
                ScreenProtectButton.setTextColor(getResources().getColor(R.color.set_menu_uncheck, null));
                ScreenProtectButton.setBackground(null);
                Promaptext.setText(R.string.set_LockScreen_Text);
            }
            check.setChecked(true);
            check.setVisibility(View.VISIBLE);
            check.setBackground(getResources().getDrawable(R.drawable.set_shape_view_menu_button, null));
            check.setTextColor(getResources().getColor(R.color.libcom_theme_titlebarbg_cheers_skin, null));
        }
    }

    //护士信息 
    List<P_Nurse> nurseList = Lists.newArrayList();

    @Subscribe()
    public void onEvent(Event.AllNurseEvent event) {
        if (event == null) {
            nurseList = Lists.newArrayList();
        } else {
            nurseList.clear();
            nurseList.addAll(event.p_nurses);
        }
    }

    //切换屏保图片
    @Subscribe()
    public void onEvent(Event.MinuteTimeEvent event) {
        if (event.time == null) {
            return;
        } else {
            if (Plat.IsScreenSave) {
                if (++ScreenSaveImageTime < 15) {
                    GetSaveImageDate();
                    RoundImageView imageView = (RoundImageView) dialog.findViewById(R.id.set_riv_ShowScreenSaveImage);
                    ScreenSaveImageIndex++;
                    if (ScreenSaveImageIndex >= ChooseScreenSaveImage.split(",").length)
                        ScreenSaveImageIndex = 0;
                    CreateImage(imageView, "set_image" + ChooseScreenSaveImage.split(",")[ScreenSaveImageIndex] + ".png",true);
                } else {
                    ClossDialog();
                }
            }
        }
    }

    //打开屏保或锁屏
    @Subscribe()
    public void onEvent(Event.ScreenLockEvent event) {
        //0 是30分钟锁屏  ，1   00:00点12：00点屏保事件
        if (event.lock == 0) {
            if (!Plat.IsScreenSave)
                ShowLockScreen();
            else {
                if (IsOpenLockScreen)
                    Plat.IsLockScreen = true;
            }
        } else if (event.lock == 1) {
            ShowScreenSaveImage();
        }
    }

    int ScreenSaveImageTime = 0;
    int ScreenSaveImageIndex = 0;

}
