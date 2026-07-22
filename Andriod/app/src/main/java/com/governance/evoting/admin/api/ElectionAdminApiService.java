package com.governance.evoting.admin.api;

import com.governance.evoting.admin.model.AdminElection;
import com.governance.evoting.admin.model.AdminNominee;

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

public interface ElectionAdminApiService {

    // ── Elections ─────────────────────────────────────────────────────────────
    @GET("api/election/getall")
    Call<List<AdminElection>> getAllElections(@Header("Authorization") String token);

    @POST("api/election/create")
    Call<AdminElection> createElection(@Header("Authorization") String token, @Body AdminElection body);

    @PUT("api/election/status/{id}")
    Call<AdminElection> updateElectionStatus(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @DELETE("api/election/delete/{id}")
    Call<Map<String, Object>> deleteElection(@Header("Authorization") String token, @Path("id") int id);

    // ── Nominees ─────────────────────────────────────────────────────────────
    @GET("api/nominee/getall")
    Call<List<AdminNominee>> getAllNominees(@Header("Authorization") String token);

    @PUT("api/nominee/approve/{id}")
    Call<Object> approveNominee(@Header("Authorization") String token, @Path("id") int id);

    @PUT("api/nominee/reject/{id}")
    Call<Object> rejectNominee(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @DELETE("api/nominee/delete/{id}")
    Call<Object> deleteNominee(@Header("Authorization") String token, @Path("id") int id);

    // ── Vote Results & Analytics ──────────────────────────────────────────────
    @GET("api/vote/result/{electionId}")
    Call<List<Map<String, Object>>> getResult(@Header("Authorization") String token, @Path("electionId") int electionId);

    @GET("api/vote/analytics/{electionId}")
    Call<Map<String, Object>> getAnalytics(@Header("Authorization") String token, @Path("electionId") int electionId);
}
