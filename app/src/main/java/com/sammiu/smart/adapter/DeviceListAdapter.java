package com.sammiu.smart.adapter;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sammiu.smart.R;
import com.sammiu.smart.manager.DeviceIconManager;
import com.sammiu.smart.model.DeviceModel;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DeviceListAdapter extends RecyclerView.Adapter<DeviceListAdapter.ViewHolder> {

    private final Context context;
    private final int itemWidth;
    private final int spacing;
    private final Set<Integer> executingSet;
    private List<DeviceModel> dataSource;
    private OnClickListener listener;

    public DeviceListAdapter(Context context, int spacing, List<DeviceModel> devices) {
        this.context = context;
        this.dataSource = devices;
        this.spacing = spacing;
        this.executingSet = new HashSet<>();
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        this.itemWidth = (screenWidth - spacing * 3) / 2;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.device_list_item, parent, false);
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.width = itemWidth;

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        if ((position & 1) == 0) {
            params.setMargins(0, 0, spacing, spacing);
        } else {
            params.setMargins(0, 0, 0, spacing);
        }
        DeviceModel item = dataSource.get(position);
        int iconRes = DeviceIconManager.getIconForDeviceType(item.getCategoryKey());
        holder.txtName.setText(item.getName());
        holder.txtSName.setText(TextUtils.isEmpty(item.getsName()) ? context.getString(R.string.unbound) : item.getsName());
        holder.iconView.setImageResource(iconRes);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getBindingAdapterPosition();
                if (!executingSet.contains(pos)) {
                    executingSet.add(pos);
                    animateCard(v, pos);

                    if (listener != null) {
                        listener.onClickCardItem(item, pos);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        if (dataSource == null) {
            return 0;
        }
        return dataSource.size();
    }

    public void setOnClickListener(OnClickListener listener) {
        this.listener = listener;
    }

    public void updateDataSource(List<DeviceModel> data) {
        this.dataSource = data;
        notifyDataSetChanged();
    }

    public void clear() {
        if (this.dataSource != null) {
            this.dataSource.clear();
            notifyItemRangeRemoved(0, this.dataSource.size());
        }
    }

    // 实现缩小和恢复的动画效果
    private void animateCard(View view, final int position) {
        // 创建缩小动画
        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 0.9f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 0.9f);

        // 创建恢复动画
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1f);

        // 设置动画时间
        scaleDownX.setDuration(150);
        scaleDownY.setDuration(150);
        scaleUpX.setDuration(150);
        scaleUpY.setDuration(150);

        // 将缩小和恢复动画组合起来
        AnimatorSet scaleDown = new AnimatorSet();
        AnimatorSet scaleUp = new AnimatorSet();

        // 首先执行缩小动画，然后执行恢复动画
        scaleDown.play(scaleDownX).with(scaleDownY);
        scaleUp.play(scaleUpX).with(scaleUpY).after(scaleDown);

        // 为动画添加监听器
        scaleUp.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                executingSet.remove(position);
            }
        });

        // 启动动画
        scaleUp.start();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName;
        TextView txtSName;
        ImageView iconView;

        public ViewHolder(View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txt_name);
            txtSName = itemView.findViewById(R.id.txt_space_name);
            iconView = itemView.findViewById(R.id.icon_view);
        }
    }

    public interface OnClickListener {
        void onClickCardItem(DeviceModel item, int position);
    }
}
