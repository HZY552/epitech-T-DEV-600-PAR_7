package com.example.myapplication.tools;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.RequestBody;
import okhttp3.MediaType;




public class ApiConnector {

    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");


    public static <T> T MethodGet(String url, Class<T> classOfT) {
        try {
            Request request = new Request.Builder()
                    .get()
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

    public static <T> T MethodPost(String url, Object payload, Class<T> classOfT) {

        String jsonPayload = gson.toJson(payload); // Convert the payload object to JSON string This allows you to pass any object that will be converted into a JSON string as the body of the POST request

        try {
            RequestBody body = RequestBody.create(jsonPayload, JSON);
            Request request = new Request.Builder()
                    .post(body)
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response.code() + ": " + response.message());
                }

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, classOfT);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static <T> T update(String url, Class<T> classOfT) {

        RequestBody requestBody = RequestBody.create("", null);

        Request request = new Request.Builder()
                .put(requestBody)
                .url(url)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }

            if (response.body() == null) {
                throw new NullPointerException("Response body is null");
            }

            String responseBody = response.body().string();
            return gson.fromJson(responseBody, classOfT);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static <T> T MethodDelete(String url, Class<T> classOfT) {
        try {
            Request request = new Request.Builder()
                    .delete()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Unexpected code " + response);
                }

                if (response.body() == null) {
                    throw new NullPointerException("Response body is null");
                }

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, classOfT);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static JsonObject MethodGetJsonObject(String url) {
        try {
            Request request = new Request.Builder()
                    .get()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                String responseBody = response.body().string();
                JsonElement element = new JsonParser().parse(responseBody);
                return element.getAsJsonObject();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static JsonArray MethodGetJsonArray(String url) {
        try {
            Request request = new Request.Builder()
                    .get()
                    .url(url)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                String responseBody = response.body().string();

                JsonElement element = new JsonParser().parse(responseBody);
                return element.getAsJsonArray();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static JsonObject MethodPostJsonObject(String url, JsonObject jsonPayload) {
        try {
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(jsonPayload.toString(), JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, JsonObject.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static JsonObject MethodPutJsonObject(String url, JsonObject jsonPayload) {
        try {
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(jsonPayload.toString(), JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .put(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, JsonObject.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static JsonArray MethodPutJsonArray(String url, JsonArray jsonPayload) {
        try {
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(jsonPayload.toString(), JSON);
            Request request = new Request.Builder()
                    .url(url)
                    .put(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

                String responseBody = response.body().string();
                return gson.fromJson(responseBody, JsonArray.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
