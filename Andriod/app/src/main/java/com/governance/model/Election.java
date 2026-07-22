package com.governance.model;

import com.google.gson.annotations.SerializedName;

public class Election {
    @SerializedName("id")           private int    id;
    @SerializedName("name")         private String name;
    @SerializedName("type")         private String type;
    @SerializedName("area")         private String area;
    @SerializedName("startDate")    private String startDate;
    @SerializedName("endDate")      private String endDate;
    @SerializedName("status")       private String status;

    public int    getId()        { return id; }
    public String getName()      { return name; }
    public String getType()      { return type; }
    public String getArea()      { return area; }
    public String getStartDate() { return startDate; }
    public String getEndDate()   { return endDate; }
    public String getStatus()    { return status; }
}
