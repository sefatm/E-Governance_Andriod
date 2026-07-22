package com.governance.evoting.admin.api;

import com.governance.api.RetrofitClient;

public class ElectionAdminRetrofitClient {

    private static ElectionAdminApiService apiService = null;

    public static ElectionAdminApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(ElectionAdminApiService.class);
        }
        return apiService;
    }
}
