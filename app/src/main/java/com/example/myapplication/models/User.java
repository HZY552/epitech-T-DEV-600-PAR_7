package com.example.myapplication.models;

import java.lang.reflect.Array;

public class  User {
    private String id;
    private String fullName;
    private String email;
    private String[] idBoards;
    private String[] idOrganizations;
    private String username;


    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String[] getIdBoards() {
        return idBoards;
    }

    public void setIdBoards(String[] idBoards) {
        this.idBoards = idBoards;
    }

    public String[] getIdOrganizations() {
        return idOrganizations;
    }

    public void setIdOrganizations(String[] idOrganizations) {
        this.idOrganizations = idOrganizations;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
