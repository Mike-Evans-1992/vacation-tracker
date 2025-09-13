package com.example.personalvacationtracker.helpers;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.personalvacationtracker.R;
import com.example.personalvacationtracker.entity.Excursion;
import com.example.personalvacationtracker.ui.EnterExcursion;

import java.sql.Array;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ExcursionViewHolder> {
    List<Excursion> mExcursions = new ArrayList<>();
    private final Context context;
    private final LayoutInflater mInflater;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
    private final String vacationStartDate, vacationEndDate;

    public ExcursionAdapter(Context context, String vacationStartDate, String vacationEndDate) {
        mInflater = LayoutInflater.from(context);
        this.context = context;
        this.vacationStartDate = vacationStartDate;
        this.vacationEndDate = vacationEndDate;
    }

    public class ExcursionViewHolder extends RecyclerView.ViewHolder {
        private final TextView excursionNameItemView, excursionDateItemView;

        public ExcursionViewHolder(@NonNull View itemView) {
            super(itemView);
            excursionNameItemView = itemView.findViewById(R.id.excursion);
            excursionDateItemView = itemView.findViewById(R.id.date);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getAdapterPosition();
                    final Excursion current = mExcursions.get(position);
                    Intent intent = new Intent(context, EnterExcursion.class);
                    intent.putExtra("excursionId", current.getExcursionId());
                    intent.putExtra("excursion_name", current.getExcursionName());

                    String excursionDateString = (current.getExcursionDate() != null) ? current.getExcursionDate().format(formatter): "";
                    intent.putExtra("excursion_date", excursionDateString);

                    intent.putExtra("vacationId", current.getVacationId());
                    intent.putExtra("start_date", vacationStartDate);
                    intent.putExtra("end_date", vacationEndDate);

                    context.startActivity(intent);
                }
            });
        }
    }

    @NonNull
    @Override
    public ExcursionAdapter.ExcursionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = mInflater.inflate(R.layout.item_excursion, parent, false);
        return new ExcursionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExcursionAdapter.ExcursionViewHolder holder, int position) {
        if(mExcursions != null) {
            Excursion current = mExcursions.get(position);
            String excursionName = current.getExcursionName();
            String excursionDate = current.getExcursionDate() != null ? current.getExcursionDate().format(formatter) : "No Excursion Set";

            holder.excursionNameItemView.setText(excursionName);
            if(excursionDate != null) {
                holder.excursionDateItemView.setText(excursionDate);
            }
            else {
                holder.excursionDateItemView.setText("no excursions");
            }

        }
        else {
            holder.excursionNameItemView.setText("No Excursions for this vacation");
        }
    }

    @Override
    public int getItemCount() {
        if(mExcursions != null) {
            return mExcursions.size();
        }
        else return 0;
    }

    public void setExcursions(List<Excursion> excursions) {
        mExcursions = excursions;
        notifyDataSetChanged();
    }
}
