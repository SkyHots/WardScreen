package com.cheerslife.tv.pro_nursing.page;

import android.graphics.Rect;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.utils.api.DisplayUtils;

import butterknife.BindView;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public class NursePage extends HeadPage {

    @BindView(R.id.fragment_home_recyc)
    RecyclerView fragment_home_recyc;

    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }


    @Override
    protected int getLayoutId() {
        return R.layout.nurse_fragment_home_;
    }

    @Override
    protected void initWidget() {
        super.initWidget();
        initDefaultwidget();
        fragment_home_recyc = mRootView.findViewById(R.id.fragment_home_recyc);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 6);
        fragment_home_recyc.setLayoutManager(gridLayoutManager);
        fragment_home_recyc.setAdapter(new NurseItemAdapter());
        fragment_home_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                super.getItemOffsets(outRect, view, parent, state);
                outRect.bottom = DisplayUtils.dip2px(NursePage.this.getActivity(), 6);
                int index = parent.getChildAdapterPosition(view);
                if (index % 6 != 0)
                    outRect.left = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
                if (index % 6 != 5)
                    outRect.right = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);

            }
        });
    }

    class NurseItemAdapter extends RecyclerView.Adapter {

        class ViewHolder extends RecyclerView.ViewHolder {

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = NursePage.this.mInflater.inflate(R.layout.nurse_menu_item, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {

        }

        @Override
        public int getItemCount() {
            return 40;
        }
    }
}
