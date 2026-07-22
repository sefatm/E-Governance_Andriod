package com.governance.model;

import com.google.gson.annotations.SerializedName;

/**
 * Response body for POST /api/voter/verify.
 * Returns the voter_registration record id (voterId) needed when casting a vote
 * — distinct from the app_user id used for account login.
 */
public class VerifyResponse {
    @SerializedName("voterId") private int    voterId;
    @SerializedName("name")    private String name;
    @SerializedName("email")   private String email;
    @SerializedName("message") private String message;

    public int    getVoterId() { return voterId; }
    public String getName()    { return name; }
    public String getEmail()   { return email; }
    public String getMessage() { return message; }
}
