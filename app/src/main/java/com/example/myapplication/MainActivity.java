package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapplication.Adapter.AdapterTableaux;
import com.example.myapplication.models.Board;
import com.example.myapplication.models.User;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.JsonArray;
import java.util.concurrent.CopyOnWriteArrayList;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private String userId = null;
    private DrawerLayout drawerLayout;

    private RecyclerView list_tableaux;
    private AdapterTableaux adapterTableaux;

    private List<Board> boardList = new CopyOnWriteArrayList<>();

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


        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.nav_home) {
                    // Handle the home action
                } else if (id == R.id.nav_tableaux) {
                    // Handle the gallery action
                } else if (id == R.id.nav_profile) {
                    // Handle the settings action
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
            public void onPostExecute() {
                Toast.makeText(MainActivity.this, userId, Toast.LENGTH_SHORT).show();

                list_tableaux = findViewById(R.id.list_tableaux);
                list_tableaux.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                adapterTableaux = new AdapterTableaux(boardList); // 使用空列表初始化adapter
                list_tableaux.setAdapter(adapterTableaux);

                /*
                if (adapterTableaux != null) {
                    adapterTableaux.notifyDataSetChanged(); // 通知适配器数据变更
                } */
            }
        }.execute();
    }

    public void getData() {
        String url = "https://api.trello.com/1/members/me?key=" + Constants.api_key + "&token=" + Constants.api_token;
        User user = ApiConnector.MethodGet(url, User.class);

        boardList = new ArrayList<>();

        if (user != null) {
            userId = user.getId();

            for (String boardId : user.getIdBoards()) {

                Board board = new Board();
                board.setId(boardId);
                String url_board = "https://api.trello.com/1/boards/" + boardId  + "?key=" + Constants.api_key + "&token=" + Constants.api_token;
                Board res_board = ApiConnector.MethodGet(url_board, Board.class);
                System.out.println(res_board);
                if (res_board != null){
                    board.setName(res_board.getName());
                }
                boardList.add(board);
            }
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
            public void onPostExecute() {
                runOnUiThread(() -> {
                    adapterTableaux.notifyDataSetChanged();
                    Toast.makeText(MainActivity.this, "Board created", Toast.LENGTH_SHORT).show();
                });
            }
        }.execute();
    }

    protected void create_board_inputDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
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
    }

}