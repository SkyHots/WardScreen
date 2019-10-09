package com.cheerslife.pro_bed.page;


import android.support.annotation.NonNull;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_bed.BedPageKey;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;

/**
 * @Created by    Administrator
 * @CreateTime 2019/8/30 11:35
 * 花费清单
 */
public class CostListPage extends BaseFragment {

    @Override
    protected void initWidget() {
        mRootView.findViewById(R.id.cost_list_close).setOnClickListener(v -> UIService.getInstance().popBack());
        mRootView.findViewById(R.id.tv_day_cost).setOnClickListener(v -> UIService.getInstance().postPage(BedPageKey.DayCostPage));

        RecyclerView recyclerView = mRootView.findViewById(R.id.recyclerView_bed_cost_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        /*DividerItemDecoration divider = new DividerItemDecoration(getActivity(), DividerItemDecoration.VERTICAL);
        divider.setDrawable(ContextCompat.getDrawable(getActivity(), R.drawable.bed_cost_list_custom_divider));
        recyclerView.addItemDecoration(divider);*/
        recyclerView.setAdapter(new MyAdapter());
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_cost_list_page;
    }


    public class MyAdapter extends RecyclerView.Adapter {
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.bed_cost_list_item1, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            View itemView = viewHolder.itemView;
        }

        @Override
        public int getItemCount() {
            return 20;
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

    }

}
