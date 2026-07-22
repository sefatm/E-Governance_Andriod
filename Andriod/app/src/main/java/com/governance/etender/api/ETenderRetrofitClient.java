package com.governance.etender.api;

import com.governance.api.RetrofitClient;

public class ETenderRetrofitClient {

    private static ETenderApiService apiService = null;

    public static ETenderApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(ETenderApiService.class);
        }
        return apiService;
    }
}
