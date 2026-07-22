package com.governance.familycard.api;

import com.governance.familycard.model.FamilyCard;
import com.governance.familycard.model.FamilyCardStatusResponse;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface FamilyCardApiService {

    @Multipart
    @POST("api/family-card/apply")
    Call<Map<String, Object>> apply(
            @Part("holderName") RequestBody holderName,
            @Part("nid") RequestBody nid,
            @Part("dateOfBirth") RequestBody dateOfBirth,
            @Part("contact") RequestBody contact,
            @Part("address") RequestBody address,
            @Part("ward") RequestBody ward,
            @Part("unionName") RequestBody unionName,
            @Part("upazila") RequestBody upazila,
            @Part("district") RequestBody district,
            @Part("membersCount") RequestBody membersCount,
            @Part("incomeMonthly") RequestBody incomeMonthly,
            @Part("occupation") RequestBody occupation,
            @Part("husbandOrFatherName") RequestBody husbandOrFatherName,
            @Part("hasOtherCard") RequestBody hasOtherCard,
            @Part MultipartBody.Part photo,
            @Part MultipartBody.Part nidFile
    );

    @GET("api/family-card/check/{nid}")
    Call<FamilyCardStatusResponse> checkByNid(@Path("nid") String nid);

    // ── Admin ────────────────────────────────────────────────────────────────
    @GET("api/family-card/getall")
    Call<List<FamilyCard>> getAll(@Header("Authorization") String token);

    @GET("api/family-card/status/{status}")
    Call<List<FamilyCard>> getByStatus(@Header("Authorization") String token, @Path("status") String status);

    @PUT("api/family-card/status/{id}")
    Call<Map<String, Object>> updateStatus(@Header("Authorization") String token, @Path("id") int id, @Body Map<String, String> body);

    @DELETE("api/family-card/{id}")
    Call<Map<String, Object>> deleteCard(@Header("Authorization") String token, @Path("id") int id);

    // ── PDF Download ──────────────────────────────────────────────────────────
    // Uses Retrofit's own OkHttp client (instead of DownloadManager) so it isn't
    // blocked by Android's cleartext-HTTP restriction on targetSdk 28+.
    @retrofit2.http.Streaming
    @GET("api/family-card/download/{id}")
    Call<okhttp3.ResponseBody> downloadCardPdf(@Header("Authorization") String token, @Path("id") int id);
}

