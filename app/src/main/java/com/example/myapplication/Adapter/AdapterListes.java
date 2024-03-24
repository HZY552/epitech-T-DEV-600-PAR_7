package com.example.myapplication.Adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Point;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.models.Cards;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class AdapterListes extends RecyclerView.Adapter<AdapterListes.ViewHolder> {

    private List<com.example.myapplication.models.List> BdataList;
    private Context context;
    private String card_id;

    public AdapterListes(List<com.example.myapplication.models.List> dataList,Context context) {
        this.BdataList = dataList;
        this.context = context;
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

        if (list.getClosed()) {
            holder.list_name.setText(list.getName() + " (Closed)");
        } else {
            holder.list_name.setText(list.getName());
        }

        get_cards(list.getId());

        holder.list_name.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        holder.btn_delete_list.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                notification_delete(list.getName(), list.getId(), v);
            }
        });

        holder.list_cards.setLayoutManager(new LinearLayoutManager(context));
        AdapterCards adapterCards = new AdapterCards(context,this.card_id);
        holder.list_cards.setAdapter(adapterCards);

        holder.btn_add_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                create_card_inputDialog(list.getId(),view);
            }
        });
    }

    @Override
    public int getItemCount() {
        return BdataList.size();
    }

    public void add_card(String list_id,String name){
        new BackgroundTask((Activity) context){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards?idList=" + list_id + "&name=" + name;
                url += "&key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token);

                Object payload = new Object();

                Cards new_card = ApiConnector.MethodPost(url, payload, Cards.class);
            }

            @Override
            public String onPostExecute() {
                notifyDataSetChanged();
                return null;
            }
        }.execute();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        Button list_name;
        Button btn_delete_list;
        Button btn_add_card;

        RecyclerView list_cards;

        public ViewHolder(View itemView) {
            super(itemView);
            list_name = itemView.findViewById(R.id.btn_organisation);
            btn_delete_list = itemView.findViewById(R.id.btn_d_list);
            list_cards = itemView.findViewById(R.id.list_cards);
            btn_add_card = itemView.findViewById(R.id.btn_add_card);
        }
    }

    public void get_cards(String id){
        this.card_id = id;
    }

    protected void notification_delete(String name,String listId,View view){
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(view.getContext());
        builder.setTitle("Delete list '" + name + "'");


        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                delete_list(listId);
            }
        });

        builder.setNegativeButton("Cancel", null);

        android.app.AlertDialog dialog = builder.create();
        dialog.show();
    }

    protected void create_card_inputDialog(String list_id,View view){
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(view.getContext(), R.style.CustomAlertDialog);
        builder.setTitle("Create a new card ");

        final EditText inputField = new EditText(view.getContext());
        inputField.setHint("Card Name");

        builder.setView(inputField);

        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String new_name = inputField.getText().toString();
                add_card(list_id,new_name);
            }
        });

        builder.setNegativeButton("Cancel", null);

        android.app.AlertDialog dialog = builder.create();
        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(dialog.getWindow().getAttributes());

            Display display = ((Activity) context).getWindowManager().getDefaultDisplay();
            Point size = new Point();
            display.getSize(size);
            int width = size.x;

            layoutParams.width = (int) (width * 0.75);

            dialog.getWindow().setAttributes(layoutParams);
        }
    }

    protected void delete_list(String id){
        if (context instanceof Activity) {
            new BackgroundTask((Activity) context){

                @Override
                public void doInBackground() {
                    String url = "https://api.trello.com/1/lists/" + id + "/closed";

                    url += "?key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token) + "&value=true";

                    JsonObject jsonPayload = new JsonObject();

                    JsonObject obj = ApiConnector.MethodPutJsonObject(url,jsonPayload);

                    updateListClosedStatus(id,true);
                }

                @Override
                public String onPostExecute() {

                    return null;
                }
            }.execute();
        }

    }

    public void updateListClosedStatus(String id, boolean newClosedStatus) {
        for (int i = 0; i < BdataList.size(); i++) {
            com.example.myapplication.models.List listItem = BdataList.get(i);
            if (listItem.getId().equals(id)) {
                listItem.setClosed(newClosedStatus);
                ((Activity) context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        notifyDataSetChanged();
                    }
                });
                break;
            }
        }
    }


}
