package com.example.myapplication;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Window;
import android.view.WindowManager;

import com.example.myapplication.Adapter.AdapterListes;
import com.example.myapplication.models.Board;
import com.example.myapplication.models.DeleteRes;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class Tableaux extends AppCompatActivity {

    protected TextView tableaux_name;
    protected String boardId;
    protected Board res_board;
    protected Button btn_delete_board, add_list;
    protected ArrayList<com.example.myapplication.models.List> lists_on_board = new ArrayList<>();
    private AdapterListes adapterListes;
    private RecyclerView list_lists;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tableaux);

        boardId = getIntent().getStringExtra("BOARD_ID");

        tableaux_name = findViewById(R.id.tableaux_name);

        btn_delete_board = findViewById(R.id.btn_delete_board);

        btn_delete_board.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirm_delete();
            }
        });

        add_list = findViewById(R.id.add_list);
        add_list.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View v) {
                create_list_inputDialog();
            }
        });

        load_data();
    }

    public void load_data(){

        new BackgroundTask(Tableaux.this) {
            @Override
            public void doInBackground() {
                getData();
                get_lists_on_a_board();
            }

            @Override
            public String onPostExecute() {
                tableaux_name.setText(res_board.getName());

                list_lists = findViewById(R.id.list_lists);
                list_lists.setLayoutManager(new LinearLayoutManager(Tableaux.this,LinearLayoutManager.HORIZONTAL, false));
                adapterListes = new AdapterListes(lists_on_board,Tableaux.this);
                list_lists.setAdapter(adapterListes);
                return null;
            }
        }.execute();
    }

    protected void getData(){
        String url_board = "https://api.trello.com/1/boards/" + boardId  + "?key=" + Constants.api_key + "&token=" + Constants.api_token;
        res_board = ApiConnector.MethodGet(url_board, Board.class);
    }

    protected void get_lists_on_a_board(){
        String url = "https://api.trello.com/1/boards/" + boardId + "/lists?key=" + Constants.api_key + "&token=" + Constants.api_token;
        lists_on_board = new ArrayList<>();
        List list_lists = ApiConnector.MethodGet(url, List.class);
        for (int i = 0;i<list_lists.size();i++){
            Gson g = new Gson();
            com.example.myapplication.models.List bl = g.fromJson(convertToJson(list_lists.get(i).toString()), com.example.myapplication.models.List.class);
            lists_on_board.add(bl);
        }
        System.out.println(lists_on_board.size());
    }

    protected void delete_board(){
        new BackgroundTask(Tableaux.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/boards/" + res_board.getId() +
                        "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                DeleteRes res = ApiConnector.MethodDelete(url,DeleteRes.class);

                returnToMainActivity();
            }

            @Override
            public String onPostExecute() {

                return null;
            }
        }.execute();
    }

    protected void confirm_delete(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Delete Board : " + res_board.getName());

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                delete_board();
            }
        });

        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    protected void returnToMainActivity() {
        Intent intent = new Intent(Tableaux.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    public static String convertToJson(String input) {
        String trimmedInput = input.trim().substring(1, input.length() - 1);

        String[] keyValuePairs = trimmedInput.split(", ");

        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");

        for (int i = 0; i < keyValuePairs.length; i++) {
            String[] keyValuePair = keyValuePairs[i].split("=");

            jsonBuilder.append("\"").append(keyValuePair[0]).append("\":");

            if (keyValuePair.length > 1) {
                String value = keyValuePair[1];
                if (value.equals("null") || value.equals("true") || value.equals("false") || isNumeric(value)) {
                    jsonBuilder.append(value);
                } else {
                    jsonBuilder.append("\"").append(value).append("\"");
                }
            } else {
                jsonBuilder.append("null");
            }

            if (i < keyValuePairs.length - 1) {
                jsonBuilder.append(", ");
            }
        }

        jsonBuilder.append("}");

        return jsonBuilder.toString();
    }

    private static boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch(NumberFormatException e){
            return false;
        }
    }

    protected void create_list_inputDialog(){
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Create New List");

        final EditText inputField = new EditText(this);
        builder.setView(inputField);

        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String inputText = inputField.getText().toString();
                create_list(inputText);
            }
        });

        builder.setNegativeButton("Cancel", null);

        android.app.AlertDialog dialog = builder.create();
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

    protected void create_list(final String name){
        new BackgroundTask(Tableaux.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/lists?name=" + name + "&idBoard=" + boardId;

                JsonObject jsonPayload = new JsonObject();

                jsonPayload.addProperty("name", name);
                jsonPayload.addProperty("idBoard", boardId);

                url += "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                JsonObject response = ApiConnector.MethodPostJsonObject(url, jsonPayload);

                com.example.myapplication.models.List new_list = new com.example.myapplication.models.List();
                assert response != null;
                new_list.setId(String.valueOf(response.get("id")));
                new_list.setName(String.valueOf(response.get("name")));

                lists_on_board.add(new_list);
            }

            @Override
            public String onPostExecute() {
                runOnUiThread(() -> {
                    adapterListes.notifyDataSetChanged();
                    Toast.makeText(Tableaux.this, "List created", Toast.LENGTH_SHORT).show();
                });
                return null;
            }
        }.execute();
    }


}