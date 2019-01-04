package com.cheerslife.tv.pro_nursing.view;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.cheerslife.lib_common.view.MenuCustomLinear;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/8
 * des:
 */
public class NurseMenuCustomLinear<E> extends MenuCustomLinear {
    public NurseMenuCustomLinear(Context context) {
        super(context);
    }

    public NurseMenuCustomLinear(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public NurseMenuCustomLinear(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public NurseMenuCustomLinear(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    ListView listView;

    @Override
    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super.init(attrs, defStyleAttr, defStyleRes);
        listView = findViewById(R.id.menu_content_listview);
    }

    private BaseAdapter baseAdapter;
    List<E> list;
    short[] shorts;

    public void setEditView(BaseAdapter baseAdapter, List<E> list, short[] shorts) {
        this.baseAdapter = baseAdapter;
        this.list = list;
        this.shorts = shorts;
//        title
        View view = new View(getContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 5);
        params.weight = 1;
        view.setLayoutParams(params);
        title.setPadding(title.getPaddingStart(), title.getPaddingTop(), dtp(4), title.getPaddingBottom());
        title.addView(view);

        View.OnTouchListener touchListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                gestureDetector.onTouchEvent(event);
                return true;
            }

            GestureDetector gestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() {

                /**
                 * 发生确定的单击时执行
                 * @param e
                 * @return
                 */
                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {//单击事件
                    return super.onSingleTapConfirmed(e);
                }

                /**
                 * 双击发生时的通知
                 * @param e
                 * @return
                 */
                @Override
                public boolean onDoubleTap(MotionEvent e) {//双击事件
                    View view = title.getChildAt(title.getChildCount() - 1);
                    if (view instanceof LinearLayout) {
                        ObjectAnimator[] addObj = (ObjectAnimator[]) view.getTag();
                        if (addObj[0].isRunning() || addObj[1].isRunning())
                            return super.onDoubleTap(e);
                        else {
                            if (view.getAlpha() < 1) {
                                addObj[0].start();
                            } else {
                                addObj[1].start();
                                for (int i = 0; i < layout.getChildCount(); i++) {
                                    ((IconTextView) layout.getChildAt(i)).setTextColor(getResources().getColor(R.color.libui_Black_7, null));
                                }
                                shorts[0] = 0;
                                baseAdapter.notifyDataSetChanged();
                            }
                        }
                    }
                    return super.onDoubleTap(e);
                }

                /**
                 * 双击手势过程中发生的事件，包括按下、移动和抬起事件
                 * @param e
                 * @return
                 */
                @Override
                public boolean onDoubleTapEvent(MotionEvent e) {
                    return super.onDoubleTapEvent(e);
                }
            });
        };

        title.setOnTouchListener(touchListener);
        View.OnClickListener onClickListener = v -> {
            if (layout.getAlpha() < 1)
                return;
            for (int i = 0; i < layout.getChildCount(); i++) {
                ((IconTextView) layout.getChildAt(i)).setTextColor(getResources().getColor(R.color.libui_Black_7, null));
            }
            ((TextView) v).setTextColor(getResources().getColor(R.color.libui_White, null));
            if ("add".equals((String) v.getTag())) {
                shorts[0] = 1;
                baseAdapter.notifyDataSetChanged();
            } else if ("update".equals((String) v.getTag())) {
                shorts[0] = 2;
                baseAdapter.notifyDataSetChanged();
            } else if ("del".equals((String) v.getTag())) {
                shorts[0] = 3;
                baseAdapter.notifyDataSetChanged();
            }

        };
        int paddding = dtp(5);
        LinearLayout.LayoutParams prams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        prams.gravity = Gravity.CENTER_VERTICAL;
        layout = new LinearLayout(getContext());
        layout.setLayoutParams(new LinearLayout.LayoutParams(prams));
        layout.setTag(new ObjectAnimator[]{ObjectAnimator.ofFloat(layout, "alpha", 0.2f, 1f).setDuration(600),
                ObjectAnimator.ofFloat(layout, "alpha", 1f, 0.2f).setDuration(600)});
        layout.setAlpha(0.2f);
        add = new IconTextView(getContext());
        add.setTag("add");
        add.setLayoutParams(new LinearLayout.LayoutParams(prams));
        add.setPadding(paddding, paddding, paddding, paddding);
        add.setText(getResources().getString(R.string.libui_add));
        add.setTextSize(10);
        add.performClick();
        add.setTextColor(getResources().getColor(R.color.libui_Black_7, null));
        add.setOnClickListener(onClickListener);
        layout.addView(add);
        if (list == null) {
            update = new IconTextView(getContext());
            update.setTag("update");
            update.setLayoutParams(new LinearLayout.LayoutParams(prams));
            update.setPadding(paddding, paddding, paddding, paddding);
            update.setText(getResources().getString(R.string.libui_edit));
            update.setTextSize(10);
            update.setTextColor(getResources().getColor(R.color.libui_Black_7, null));
            update.setOnClickListener(onClickListener);
            layout.addView(update);
        }
        del = new IconTextView(getContext());
        del.setTag("del");
        del.setLayoutParams(new LinearLayout.LayoutParams(prams));
        del.setPadding(paddding, paddding, paddding, paddding);
        del.setText(getResources().getString(R.string.libui_del));
        del.setTextSize(10);
        del.setOnClickListener(onClickListener);
        del.setTextColor(getResources().getColor(R.color.libui_Black_7, null));
        layout.addView(del);
        title.addView(layout);
    }

    public LinearLayout layout;
    public IconTextView add, update, del;

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(getContext(), dpValue);
    }

    public interface CRUDClickListeren {
        void doCRUD();
    }
}

