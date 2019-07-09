package com.cheerslife.utils.api;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.annotation.DrawableRes;
import android.support.annotation.NonNull;
import android.support.v7.widget.DividerItemDecoration;

public class RecyclerViewUtil {
    @NonNull
    public static DividerItemDecoration generateDividerItemDecoration(Context context,
                                                                      int orientation,
                                                                      @DrawableRes int drawable) {
        DividerItemDecoration itemDecoration = new DividerItemDecoration(context, orientation);
        itemDecoration.setDrawable(context.getResources().getDrawable(drawable));
        return itemDecoration;
    }

    @NonNull
    public static DividerItemDecoration generateDividerItemDecoration(Context context,
                                                                      int orientation,
                                                                      Drawable drawable) {
        DividerItemDecoration itemDecoration = new DividerItemDecoration(context, orientation);
        itemDecoration.setDrawable(drawable);
        return itemDecoration;
    }
}
