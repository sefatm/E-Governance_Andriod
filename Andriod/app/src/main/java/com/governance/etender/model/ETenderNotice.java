package com.governance.etender.model;

import com.google.gson.annotations.SerializedName;

public class ETenderNotice {
    @SerializedName(value = "id")
    private int id;

    @SerializedName(value = "tenderNo", alternate = "tender_no")
    private String tenderNo;

    @SerializedName(value = "title", alternate = "tender_title")
    private String title;

    @SerializedName(value = "category", alternate = "tender_category")
    private String category;

    @SerializedName(value = "description", alternate = "tender_description")
    private String description;

    @SerializedName(value = "estimatedCost", alternate = "estimated_cost")
    private Object estimatedCost;

    @SerializedName(value = "emdAmount", alternate = "emd_amount")
    private Object emdAmount;

    @SerializedName(value = "startDate", alternate = "start_date")
    private String startDate;

    @SerializedName(value = "endDate", alternate = "end_date")
    private String endDate;

    @SerializedName(value = "workLocation", alternate = "work_location")
    private String workLocation;

    @SerializedName(value = "documentUrl", alternate = "document_url")
    private String documentUrl;

    @SerializedName(value = "status", alternate = "tender_status")
    private String status;

    @SerializedName(value = "bidCount", alternate = "bid_count")
    private Object bidCount;

    @SerializedName(value = "lowestBid", alternate = "lowest_bid")
    private Object lowestBid;

    @SerializedName(value = "createdAt", alternate = "created_at")
    private String createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenderNo() { return tenderNo; }
    public void setTenderNo(String tenderNo) { this.tenderNo = tenderNo; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getEstimatedCost() {
        if (estimatedCost == null) return null;
        if (estimatedCost instanceof Number) return ((Number) estimatedCost).doubleValue();
        try { return Double.parseDouble(estimatedCost.toString()); } catch (Exception e) { return null; }
    }
    public void setEstimatedCost(Object estimatedCost) { this.estimatedCost = estimatedCost; }

    public Double getEmdAmount() {
        if (emdAmount == null) return null;
        if (emdAmount instanceof Number) return ((Number) emdAmount).doubleValue();
        try { return Double.parseDouble(emdAmount.toString()); } catch (Exception e) { return null; }
    }
    public void setEmdAmount(Object emdAmount) { this.emdAmount = emdAmount; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getWorkLocation() { return workLocation; }
    public void setWorkLocation(String workLocation) { this.workLocation = workLocation; }

    public String getDocumentUrl() { return documentUrl; }
    public void setDocumentUrl(String documentUrl) { this.documentUrl = documentUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getBidCount() {
        if (bidCount == null) return 0;
        if (bidCount instanceof Number) return ((Number) bidCount).intValue();
        try { return Integer.parseInt(bidCount.toString()); } catch (Exception e) { return 0; }
    }
    public void setBidCount(Object bidCount) { this.bidCount = bidCount; }

    public Double getLowestBid() {
        if (lowestBid == null) return null;
        if (lowestBid instanceof Number) return ((Number) lowestBid).doubleValue();
        try { return Double.parseDouble(lowestBid.toString()); } catch (Exception e) { return null; }
    }
    public void setLowestBid(Object lowestBid) { this.lowestBid = lowestBid; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
