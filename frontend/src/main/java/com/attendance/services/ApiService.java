package com.attendance.services;

import com.attendance.models.ApiResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;

public class ApiService {
    private static final String BASE_URL = "http://127.0.0.1:8000";
    private final OkHttpClient client;
    private final Gson gson;

    public ApiService() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    public ApiResponse registerStudent(String name, String rollNo, String className, java.util.List<String> base64Images) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("roll_no", rollNo);
        json.addProperty("class_name", className);
        
        com.google.gson.JsonArray imagesArray = new com.google.gson.JsonArray();
        for (String img : base64Images) {
            imagesArray.add(img);
        }
        json.add("face_images", imagesArray);

        RequestBody body = RequestBody.create(json.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/students/register")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse markAttendance(String base64Image) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("face_image", base64Image);

        RequestBody body = RequestBody.create(json.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/attendance/mark")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse getTodayAttendance() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/attendance/today")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }
    
    public ApiResponse getStudentHistory(String rollNo) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/attendance/history?roll_no=" + rollNo)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse getSettings() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/attendance/settings")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse updateSettings(int startHour, int endHour) throws IOException {
        JsonObject json = new JsonObject();
        json.addProperty("start_hour", startHour);
        json.addProperty("end_hour", endHour);

        RequestBody body = RequestBody.create(json.toString(), MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/attendance/settings")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse getClassDistribution() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/analytics/class-distribution")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse getTopStudents() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/analytics/top-students")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse getStudents() throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/students/list")
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }

    public ApiResponse deleteStudent(int id) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + "/students/" + id)
                .delete()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return gson.fromJson(response.body().string(), ApiResponse.class);
        }
    }
}
