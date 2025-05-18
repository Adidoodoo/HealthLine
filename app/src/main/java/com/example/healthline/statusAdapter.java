package com.example.healthline;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class statusAdapter extends RecyclerView.Adapter<statusAdapter.DepartmentViewHolder> {

    private List<Status> status;

    public statusAdapter(List<Status> departments) {
        this.status = departments;
    }

    @Override
    public DepartmentViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_department, parent, false);
        return new DepartmentViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(DepartmentViewHolder holder, int position) {
        Status status = this.status.get(position);
        holder.departmentNameTextView.setText(status.getDepartmentName());
        holder.departmentDoctorTextView.setText(status.getDoctorName());
        if (!status.isOpen()) {
            holder.departmentQueueNumberTextView.setText("Closed");
        } else {
            holder.departmentQueueNumberTextView.setText(String.valueOf(status.getCurrentQueue()));
        }
    }

    @Override
    public int getItemCount() {
        return status.size();
    }

    public class DepartmentViewHolder extends RecyclerView.ViewHolder {
        public TextView departmentNameTextView;
        public TextView departmentDoctorTextView;
        public TextView departmentQueueNumberTextView;

        public DepartmentViewHolder(View itemView) {
            super(itemView);
            departmentNameTextView = itemView.findViewById(R.id.tvDepartmentName);
            departmentDoctorTextView = itemView.findViewById(R.id.tvDoctorName);
            departmentQueueNumberTextView = itemView.findViewById(R.id.tvQueueCount);
        }
    }
}