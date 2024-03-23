package com.example.myapplication.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Label;

import java.util.List;

public class AdapterLabels extends RecyclerView.Adapter<AdapterLabels.ViewHolder> {
    private Context context;

    private List<Label> list_label;

    public AdapterLabels(Context context,List<Label> labels){
        this.context = context;
        this.list_label = labels;
    }
    @NonNull
    @Override
    public AdapterLabels.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_label,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Label label = list_label.get(position);
        //holder.label_color.setText(label.getColor());
        holder.label_color.setBackgroundColor(Color.parseColor(label.getColor()));
        //holder.label_color.setTextColor(Color.WHITE);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView label_color;
        public ViewHolder(View itemView) {
            super(itemView);
            label_color = itemView.findViewById(R.id.label_color);
        }
    }

    @Override
    public int getItemCount() {
        return list_label.size();
    }
}
