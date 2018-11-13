package com.cheerslife.tv.ui.form;

import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.tv.R;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;

/**
 * Author:rent
 * date:2018/10/30
 * des:
 */
public class MainActivity extends BaseActivity {
    static final String FORM_KEY = "NurseForm";
    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }


    @Override
    protected void init() {
        FrameLayout frame = findViewById(R.id.main_fragment);
        getLayoutInflater().inflate(R.layout.bottom_navigation_layout, (ViewGroup) frame.getParent(), true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}
