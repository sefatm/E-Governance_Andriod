package com.governance.health.model;

import com.google.gson.annotations.SerializedName;

public class EpiChild {
    @SerializedName("id")            private Integer id;
    @SerializedName("childName")     private String childName;
    @SerializedName("dateOfBirth")   private String dateOfBirth;
    @SerializedName("gender")        private String gender;
    @SerializedName("fatherName")    private String fatherName;
    @SerializedName("motherName")    private String motherName;
    @SerializedName("guardianNid")   private String guardianNid;
    @SerializedName("guardianPhone") private String guardianPhone;
    @SerializedName("guardianEmail") private String guardianEmail;
    @SerializedName("ward")          private String ward;
    @SerializedName("unionName")     private String unionName;
    @SerializedName("upazila")       private String upazila;
    @SerializedName("district")      private String district;
    @SerializedName("address")       private String address;
    @SerializedName("cardNo")        private String cardNo;
    @SerializedName("status")        private String status;
    @SerializedName("registeredBy")  private String registeredBy;
    @SerializedName("createdAt")     private String createdAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getChildName() { return childName; }
    public void setChildName(String childName) { this.childName = childName; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }

    public String getGuardianNid() { return guardianNid; }
    public void setGuardianNid(String guardianNid) { this.guardianNid = guardianNid; }

    public String getGuardianPhone() { return guardianPhone; }
    public void setGuardianPhone(String guardianPhone) { this.guardianPhone = guardianPhone; }

    public String getGuardianEmail() { return guardianEmail; }
    public void setGuardianEmail(String guardianEmail) { this.guardianEmail = guardianEmail; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getUnionName() { return unionName; }
    public void setUnionName(String unionName) { this.unionName = unionName; }

    public String getUpazila() { return upazila; }
    public void setUpazila(String upazila) { this.upazila = upazila; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCardNo() { return cardNo; }
    public void setCardNo(String cardNo) { this.cardNo = cardNo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRegisteredBy() { return registeredBy; }
    public void setRegisteredBy(String registeredBy) { this.registeredBy = registeredBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
