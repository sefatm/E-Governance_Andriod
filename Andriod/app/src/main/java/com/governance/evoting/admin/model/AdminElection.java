package com.governance.evoting.admin.model;

import com.google.gson.annotations.SerializedName;

public class AdminElection {
    @SerializedName("id")          private int    id;
    @SerializedName("name")        private String name;
    @SerializedName("type")        private String type;
    @SerializedName("area")        private String area;
    @SerializedName("startDate")   private String startDate;
    @SerializedName("endDate")     private String endDate;
    @SerializedName("status")      private String status;
    @SerializedName("description") private String description;

    public int    getId()          { return id; }
    public String getName()        { return name; }
    public String getType()        { return type; }
    public String getArea()        { return area; }
    public String getStartDate()   { return startDate; }
    public String getEndDate()     { return endDate; }
    public String getStatus()      { return status; }
    public String getDescription() { return description; }

    public void setId(int id)                   { this.id = id; }
    public void setName(String name)            { this.name = name; }
    public void setType(String type)            { this.type = type; }
    public void setArea(String area)            { this.area = area; }
    public void setStartDate(String d)          { this.startDate = d; }
    public void setEndDate(String d)            { this.endDate = d; }
    public void setStatus(String status)        { this.status = status; }
    public void setDescription(String desc)     { this.description = desc; }
}
