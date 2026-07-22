package com.governance.familycard.api;

import com.governance.api.RetrofitClient;

public class FamilyCardRetrofitClient {

    public static final String BASE_URL = RetrofitClient.BASE_URL;

    private static FamilyCardApiService apiService = null;

    public static FamilyCardApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(FamilyCardApiService.class);
        }
        return apiService;
    }
}
