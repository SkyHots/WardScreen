package com.cheerslife.tv.ui.form;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.ImageView;
import android.widget.TextView;

import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.tv.R;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.third.QRCodeUtil;

import java.util.List;

import am.widget.wraplayout.WrapLayout;

/**
 * Author:rent
 * date:2018/12/20
 * des:
 */
public class Manage {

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


    public static int dtp(float dpValue) {
        return DisplayUtils.dip2px(Plat.app, dpValue);
    }
}
