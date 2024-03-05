package com.example.myapplication.interfaces;

public interface FetchDataCallback<T>{
    public void onFetchDataCompleted(Class<T> result);
}
