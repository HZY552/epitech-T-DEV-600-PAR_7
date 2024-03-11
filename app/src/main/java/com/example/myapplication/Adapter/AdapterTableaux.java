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
import com.example.myapplication.models.Board;

import java.util.List;

public class AdapterTableaux extends RecyclerView.Adapter<AdapterTableaux.ViewHolder> {
    private List<Board> dataList;


    public AdapterTableaux(List<Board> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public AdapterTableaux.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_tableaux, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterTableaux.ViewHolder holder, int position) {
        Board board = dataList.get(position);

        holder.btn_tableaux.setText(board.getName());

        holder.btn_tableaux.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), Tableaux.class);
                intent.putExtra("BOARD_ID", board.getId());
                v.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        Button btn_tableaux;

        public ViewHolder(View itemView) {
            super(itemView);
            btn_tableaux = itemView.findViewById(R.id.btn_tableaux);
        }
    }


}
