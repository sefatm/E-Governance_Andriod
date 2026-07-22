package com.governance.familycard.model;

import com.google.gson.annotations.SerializedName;

public class FamilyCardStatusResponse {
    @SerializedName("cardNo")          private String cardNo;
    @SerializedName("status")          private String status;
    @SerializedName("holderName")      private String holderName;
    @SerializedName("rejectionReason") private String rejectionReason;

    public String getCardNo() { return cardNo; }
    public String getStatus() { return status; }
    public String getHolderName() { return holderName; }
    public String getRejectionReason() { return rejectionReason; }
}
