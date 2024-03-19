package com.example.myapplication.Adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Organizations;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;

import java.util.ArrayList;
import java.util.List;

public class AdapterOrganisation extends RecyclerView.Adapter<AdapterOrganisation.ViewHolder> {

    private ArrayList<String> ListOrganisation;
    private ArrayList<String> ListOrganisation_name = new ArrayList<>();
    private Context context;

    public AdapterOrganisation(ArrayList<String> list, Context context){
        this.ListOrganisation = list;
        this.context = context;

        new BackgroundTask((Activity) context){

            @Override
            public void doInBackground() {
                for (int i = 0;i < ListOrganisation.size();i++){
                    ListOrganisation_name.add(get_name(ListOrganisation.get(i)));
                }
            }

            @Override
            public String onPostExecute() {
                return null;
            }
        }.execute();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_organisation,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.btn_organisation.setText(ListOrganisation.get(position));
    }

    @Override
    public int getItemCount() {
        return ListOrganisation.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        Button btn_organisation;

        public ViewHolder(View itemView){
            super(itemView);
            btn_organisation = itemView.findViewById(R.id.btn_organisation);
        }
    }

    public String get_name(String id){
        String url = "https://api.trello.com/1/organizations/" + id;
        url += "?key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token);

        Organizations organizations = ApiConnector.MethodGet(url,Organizations.class);

        assert organizations != null;
        return organizations.getDisplayName();
    };
}
