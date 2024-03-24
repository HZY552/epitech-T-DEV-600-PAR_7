package com.example.myapplication.Adapter;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.CardActivity;
import com.example.myapplication.R;
import com.example.myapplication.models.Cards;
import com.example.myapplication.models.Label;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.google.gson.JsonObject;

import java.util.List;

public class AdapterLabelUpdate extends RecyclerView.Adapter<AdapterLabelUpdate.ViewHolder> {
    private Context context;
    private List<Label> lables;

    private String id_card;

    final String[] colorNames = {"red", "green", "yellow", "blue"};

    public AdapterLabelUpdate(Context context,List<Label> labels,String id_card){
        this.context = context;
        this.lables = labels;
        this.id_card = id_card;
    }
    @NonNull
    @Override
    public AdapterLabelUpdate.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.label_update,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterLabelUpdate.ViewHolder holder, int position) {
        Label label = lables.get(position);
        holder.tv_label_color.setBackgroundColor(Color.parseColor(label.getColor()));
        holder.tv_label_color.setText(label.getName());
        holder.tv_label_color.setTextColor(Color.parseColor("white"));
        holder.btn_label_update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                update_dialog_label(view,label.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return lables.size();
    }

    protected void update_dialog_label(View view, String id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.CustomAlertDialog);
        builder.setTitle("Update Label");

        View dialogView = LayoutInflater.from(view.getContext()).inflate(R.layout.dialog_label, null);
        builder.setView(dialogView);

        final EditText inputField = dialogView.findViewById(R.id.input_label_name);

        Spinner colorSpinner = dialogView.findViewById(R.id.color_spinner);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, colorNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colorSpinner.setAdapter(adapter);

        builder.setNeutralButton("Remove", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                remove_label(id_card,id);
            }
        });

        builder.setPositiveButton("Update", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int selectedPosition = colorSpinner.getSelectedItemPosition();
                String selectedColor = colorNames[selectedPosition];
                String labelName = inputField.getText().toString();
                update_label(id,selectedColor,labelName);
            }
        });

        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView tv_label_color;
        Button btn_label_update;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_label_color = itemView.findViewById(R.id.tv_label_color);
            btn_label_update = itemView.findViewById(R.id.btn_label_update);
        }
    }

    public void update_label(String id,String color,String name){
        new BackgroundTask((Activity) context){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/labels/" + id + "?name=" + name + "&color=" + color;
                url += "&key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token);

                ApiConnector.MethodPutJsonObject(url,new JsonObject());
            }

            @Override
            public String onPostExecute() {
                for (int i = 0;i < lables.size();i++){
                    if (lables.get(i).getId().equals(id)){
                        lables.get(i).setName(name);
                        lables.get(i).setColor(color);
                    }
                }
                ((Activity) context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        notifyDataSetChanged();
                    }
                });
                return null;
            }
        }.execute();

    }


    public void remove_label(String id_card,String id_label){
        new BackgroundTask((Activity) context){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id_card + "/idLabels/" + id_label;

                url += "?key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token);

                ApiConnector.MethodDelete(url,Label.class);

                String url_reload = "https://api.trello.com/1/cards/" + id_card;
                url_reload += "?key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token);

                Cards cards = ApiConnector.MethodGet(url_reload,Cards.class);

                lables = cards.getLabels();
            }

            @Override
            public String onPostExecute() {
                notifyDataSetChanged();
                return null;
            }
        }.execute();
    }
}
