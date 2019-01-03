package com.cheerslife.lib_common.dialog;

import android.app.Dialog;

public class DialogShowEvent {
    private Dialog dialog;

    public DialogShowEvent(Dialog dialog) {
        this.dialog = dialog;
    }

    public Dialog getDialog() {
        return dialog;
    }
}
