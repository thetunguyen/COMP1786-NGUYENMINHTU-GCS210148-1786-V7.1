package com.coursework1786.eventmanager.ui;

import android.app.Dialog;
import android.view.WindowManager;

public final class Dialogs {

    private Dialogs() {
    }

    public static void fit(Dialog dialog) {
        if (dialog.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.height = (int) (dialog.getContext().getResources().getDisplayMetrics().heightPixels * 0.92);
        dialog.getWindow().setAttributes(params);
    }
}