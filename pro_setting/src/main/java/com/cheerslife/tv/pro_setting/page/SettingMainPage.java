package com.cheerslife.tv.pro_setting.page;


import android.app.Dialog;
import android.content.DialogInterface;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Icon;
import android.view.View;
import android.widget.CheckedTextView;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.tv.pro_setting.R;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.ToastUtils;

import java.io.IOException;
import java.io.InputStream;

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
    //密码
    TextView pass1;
    TextView pass2;
    TextView pass3;
    TextView pass4;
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
    //
    Dialog dialog;
    //屏保图片
    RoundImageView preimage;

    @Override
    protected int getLayoutId() {
        return R.layout.set_menu_page;
    }

    @Override
    protected void initWidget() {
        //菜单
        ScreenProtectButton = (CheckedTextView) mRootView.findViewById(R.id.ScreenProtectButton);
        ScreenLockButton = (CheckedTextView) mRootView.findViewById(R.id.ScreenLockButton);
        Promaptext = (TextView) mRootView.findViewById(R.id.set_tv_prompt);
        FLContent = (FrameLayout) mRootView.findViewById(R.id.set_fl_content);
        dialog = new Dialog(SettingMainPage.this.getActivity(), R.style.set_dialog_fullscreen);
        //创建屏保图片
        CreateScreenSaveImage(true);

        //界面布局
        PassLay = (LinearLayout) mRootView.findViewById(R.id.set_ll_setingpass);
        LuckScreen = (LinearLayout) mRootView.findViewById(R.id.set_lockscreen_page);
        ScreenSave = (GridLayout) mRootView.findViewById(R.id.set_screensave_page);
        //锁屏开关
        but = (View) mRootView.findViewById(R.id.set_bt_switch);
        Up = (TextView) mRootView.findViewById(R.id.set_tv_open);
        Down = (TextView) mRootView.findViewById(R.id.set_tv_close);

        //是否开启锁屏
        if (Boolean.parseBoolean(PreferenceUtils.getString("IsShowLuckScreen", null))) {
            Up.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_shade, null));
            Down.setBackground(null);
            PassLay.setVisibility(View.VISIBLE);
            but.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_radius, null));
        }
        //获取保存的密码
        String getPass = PreferenceUtils.getString("SettingPassWordDataString", null);
        if (!(getPass == null) && getPass.length() == 7) {
            for (int i = 0; i < 4; i++) {
                Password[i] = (String) getPass.split(",")[i];
            }
        }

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

        //预览左右按钮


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
        //菜单按钮
        ScreenProtectButton.setOnClickListener(new SettingMainListener());
        ScreenLockButton.setOnClickListener(new SettingMainListener());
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
        if(isCreate)
        {
            ChooseScreenSaveImage = PreferenceUtils.getString("ScreenSaveImageData", null);
            image1 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image1);
            CreateImage(image1, "set_image1.jpg");
            image1.setTag("1");

            image2 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image2);
            CreateImage(image2, "set_image2.jpg");
            image2.setTag("2");

            image3 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image3);
            CreateImage(image3, "set_image3.jpg");
            image3.setTag("3");

            image4 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image4);
            CreateImage(image4, "set_image4.jpg");
            image4.setTag("4");

            image5 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image5);
            CreateImage(image5, "set_image5.jpg");
            image5.setTag("5");

            image6 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image6);
            CreateImage(image6, "set_image6.jpg");
            image6.setTag("6");

            image7 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image7);
            CreateImage(image7, "set_image7.jpg");
            image7.setTag("7");

            image8 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image8);
            CreateImage(image8, "set_image8.jpg");
            image8.setTag("8");

            image9 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image9);
            CreateImage(image9, "set_image9.jpg");
            image9.setTag("9");

            image10 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image10);
            CreateImage(image10, "set_image10.jpg");
            image10.setTag("10");

            image11 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image11);
            CreateImage(image11, "set_image11.jpg");
            image11.setTag("11");

            image12 = (RoundImageView) mRootView.findViewById(R.id.set_riv_image12);
            CreateImage(image12, "set_image12.jpg");
            image12.setTag("12");
        }
        if(ChooseScreenSaveImage==null)//2018/12/7 报空指针 rent添加
            return;
        GetSaveScreenSaveImage(image1, ChooseScreenSaveImage.contains(image1.getTag().toString()));

        GetSaveScreenSaveImage(image2, ChooseScreenSaveImage.contains(image2.getTag().toString()));

        GetSaveScreenSaveImage(image3, ChooseScreenSaveImage.contains(image3.getTag().toString()));

        GetSaveScreenSaveImage(image4, ChooseScreenSaveImage.contains(image4.getTag().toString()));

        GetSaveScreenSaveImage(image5, ChooseScreenSaveImage.contains(image5.getTag().toString()));

        GetSaveScreenSaveImage(image6, ChooseScreenSaveImage.contains(image6.getTag().toString()));

        GetSaveScreenSaveImage(image7, ChooseScreenSaveImage.contains(image7.getTag().toString()));

        GetSaveScreenSaveImage(image8, ChooseScreenSaveImage.contains(image8.getTag().toString()));

        GetSaveScreenSaveImage(image9, ChooseScreenSaveImage.contains(image9.getTag().toString()));

        GetSaveScreenSaveImage(image10, ChooseScreenSaveImage.contains(image10.getTag().toString()));

        GetSaveScreenSaveImage(image11, ChooseScreenSaveImage.contains(image11.getTag().toString()));

        GetSaveScreenSaveImage(image12, ChooseScreenSaveImage.contains(image12.getTag().toString()));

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
        if (isChoose) {
            if (linearLayout.getVisibility() == View.INVISIBLE) {
                linearLayout.setVisibility(View.VISIBLE);
            } else {
                linearLayout.setVisibility(View.INVISIBLE);
            }
        }
        IconTextView preview = (IconTextView) linearLayout.getChildAt(0);
        preview.setOnClickListener(new SettingPreviewListener());
    }

    //显示屏保预览
    class SettingPreviewListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            FrameLayout frameLayout = (FrameLayout) v.getParent().getParent();
            RoundImageView roundImageView = (RoundImageView) frameLayout.getChildAt(0);

            dialog.setContentView(R.layout.set_screensave_preview_page);
            preimage = (RoundImageView) dialog.findViewById(R.id.set_riv_ShowScreenSaveImage);
            preimage.setTag(roundImageView.getTag());

            CreateImage(preimage, "set_image" + roundImageView.getTag().toString() + ".jpg");
            preimage.setTag(roundImageView.getTag());
            dialog.show();
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {

                }
            });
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
            if (index <= 12 && index >= 1) {
                iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                right.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                CreateImage(preimage, "set_image" + index + ".jpg");
                preimage.setTag(index);
                if (index <= 1) {
                    iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_notimage, null));
                }
            }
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
            if (index <= 12 && index >= 1) {
                iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                left.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_existimage, null));
                CreateImage(preimage, "set_image" + index + ".jpg");
                preimage.setTag(index);
                if (index >= 12) {
                    iconTextView.setTextColor(getResources().getColor(R.color.set_screensaveimage_preview_notimage, null));
                }
            }
        }
    }

    //选中预览的屏保图片
    class SettingImagePreviewChoose implements View.OnClickListener {
        @Override
        public void onClick(View v) {

        }
    }

    //取消预览显示
    class SettingCancelImagePreview implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            dialog.dismiss();

        }
    }

    //创建图片
    private void CreateImage(RoundImageView image, String filename) {
        InputStream inputStream = null;
        try {
            //获取访问assets下文件的对象
            assets = this.getActivity().getAssets();
            inputStream = assets.open(filename);
        } catch (Exception e) {
            e.printStackTrace();
        }

        //回收图片
        BitmapDrawable bitmapDrawable = (BitmapDrawable) image.getDrawable();
        if (bitmapDrawable != null && !bitmapDrawable.getBitmap().isRecycled()) {
            bitmapDrawable.getBitmap().recycle();
        }

        //显示图片
        image.setImageBitmap(BitmapFactory.decodeStream(inputStream));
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
                    if (!ChooseScreenSaveImage.contains(v.getTag().toString())) {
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
                PreferenceUtils.setString("IsShowLuckScreen", "true");
                but.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_radius, null));

            } else {
                Up.setBackground(null);
                PassLay.setVisibility(View.INVISIBLE);
                PreferenceUtils.setString("IsShowLuckScreen", "false");
                Down.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_shade, null));
                but.setBackground(getResources().getDrawable(R.drawable.set_shape_view_lockscreen_button_down, null));
            }
        }
    }

    //实现CheckedTextView点击事件的监听器(切换界面)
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


}
