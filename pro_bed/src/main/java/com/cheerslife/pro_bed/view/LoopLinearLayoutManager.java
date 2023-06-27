package com.cheerslife.pro_bed.view;

import android.content.Context;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;

public class LoopLinearLayoutManager extends LinearLayoutManager {
    private boolean mIsLoopEnabled = true;

    public LoopLinearLayoutManager(Context context) {
        super(context);
    }

    public LoopLinearLayoutManager(Context context, int orientation, boolean reverseLayout) {
        super(context, orientation, reverseLayout);
    }

    public void setLoopEnabled(boolean enabled) {
        mIsLoopEnabled = enabled;
    }

    @Override
    public int scrollHorizontallyBy(int dx, RecyclerView.Recycler recycler, RecyclerView.State state) {
        if (mIsLoopEnabled && getChildCount() > 0) {
            int leftItemPosition = getPosition(getChildAt(0));
            int rightItemPosition = getPosition(getChildAt(getChildCount() - 1));
            int itemCount = getItemCount();
            View leftView = getChildAt(0);
            View rightView = getChildAt(getChildCount() - 1);
            int leftEdge = getDecoratedLeft(leftView);
            int rightEdge = getDecoratedRight(rightView);
            int width = getWidth();

            if (dx > 0 && rightItemPosition == itemCount - 1) {
                if (rightEdge + dx <= width) {
                    dx = width - rightEdge;
                }
            } else if (dx < 0 && leftItemPosition == 0) {
                if (leftEdge + dx >= 0) {
                    dx = -leftEdge;
                }
            }
        }
        return super.scrollHorizontallyBy(dx, recycler, state);
    }

    @Override
    public int scrollVerticallyBy(int dy, RecyclerView.Recycler recycler, RecyclerView.State state) {
        if (mIsLoopEnabled && getChildCount() > 0) {
            int topItemPosition = getPosition(getChildAt(0));
            int bottomItemPosition = getPosition(getChildAt(getChildCount() - 1));
            int itemCount = getItemCount();
            View topView = getChildAt(0);
            View bottomView = getChildAt(getChildCount() - 1);
            int topEdge = getDecoratedTop(topView);
            int bottomEdge = getDecoratedBottom(bottomView);
            int height = getHeight();

            if (dy > 0 && bottomItemPosition == itemCount - 1) {
                if (bottomEdge + dy <= height) {
                    dy = height - bottomEdge;
                }
            } else if (dy < 0 && topItemPosition == 0) {
                if (topEdge + dy >= 0) {
                    dy = -topEdge;
                }
            }
        }

        return super.scrollVerticallyBy(dy, recycler, state);
    }
}