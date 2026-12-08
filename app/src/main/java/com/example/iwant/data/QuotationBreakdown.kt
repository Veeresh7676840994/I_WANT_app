package com.example.iwant.data

data class DealershipQuoteItem(
    val id: String,
    val dealershipName: String,
    val area: String,
    val variantAndColor: String,
    val exShowroomInr: Int,
    val rtoAndRegistrationInr: Int,
    val insuranceInr: Int,
    val insuranceDiscountInr: Int,
    val accessoriesBundleInr: Int,
    val cashDiscountInr: Int,
    val deliveryDays: Int,
    val isLockedForShowroomDelivery: Boolean = false,
    val testDriveRequested: Boolean = false,
    val testDriveSlot: String? = null,
) {
    val finalOnRoadInr: Int
        get() = exShowroomInr +
            rtoAndRegistrationInr +
            (insuranceInr - insuranceDiscountInr).coerceAtLeast(0) +
            accessoriesBundleInr -
            cashDiscountInr
}

object SampleDealershipQuotes {
    fun defaultBengaluruQuotes(): List<DealershipQuoteItem> = listOf(
        DealershipQuoteItem(
            id = "quote_1",
            dealershipName = "Surakshaa Motors",
            area = "HSR Layout",
            variantAndColor = "ZXi+ AMT • Metallic Black",
            exShowroomInr = 849000,
            rtoAndRegistrationInr = 128500,
            insuranceInr = 42000,
            insuranceDiscountInr = 11500,
            accessoriesBundleInr = 14500,
            cashDiscountInr = 15000,
            deliveryDays = 5,
        ),
        DealershipQuoteItem(
            id = "quote_2",
            dealershipName = "Pratham Motors",
            area = "Koramangala",
            variantAndColor = "ZXi+ AMT • Metallic Black",
            exShowroomInr = 849000,
            rtoAndRegistrationInr = 128500,
            insuranceInr = 42000,
            insuranceDiscountInr = 8000,
            accessoriesBundleInr = 9500,
            cashDiscountInr = 18000,
            deliveryDays = 3,
        ),
        DealershipQuoteItem(
            id = "quote_3",
            dealershipName = "Kalyani Motors",
            area = "Whitefield",
            variantAndColor = "ZXi+ AMT • Metallic Black",
            exShowroomInr = 849000,
            rtoAndRegistrationInr = 128500,
            insuranceInr = 42000,
            insuranceDiscountInr = 14000,
            accessoriesBundleInr = 12000,
            cashDiscountInr = 10000,
            deliveryDays = 7,
        ),
    )
}
