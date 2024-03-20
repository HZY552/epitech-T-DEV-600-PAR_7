package com.example.myapplication.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Organizations implements Serializable {

    private String id;
    private String name;
    private String displayName;

    public Organizations(String id, String name, String displayName){
        this.id = id;
        this.name = name;
        this.displayName = displayName;
    }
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
