package com.example.myapplication.models;

public class List {

    private String id;
    private String name;
    private Boolean closed;
    private String color;
    private String idBoard;
    private int pos;
    private boolean subscribed;
    private String softLimit;

    public String getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Boolean getClosed() {
        return closed;
    }

    public boolean isSubscribed() {
        return subscribed;
    }

    public int getPos() {
        return pos;
    }

    public String getColor() {
        return color;
    }

    public String getIdBoard() {
        return idBoard;
    }

    public String getSoftLimit() {
        return softLimit;
    }

    public void setClosed(Boolean closed) {
        this.closed = closed;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setIdBoard(String idBoard) {
        this.idBoard = idBoard;
    }

    public void setPos(int pos) {
        this.pos = pos;
    }

    public void setSoftLimit(String softLimit) {
        this.softLimit = softLimit;
    }

    public void setSubscribed(boolean subscribed) {
        this.subscribed = subscribed;
    }
}
