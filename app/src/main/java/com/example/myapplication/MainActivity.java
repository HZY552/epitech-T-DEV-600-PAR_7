package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private String UserId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void btn_token_onclick(View v){
        EditText dt_token = findViewById(R.id.et_token);
        String token = String.valueOf(dt_token.getText());

        fetchTrelloId();

        Toast.makeText(MainActivity.this, UserId, Toast.LENGTH_SHORT).show();
    }

    public void fetchTrelloId() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String urlString = "https://api.trello.com/1/members/me?key=REDACTED&token=REDACTED";
                    URL url = new URL(urlString);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");

                    // Read the response
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());

                    String id = jsonResponse.getString("id");

                    // Use the id as needed
                    //Toast.makeText(MainActivity.this,"User ID : " + id, Toast.LENGTH_SHORT).show();
                    System.out.println("User ID : " + id);
                    UserId = id;

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        thread.start();
    }
}