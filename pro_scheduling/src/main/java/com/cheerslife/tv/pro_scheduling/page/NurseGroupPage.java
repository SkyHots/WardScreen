package com.cheerslife.tv.pro_scheduling.page;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.cheerslife.tv.pro_scheduling.R;

public class NurseGroupPage extends RecyclerView {


    public NurseGroupPage(@NonNull Context context) {
        super(context);
        init(context,null);
    }

    public NurseGroupPage(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context,attrs);
    }

    public NurseGroupPage(@NonNull Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context,attrs);
    }

    private void init(Context content, AttributeSet attrs) {
       View group=  LayoutInflater.from(content).inflate(R.layout.sch_nurse_scheding_group,this,true);

    }
}
