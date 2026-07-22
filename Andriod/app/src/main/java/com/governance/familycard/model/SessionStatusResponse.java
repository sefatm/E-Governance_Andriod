package com.governance.familycard.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class SessionStatusResponse {
    @SerializedName("session") private DistributionSession session;
    @SerializedName("logs")    private List<DistributionLog> logs;
    @SerializedName("stock")   private Map<String, Object> stock;

    public DistributionSession getSession() { return session; }
    public List<DistributionLog> getLogs() { return logs; }
    public Map<String, Object> getStock() { return stock; }
}
