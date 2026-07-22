package com.governance.evoting.admin.model;

import com.google.gson.annotations.SerializedName;

public class AdminNominee {
    @SerializedName("id")               private int    id;
    @SerializedName("name")             private String name;
    @SerializedName("fathersName")      private String fathersName;
    @SerializedName("mothersName")      private String mothersName;
    @SerializedName("nid")              private String nid;
    @SerializedName("mobileNumber")     private String mobileNumber;
    @SerializedName("dob")              private String dob;
    @SerializedName("electionType")     private String electionType;
    @SerializedName("area")             private String area;
    @SerializedName("party")            private String party;
    @SerializedName("symbol")           private String symbol;
    @SerializedName("symbolFileUrl")    private String symbolFileUrl;
    @SerializedName("status")           private String status;
    @SerializedName("rejectReason")     private String rejectReason;

    public int    getId()            { return id; }
    public String getName()          { return name; }
    public String getFathersName()   { return fathersName; }
    public String getMothersName()   { return mothersName; }
    public String getNid()           { return nid; }
    public String getMobileNumber()  { return mobileNumber; }
    public String getDob()           { return dob; }
    public String getElectionType()  { return electionType; }
    public String getArea()          { return area; }
    public String getParty()         { return party; }
    public String getSymbol()        { return symbol; }
    public String getSymbolFileUrl() { return symbolFileUrl; }
    public String getStatus()        { return status; }
    public String getRejectReason()  { return rejectReason; }
}
