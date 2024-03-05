package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.Adapter.AdapterTableaux;
import com.example.myapplication.models.Board;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;

public class Tableaux extends AppCompatActivity {

    protected TextView tableaux_name;
    protected String boardId;
    protected Board res_board;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tableaux);

        boardId = getIntent().getStringExtra("BOARD_ID");

        tableaux_name = findViewById(R.id.tableaux_name);

        load_data();
    }

    public void load_data(){

        new BackgroundTask(Tableaux.this) {
            @Override
            public void doInBackground() {
                getData();
            }

            @Override
            public void onPostExecute() {
                tableaux_name.setText(res_board.getName());
            }
        }.execute();
    }

    protected void getData(){
        String url_board = "https://api.trello.com/1/boards/" + boardId  + "?key=" + Constants.api_key + "&token=" + Constants.api_token;
        res_board = ApiConnector.fetchFromApi(url_board, Board.class);
    }
}