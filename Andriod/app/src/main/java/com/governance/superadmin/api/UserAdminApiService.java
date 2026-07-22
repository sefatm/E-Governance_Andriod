package com.governance.superadmin.api;

import com.governance.superadmin.model.AppUserInfo;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UserAdminApiService {

    @GET("api/users/getall")
    Call<List<AppUserInfo>> getAll(@Header("Authorization") String token);

    @GET("api/users/pending")
    Call<List<AppUserInfo>> getPending(@Header("Authorization") String token);

    @GET("api/users/{id}")
    Call<AppUserInfo> getById(@Header("Authorization") String token, @Path("id") int id);

    @PUT("api/users/update-role/{id}")
    Call<Map<String, Object>> updateRole(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @PUT("api/users/update-status/{id}")
    Call<Map<String, Object>> updateStatus(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @PUT("api/users/approve/{id}")
    Call<Map<String, Object>> approve(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @PUT("api/users/reject/{id}")
    Call<Map<String, Object>> reject(@Header("Authorization") String token, @Path("id") int id);

    @DELETE("api/users/delete/{id}")
    Call<Map<String, Object>> delete(@Header("Authorization") String token, @Path("id") int id);
}
