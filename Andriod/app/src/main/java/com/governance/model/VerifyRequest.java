package com.governance.model;

import com.google.gson.annotations.SerializedName;

/**
 * Request body for POST /api/voter/verify.
 * Verifies a citizen's election-voter registration using NID + Date of Birth
 * (separate from app account login — see /api/auth/login for that).
 */
public class VerifyRequest {
    @SerializedName("nid") private String nid;
    @SerializedName("dob") private String dob;

    public VerifyRequest(String nid, String dob) {
        this.nid = nid;
        this.dob = dob;
    }
}
