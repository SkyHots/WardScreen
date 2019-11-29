package com.cheerslife.pro_bed.page;


import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientDayListing;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Created by    Administrator
 * @CreateTime 2019/8/30 17:07
 * 日消费
 */

public class DayCostPage extends BaseFragment implements View.OnClickListener {

    List<P_PatientDayListing> mP_patientDayListings = new ArrayList<>();
    private MyAdapter mAdapter;
    private String mStringDate;
    private boolean mIsRequesting;
    private TextView mTodayPay;

    @Override
    protected void initWidget() {
        mRootView.findViewById(R.id.day_cost_close).setOnClickListener(v -> UIService.getInstance().popBack());

        RecyclerView recyclerView = mRootView.findViewById(R.id.recyclerView_bed_day_cost);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        /*DividerItemDecoration divider = new DividerItemDecoration(getActivity(), DividerItemDecoration.VERTICAL);
        divider.setDrawable(ContextCompat.getDrawable(getActivity(), R.drawable.bed_cost_list_custom_divider));
        recyclerView.addItemDecoration(divider);*/
        mAdapter = new MyAdapter();
        recyclerView.setAdapter(mAdapter);

        mTodayPay = mRootView.findViewById(R.id.tv_today_cost);
        mStringDate = TimeUtils.SDF_DATE.format(new Date());
        mTodayPay.setText(mStringDate + "花费");
        TextView prePay = mRootView.findViewById(R.id.tv_pre_pay);
        TextView allCost = mRootView.findViewById(R.id.tv_all_cost);
        TextView balanceAmount = mRootView.findViewById(R.id.tv_balance_amount);
        HttpRestCloudService.GetPatientCost(new Callback<P_PatientCost>() {
            @Override
            public void onSuccess(P_PatientCost p_patientCost) {
                prePay.setText("预存：" + p_patientCost.getPrepaymentAmount() + "元");
                allCost.setText("消费：" + p_patientCost.getTotalConsumeAmount() + "元");
                balanceAmount.setText("余额：" + p_patientCost.getBalanceAmount() + "元");
            }

            @Override
            public void onFailure(Throwable t) {
                ToastUtils.showShort(t.getMessage());
            }
        });

        mIsRequesting = true;
        HttpRestCloudService.GetPatientDayListing(mStringDate, new Callback<List<P_PatientDayListing>>() {
            @Override
            public void onSuccess(List<P_PatientDayListing> p_patientDayListings) {
                mIsRequesting = false;
                if (p_patientDayListings == null || p_patientDayListings.size() == 0) {
                    mP_patientDayListings = new ArrayList<>();
                    Log.e(TAG, "日花费列表为空");
                } else {
                    mP_patientDayListings = p_patientDayListings;
                }
                mAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Throwable t) {
                mIsRequesting = false;
                ToastUtils.showShort(t.getMessage());
            }
        });

        mRootView.findViewById(R.id.tvLastDay).setOnClickListener(this);
        mRootView.findViewById(R.id.tv_day_cost).setOnClickListener(this);

    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_day_cost_page;
    }

    @Override
    public void onClick(View v) {
        if (mIsRequesting) {
            return;
        }
        int id = v.getId();
        if (id == R.id.tvLastDay) {
            try {
                long parse = TimeUtils.SDF_DATE.parse(mStringDate).getTime();
                mStringDate = TimeUtils.SDF_DATE.format(new Date(parse - 24 * 60 * 60 * 1000));
                mIsRequesting = true;
                HttpRestCloudService.GetPatientDayListing(mStringDate, new Callback<List<P_PatientDayListing>>() {
                    @Override
                    public void onSuccess(List<P_PatientDayListing> p_patientDayListings) {
                        mIsRequesting = false;
                        if (p_patientDayListings == null || p_patientDayListings.size() == 0) {
                            mP_patientDayListings = new ArrayList<>();
                            Log.e(TAG, "日花费列表为空");
                        } else {
                            mP_patientDayListings = p_patientDayListings;
                        }
                        mTodayPay.setText(mStringDate + "花费");
                        mAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        mIsRequesting = false;
                        ToastUtils.showShort(t.getMessage());
                    }
                });
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else if (id == R.id.tv_day_cost) {
            try {
                long parse = TimeUtils.SDF_DATE.parse(mStringDate).getTime();
                mStringDate = TimeUtils.SDF_DATE.format(new Date(parse + 24 * 60 * 60 * 1000));
                mIsRequesting = true;
                HttpRestCloudService.GetPatientDayListing(mStringDate, new Callback<List<P_PatientDayListing>>() {
                    @Override
                    public void onSuccess(List<P_PatientDayListing> p_patientDayListings) {
                        mIsRequesting = false;
                        if (p_patientDayListings == null || p_patientDayListings.size() == 0) {
                            mP_patientDayListings = new ArrayList<>();
                            Log.e(TAG, "日花费列表为空");
                        } else {
                            mP_patientDayListings = p_patientDayListings;
                        }
                        mTodayPay.setText(mStringDate + "花费");
                        mAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        mIsRequesting = false;
                        ToastUtils.showShort(t.getMessage());
                    }
                });
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    public class MyAdapter extends RecyclerView.Adapter {
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.bed_cost_list_item1, viewGroup, false);
            return new MyAdapter.ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            View itemView = viewHolder.itemView;
            TextView item = itemView.findViewById(R.id.tv_item);
            TextView unit = itemView.findViewById(R.id.tv_unit);
            TextView singlePrice = itemView.findViewById(R.id.tv_single_price);
            TextView allAmount = itemView.findViewById(R.id.tv_all_amount);
            TextView allCost = itemView.findViewById(R.id.tv_all_cost);
            TextView recordTime = itemView.findViewById(R.id.tv_record_time);

            P_PatientDayListing bean = mP_patientDayListings.get(i);
            item.setText(bean.getChargeItemName());
            unit.setText(bean.getUnit());
            singlePrice.setText(bean.getUnitPrice() + "");
            allAmount.setText(bean.getQuantity());
            allCost.setText(bean.getAmount() + "");
            recordTime.setText(bean.getRecordTime());
        }

        @Override
        public int getItemCount() {
            return mP_patientDayListings.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

    }

}
