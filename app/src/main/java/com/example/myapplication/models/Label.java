package com.example.myapplication.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Label {

    private String id;
    private String idBoard;
    private String color;
    private String name;


    public String getId() {
        return id;
    }

    public Label setId(String id) {
        this.id = id;
        return this;
    }

    public String getColor() {
        return color;
    }

    public Label setColor(String color) {
        this.color = color;
        return this;
    }

    public String getName() {
        return name;
    }

    public Label setName(String name) {
        this.name = name;
        return this;
    }

    public String getIdBoard() {
        return idBoard;
    }

    public Label setIdBoard(String idBoard) {
        this.idBoard = idBoard;
        return this;
    }


}