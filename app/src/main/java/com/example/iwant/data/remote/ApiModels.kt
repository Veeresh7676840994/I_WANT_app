package com.example.iwant.data.remote

data class LoginRequest(
    val email: String,
    val password_hash: String,
)

data class RegisterRequest(
    val full_name: String,
    val email: String,
    val mobile_number: String,
    val password_hash: String,
    val state_id: String? = null,
    val city_id: String? = null,
    val preferred_language: String = "English",
)

data class UserPayload(
    val id: String,
    val name: String,
    val email: String,
)

data class AuthResponse(
    val access_token: String,
    val customer: UserPayload,
)

data class SearchResult(
    val id: String,
    val title: String,
    val category: String,
    val price: String,
    val rating: String,
    val vendorName: String,
    val timeAgo: String,
)

data class SearchResponse(
    val query: String,
    val results: List<SearchResult>,
)

data class ListingDetailsResponse(
    val id: String,
    val title: String,
    val price: String,
    val vendorName: String,
    val rating: String,
    val specs: Map<String, String>,
)

data class EnquiryRequest(
    val listingId: String,
    val message: String,
    val targetPrice: String? = null,
)

data class EnquiryResponse(
    val enquiryId: String,
    val status: String,
    val message: String,
)

data class PriceAlertRequest(
    val listing_id: String,
    val target_price: Double,
)

data class BasicResponse(
    val success: Boolean,
    val message: String,
)
