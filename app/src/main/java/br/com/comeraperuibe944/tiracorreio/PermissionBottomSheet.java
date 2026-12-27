/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class PermissionBottomSheet extends BottomSheetDialogFragment {
    public static final String TAG = "PermissionBottomSheet";

    private BottomSheetBehavior<FrameLayout> dialogBehavior;
    private BottomSheetBehavior<View> behavior;
    private BottomSheetDialog dialog;
    private Button enableButton;
    private Button appInfoButton;
    private OnClickListener enableButtonCallback;
    private OnClickListener appInfoButtonCallback;
    private boolean shouldHide = true;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        View rootView = inflater.inflate(R.layout.service_permission_request_view, container, false);
        behavior = BottomSheetBehavior.from(rootView.findViewById(R.id.service_permission_bottom_sheet));
        Dialog rawDialog = getDialog();
        if (rawDialog instanceof BottomSheetDialog) {
            dialog = (BottomSheetDialog) rawDialog;
            dialogBehavior = dialog.getBehavior();
            dialogBehavior.setDraggable(false);
            dialog.setCancelable(false);
        }
        behavior.setDraggable(false);

        enableButton = rootView.findViewById(R.id.enable_button);
        appInfoButton = rootView.findViewById(R.id.app_info_button);
        return rootView;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (enableButton != null) {
            enableButton.setOnClickListener(v -> {
                if (enableButtonCallback != null) {
                    enableButtonCallback.onClick(v);
                }
            });
        }
        if (appInfoButton != null) {
            appInfoButton.setOnClickListener(v -> {
                if (appInfoButtonCallback != null) {
                    appInfoButtonCallback.onClick(v);
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateVisibility();
    }

    public void setOnEnableClickListener(OnClickListener listener) {
        this.enableButtonCallback = listener;
    }

    public void setOnAppInfoClickListener(OnClickListener listener) {
        this.appInfoButtonCallback = listener;
    }

    public void hide(boolean hide) {
        this.shouldHide = hide;
        if (behavior != null && dialog != null) {
            updateVisibility();
        }
    }

    private void updateVisibility() {
        if (behavior == null || dialog == null) return;
        if (shouldHide) {
            behavior.setState(BottomSheetBehavior.STATE_HIDDEN);
            dialog.hide();
        } else {
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            dialog.show();
        }
    }
}
