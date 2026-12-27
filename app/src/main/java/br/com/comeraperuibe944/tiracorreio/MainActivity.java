/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MainActivity extends NotificationListenerActivity implements SwipeRefreshLayout.OnRefreshListener {

    private View rootContainer;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView notificationList;
    private NotificationListAdapter adapter;
    private NotificationListener notificationListener;
    private PermissionBottomSheet permissionBottomSheet;
    private TextView emptyStateView;
    private View voicemailBanner;
    private Button hideVoicemailButton;
    private boolean showOnlyFixed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        rootContainer = findViewById(R.id.root_container);
        swipeRefreshLayout = findViewById(R.id.swipe_layout);
        notificationList = findViewById(R.id.notification_list);
        emptyStateView = findViewById(R.id.no_items_prompt);
        voicemailBanner = findViewById(R.id.voicemail_banner);
        hideVoicemailButton = findViewById(R.id.btn_hide_voicemail);
        ChipGroup filterChipGroup = findViewById(R.id.filter_chip_group);

        swipeRefreshLayout.setOnRefreshListener(this);

        int iconColor = MaterialColors.getColor(
                this, com.google.android.material.R.attr.colorPrimary, Color.parseColor("#0F766E")
        );

        adapter = new NotificationListAdapter(iconColor, (item, hidden) -> {
            int messageRes = hidden ? R.string.toast_hidden : R.string.toast_restored;
            Snackbar.make(rootContainer, messageRes, Snackbar.LENGTH_SHORT).show();
        });
        notificationList.setLayoutManager(new LinearLayoutManager(this));
        notificationList.setAdapter(adapter);

        filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            showOnlyFixed = checkedIds.contains(R.id.chip_fixed);
            updateMainScreen();
        });

        hideVoicemailButton.setOnClickListener(v -> {
            if (notificationListener == null) return;
            int count = notificationListener.hideAllVoicemailNotifications();
            if (count > 0) {
                Snackbar.make(rootContainer, R.string.toast_voicemail_hidden, Snackbar.LENGTH_SHORT).show();
            }
        });

        permissionBottomSheet = new PermissionBottomSheet();
        permissionBottomSheet.setOnEnableClickListener(v -> jumpToNotificationServicePermissionSettingPage());
        permissionBottomSheet.setOnAppInfoClickListener(v -> openAppDetailsSettings());
        permissionBottomSheet.show(getSupportFragmentManager(), PermissionBottomSheet.TAG);
        permissionBottomSheet.hide(true);
    }

    @Override
    public void onRefresh() {
        if (notificationListener != null) {
            notificationListener.retrieveCurrentStatusBarNotifications();
            updateMainScreen();
        }
        swipeRefreshLayout.setRefreshing(false);
    }

    @Override
    protected void askForNotificationServicePermission(boolean needPermission) {
        if (permissionBottomSheet != null) {
            permissionBottomSheet.hide(!needPermission);
        }
    }

    @Override
    public void onNotificationListenerServiceStarted(NotificationListener listener) {
        this.notificationListener = listener;
        listener.retrieveCurrentStatusBarNotifications();
        listener.registerListenerCallback(l -> runOnUiThread(this::updateMainScreen));
        updateMainScreen();
    }

    @Override
    public void onNotificationListenerServiceStopped() {
        if (notificationListener != null) {
            notificationListener.clearListenerCallbacks();
        }
        notificationListener = null;
    }

    private void updateMainScreen() {
        if (notificationListener == null) return;

        List<NotificationItem> allItems = notificationListener.getAllNotifications();
        boolean hasActiveVoicemail = false;
        for (NotificationItem item : allItems) {
            if (item.isActive() && item.isLikelyVoicemail()) {
                hasActiveVoicemail = true;
                break;
            }
        }
        voicemailBanner.setVisibility(hasActiveVoicemail ? View.VISIBLE : View.GONE);

        adapter.updateItems(allItems, showOnlyFixed);

        if (adapter.getItemCount() == 0) {
            swipeRefreshLayout.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
            emptyStateView.setText(showOnlyFixed ? R.string.no_fixed_prompt : R.string.no_notifications_prompt);
        } else {
            swipeRefreshLayout.setVisibility(View.VISIBLE);
            emptyStateView.setVisibility(View.GONE);
        }
    }
}
