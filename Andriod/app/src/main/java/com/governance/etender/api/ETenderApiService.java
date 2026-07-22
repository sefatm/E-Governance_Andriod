package com.governance.etender.api;

import com.governance.etender.model.AdminLoginResponse;
import com.governance.etender.model.ETenderAward;
import com.governance.etender.model.ETenderBid;
import com.governance.etender.model.ETenderNotice;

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

public interface ETenderApiService {

    // ── Admin Login ──────────────────────────────────────────────────────────
    @POST("api/auth/login")
    Call<AdminLoginResponse> login(@Body Map<String, String> body);

    // ── Tender Notices ───────────────────────────────────────────────────────
    @GET("api/etender/notice/getall")
    Call<List<ETenderNotice>> getAllNotices();

    @GET("api/etender/notice/open")
    Call<List<ETenderNotice>> getOpenNotices();

    @GET("api/etender/notice/{id}")
    Call<ETenderNotice> getNoticeById(@Path("id") int id);

    @POST("api/etender/notice/create")
    Call<ETenderNotice> createNotice(@Header("Authorization") String token, @Body ETenderNotice notice);

    @PUT("api/etender/notice/update/{id}")
    Call<ETenderNotice> updateNotice(@Header("Authorization") String token, @Path("id") int id, @Body ETenderNotice notice);

    @PUT("api/etender/notice/status/{id}")
    Call<Map<String, Object>> updateNoticeStatus(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @DELETE("api/etender/notice/delete/{id}")
    Call<Map<String, Object>> deleteNotice(@Header("Authorization") String token, @Path("id") int id);

    // ── Bids ─────────────────────────────────────────────────────────────────
    @POST("api/etender/bid/submit")
    Call<ETenderBid> submitBid(@Header("Authorization") String token, @Body ETenderBid bid);

    @GET("api/etender/bid/getall")
    Call<List<ETenderBid>> getAllBids(@Header("Authorization") String token);

    @GET("api/etender/bid/tender/{tenderId}")
    Call<List<ETenderBid>> getBidsByTender(@Header("Authorization") String token, @Path("tenderId") int tenderId);

    @GET("api/etender/bid/lowest/{tenderId}")
    Call<Map<String, Object>> getLowestBid(@Path("tenderId") int tenderId);

    @GET("api/etender/bid/count/{tenderId}")
    Call<Map<String, Object>> getBidCount(@Path("tenderId") int tenderId);

    @PUT("api/etender/bid/verify-doc/{id}")
    Call<Map<String, Object>> verifyDoc(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, Object> body);

    @PUT("api/etender/bid/status/{id}")
    Call<Map<String, Object>> updateBidStatus(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    // ── Award ────────────────────────────────────────────────────────────────
    @POST("api/etender/award/create")
    Call<ETenderAward> createAward(@Header("Authorization") String token, @Body ETenderAward award);

    @GET("api/etender/award/getall")
    Call<List<ETenderAward>> getAllAwards(@Header("Authorization") String token);

    @GET("api/etender/award/tender/{tenderId}")
    Call<ETenderAward> getAwardByTender(@Header("Authorization") String token, @Path("tenderId") int tenderId);
}
