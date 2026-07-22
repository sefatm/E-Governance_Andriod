package com.governance.etender.model;

import com.google.gson.annotations.SerializedName;

public class ETenderBid {
    @SerializedName("id")              private int id;
    @SerializedName("tenderId")        private int tenderId;
    @SerializedName("bidderName")      private String bidderName;
    @SerializedName("companyName")     private String companyName;
    @SerializedName("nid")             private String nid;
    @SerializedName("mobile")          private String mobile;
    @SerializedName("email")           private String email;
    @SerializedName("bidAmount")       private Double bidAmount;
    @SerializedName("completionDays")  private int completionDays;
    @SerializedName("experienceYears") private int experienceYears;
    @SerializedName("previousWorks")   private String previousWorks;
    @SerializedName("emdReceiptNo")    private String emdReceiptNo;
    @SerializedName("documentUrl")     private String documentUrl;
    @SerializedName("docVerified")     private Boolean docVerified;
    @SerializedName("docRemark")       private String docRemark;
    @SerializedName("isLowest")        private Boolean isLowest;
    @SerializedName("status")          private String status;
    @SerializedName("submittedAt")     private String submittedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTenderId() { return tenderId; }
    public void setTenderId(int tenderId) { this.tenderId = tenderId; }

    public String getBidderName() { return bidderName; }
    public void setBidderName(String bidderName) { this.bidderName = bidderName; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getNid() { return nid; }
    public void setNid(String nid) { this.nid = nid; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Double getBidAmount() { return bidAmount; }
    public void setBidAmount(Double bidAmount) { this.bidAmount = bidAmount; }

    public int getCompletionDays() { return completionDays; }
    public void setCompletionDays(int completionDays) { this.completionDays = completionDays; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    public String getPreviousWorks() { return previousWorks; }
    public void setPreviousWorks(String previousWorks) { this.previousWorks = previousWorks; }

    public String getEmdReceiptNo() { return emdReceiptNo; }
    public void setEmdReceiptNo(String emdReceiptNo) { this.emdReceiptNo = emdReceiptNo; }

    public String getDocumentUrl() { return documentUrl; }
    public void setDocumentUrl(String documentUrl) { this.documentUrl = documentUrl; }

    public Boolean getDocVerified() { return docVerified; }
    public void setDocVerified(Boolean docVerified) { this.docVerified = docVerified; }

    public String getDocRemark() { return docRemark; }
    public void setDocRemark(String docRemark) { this.docRemark = docRemark; }

    public Boolean getIsLowest() { return isLowest; }
    public void setIsLowest(Boolean isLowest) { this.isLowest = isLowest; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
}
