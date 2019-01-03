package com.cheerslife.lib_common.dialog;

import android.app.Dialog;

public class DialogDismissEvent {
    private Dialog dialog;

    public DialogDismissEvent(Dialog dialog) {
        this.dialog = dialog;
    }

    public Dialog getDialog() {
        return dialog;
    }
}
