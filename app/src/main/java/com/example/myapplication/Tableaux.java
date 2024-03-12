package com.example.myapplication;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.models.Board;
import com.example.myapplication.models.DeleteRes;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;

public class Tableaux extends AppCompatActivity {

    protected TextView tableaux_name;
    protected String boardId;
    protected Board res_board;
    protected Button btn_delete_board;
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
        res_board = ApiConnector.MethodGet(url_board, Board.class);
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
            public void onPostExecute() {

            }
        }.execute();
    }

    protected void confirm_delete(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Board : " + res_board.getName());

        builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                delete_board();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    protected void returnToMainActivity() {
        Intent intent = new Intent(Tableaux.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}