package com.example.myapplication.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.Tableaux;
import com.example.myapplication.models.BList;
import com.example.myapplication.models.Board;

import java.util.List;

public class AdapterListes extends RecyclerView.Adapter<AdapterListes.ViewHolder> {

    private List<com.example.myapplication.models.List> BdataList;

    public AdapterListes(List<com.example.myapplication.models.List> dataList) {
        this.BdataList = dataList;
    }

    @NonNull
    @Override
    public AdapterListes.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_lists,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterListes.ViewHolder holder, int position) {
        com.example.myapplication.models.List list = BdataList.get(position);

        holder.list_name.setText(list.getName());

        holder.list_name.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("ok");
            }
        });
    }

    @Override
    public int getItemCount() {
        return BdataList.size();
    }



    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView list_name;

        public ViewHolder(View itemView) {
            super(itemView);
            list_name = itemView.findViewById(R.id.list_name);
        }
    }
}
