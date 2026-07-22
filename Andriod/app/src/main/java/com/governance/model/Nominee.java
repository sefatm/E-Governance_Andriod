package com.governance.model;

import com.google.gson.annotations.SerializedName;

public class Nominee {
    @SerializedName("id")             private int    id;
    @SerializedName("name")           private String name;
    @SerializedName("party")          private String party;
    @SerializedName("symbol")         private String symbol;
    @SerializedName("symbolFileUrl")  private String symbolFileUrl;
    @SerializedName("area")           private String area;
    @SerializedName("electionType")   private String electionType;
    @SerializedName("status")         private String status;

    public int    getId()            { return id; }
    public String getName()          { return name; }
    public String getParty()         { return party; }
    public String getSymbol()        { return symbol; }
    public String getSymbolFileUrl() { return symbolFileUrl; }
    public String getArea()          { return area; }
    public String getElectionType()  { return electionType; }
    public String getStatus()        { return status; }
}
