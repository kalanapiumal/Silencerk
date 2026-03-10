package com.appsilencer.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.appsilencer.app.R;
import com.appsilencer.app.model.AppInfo;
import com.appsilencer.app.utils.AppUtils;

import java.util.List;

public class AppPickerAdapter extends RecyclerView.Adapter<AppPickerAdapter.ViewHolder> {

    public interface OnAppToggleListener {
        void onToggle(AppInfo appInfo, boolean isChecked);
    }

    private List<AppInfo> apps;
    private final OnAppToggleListener listener;

    public AppPickerAdapter(List<AppInfo> apps, OnAppToggleListener listener) {
        this.apps = apps;
        this.listener = listener;
    }

    public void updateList(List<AppInfo> newApps) {
        this.apps = newApps;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_app, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppInfo app = apps.get(position);
        holder.tvName.setText(app.getAppName());
        holder.tvPackage.setText(app.getPackageName());
        holder.ivIcon.setImageDrawable(AppUtils.getAppIcon(holder.itemView.getContext(), app.getPackageName()));

        holder.cbSilence.setOnCheckedChangeListener(null);
        holder.cbSilence.setChecked(app.isSilenced());
        holder.cbSilence.setOnCheckedChangeListener((btn, checked) -> {
            app.setSilenced(checked);
            listener.onToggle(app, checked);
        });

        holder.itemView.setOnClickListener(v -> {
            holder.cbSilence.toggle();
        });
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName, tvPackage;
        CheckBox cbSilence;

        ViewHolder(View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_app_icon);
            tvName = itemView.findViewById(R.id.tv_app_name);
            tvPackage = itemView.findViewById(R.id.tv_package_name);
            cbSilence = itemView.findViewById(R.id.cb_silence);
        }
    }
}
