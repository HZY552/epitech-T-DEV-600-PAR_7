package com.example.myapplication.models;

import java.util.ArrayList;
import java.util.List;

public class Organizations {

    private String id;
    private String name;
    private String displayName;
    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getName() {
        return name;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setName(String name) {
        this.name = name;
    }
}
