package com.sammiu.smart.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sammiu.smart.R;
import com.sammiu.smart.constants.SceneConstant;
import com.sammiu.smart.model.LogItem;
import com.sammiu.smart.model.SceneExecLogModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class SceneExecLogListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<LogItem> dataSource;
    private final Set<String> dateSet;
    private final Map<String, Integer> icons;

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private final Context context;

    public SceneExecLogListAdapter(Context context) {
        this(context, new ArrayList<>());
    }

    public SceneExecLogListAdapter(Context context, List<LogItem> dataSource) {
        this.context = context;
        this.dataSource = dataSource;
        this.dateSet = new HashSet<>();
        this.icons = SceneConstant.getSceneIcons();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == LogItem.TYPE_DATE) {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.exec_log_date_item, parent, false);
            return new GroupTitleViewHolder(itemView);
        } else {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.exec_log_list_item, parent, false);
            return new ExecLogViewHolder(itemView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        LogItem logItem = dataSource.get(position);
        if (holder instanceof GroupTitleViewHolder) {
            GroupTitleViewHolder viewHolder = (GroupTitleViewHolder) holder;
            viewHolder.txtDate.setText(logItem.getDate());
        } else if (holder instanceof ExecLogViewHolder) {
            ExecLogViewHolder viewHolder = (ExecLogViewHolder) holder;
            SceneExecLogModel log = logItem.getData();
            int iconResId = icons.getOrDefault(log.getIcon(), 0);
            viewHolder.iconView.setImageResource(iconResId);
            viewHolder.txtName.setText(logItem.getData().getName());

            String time = getTime(log.getDateTime());
            int strResId;
            if (SceneConstant.TRIGGER_MANUAL_CLICK_TYPE.equals(log.getType())) {
                strResId = log.isSuccess() ? R.string.manual_execute_success : R.string.manual_execute_failure;
            } else {
                strResId = log.isSuccess() ? R.string.auto_execute_success : R.string.auto_execute_failure;
            }
            viewHolder.txtSubName.setText(String.format("%s  %s", time, context.getString(strResId)));
        }
    }

    @Override
    public int getItemCount() {
        if (dataSource == null) {
            return 0;
        }
        return dataSource.size();
    }

    @Override
    public int getItemViewType(int position) {
        LogItem item = dataSource.get(position);
        return item.getItemType();
    }

    public void setDataSource(List<SceneExecLogModel> data) {
        dateSet.clear();
        dataSource.clear();
        AtomicInteger itemCount = handleGroupLogsAndReturnItemCount(data);
        notifyDataSetChanged();
    }

    public void appendData(List<SceneExecLogModel> data) {
        if (data == null) {
            return;
        }
        int startPosition = dataSource == null || dataSource.isEmpty() ? 0 : dataSource.size() - 1;
        AtomicInteger itemCount = handleGroupLogsAndReturnItemCount(data);
        notifyItemRangeInserted(startPosition, itemCount.get());
    }

    private AtomicInteger handleGroupLogsAndReturnItemCount(List<SceneExecLogModel> data) {
        AtomicInteger itemCount = new AtomicInteger(0);
        if (data == null) {
            return itemCount;
        }

        data.forEach(log -> {
            String date = getDate(log.getDateTime());
            if (dateSet.contains(date)) {
                dataSource.add(new LogItem(log));
                itemCount.getAndIncrement();
            } else {
                dateSet.add(date);
                dataSource.add(new LogItem(date));
                dataSource.add(new LogItem(log));
                itemCount.addAndGet(2);
            }
        });
        return itemCount;
    }

    private String getDate(String dateTimeString) {
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, dateTimeFormatter);
        return dateTime.format(dateFormatter);
    }

    private String getTime(String dateTimeString) {
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, dateTimeFormatter);
        return dateTime.format(timeFormatter);
    }

    public static class GroupTitleViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtDate;

        public GroupTitleViewHolder(View itemView) {
            super(itemView);

            txtDate = itemView.findViewById(R.id.txt_date);
        }
    }

    public static class ExecLogViewHolder extends RecyclerView.ViewHolder {

        private final ImageView iconView;
        private final TextView txtName;
        private final TextView txtSubName;

        public ExecLogViewHolder(View itemView) {
            super(itemView);

            iconView = itemView.findViewById(R.id.icon_view);
            txtName = itemView.findViewById(R.id.txt_name);
            txtSubName = itemView.findViewById(R.id.txt_subtitle);
        }
    }
}
