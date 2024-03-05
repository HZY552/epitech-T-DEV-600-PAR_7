package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import com.example.myapplication.models.User;
import com.example.myapplication.tools.ApiConnector;
import com.example.myapplication.tools.BackgroundTask;
import com.example.myapplication.tools.Constants;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {
    private String userId = null;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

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
    }

    public void btn_token_onclick(View v){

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