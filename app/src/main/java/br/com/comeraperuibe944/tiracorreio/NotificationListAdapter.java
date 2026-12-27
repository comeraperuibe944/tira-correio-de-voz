/*
 * Baseado em tjysdsg/notification_remover (GPL-3.0).
 */
package br.com.comeraperuibe944.tiracorreio;

import android.app.Notification;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationListAdapter extends RecyclerView.Adapter<NotificationListAdapter.ViewHolder> {

    public interface OnNotificationToggleListener {
        void onToggled(NotificationItem item, boolean hidden);
    }

    private final List<NotificationItem> visibleItems = new ArrayList<>();
    private final int notificationIconColor;
    private final OnNotificationToggleListener toggleListener;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final View root;
        private final CheckBox checkBox;
        private final ImageView icon;
        private final TextView appName;
        private final TextView statusBadge;
        private final TextView title;
        private final TextView detail;
        private final int iconColor;
        private final OnNotificationToggleListener toggleListener;

        public ViewHolder(View view, int iconColor, OnNotificationToggleListener toggleListener) {
            super(view);
            this.root = view;
            this.checkBox = view.findViewById(R.id.clear_notification_checkbox);
            this.icon = view.findViewById(R.id.notification_icon);
            this.appName = view.findViewById(R.id.app_name);
            this.statusBadge = view.findViewById(R.id.status_badge);
            this.title = view.findViewById(R.id.notification_title);
            this.detail = view.findViewById(R.id.notification_detail);
            this.iconColor = iconColor;
            this.toggleListener = toggleListener;
        }

        public void bind(NotificationItem item) {
            Context context = root.getContext();
            StatusBarNotification sbn = item.getSbn();
            Notification notification = sbn.getNotification();
            Bundle extras = notification != null ? notification.extras : null;

            boolean isHidden = !item.isActive();
            checkBox.setOnCheckedChangeListener(null);
            checkBox.setChecked(isHidden);

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                item.setActive(!isChecked);
                if (toggleListener != null) {
                    toggleListener.onToggled(item, isChecked);
                }
            });

            root.setOnClickListener(v -> checkBox.setChecked(!checkBox.isChecked()));

            Icon smallIcon = notification != null ? notification.getSmallIcon() : null;
            if (smallIcon != null) {
                smallIcon.setTint(iconColor);
                icon.setImageIcon(smallIcon);
                icon.setVisibility(View.VISIBLE);
            } else {
                icon.setImageResource(R.drawable.ic_launcher_foreground);
                icon.setVisibility(View.VISIBLE);
            }

            appName.setText(AppUtils.getAppName(context, sbn.getPackageName()));

            if (isHidden) {
                statusBadge.setVisibility(View.VISIBLE);
                statusBadge.setText(R.string.badge_hidden);
                statusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_hidden_text));
                statusBadge.setBackgroundResource(R.drawable.bg_badge_hidden);
            } else if (item.isLikelyVoicemail()) {
                statusBadge.setVisibility(View.VISIBLE);
                statusBadge.setText(R.string.badge_voicemail);
                statusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_voicemail_text));
                statusBadge.setBackgroundResource(R.drawable.bg_badge_voicemail);
            } else if (item.isOngoingOrFixed()) {
                statusBadge.setVisibility(View.VISIBLE);
                statusBadge.setText(R.string.badge_fixed);
                statusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_fixed_text));
                statusBadge.setBackgroundResource(R.drawable.bg_badge_fixed);
            } else {
                statusBadge.setVisibility(View.GONE);
            }

            CharSequence titleText = extras != null ? extras.getCharSequence(Notification.EXTRA_TITLE) : null;
            CharSequence bodyText = extras != null ? extras.getCharSequence(Notification.EXTRA_TEXT) : null;

            if (!TextUtils.isEmpty(titleText)) {
                title.setText(titleText);
                title.setVisibility(View.VISIBLE);
            } else {
                title.setVisibility(View.GONE);
            }

            if (!TextUtils.isEmpty(bodyText)) {
                detail.setText(bodyText);
                detail.setVisibility(View.VISIBLE);
            } else {
                detail.setVisibility(View.GONE);
            }

            root.setAlpha(isHidden ? 0.65f : 1.0f);
        }
    }

    public NotificationListAdapter(int notificationIconColor, OnNotificationToggleListener toggleListener) {
        this.notificationIconColor = notificationIconColor;
        this.toggleListener = toggleListener;
    }

    public void updateItems(List<NotificationItem> allItems, boolean showOnlyFixed) {
        visibleItems.clear();
        for (NotificationItem item : allItems) {
            if (!showOnlyFixed || item.isOngoingOrFixed() || item.isLikelyVoicemail() || !item.isActive()) {
                visibleItems.add(item);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.notification_item_view, parent, false);
        return new ViewHolder(view, notificationIconColor, toggleListener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(visibleItems.get(position));
    }

    @Override
    public int getItemCount() {
        return visibleItems.size();
    }
}
