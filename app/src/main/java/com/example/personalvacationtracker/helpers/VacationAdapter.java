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
import com.example.personalvacationtracker.entity.Vacation;
import com.example.personalvacationtracker.ui.EnterVacation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    List<Vacation> mVacations = new ArrayList<>();
    private final Context context;
    private final LayoutInflater mInflater;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    public VacationAdapter(Context context) {
        mInflater = LayoutInflater.from(context);
        this.context = context;
    }

    public class VacationViewHolder extends RecyclerView.ViewHolder {
        private final TextView destinationItemView;

        public VacationViewHolder(@NonNull View itemView) {
            super(itemView);
            destinationItemView = itemView.findViewById(R.id.destinationText);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getAdapterPosition();
                    final Vacation current = mVacations.get(position);
                    Intent intent = new Intent(context, EnterVacation.class);
                    intent.putExtra("vacation_id", current.getVacationId());
                    intent.putExtra("destination", current.getDestination());
                    intent.putExtra("hotel_name", current.getHotelName());


                    String startDateString = (current.getStartDate() != null) ? current.getStartDate().format(formatter) : "";
                    String endDateString = (current.getEndDate() != null) ? current.getEndDate().format(formatter) : "";

                    intent.putExtra("start_date", startDateString);
                    intent.putExtra("end_date", endDateString);
                    intent.putExtra("vacation_type", current.getVacationType());

                    context.startActivity(intent);
                }
            });
        }
    }

    @NonNull
    @Override
    public VacationAdapter.VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = mInflater.inflate(R.layout.item_vacation, parent, false);
        return new VacationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationAdapter.VacationViewHolder holder, int position) {
        if(mVacations != null) {
            Vacation current = mVacations.get(position);
            String destination = current.getDestination();

            holder.destinationItemView.setText(destination);
        }
        else {
            holder.destinationItemView.setText("Vacation doesn't exist");
        }
    }

    @Override
    public int getItemCount() {
        if(mVacations != null) {
            return mVacations.size();
        }
        else return 0;
    }

    public void setVacations(List<Vacation> vacations) {
        mVacations = vacations;
        notifyDataSetChanged();
    }

}
