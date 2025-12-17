package com.attendance.models;

import com.google.gson.JsonElement;

public class ApiResponse {
    private boolean success;
    private String message;
    private JsonElement data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public JsonElement getData() { return data; }
}
