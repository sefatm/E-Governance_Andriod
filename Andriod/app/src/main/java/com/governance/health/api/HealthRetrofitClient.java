package com.governance.health.api;

import com.governance.api.RetrofitClient;

public class HealthRetrofitClient {

    public static final String BASE_URL = RetrofitClient.BASE_URL;

    private static HealthApiService apiService = null;

    public static HealthApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(HealthApiService.class);
        }
        return apiService;
    }
}
