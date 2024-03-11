package com.example.myapplication;


import androidx.appcompat.app.AppCompatActivity;

import org.junit.Test;

import static org.junit.Assert.*;
import android.os.Bundle;
import android.widget.TextView;

import com.example.myapplication.models.Board;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;


/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest extends AppCompatActivity {
    @Test
    public void testAPIGET() {
        String boardId = getIntent().getStringExtra("BOARD_ID");
        Board res_board;
        String url_board = "https://api.trello.com/1/boards/" + boardId  + "?key=" + Constants.api_key + "&token=" + Constants.api_token;
        res_board = ApiConnector.MethodGet(url_board, Board.class);
    }
}