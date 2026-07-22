package com.governance.familycard.model;

import com.google.gson.annotations.SerializedName;

public class TcbStock {
    @SerializedName("id")                 private int id;
    @SerializedName("batchLabel")         private String batchLabel;
    @SerializedName("cycleMonth")         private String cycleMonth;
    @SerializedName("ward")               private String ward;
    @SerializedName("dealerName")         private String dealerName;
    @SerializedName("oilLitre")           private double oilLitre;
    @SerializedName("riceKg")             private double riceKg;
    @SerializedName("lentilKg")           private double lentilKg;
    @SerializedName("sugarKg")            private double sugarKg;
    @SerializedName("cashAmount")         private double cashAmount;
    @SerializedName("totalCards")         private int totalCards;
    @SerializedName("distributed")        private int distributed;

    public int getId() { return id; }
    public String getBatchLabel() { return batchLabel; }
    public String getCycleMonth() { return cycleMonth; }
    public String getWard() { return ward; }
    public String getDealerName() { return dealerName; }
    public double getOilLitre() { return oilLitre; }
    public double getRiceKg() { return riceKg; }
    public double getLentilKg() { return lentilKg; }
    public double getSugarKg() { return sugarKg; }
    public double getCashAmount() { return cashAmount; }
    public int getTotalCards() { return totalCards; }
    public int getDistributed() { return distributed; }
}
