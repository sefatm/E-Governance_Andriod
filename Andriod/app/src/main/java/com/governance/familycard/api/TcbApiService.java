package com.governance.familycard.api;

import com.governance.familycard.model.DistributionSession;
import com.governance.familycard.model.SessionStatusResponse;
import com.governance.familycard.model.TcbStock;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface TcbApiService {

    // ── Stock ────────────────────────────────────────────────────────────────
    @POST("api/tcb/stock")
    Call<TcbStock> createStock(@Header("Authorization") String token, @Body Map<String, Object> body);

    @GET("api/tcb/stock")
    Call<List<TcbStock>> getAllStock(@Header("Authorization") String token);

    // ── Session ──────────────────────────────────────────────────────────────
    @POST("api/tcb/session/open")
    Call<Map<String, Object>> openSession(@Header("Authorization") String token, @Body Map<String, String> body);

    @PUT("api/tcb/session/{id}/close")
    Call<Map<String, Object>> closeSession(@Header("Authorization") String token, @Path("id") int id);

    @GET("api/tcb/session/{id}/status")
    Call<SessionStatusResponse> getSessionStatus(@Header("Authorization") String token, @Path("id") int id);

    @GET("api/tcb/sessions")
    Call<List<DistributionSession>> getAllSessions(@Header("Authorization") String token);

    // ── Scan / Distribute ────────────────────────────────────────────────────
    @POST("api/tcb/scan")
    Call<Map<String, Object>> scan(@Header("Authorization") String token, @Body Map<String, Object> body);

    // ── History ──────────────────────────────────────────────────────────────
    @GET("api/tcb/history/{cardNo}")
    Call<java.util.List<java.util.Map<String, Object>>> getHistoryByCard(
            @Header("Authorization") String token,
            @retrofit2.http.Path("cardNo") String cardNo);
}
