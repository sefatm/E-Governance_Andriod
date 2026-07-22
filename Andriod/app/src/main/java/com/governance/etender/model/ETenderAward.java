package com.governance.etender.model;

import com.google.gson.annotations.SerializedName;

public class ETenderAward {
    @SerializedName("id")            private int id;
    @SerializedName("tenderId")      private int tenderId;
    @SerializedName("bidId")         private int bidId;
    @SerializedName("awardedTo")     private String awardedTo;
    @SerializedName("awardedAmount") private Double awardedAmount;
    @SerializedName("awardDate")     private String awardDate;
    @SerializedName("remarks")       private String remarks;
    @SerializedName("createdAt")     private String createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public int getBidId() { return bidId; }
    public void setBidId(int bidId) { this.bidId = bidId; }

    public String getAwardedTo() { return awardedTo; }
    public void setAwardedTo(String awardedTo) { this.awardedTo = awardedTo; }

    public Double getAwardedAmount() { return awardedAmount; }
    public void setAwardedAmount(Double awardedAmount) { this.awardedAmount = awardedAmount; }

    public String getAwardDate() { return awardDate; }
    public void setAwardDate(String awardDate) { this.awardDate = awardDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
