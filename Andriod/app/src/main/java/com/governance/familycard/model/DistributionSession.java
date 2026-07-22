package com.governance.familycard.model;

import com.google.gson.annotations.SerializedName;

public class DistributionSession {
    @SerializedName("id")           private int id;
    @SerializedName("sessionCode")  private String sessionCode;
    @SerializedName("stockId")      private int stockId;
    @SerializedName("dealerName")   private String dealerName;
    @SerializedName("ward")         private String ward;
    @SerializedName("cycleMonth")   private String cycleMonth;
    @SerializedName("status")       private String status;
    @SerializedName("openedAt")     private String openedAt;
    @SerializedName("closedAt")     private String closedAt;
    @SerializedName("totalScanned") private int totalScanned;

    public int getId() { return id; }
    public String getSessionCode() { return sessionCode; }
    public int getStockId() { return stockId; }
    public String getDealerName() { return dealerName; }
    public String getWard() { return ward; }
    public String getCycleMonth() { return cycleMonth; }
    public String getStatus() { return status; }
    public String getOpenedAt() { return openedAt; }
    public String getClosedAt() { return closedAt; }
    public int getTotalScanned() { return totalScanned; }
}
