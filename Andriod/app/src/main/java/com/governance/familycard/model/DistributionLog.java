package com.governance.familycard.model;

import com.google.gson.annotations.SerializedName;

public class DistributionLog {
    @SerializedName("id")         private int id;
    @SerializedName("sessionId")  private int sessionId;
    @SerializedName("cardNo")     private String cardNo;
    @SerializedName("cardType")   private String cardType;
    @SerializedName("holderName") private String holderName;
    @SerializedName("nid")        private String nid;
    @SerializedName("ward")       private String ward;
    @SerializedName("oilLitre")   private double oilLitre;
    @SerializedName("riceKg")     private double riceKg;
    @SerializedName("lentilKg")   private double lentilKg;
    @SerializedName("sugarKg")    private double sugarKg;
    @SerializedName("cashAmount") private double cashAmount;
    @SerializedName("scannedAt")  private String scannedAt;
    @SerializedName("scannedBy")  private String scannedBy;

    public int getId() { return id; }
    public int getSessionId() { return sessionId; }
    public String getCardNo() { return cardNo; }
    public String getCardType() { return cardType; }
    public String getHolderName() { return holderName; }
    public String getNid() { return nid; }
    public String getWard() { return ward; }
    public double getOilLitre() { return oilLitre; }
    public double getRiceKg() { return riceKg; }
    public double getLentilKg() { return lentilKg; }
    public double getSugarKg() { return sugarKg; }
    public double getCashAmount() { return cashAmount; }
    public String getScannedAt() { return scannedAt; }
    public String getScannedBy() { return scannedBy; }
}
