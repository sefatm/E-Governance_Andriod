package com.governance.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("id")           private int    id;
    @SerializedName("name")         private String name;
    @SerializedName("email")        private String email;
    @SerializedName("role")         private String role;
    @SerializedName("status")       private String status;
    @SerializedName("photoUrl")     private String photoUrl;
    @SerializedName("token")        private String token;
    @SerializedName("refreshToken") private String refreshToken;
    @SerializedName("expiresIn")    private long   expiresIn;
    @SerializedName("message")      private String message;

    public int    getId()           { return id; }
    public String getName()         { return name; }
    public String getEmail()        { return email; }
    public String getRole()         { return role; }
    public String getStatus()       { return status; }
    public String getPhotoUrl()     { return photoUrl; }
    public String getToken()        { return token; }
    public String getRefreshToken() { return refreshToken; }
    public long   getExpiresIn()    { return expiresIn; }
    public String getMessage()      { return message; }
}
