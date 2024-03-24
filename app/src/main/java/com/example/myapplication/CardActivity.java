package com.example.myapplication;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Adapter.AdapterLabelUpdate;
import com.example.myapplication.Adapter.AdapterLabels;
import com.example.myapplication.models.Cards;
import com.example.myapplication.models.Label;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.google.gson.JsonObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class CardActivity extends AppCompatActivity {
    private String name,id,dueDateTime,is_closed = "false";
    private TextView card_name;
    private Button b_delete_card,btn_update_card;
    private String idBoard;
    private EditText et_name,et_desc;
    private CalendarView calendarDue;
    private Switch sw_closed;

    private RecyclerView list_label_update;

    private AdapterLabelUpdate adapterLableUpdate;

    private Cards cards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_card);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        name = getIntent().getStringExtra("name");
        id = getIntent().getStringExtra("id");
        idBoard = getIntent().getStringExtra("idBoard");

        load_card();

        card_name = findViewById(R.id.card_name);
        et_name = findViewById(R.id.et_name);
        b_delete_card = findViewById(R.id.b_delete_card);
        calendarDue = findViewById(R.id.calendarDue);
        et_desc = findViewById(R.id.et_desc);
        sw_closed = findViewById(R.id.sw_closed);
        btn_update_card = findViewById(R.id.btn_update_card);
        list_label_update = findViewById(R.id.list_label_update);

        b_delete_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirm_delete();
            }
        });

        btn_update_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                update_card();
            }
        });

        calendarDue.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, dayOfMonth);

                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);

                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

                dueDateTime = dateFormat.format(calendar.getTime());
            }
        });

        sw_closed.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    is_closed = "true";
                } else {
                    is_closed = "false";
                }
            }
        });
    }

    public void delete_card(String id){
        new BackgroundTask(CardActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id;

                url += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                ApiConnector.MethodDelete(url, Cards.class);
            }

            @Override
            public String onPostExecute() {
                Intent intent = new Intent(CardActivity.this,Tableaux.class);
                intent.putExtra("BOARD_ID",idBoard);
                startActivity(intent);
                return null;
            }
        }.execute();
    }

    protected void confirm_delete(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Board : " + name);

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                delete_card(id);
            }
        });

        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    protected void load_card(){
        new BackgroundTask(CardActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id;
                url += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                cards = ApiConnector.MethodGet(url,Cards.class);
            }

            @Override
            public String onPostExecute() {
                card_name.setText("Card : " + name);
                et_name.setText(name);
                et_desc.setText(cards.getDesc());

                list_label_update.setLayoutManager(new LinearLayoutManager(CardActivity.this));
                adapterLableUpdate = new AdapterLabelUpdate(CardActivity.this, cards.getLabels());
                list_label_update.setAdapter(adapterLableUpdate);

                return null;
            }
        }.execute();
    }

    protected void update_card(){
        new BackgroundTask(CardActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id + "?name=" + et_name.getText() + "&desc=" + et_desc.getText() + "&closed=" + is_closed + "&due=" + dueDateTime;

                url += "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                JsonObject obj = ApiConnector.MethodPutJsonObject(url,new JsonObject());

                System.out.println(obj);
            }

            @Override
            public String onPostExecute() {
                return null;
            }
        }.execute();
    }
}