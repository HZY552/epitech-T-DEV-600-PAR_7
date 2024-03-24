package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Point;
import android.os.Bundle;
import android.view.Display;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapplication.Adapter.AdapterOrganisation;
import com.example.myapplication.Adapter.AdapterTableaux;
import com.example.myapplication.models.Board;
import com.example.myapplication.models.Organizations;
import com.example.myapplication.models.User;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArrayList;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private String workspaceId, workspaceName;
    private String userId = null;
    private DrawerLayout drawerLayout;
    private RecyclerView list_tableaux,list_organisation;
    private AdapterTableaux adapterTableaux;
    private AdapterOrganisation adapterOrganisation;
    private List<Board> boardList = new CopyOnWriteArrayList<>();
    private ArrayList<Organizations> data_organisation;

    //private final Button add_board_button = findViewById(R.id.Add_Board);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        Button openDrawerButton = findViewById(R.id.btn_open);

        openDrawerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        workspaceId = getIntent().getStringExtra("idOrganization");


        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.nav_home) {
                    // Handle the home action
                } else if (id == R.id.nav_board) {
                    // Handle the gallery action
                } else if (id == R.id.nav_workspaces) {
                    Intent intent = new Intent(MainActivity.this, OrganizationsActivity.class);
                    intent.putExtra("organizations_data", data_organisation);
                    startActivity(intent);
                    return true;
                }
                drawerLayout.closeDrawers(); // Close the navigation drawer when item is selected
                return true;
            }
        });

        btn_token_onclick();

        FloatingActionButton btn_add_board = findViewById(R.id.add_board);

        btn_add_board.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                create_board_inputDialog();
                //Toast.makeText(MainActivity.this,"ok",Toast.LENGTH_SHORT).show();
            }
        });
    }
    public void btn_token_onclick(){

        new BackgroundTask(MainActivity.this) {
            @Override
            public void doInBackground() {
                getData();
            }

            @Override
            public String onPostExecute() {
                if (!isFinishing()) { // If activity is not finishing, proceed
                    Toast.makeText(MainActivity.this, userId, Toast.LENGTH_SHORT).show();


                    list_organisation = findViewById(R.id.list_organisation);
                    if (list_organisation != null) {
                        list_organisation.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                        adapterOrganisation = new AdapterOrganisation(data_organisation, MainActivity.this);
                        list_organisation.setAdapter(adapterOrganisation);
                    }
                }
                return null;
            }
        }.execute();
    }

    public void getData() {
        String url = "https://api.trello.com/1/members/me?key=" + Constants.api_key + "&token=" + Constants.api_token;
        User user = ApiConnector.MethodGet(url, User.class);

        boardList = new ArrayList<>();
        data_organisation = new ArrayList<>();

        if (user != null) {
            String[] str_data_organisation = user.getIdOrganizations();
            // change to json obj;

            userId = user.getId();

            for (String boardId : user.getIdBoards()) {

                Board board = new Board();
                board.setId(boardId);
                String url_board = "https://api.trello.com/1/boards/" + boardId  + "?key=" + Constants.api_key + "&token=" + Constants.api_token;
                Board res_board = ApiConnector.MethodGet(url_board, Board.class);
                if (res_board != null){
                    board.setName(res_board.getName());
                }
                boardList.add(board);
            }

            for (int i = 0;i < str_data_organisation.length;i++){
                String api_organisation = "https://api.trello.com/1/organizations/" + str_data_organisation[i];
                api_organisation += "?key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                Organizations organizations = ApiConnector.MethodGet(api_organisation,Organizations.class);

                System.out.println(organizations.getDisplayName());
                //System.out.println(organizations.getId());
                //System.out.println(organizations.getName());
                data_organisation.add(organizations);
            };
        }
    }

    protected void create_board(final String name){
        new BackgroundTask(MainActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/boards/?name=" + name + "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);
                JsonArray payload = new JsonArray();
                String payload_str = "{name: " + name + "}";
                payload.add(payload_str);
                Board new_board = ApiConnector.MethodPost(url,payload,Board.class);

                assert new_board != null;
                if (new_board.getId() != null) {
                    boardList.add(new_board);
                }
            }

            @Override
            public String onPostExecute() {
                runOnUiThread(() -> {
                    adapterTableaux.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "Board created", Toast.LENGTH_SHORT).show();
                });
                return null;
            }
        }.execute();
    }

    protected void create_board_inputDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Create New Workspaces");

        final EditText inputField = new EditText(this);
        inputField.setTextColor(Color.WHITE);
        inputField.setHint("Workspace Name");
        inputField.setHintTextColor(Color.GRAY);
        builder.setView(inputField);

        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String inputText = inputField.getText().toString();
                create_new_workspaces(inputText);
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

    protected void create_new_workspaces(String name){
        new BackgroundTask(MainActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/organizations?displayName=" + name;
                url += "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                Organizations organizations = ApiConnector.MethodPost(url,new JsonObject(),Organizations.class);

                data_organisation.add(organizations);
            }

            @Override
            public String onPostExecute() {
                adapterOrganisation.notifyDataSetChanged();
                return null;
            }
        }.execute();
    }

    protected void delete_workspaces(String id){
        new BackgroundTask(MainActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/organizations?id=" + workspaceId;
                url += "&key=" + getString(R.string.app_key) + "&token=" + getString(R.string.app_token);

                ApiConnector.MethodDelete(url, Organizations.class);
            }

            @Override
            public String onPostExecute() {
                Intent intent = new Intent(MainActivity.this,Organizations.class);
                intent.putExtra("Organization_ID",workspaceId);
                startActivity(intent);
                return null;
            }
        }.execute();
    }

    protected void confirm_delete(){
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this, R.style.CustomAlertDialog);
        builder.setTitle("Delete Workspace ? ");

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                delete_workspaces(workspaceId);
            }
        });

        builder.setNegativeButton("Cancel", null);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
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

    protected void update_Organization(){
        new BackgroundTask(MainActivity.this){

            @Override
            public void doInBackground() {
                String url = "https://api.trello.com/1/boards/" + workspaceId;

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

    public ArrayList<Organizations> getData_organisation() {
        return data_organisation;
    }
}