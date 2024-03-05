package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import com.example.myapplication.models.User;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;

public class MainActivity extends AppCompatActivity {
    private String userId = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void btn_token_onclick(View v){
        EditText dt_token = findViewById(R.id.et_token);
        String token = String.valueOf(dt_token.getText());

        new BackgroundTask(MainActivity.this) {
            @Override
            public void doInBackground() {
                getData();
                System.out.println(userId);
            }

            @Override
            public void onPostExecute() {
                Toast.makeText(MainActivity.this, userId, Toast.LENGTH_SHORT).show();
            }
        }.execute();
    }

    public void getData(){
        //https://api.trello.com/1/members/me?key=REDACTED&token=REDACTED
        String url = "https://api.trello.com/1/members/me?key=" + Constants.api_key + "&token=" + Constants.api_token;
        User user = ApiConnector.fetchFromApi(url, User.class);

        if (user != null) {
            System.out.println(user.getFullName());
            System.out.println(user.getIdBoards());
            System.out.println(user.getUsername());
            userId = user.getId();
        }
    }
}