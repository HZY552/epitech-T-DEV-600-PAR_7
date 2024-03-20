package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.Adapter.AdapterOrganisation;
import com.example.myapplication.models.Organizations;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class OrganizationsActivity extends AppCompatActivity {

    private RecyclerView listOrganisation;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organizations);

        NavigationView navigationView = findViewById(R.id.nav_view);
        drawerLayout = findViewById(R.id.drawer_layout);
        Button openDrawerButton = findViewById(R.id.btn_open);

        ArrayList<Organizations> organizationsArrayList;
        if (getIntent() != null && getIntent().getSerializableExtra("organizations_data") != null) {
            organizationsArrayList = (ArrayList<Organizations>) getIntent().getSerializableExtra("organizations_data");
        } else {
            organizationsArrayList = new ArrayList<>();
        }

        listOrganisation = findViewById(R.id.list_organisation);
        listOrganisation.setLayoutManager(new LinearLayoutManager(this));
        AdapterOrganisation adapter = new AdapterOrganisation(organizationsArrayList, this);
        listOrganisation.setAdapter(adapter);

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
                    Intent intent2 = new Intent(OrganizationsActivity.this, MainActivity.class);
                    startActivity(intent2);
                } else if (id == R.id.nav_board) {
                    Intent intent2 = new Intent(OrganizationsActivity.this, MainActivity.class);
                    startActivity(intent2);
                } else if (id == R.id.nav_workspaces) {

                }
                drawerLayout.closeDrawers(); // Close the navigation drawer when item is selected
                return true;
            }
        });

    }


}
