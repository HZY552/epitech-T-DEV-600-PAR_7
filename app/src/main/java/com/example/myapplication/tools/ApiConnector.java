package com.example.myapplication.tools;

import com.google.gson.Gson;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


public class ApiConnector {

    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();

    public static <T> T fetchFromApi(String url, Class<T> classOfT) {
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                assert response.body() != null;
                String responseBody = response.body().string();
                return gson.fromJson(responseBody, classOfT);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}
