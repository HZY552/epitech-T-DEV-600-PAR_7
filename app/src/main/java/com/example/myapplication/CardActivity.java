package com.example.myapplication;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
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
import com.example.myapplication.Adapter.AdapterMember;
import com.example.myapplication.Adapter.AdapterTableaux;
import com.example.myapplication.models.Cards;
import com.example.myapplication.models.Label;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class CardActivity extends AppCompatActivity {
    private String name,id,dueDateTime,is_closed = "false";
    private TextView card_name;
    private Button b_delete_card,btn_update_card,btn_add_label;
    private String idBoard;
    private EditText et_name,et_desc;
    private CalendarView calendarDue;
    private Switch sw_closed;

    private RecyclerView list_label_update,list_member;

    private AdapterLabelUpdate adapterLableUpdate;

    private Cards cards;

    final String[] colorNames = {"red", "green", "yellow", "blue"};

    private List<Label> list_labels_on_borad;

    private JsonArray list_jsonArray,l_member;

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
        btn_add_label = findViewById(R.id.btn_add_label);
        list_member = findViewById(R.id.list_member);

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

        btn_add_label.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                update_dialog_label(view);
            }
        });

        get_member();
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
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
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
        Window window = dialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(dialog.getWindow().getAttributes());

            Display display = getWindowManager().getDefaultDisplay();
            Point size = new Point();
            display.getSize(size);
            int width = size.x;

            layoutParams.width = (int) (width * 0.75);

            dialog.getWindow().setAttributes(layoutParams);
        }
    }

    protected void load_card(){
        new BackgroundTask(CardActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id;
                url += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                cards = ApiConnector.MethodGet(url,Cards.class);

                String url_get_labels = "https://api.trello.com/1/boards/" + cards.getIdBoard() + "/labels";

                url_get_labels += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                list_jsonArray = ApiConnector.MethodGetJsonArray(url_get_labels);
            }

            @Override
            public String onPostExecute() {
                card_name.setText("Card : " + name);
                et_name.setText(name);
                et_desc.setText(cards.getDesc());

                list_label_update.setLayoutManager(new LinearLayoutManager(CardActivity.this));
                adapterLableUpdate = new AdapterLabelUpdate(CardActivity.this, cards.getLabels(),cards.getId());
                list_label_update.setAdapter(adapterLableUpdate);

                list_labels_on_borad = new ArrayList<>();

                for (int item = 0; item < list_jsonArray.size();item++){
                    Label label = new Label();
                    JsonObject obj = list_jsonArray.get(item).getAsJsonObject();
                    label.setId(obj.get("id").getAsString());
                    label.setName(obj.get("name").getAsString());
                    label.setColor(obj.get("color").getAsString());
                    label.setIdBoard(obj.get("idBoard").getAsString());

                    list_labels_on_borad.add(label);
                }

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

    protected void update_dialog_label(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(CardActivity.this, R.style.CustomAlertDialog);
        builder.setTitle("Update Label");

        View dialogView = LayoutInflater.from(view.getContext()).inflate(R.layout.dialog_label, null);
        builder.setView(dialogView);

        final EditText inputField = dialogView.findViewById(R.id.input_label_name);

        Spinner colorSpinner = dialogView.findViewById(R.id.color_spinner);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(CardActivity.this, android.R.layout.simple_spinner_item, colorNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        colorSpinner.setAdapter(adapter);

        builder.setPositiveButton("Update", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int selectedPosition = colorSpinner.getSelectedItemPosition();
                String selectedColor = colorNames[selectedPosition];
                for (int i = 0;i < list_labels_on_borad.size();i++){
                    System.out.println(list_labels_on_borad.get(i).getColor());
                    if (selectedColor.equals(list_labels_on_borad.get(i).getColor())){
                        add_label(list_labels_on_borad.get(i).getId());
                    }
                }

            }
        });

        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    protected void add_label(String label_id){
        new BackgroundTask(CardActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id + "/idLabels" + "?value=" + label_id;

                url += "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                ApiConnector.MethodPostJsonObject(url,new JsonObject());
            }

            @Override
            public String onPostExecute() {
                load_card();
                adapterLableUpdate.notifyDataSetChanged();
                return null;
            }
        }.execute();
    }

    public void get_member(){
        new BackgroundTask(CardActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/cards/" + id + "/members";
                url += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);
                System.out.println(url);
                l_member = ApiConnector.MethodGetJsonArray(url);
            }

            @Override
            public String onPostExecute() {
                list_member.setLayoutManager(new LinearLayoutManager(CardActivity.this));
                AdapterMember adapterMember = new AdapterMember(CardActivity.this,l_member);
                list_member.setAdapter(adapterMember);
                return null;
            }
        }.execute();
    }
}