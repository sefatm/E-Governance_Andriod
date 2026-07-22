package com.governance.health.api;

import com.governance.health.model.EpiChild;
import com.governance.health.model.EpiVaccinationItem;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PUT;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface HealthApiService {

    @POST("api/epi/register")
    Call<Map<String, Object>> registerChild(@Body EpiChild child);

    @GET("api/epi/check/{cardNo}")
    Call<EpiChild> checkByCard(@Path("cardNo") String cardNo);

    @GET("api/epi/schedule/{childId}")
    Call<List<EpiVaccinationItem>> getSchedule(@Path("childId") int childId);

    // ── Admin ────────────────────────────────────────────────────────────────
    @GET("api/epi/children")
    Call<List<EpiChild>> getAllChildren(@Header("Authorization") String token);

    @GET("api/epi/children/pending")
    Call<List<EpiChild>> getPendingChildren(@Header("Authorization") String token);

    @GET("api/epi/children/search")
    Call<List<EpiChild>> searchChildren(@Header("Authorization") String token, @Query("q") String query);

    @GET("api/epi/children/{id}")
    Call<EpiChild> getChildById(@Header("Authorization") String token, @Path("id") int id);

    @PUT("api/epi/approve/{id}")
    Call<Map<String, Object>> approveChild(@Header("Authorization") String token, @Path("id") int id);

    @PUT("api/epi/vaccinate/{vaccId}")
    Call<Map<String, Object>> markGiven(@Header("Authorization") String token, @Path("vaccId") int vaccId, @Body Map<String, String> body);

    @PUT("api/epi/missed/{vaccId}")
    Call<Map<String, Object>> markMissed(@Header("Authorization") String token, @Path("vaccId") int vaccId);

    @GET("api/epi/stats")
    Call<Map<String, Object>> getStats(@Header("Authorization") String token);

    @GET("api/epi/upcoming")
    Call<List<Map<String, Object>>> getUpcoming(@Header("Authorization") String token);

    @GET("api/epi/missed")
    Call<List<Map<String, Object>>> getMissed(@Header("Authorization") String token);

    @DELETE("api/epi/children/{id}")
    Call<Map<String, Object>> deleteChild(@Header("Authorization") String token, @Path("id") int id);
}
