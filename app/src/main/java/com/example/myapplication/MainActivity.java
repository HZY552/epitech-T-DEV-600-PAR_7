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
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private String userId = null;
    private DrawerLayout drawerLayout;

    private RecyclerView list_tableaux;
    private AdapterTableaux adapterTableaux;
    private List<Board> boardList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        Button openDrawerButton = findViewById(R.id.btn_open);
        Button add_board_button = findViewById(R.id.Add_Board);


        add_board_button.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {

                AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                builder.setTitle("New Board Name"); // Set the title of the dialog

                final EditText input = new EditText(v.getContext());
                input.setInputType(InputType.TYPE_CLASS_TEXT);
                builder.setView(input);

                builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String boardName = input.getText().toString();
                        //create a new cardboard here
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                builder.show();
            }
        });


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

        // 在这里初始化boardList，确保它不为null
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
}