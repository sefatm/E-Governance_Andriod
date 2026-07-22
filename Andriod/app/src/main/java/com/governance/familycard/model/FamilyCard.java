package com.governance.familycard.model;

import com.google.gson.annotations.SerializedName;

public class FamilyCard {
    @SerializedName("id")                  private int id;
    @SerializedName("cardNo")              private String cardNo;
    @SerializedName("holderName")          private String holderName;
    @SerializedName("nid")                 private String nid;
    @SerializedName("dateOfBirth")         private String dateOfBirth;
    @SerializedName("contact")             private String contact;
    @SerializedName("address")             private String address;
    @SerializedName("ward")                private String ward;
    @SerializedName("unionName")           private String unionName;
    @SerializedName("upazila")             private String upazila;
    @SerializedName("district")            private String district;
    @SerializedName("membersCount")        private int membersCount;
    @SerializedName("incomeMonthly")       private String incomeMonthly;
    @SerializedName("occupation")          private String occupation;
    @SerializedName("husbandOrFatherName") private String husbandOrFatherName;
    @SerializedName("hasOtherCard")        private boolean hasOtherCard;
    @SerializedName("photoUrl")            private String photoUrl;
    @SerializedName("nidFileUrl")          private String nidFileUrl;
    @SerializedName("status")              private String status;
    @SerializedName("rejectionReason")     private String rejectionReason;
    @SerializedName("approvedBy")          private String approvedBy;
    @SerializedName("createdAt")           private String createdAt;

    public int getId() { return id; }
    public String getCardNo() { return cardNo; }
    public String getHolderName() { return holderName; }
    public String getNid() { return nid; }
    public String getDateOfBirth() { return dateOfBirth; }
    public String getContact() { return contact; }
    public String getAddress() { return address; }
    public String getWard() { return ward; }
    public String getUnionName() { return unionName; }
    public String getUpazila() { return upazila; }
    public String getDistrict() { return district; }
    public int getMembersCount() { return membersCount; }
    public String getIncomeMonthly() { return incomeMonthly; }
    public String getOccupation() { return occupation; }
    public String getHusbandOrFatherName() { return husbandOrFatherName; }
    public boolean isHasOtherCard() { return hasOtherCard; }
    public String getPhotoUrl() { return photoUrl; }
    public String getNidFileUrl() { return nidFileUrl; }
    public String getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public String getApprovedBy() { return approvedBy; }
    public String getCreatedAt() { return createdAt; }
}
