package com.example.iwant.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface IWantApiService {

    // Authentication
    @POST("v1/auth/register")
    suspend fun registerCustomer(@Body registerRequest: RegisterRequest): AuthResponse

    @POST("v1/auth/login")
    suspend fun loginCustomer(@Body loginRequest: LoginRequest): AuthResponse

    // Universal AI Search
    @GET("v1/search")
    suspend fun performAiSearch(
        @Query("query") query: String,
        @Query("location") location: String? = null,
        @Query("category") categoryId: String? = null,
    ): SearchResponse

    // Listing & Business Details
    @GET("v1/listings/{id}")
    suspend fun getListingDetails(@Path("id") listingId: String): ListingDetailsResponse

    // Enquiries
    @POST("v1/enquiries")
    suspend fun sendEnquiry(
        @Header("Authorization") token: String,
        @Body enquiryRequest: EnquiryRequest,
    ): EnquiryResponse

    // Price Alerts
    @POST("v1/price-alerts")
    suspend fun setPriceAlert(
        @Body request: PriceAlertRequest,
    ): BasicResponse
}
