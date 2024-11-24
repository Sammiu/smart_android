package com.sammiu.smart.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sammiu.smart.R;
import com.sammiu.smart.model.LogItem;
import com.sammiu.smart.model.PanelKeyLogModel;
import com.sammiu.smart.utils.DayOfWeekUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class PanelKeyLogListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final String TAG = PanelKeyLogListAdapter.class.getSimpleName();

    private final int VIEW_TYPE_DATE = 1;
    private final int VIEW_TYPE_DATA = 2;
    private final int VIEW_TYPE_NO_MORE = 3;

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private final List<LogItem<PanelKeyLogModel>> dataSource;
    private final Set<String> dateSet;

    private Context context;
    private boolean noMoreData;

    public PanelKeyLogListAdapter(Context ctx) {
        this.context = ctx;
        this.dataSource = new ArrayList<>();
        this.dateSet = new HashSet<>();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_DATE) {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.key_log_date_item, parent, false);
            return new DateViewHolder(itemView);
        } else if (viewType == VIEW_TYPE_NO_MORE) {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.no_more_data_list_item, parent, false);
            return new NoMoreDataViewHolder(itemView);
        } else {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.key_log_data_item, parent, false);
            return new DataViewHolder(itemView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (noMoreData && position == dataSource.size()) {
            return;
        }

        LogItem<PanelKeyLogModel> item = dataSource.get(position);
        if (holder instanceof DateViewHolder) {
            DateViewHolder viewHolder = (DateViewHolder) holder;
            LocalDate inputDate = LocalDate.parse(item.getDate(), dateFormatter);
            viewHolder.txtDate.setText(compareDate(inputDate, item.getDate()));
            viewHolder.txtWeek.setText(DayOfWeekUtil.getDayOfWeek(inputDate));
        } else if (holder instanceof DataViewHolder) {
            PanelKeyLogModel keyLog = item.getData();
            DataViewHolder viewHolder = (DataViewHolder) holder;
            String time = getTime(keyLog.getDateTime());
            viewHolder.txtTime.setText(time);
            viewHolder.txtTarget.setText(context.getString(R.string.trigger_target_key, keyLog.getNumber()));

            int nextPosition = position + 1;
            if (nextPosition != dataSource.size() && dataSource.get(nextPosition).getItemType() == VIEW_TYPE_DATA) {
                holder.itemView.setBackgroundResource(R.drawable.list_item_divider_background);
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        if (noMoreData && position == (dataSource.size())) {
            return VIEW_TYPE_NO_MORE;
        }
        return dataSource.get(position).getItemType();
    }

    @Override
    public int getItemCount() {
        return dataSource.size() + (noMoreData ? 1 : 0);
    }

    public void setDataSource(List<PanelKeyLogModel> data, boolean noMoreData) {
        this.noMoreData = noMoreData;
        setDataSource(data);
    }

    private void setDataSource(List<PanelKeyLogModel> data) {
        dateSet.clear();
        dataSource.clear();
        handleGroupLogsAndReturnItemCount(data);
        notifyDataSetChanged();
    }

    public void appendData(List<PanelKeyLogModel> data, boolean noMoreData) {
        this.noMoreData = noMoreData;
        appendData(data);
    }

    private void appendData(List<PanelKeyLogModel> data) {
        if (data == null) {
            return;
        }
        int startPosition = dataSource.size();
        AtomicInteger itemCount = handleGroupLogsAndReturnItemCount(data);
        if (startPosition > 0) {
            notifyItemChanged(startPosition - 1);
        }
        notifyItemRangeInserted(startPosition, itemCount.get());
    }

    public String compareDate(LocalDate inputDate, String strDate) {
        LocalDate today = LocalDate.now();
        long daysBetween = ChronoUnit.DAYS.between(inputDate, today);

        if (daysBetween == 0) {
            return context.getString(R.string.today);
        } else if (daysBetween == 1) {
            return context.getString(R.string.yesterday);
        } else if (daysBetween == 2) {
            return context.getString(R.string.the_day_before_yesterday);
        } else {
            return strDate;
        }
    }

    private AtomicInteger handleGroupLogsAndReturnItemCount(List<PanelKeyLogModel> data) {
        AtomicInteger itemCount = new AtomicInteger(0);
        if (data == null) {
            return itemCount;
        }

        data.forEach(log -> {
            String date = getDate(log.getDateTime());
            if (dateSet.contains(date)) {
                dataSource.add(new LogItem<>(VIEW_TYPE_DATA, log));
                itemCount.getAndIncrement();
            } else {
                dateSet.add(date);
                dataSource.add(new LogItem<>(VIEW_TYPE_DATE, date));
                dataSource.add(new LogItem<>(VIEW_TYPE_DATA, log));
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


    private static class DateViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtDate;
        private final TextView txtWeek;

        public DateViewHolder(@NonNull View itemView) {
            super(itemView);

            txtDate = itemView.findViewById(R.id.txt_date);
            txtWeek = itemView.findViewById(R.id.txt_week);
        }
    }

    private static class DataViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtTime;
        private final TextView txtTarget;

        public DataViewHolder(@NonNull View itemView) {
            super(itemView);

            txtTime = itemView.findViewById(R.id.txt_time);
            txtTarget = itemView.findViewById(R.id.txt_target);
        }
    }

    private static class NoMoreDataViewHolder extends RecyclerView.ViewHolder {

        public NoMoreDataViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
