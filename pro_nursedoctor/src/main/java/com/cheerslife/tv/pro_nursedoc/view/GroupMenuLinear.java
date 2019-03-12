package com.cheerslife.tv.pro_nursedoc.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.graphics.drawable.shapes.Shape;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.view.MenuCustomLinear;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.page.NuDocPage;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.cheerslife.tv.pro_nursedoc.pojos.Group;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.List;
import java.util.Set;

/**
 * Author:rent
 * date:2018/11/13
 * des:
 */
public class GroupMenuLinear extends MenuCustomLinear {

    public GroupMenuLinear(Context context) {
        super(context);
    }

    public GroupMenuLinear(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GroupMenuLinear(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public GroupMenuLinear(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super.init(attrs, defStyleAttr, defStyleRes);
        content.removeAllViews();
    }

    public void setTitleText(String text) {
        ((TextView) findViewById(R.id.menu_title_text)).setText(text);
        ((TextView) findViewById(R.id.menu_title_text)).setTextSize(10);
    }

    public void setDuty(Group group) {
        setTitleText(group.userGroup.getGroupName());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT);
        params.setMargins(0, 0, 0, dtp(5));
        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(VERTICAL);
        container.setLayoutParams(params);
        Set<P_Nurse> list = group.getNurses();
        if (list != null) {
            GridLayout gridLayout = new GridLayout(getContext());
            gridLayout.setPadding(dtp(2), 0, dtp(2), 0);
            gridLayout.setColumnCount(3);
            for (P_Nurse doctor : list) {
                if (doctor != null)
                    gridLayout.addView(getDoc(doctor));
            }
            container.addView(gridLayout);
        }
        if (container.getChildCount() > 0) {
            View view = new View(getContext());
            LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dtp(1));
            view.setBackgroundColor(getResources().getColor(com.cheerslife.lib_common.R.color.libui_bg206, null));
            view.setLayoutParams(param);
            container.addView(view);
        }
        String[] beds = group.getBeds();
        if (beds != null) {
            GridLayout gridLayout = new GridLayout(getContext());
            gridLayout.setPadding(dtp(2), 0, dtp(2), 0);
            gridLayout.setColumnCount(6);
            for (String bed : beds) {
                if (bed != null)
                    gridLayout.addView(setBed(bed, group.getLevelColor(bed)));
            }
            container.addView(gridLayout);
        }
        content.addView(container, params);
    }

    public LinearLayout getDoc(P_Nurse doc) {
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(dtp(48)
                , ViewGroup.LayoutParams.WRAP_CONTENT);
        LinearLayout linearLayout = new LinearLayout(getContext());
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        linearLayout.setLayoutParams(params);
        linearLayout.setPadding(dtp(4), dtp(5), dtp(4), 0);

        LinearLayout.LayoutParams layoutParam = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dtp(40));
        FrameLayout frameLayout=new FrameLayout(getContext());
        frameLayout.setLayoutParams(layoutParam);
        /*android:layout_width="@dimen/dimen_33_px"
        android:layout_height="wrap_content"
        android:layout_marginStart="@dimen/dimen_4_px"
        android:layout_marginEnd="@dimen/dimen_4_px"
        android:layout_marginBottom="@dimen/dimen_4_px"
        android:layout_gravity="center"*/
        //护士头像
        RoundImageView imageView = new RoundImageView(getContext());
        imageView.setCurrMode(RoundImageView.MODE_ROUND);
        imageView.setCurrRound(10);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        FrameLayout.LayoutParams frameLayoutParam = new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, dtp(40));
        frameLayoutParam.gravity=Gravity.RIGHT|Gravity.BOTTOM;
        imageView.setLayoutParams(frameLayoutParam);
        Glide.with(getContext()).load(doc.getWorkPhoto())
                .apply(new RequestOptions()
                        .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                .into(imageView);
        //是否组长
        IconTextView iconTextView=new IconTextView(getContext());
        iconTextView.setText(getResources().getString(R.string.nudoc_Icon_groupLevenl));
        iconTextView.setTextSize(getResources().getDimension(R.dimen.dimen_for_sp_8_px));
        if(doc.auxSub!=null)
            iconTextView.setVisibility(View.VISIBLE);
        else
            iconTextView.setVisibility(View.GONE);
        iconTextView.setBackground(GetBackgroundDrwwable("#ff404040",100));
        FrameLayout.LayoutParams frameLayoutParam2 = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        frameLayoutParam2.gravity=Gravity.RIGHT|Gravity.BOTTOM;
        frameLayoutParam2.setMargins(0,0,3,3);
        iconTextView.setLayoutParams(frameLayoutParam2);
        iconTextView.setTextColor(getResources().getColor(R.color.nudoc_nurse_group_levenl,null));

        TextView nameTV = new TextView(getContext());
        nameTV.setTextColor(getResources().getColor(R.color.libui_text002, null));
        nameTV.setTextSize(9);
        LinearLayout.LayoutParams params1 = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT);
        params1.setMargins(0, dtp(3), 0, dtp(3));
        params1.gravity = Gravity.CENTER_HORIZONTAL;
        nameTV.setLayoutParams(params1);
        nameTV.setText(doc.getName());
        nameTV.setGravity(Gravity.CENTER_HORIZONTAL);
        nameTV.setLines(1);

        frameLayout.addView(imageView);
        frameLayout.addView(iconTextView);
        linearLayout.addView(frameLayout);
        linearLayout.addView(nameTV);
        return linearLayout;
    }

    public TextView setBed(String bed, String color) {
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        GridLayout.LayoutParams gl = new GridLayout.LayoutParams(ll);


        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT
                , ViewGroup.LayoutParams.WRAP_CONTENT);
        TextView textView = new TextView(getContext());
        textView.setMinWidth(dtp(21));
        textView.setPadding(0, dtp(2), 0, dtp(2));
        textView.setLines(1);
        textView.setBackground(getResources().getDrawable(R.drawable.nudoc_shape_bed_bg, null));
        if (StringUtils.isNotBlank(color))
            textView.setBackground(GetBackgroundDrwwable(color,3));
        textView.setText(bed);
        textView.setGravity(Gravity.CENTER);
        textView.setTextSize(9);

        gl.topMargin = dtp(5);
        gl.rightMargin = dtp(1);
        gl.leftMargin = dtp(2);
        textView.setLayoutParams(gl);
        return textView;
    }
    //动态生成Drawable
    private GradientDrawable GetBackgroundDrwwable(String color,float radius) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadii(new float[]{radius, radius, radius, radius, radius, radius, radius, radius});
        gradientDrawable.setColor(Color.parseColor(color));
        return gradientDrawable;
    }
    public void setTitleBg(int res) {
        title.setBackgroundResource(res);
    }

    public void setTitle(String title) {

    }

    private int dtp(int dp) {
        return DisplayUtils.dip2px(getContext(), dp);
    }

}
