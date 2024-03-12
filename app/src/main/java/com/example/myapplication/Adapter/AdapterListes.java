package com.example.myapplication.Adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.Tableaux;
import com.example.myapplication.models.BList;
import com.example.myapplication.models.Board;

import java.util.List;

public class AdapterListes extends RecyclerView.Adapter<AdapterListes.ViewHolder> {

    private List<BList> BdataList;

    public AdapterListes(List<BList> dataList) {
        this.BdataList = dataList;
    }

    @NonNull
    @Override
    public AdapterListes.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterListes.ViewHolder holder, int position) {

    }

    @Override
    public int getItemCount() {
        return 0;
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        Button btn_tableaux;

        public ViewHolder(View itemView) {
            super(itemView);
            btn_tableaux = itemView.findViewById(R.id.btn_tableaux);
        }
    }
}
