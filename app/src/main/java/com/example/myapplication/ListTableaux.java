package com.example.myapplication;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Adapter.AdapterTableaux;
import com.example.myapplication.models.Board;
import com.example.myapplication.models.Organizations;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class ListTableaux extends AppCompatActivity {

    private TextView title_worker;
    private RecyclerView list_tableaux_work;

    private List<Board> list_tableaux = new ArrayList<>();
    private AdapterTableaux adapterTableaux;
    private FloatingActionButton btn_add_board_work;
    private String WORK_ID;

    private Button btn_update_workspace,btn_delete_workspace;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_tableaux);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        title_worker = findViewById(R.id.title_worker);
        list_tableaux_work = findViewById(R.id.list_tableaux_work);
        btn_add_board_work = findViewById(R.id.btn_add_board_work);
        btn_update_workspace = findViewById(R.id.btn_update_workspace);
        btn_delete_workspace = findViewById(R.id.btn_delete_workspace);

        WORK_ID = getIntent().getStringExtra("WORKE_ID");
        String WORK_DISPLAY_NAME = getIntent().getStringExtra("WORK_NAME");

        String title = WORK_DISPLAY_NAME;
        title_worker.setText(title);

        get_tableaux_from_board(WORK_ID);

        list_tableaux_work.setLayoutManager(new LinearLayoutManager(ListTableaux.this));
        adapterTableaux = new AdapterTableaux(list_tableaux);
        list_tableaux_work.setAdapter(adapterTableaux);

        btn_add_board_work.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                create_board_inputDialog();
            }
        });

        btn_update_workspace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog_updateWorkspace();
            }
        });

        btn_delete_workspace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog_deleteWorkSpace();
            }
        });

        unit_test();
    }

    private void get_tableaux_from_board(String id){

        new BackgroundTask(this){
            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/organizations/" + id + "/boards";
                url += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                JsonArray data = ApiConnector.MethodGetJsonArray(url);

                for(int i = 0;i < data.size();i++){
                    Board board = new Board();
                    JsonObject data_obj = data.get(i).getAsJsonObject();
                    board.setId(data_obj.get("id").getAsString());
                    board.setName(data_obj.get("name").getAsString());
                    board.setIdOrganization(id);

                    list_tableaux.add(board);
                }
            }

            @Override
            public String onPostExecute() {
                adapterTableaux.notifyDataSetChanged();
                System.out.println(list_tableaux.size());
                return null;
            }
        }.execute();
    }

    protected void create_board(final String name){
        new BackgroundTask(this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/boards/?name=" + name + "&idOrganization=" +  WORK_ID + "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);
                JsonArray payload = new JsonArray();
                String payload_str = "{name: " + name + "}";
                payload.add(payload_str);
                Board new_board = ApiConnector.MethodPost(url,payload,Board.class);

                assert new_board != null;
                if (new_board.getId() != null) {
                    list_tableaux.add(new_board);
                }
            }

            @Override
            public String onPostExecute() {
                adapterTableaux.notifyDataSetChanged();
                return null;
            }
        }.execute();
    }

    protected void create_board_inputDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Create New Board");

        final EditText inputField = new EditText(this);
        builder.setView(inputField);

        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String inputText = inputField.getText().toString();
                create_board(inputText);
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

    public void dialog_updateWorkspace(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Update WorkSpace");

        final EditText inputField = new EditText(this);
        builder.setView(inputField);
        inputField.setHint("New Name");
        builder.setPositiveButton("Update", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String inputText = inputField.getText().toString();
                update_a_workspace(inputText);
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

    public void update_a_workspace(String displayName){
        new BackgroundTask(ListTableaux.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/organizations/" + WORK_ID + "?displayName=" + displayName;
                url += "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                ApiConnector.MethodPutJsonObject(url,new JsonObject());
            }

            @Override
            public String onPostExecute() {
                Intent intent = new Intent(ListTableaux.this,MainActivity.class);
                startActivity(intent);
                return null;
            }
        }.execute();
    }

    public void dialog_deleteWorkSpace(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Delete WorkSpace");

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                delete_a_workspace();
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

    public void delete_a_workspace(){
        new BackgroundTask(ListTableaux.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/organizations/" + WORK_ID;
                url += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                ApiConnector.MethodDelete(url, Organizations.class);
            }

            @Override
            public String onPostExecute() {
                Intent intent = new Intent(ListTableaux.this,MainActivity.class);
                startActivity(intent);
                return null;
            }
        }.execute();
    }

    public void unit_test(){
        System.out.println("test");
    }
}