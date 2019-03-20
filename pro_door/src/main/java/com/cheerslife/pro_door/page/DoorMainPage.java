package com.cheerslife.pro_door.page;


import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_door.R;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2019/3/18
 * des:
 */
public class DoorMainPage extends BaseFragment {
    TextView door_main_office_num;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(DoorMainPage.this, mRootView);
        }
        door_main_office_num = mRootView.findViewById(R.id.door_main_office_num);
        SpannableString spannableString = new SpannableString("001室");
        spannableString.setSpan(new RelativeSizeSpan(3.5f), 0, 3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        door_main_office_num.setText(spannableString);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_main_layout;
    }
}
