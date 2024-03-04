package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void btn_token_onclick(View v){
        EditText dt_token = findViewById(R.id.et_token);
        String token = String.valueOf(dt_token.getText());
        Toast.makeText(MainActivity.this, token, Toast.LENGTH_SHORT).show();
    }
}