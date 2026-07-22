package com.governance.superadmin.api;

import com.governance.api.RetrofitClient;

public class UserAdminRetrofitClient {

    private static UserAdminApiService apiService = null;

    public static UserAdminApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(UserAdminApiService.class);
        }
        return apiService;
    }
}
