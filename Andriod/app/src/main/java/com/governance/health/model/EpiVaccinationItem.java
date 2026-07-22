package com.governance.health.model;

import com.google.gson.annotations.SerializedName;

public class EpiVaccinationItem {
    @SerializedName("id")            private int id;
    @SerializedName("vaccineName")   private String vaccineName;
    @SerializedName("doseNo")        private String doseNo;
    @SerializedName("scheduledDate") private String scheduledDate;
    @SerializedName("givenDate")     private String givenDate;
    @SerializedName("status")        private String status;
    @SerializedName("givenBy")       private String givenBy;
    @SerializedName("healthCenter")  private String healthCenter;
    @SerializedName("batchNo")       private String batchNo;
    @SerializedName("remarks")       private String remarks;

    public int getId() { return id; }
    public String getVaccineName() { return vaccineName; }
    public String getDoseNo() { return doseNo; }
    public String getScheduledDate() { return scheduledDate; }
    public String getGivenDate() { return givenDate; }
    public String getStatus() { return status; }
    public String getGivenBy() { return givenBy; }
    public String getHealthCenter() { return healthCenter; }
    public String getBatchNo() { return batchNo; }
    public String getRemarks() { return remarks; }
}
