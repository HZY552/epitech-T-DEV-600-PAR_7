package com.example.myapplication.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Label;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

public class AdapterMember extends RecyclerView.Adapter<AdapterMember.ViewHolder> {
    private Context context;
    private JsonArray list_id_member;

    public AdapterMember(Context c,JsonArray list){
        this.context = c;
        this.list_id_member = list;

        System.out.println(list_id_member);
    }
    @NonNull
    @Override
    public AdapterMember.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_member,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterMember.ViewHolder holder, int position) {
        JsonObject obj = list_id_member.get(position).getAsJsonObject();
        holder.tv_member.setText(obj.get("username").toString());
    }

    @Override
    public int getItemCount() {
        return list_id_member.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tv_member;
        public ViewHolder(View itemView) {
            super(itemView);
            tv_member = itemView.findViewById(R.id.tv_member);
        }
    }
}
