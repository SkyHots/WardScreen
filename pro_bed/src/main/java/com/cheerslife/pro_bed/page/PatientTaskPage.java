package com.cheerslife.pro_bed.page;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_PatientTask;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ToastUtils;
import com.yzq.zxinglibrary.encode.CodeCreator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * @Created by    fupp
 * @CreateTime 2019/11/29 16:10
 * 患者任务
 */

public class PatientTaskPage extends BaseFragment {

    private RecyclerView mRecyclerView;
    private MyAdapter mAdapter;

    List<P_PatientTask> mPatientTasks;
    private ImageView mImageView;
    private RelativeLayout mRLAudio;
    private IconTextView mAnimView;

    @Override
    protected void initWidget() {
        mPatientTasks = new ArrayList<>();
        mRootView.findViewById(R.id.patient_task_close).setOnClickListener(v -> UIService.getInstance().popBack());
        mRLAudio = mRootView.findViewById(R.id.rl_audio_play);
        mAnimView = mRootView.findViewById(R.id.itv_icon);
        mRLAudio.setOnClickListener(v -> playAudio((String) mRLAudio.getTag(), mAnimView));
        mImageView = mRootView.findViewById(R.id.iv_code_patient_task);

        mRecyclerView = mRootView.findViewById(R.id.rv_patient_task);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        mAdapter = new MyAdapter();
        mRecyclerView.setAdapter(mAdapter);

        HttpRestCloudService.GetPatientTaskList(new Callback<List<P_PatientTask>>() {
            @Override
            public void onSuccess(List<P_PatientTask> p_patientTasks) {
                if (p_patientTasks == null || p_patientTasks.size() == 0) {
                    Log.e(TAG, "患者任务列表为空: ");
                    mPatientTasks = new ArrayList<>();
                } else {
                    mPatientTasks = p_patientTasks;
                }
                mAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Throwable t) {
                ToastUtils.showShort(t.getMessage());
            }
        });


    }

    /*播放录音*/
    public void playAudio(String mFile, IconTextView view) {
        //如果第一个动画正在运行， 停止第一个播放其他的
        /*mAnimView = view;
        //播放动画
        mAnimView.setBackgroundResource(R.drawable.bed_play_anim_reverse);
        AnimationDrawable animation = (AnimationDrawable) mAnimView.getBackground();
        animation.start();

        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "云朵 - " +
                "孤独的牧羊人.mp3";
        //播放音频  完成后改回原来的background
        MediaPlayerManager.playSound(*//*mFile*//*path,
                mp -> {
                    animation.stop();
                    mAnimView.setBackgroundResource(R.drawable.adj_reverse);
                },
                msg -> {
                    ToastUtils.showShort(msg);
                    animation.stop();
                    mAnimView.setBackgroundResource(R.drawable.adj_reverse);
                });*/
    }

    // TODO: 2019/11/29 显示点击项的二维码
    private Bitmap generateCode() {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINA);
        String dynamicTimeString = format.format(new Date());
        //        ToastUtils.show(dynamicTimeString, Toast.LENGTH_SHORT);
        VLog.e("更新了二维码: " + dynamicTimeString);
        //设置二维码内容
        String content = Plat.BEDNO + "|" + dynamicTimeString;
        return CodeCreator.createQRCode(content, 400, 400, null);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_patient_task_page;
    }

    private static final String[] colorArray = {"#E67F22", "#27AE61", "#8E44AD", "#0086CD"};

    public class MyAdapter extends RecyclerView.Adapter {
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.bed_patient_task_list_item, viewGroup,
                    false);
            return new MyAdapter.ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            View itemView = viewHolder.itemView;
            GradientDrawable gradientDrawable = new GradientDrawable();
            float px = getContext().getResources().getDimension(R.dimen.dimen_6_px);
            if (i == 0) {
                gradientDrawable.setCornerRadii(new float[]{px, px, px, px, 0, 0, 0, 0});

            } else {
                gradientDrawable.setCornerRadii(new float[]{0, 0, 0, 0, 0, 0, 0, 0});
            }
            gradientDrawable.setColor(Color.parseColor(colorArray[i % 4]));
            itemView.setBackground(gradientDrawable);

            IconTextView taskIcon1 = itemView.findViewById(R.id.tv_task_icon1);
            TextView taskName = itemView.findViewById(R.id.tv_task_name);
            IconTextView taskIcon2 = itemView.findViewById(R.id.tv_task_icon2);
            TextView taskTime = itemView.findViewById(R.id.tv_task_time);
            TextView taskState = itemView.findViewById(R.id.tv_task_state);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mImageView.setImageBitmap(generateCode());
                }
            });
            if (mPatientTasks.size() == 0)
                return;
            P_PatientTask bean = mPatientTasks.get(i);
            taskName.setText(bean.getJobName());
            taskState.setText(bean.getJobType() == 0 ? "今日任务" : "临时任务");
            taskTime.setText(bean.getStartJobDateTime());

        }

        @Override
        public int getItemCount() {
            return /*mPatientTasks.size()*/20;
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

    }

    // TODO: 2019/12/2 播放语音


}
