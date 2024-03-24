package com.example.myapplication.Adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.content.Context;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.CardActivity;
import com.example.myapplication.R;
import com.example.myapplication.models.Cards;
import com.example.myapplication.models.Label;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class AdapterCards extends RecyclerView.Adapter<AdapterCards.ViewHolder>{
    private Context context;
    private String cards_id;
    private JsonArray cards_data;

    private List<Cards> cardsList;


    public AdapterCards(Context context,String cards_id){
        this.context = context;
        this.cards_id = cards_id;
        this.cards_data = new JsonArray();
        fetchCardsData(cards_id);
    }
    @NonNull
    @Override
    public AdapterCards.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_cards,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterCards.ViewHolder holder, int position) {
        Cards card = cardsList.get(position);
        holder.tv_name.setText(card.getName());

        // Format et affichage de la date
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        if (card.getDue() != null) {
            String dueDateString = sdf.format(card.getDue());
            holder.tv_dueDate.setText(dueDateString);
        } else {
            holder.tv_dueDate.setText("Pas de date"); // Ou laissez-le vide ou comme vous préférez
        }

        holder.list_label.setLayoutManager(new LinearLayoutManager(context));
        AdapterLabels adapterLabels = new AdapterLabels(context, card.getLabels());
        holder.list_label.setAdapter(adapterLabels);

        holder.card_cards.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, CardActivity.class);
                intent.putExtra("name",card.getName());
                intent.putExtra("id",card.getId());
                intent.putExtra("idList",card.getIdList());
                intent.putExtra("idBoard",card.getIdBoard());
                context.startActivity(intent);
            }
        });
    }


    @Override
    public int getItemCount() {
        return cards_data.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tv_name;
        RecyclerView list_label;
        TextView tv_dueDate;

        CardView card_cards;
        public ViewHolder(View itemView) {
            super(itemView);
            tv_name = itemView.findViewById(R.id.textview_card_name);
            list_label = itemView.findViewById(R.id.list_lable);
            tv_dueDate = itemView.findViewById(R.id.textview_card_due_date);
            card_cards = itemView.findViewById(R.id.card_cards);
        }
    }

    public void fetchCardsData(String id){
        new BackgroundTask((Activity) context){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/lists/" + id + "/cards";
                url += "?key=" + context.getString(R.string.app_key) + "&token=" + context.getString(R.string.app_token);

                cards_data = ApiConnector.MethodGetJsonArray(url);

                cardsList = new ArrayList<>();

                for(int i = 0;i < cards_data.size();i++){
                    JsonObject cardJson = cards_data.get(i).getAsJsonObject();
                    String name = cardJson.get("name").getAsString();
                    String id = cardJson.get("id").getAsString();
                    JsonArray labels = cardJson.get("labels").getAsJsonArray();
                    String id_list = cardJson.get("idList").getAsString();
                    String id_board = cardJson.get("idBoard").getAsString();
                    List<Label> labelList = new ArrayList<>();

                    for(int z = 0;z < labels.size();z++){
                        Label label = new Label();
                        JsonObject obj = labels.get(z).getAsJsonObject();
                        String label_id = obj.get("id").getAsString();
                        label.setId(label_id);
                        String label_color = obj.get("color").getAsString();
                        label.setColor(label_color);
                        labelList.add(label);
                    }

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                    sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

                    Cards card = new Cards();
                    card.setName(name);
                    card.setId(id);
                    card.setLabels(labelList);
                    card.setIdList(id_list);
                    card.setIdBoard(id_board);

                    if (!cardJson.get("due").isJsonNull()){
                        String dueString = cardJson.get("due").getAsString();
                        if (!"null".equals(dueString)){
                            try{
                                dueString = dueString.replace("\"","");
                                Date dueDate = sdf.parse(dueString);
                                card.setDue(dueDate);
                            }catch (ParseException e){
                                e.printStackTrace();
                            }
                        }
                    }else {
                        card.setDue(null);
                    }

                    cardsList.add(card);
                }
            }

            @Override
            public String onPostExecute() {
                notifyDataSetChanged();
                return null;
            }
        }.execute();
    }

}


