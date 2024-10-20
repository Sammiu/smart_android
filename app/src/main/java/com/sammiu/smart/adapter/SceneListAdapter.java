package com.sammiu.smart.adapter;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.sammiu.smart.R;
import com.sammiu.smart.constants.SceneConstant;
import com.sammiu.smart.model.SceneModel;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SceneListAdapter extends RecyclerView.Adapter<SceneListAdapter.ViewHolder> {

    private final String TAG = SceneListAdapter.class.getSimpleName();
    private final Context context;
    private List<SceneModel> dataSource;
    private final int itemWidth;
    private final int spacing;
    private final Map<String, Integer> icons;
    private final Set<Integer> executingSet;

    private OnListItemListener itemListener;

    public SceneListAdapter(Context ctx, int spacing, List<SceneModel> data) {
        this.context = ctx;
        this.dataSource = data;
        this.spacing = spacing;
        this.executingSet = new HashSet<>();
        int screenWidth = ctx.getResources().getDisplayMetrics().widthPixels;
        this.itemWidth = (screenWidth - spacing * 3) / 2;
        this.icons = SceneConstant.getSceneIcons();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.scene_list_item, parent, false);
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.width = itemWidth;

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SceneModel item = dataSource.get(position);
        holder.itemText.setText(item.getName());
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.itemView.getLayoutParams();
        if ((position & 1) == 0) {
            params.setMargins(0, 0, spacing, spacing);
        } else {
            params.setMargins(0, 0, 0, spacing);
        }

        int iconResId = 0;
        String icon = item.getIcon();
        if (icons.containsKey(icon)) {
            iconResId = icons.get(icon);
        }
        int visibility = item.getTriggers().contains(SceneConstant.TRIGGER_SMART_DEVICE_TYPE) ? View.VISIBLE : View.GONE;
        holder.switchCompat.setVisibility(visibility);
        holder.switchCompat.setOnCheckedChangeListener(null);
        if (visibility == View.VISIBLE) {
            CompoundButton.OnCheckedChangeListener listener = new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (itemListener != null) {
                        itemListener.onToggleStatus(item, holder.switchCompat, this);
                    }
                }
            };
            holder.switchCompat.setChecked(item.isEnable());
            holder.switchCompat.setOnCheckedChangeListener(listener);
        }
        holder.iconView.setImageResource(iconResId);
        holder.itemView.setLayoutParams(params);
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getBindingAdapterPosition();
                Log.i(TAG, String.valueOf(pos));
                if (!executingSet.contains(pos)) {
                    executingSet.add(pos);
                    animateCard(v, pos);
                    if (itemListener != null) {
                        itemListener.onItemClick(item);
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

    public void updateDataSource(List<SceneModel> dataSource) {
        this.dataSource = dataSource;
        notifyDataSetChanged();
    }

    public void setItemListener(OnListItemListener itemListener) {
        this.itemListener = itemListener;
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
        scaleDownX.setDuration(250);
        scaleDownY.setDuration(250);
        scaleUpX.setDuration(250);
        scaleUpY.setDuration(250);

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

    public interface OnListItemListener {
        void onItemClick(SceneModel item);

        void onToggleStatus(SceneModel item, SwitchCompat switchCompat, CompoundButton.OnCheckedChangeListener listener);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemText;
        ImageView iconView;
        SwitchCompat switchCompat;

        public ViewHolder(View itemView) {
            super(itemView);

            itemText = itemView.findViewById(R.id.txt_name);
            iconView = itemView.findViewById(R.id.icon);
            switchCompat = itemView.findViewById(R.id.switch_compat);
        }
    }
}
