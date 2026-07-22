package com.governance.superadmin.model;

import com.google.gson.annotations.SerializedName;

public class AppUserInfo {
    @SerializedName("id")        private int    id;
    @SerializedName("name")      private String name;
    @SerializedName("email")     private String email;
    @SerializedName("role")      private String role;
    @SerializedName("status")    private String status;
    @SerializedName("photoUrl")  private String photoUrl;
    @SerializedName("createdAt") private String createdAt;

    public int    getId()        { return id; }
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public String getRole()      { return role; }
    public String getStatus()    { return status; }
    public String getPhotoUrl()  { return photoUrl; }
    public String getCreatedAt() { return createdAt; }
}
