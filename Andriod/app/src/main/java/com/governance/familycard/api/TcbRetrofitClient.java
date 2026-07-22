package com.governance.familycard.api;

import com.governance.api.RetrofitClient;

public class TcbRetrofitClient {

    private static TcbApiService apiService = null;

    public static TcbApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(TcbApiService.class);
        }
        return apiService;
    }
}
