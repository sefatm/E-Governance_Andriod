package com.governance.api;

import com.governance.model.AuthResponse;
import com.governance.model.Election;
import com.governance.model.Nominee;
import com.governance.model.VoteRequest;
import com.governance.model.VerifyRequest;
import com.governance.model.VerifyResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Multipart;
import retrofit2.http.Part;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // ── Account Auth (app_user) ──────────────────────────────────────────────
    @POST("api/auth/login")
    Call<AuthResponse> login(@Body Map<String, String> body);

    @POST("api/auth/register")
    Call<Map<String, Object>> register(@Body Map<String, Object> body);

    // ── Forgot / Reset Password (OTP flow) ───────────────────────────────────
    @POST("api/auth/forgot-password/send-otp")
    Call<Map<String, String>> forgotPassword(@Body Map<String, String> email);

    @POST("api/auth/forgot-password/verify-otp")
    Call<Map<String, String>> verifyResetOtp(@Body Map<String, String> data);

    @POST("api/auth/forgot-password/reset")
    Call<Map<String, String>> resetPassword(@Body Map<String, String> data);

    // ── Voter Verify (NID + DOB — election voter lookup, not account login) ──
    @POST("api/voter/verify")
    Call<VerifyResponse> verifyVoter(@Body VerifyRequest request);

    // ── Voter Registration for Elections (requires login) ────────────────────
    @POST("api/voter/create")
    Call<Map<String, Object>> createVoterRegistration(@Header("Authorization") String token, @Body Map<String, Object> body);

    @GET("api/voter/has-voted/{voterId}/{electionId}")
    Call<Boolean> hasVoted(@Header("Authorization") String token, @Path("voterId") int voterId, @Path("electionId") int electionId);

    // ── Voting Zones / Centers (for the Voter Apply form's dropdowns) ────────
    @GET("api/zone/getall")
    Call<List<Map<String, Object>>> getAllZones();

    @GET("api/center/by-zone/{zoneId}")
    Call<List<Map<String, Object>>> getCentersByZone(@Path("zoneId") int zoneId);

    // ── Elections ────────────────────────────────────────────────────────────
    @GET("api/election/getall")
    Call<List<Election>> getAllElections(@Header("Authorization") String token);

    // ── Candidates by election ────────────────────────────────────────────────
    @GET("api/nominee/approved/{electionId}")
    Call<List<Nominee>> getCandidates(@Header("Authorization") String token, @Path("electionId") int electionId);

    // ── Cast Vote ────────────────────────────────────────────────────────────
    @POST("api/vote/cast")
    Call<Map<String, Object>> castVote(@Header("Authorization") String token, @Body VoteRequest request);

    // ── Result ───────────────────────────────────────────────────────────────
    @GET("api/vote/result/{electionId}")
    Call<List<Map<String, Object>>> getResult(@Header("Authorization") String token, @Path("electionId") int electionId);

    // ── Analytics (Election officer / Admin only) ────────────────────────────
    @GET("api/vote/analytics/{electionId}")
    Call<Map<String, Object>> getAnalytics(@Header("Authorization") String token, @Path("electionId") int electionId);

    // ── Voter Management (Admin) ─────────────────────────────────────────────
    @GET("api/voter/getall")
    Call<List<Map<String, Object>>> getAllVoters(@Header("Authorization") String token);

    @GET("api/nominee/getall")
    Call<List<Map<String, Object>>> getAllNomineesRaw(@Header("Authorization") String token);

    @PUT("api/voter/approve/{id}")
    Call<Map<String, Object>> approveVoter(@Header("Authorization") String token, @Path("id") int id);

    @PUT("api/voter/reject/{id}")
    Call<Map<String, Object>> rejectVoter(@Header("Authorization") String token, @Path("id") int id);

    // ── Election Detail ───────────────────────────────────────────────────────
    @GET("api/election/{id}")
    Call<Election> getElectionById(@Header("Authorization") String token, @Path("id") int id);

    // ── Nominee Create (citizen) ─────────────────────────────────────────────
    @Multipart
    @POST("api/nominee/create")
    Call<Map<String, Object>> createNominee(
            @Header("Authorization") String token,
            @Part("name") okhttp3.RequestBody name,
            @Part("fathersName") okhttp3.RequestBody fathersName,
            @Part("mothersName") okhttp3.RequestBody mothersName,
            @Part("nid") okhttp3.RequestBody nid,
            @Part("mobileNumber") okhttp3.RequestBody mobileNumber,
            @Part("dob") okhttp3.RequestBody dob,
            @Part("electionType") okhttp3.RequestBody electionType,
            @Part("area") okhttp3.RequestBody area,
            @Part("party") okhttp3.RequestBody party,
            @Part("symbol") okhttp3.RequestBody symbol,
            @Part okhttp3.MultipartBody.Part symbolFile
    );

    // ── Profile (shared by Admin + Citizen — same app_user account) ──────────
    @GET("api/auth/profile/{id}")
    Call<AuthResponse> getProfile(@Path("id") int id);

    @PUT("api/auth/update-profile")
    Call<AuthResponse> updateProfile(@Header("Authorization") String token, @Body Map<String, Object> body);

    @POST("api/auth/change-password")
    Call<Map<String, Object>> changePassword(@Header("Authorization") String token, @Body Map<String, Object> body);

    @Multipart
    @POST("api/auth/upload-photo")
    Call<Map<String, Object>> uploadProfilePhoto(
            @Header("Authorization") String token,
            @Part("userId") okhttp3.RequestBody userId,
            @Part okhttp3.MultipartBody.Part file
    );

}
