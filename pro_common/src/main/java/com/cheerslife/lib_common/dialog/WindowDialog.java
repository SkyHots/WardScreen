package com.cheerslife.lib_common.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;

import com.cheerslife.utils.third.EventUtils;

public class WindowDialog extends Dialog {
    public WindowDialog(Context context) {
        super(context);
    }

    public WindowDialog(Context context, int themeResId) {
        super(context, themeResId);
    }

    protected WindowDialog(Context context, boolean cancelable, DialogInterface.OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }

    @Override
    public void show() {
        super.show();
        EventUtils.postEvent(new DialogShowEvent(this));
    }

    @Override
    public void dismiss() {
        super.dismiss();
        EventUtils.postEvent(new DialogDismissEvent(this));
    }
}
