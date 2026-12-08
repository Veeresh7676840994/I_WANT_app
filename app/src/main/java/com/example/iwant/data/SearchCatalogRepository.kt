package com.example.iwant.data

enum class ListingIntent { ALL, PURCHASE, RENT }
enum class ViewMode { SMART, LIST, GRID }
enum class SortTab { BEST_OVERALL, LOWEST_PRICE, BEST_VALUE }

data class SearchListingItem(
    val id: String,
    val title: String,
    val category: String,
    val vendorName: String,
    val updatedAgo: String,
    val purchasePriceInr: Int,
    val rentPriceInr: Int?,
    val rentUnit: String = "/day",
    val valueScore: Double,
    val specs: Map<String, String>,
)

object SearchCatalogRepository {
    private val catalog = listOf(
        SearchListingItem(
            id = "bike_sp125",
            title = "Honda SP 125",
            category = "bike",
            vendorName = "Verified Dealership • Bengaluru",
            updatedAgo = "2h ago",
            purchasePriceInr = 104500,
            rentPriceInr = 499,
            valueScore = 9.4,
            specs = mapOf("Engine" to "123.94 cc", "Mileage" to "65 kmpl", "Weight" to "116 kg"),
        ),
        SearchListingItem(
            id = "bike_fzs_v4",
            title = "Yamaha FZ-S V4",
            category = "bike",
            vendorName = "Verified Dealership • Bengaluru",
            updatedAgo = "1h ago",
            purchasePriceInr = 152800,
            rentPriceInr = 699,
            valueScore = 9.1,
            specs = mapOf("Engine" to "149 cc", "Mileage" to "46 kmpl", "ABS" to "Single-Channel"),
        ),
        SearchListingItem(
            id = "bike_apache160",
            title = "TVS Apache RTR 160",
            category = "bike",
            vendorName = "Verified Dealership • Bengaluru",
            updatedAgo = "3h ago",
            purchasePriceInr = 144200,
            rentPriceInr = 649,
            valueScore = 9.2,
            specs = mapOf("Engine" to "159.7 cc", "Mileage" to "47 kmpl", "Modes" to "Sport/Urban/Rain"),
        ),
        SearchListingItem(
            id = "bike_pulsar_n160",
            title = "Bajaj Pulsar N160",
            category = "bike",
            vendorName = "Verified Dealership • Bengaluru",
            updatedAgo = "2h ago",
            purchasePriceInr = 156900,
            rentPriceInr = 679,
            valueScore = 9.0,
            specs = mapOf("Engine" to "164.82 cc", "Mileage" to "45 kmpl", "ABS" to "Dual-Channel"),
        ),
        SearchListingItem(
            id = "car_swift_zxi",
            title = "Maruti Suzuki Swift ZXi",
            category = "car",
            vendorName = "Verified Dealership • Bengaluru",
            updatedAgo = "1h ago",
            purchasePriceInr = 895000,
            rentPriceInr = 1899,
            valueScore = 9.2,
            specs = mapOf("Fuel" to "Petrol", "Mileage" to "24.8 kmpl", "Transmission" to "Manual"),
        ),
        SearchListingItem(
            id = "laptop_macbook_air_m3",
            title = "Apple MacBook Air M3 (16GB)",
            category = "laptop",
            vendorName = "Authorized Store • Indiranagar",
            updatedAgo = "30m ago",
            purchasePriceInr = 109900,
            rentPriceInr = 2499,
            rentUnit = "/month",
            valueScore = 9.5,
            specs = mapOf("Chip" to "Apple M3", "RAM" to "16 GB", "Storage" to "512 GB SSD"),
        ),
        SearchListingItem(
            id = "phone_s24_ultra",
            title = "Samsung Galaxy S24 Ultra",
            category = "phone",
            vendorName = "Authorized Mobile Hub • Koramangala",
            updatedAgo = "45m ago",
            purchasePriceInr = 119999,
            rentPriceInr = null,
            valueScore = 9.4,
            specs = mapOf("Display" to "6.8\" QHD+", "Camera" to "200 MP", "Battery" to "5000 mAh"),
        ),
        SearchListingItem(
            id = "audio_sony_xm5",
            title = "Sony WH-1000XM5 Headphones",
            category = "headphones",
            vendorName = "Authorized Electronics • Indiranagar",
            updatedAgo = "45m ago",
            purchasePriceInr = 26990,
            rentPriceInr = 350,
            valueScore = 9.5,
            specs = mapOf("ANC" to "Industry-leading", "Battery" to "30 hrs", "Weight" to "250 g"),
        ),
        SearchListingItem(
            id = "audio_bose_qc",
            title = "Bose QuietComfort Ultra",
            category = "headphones",
            vendorName = "Authorized Electronics • Koramangala",
            updatedAgo = "1h ago",
            purchasePriceInr = 31900,
            rentPriceInr = 399,
            valueScore = 9.3,
            specs = mapOf("ANC" to "CustomTune", "Battery" to "24 hrs", "Weight" to "252 g"),
        ),
        SearchListingItem(
            id = "rent_2bhk_hsr",
            title = "2 BHK Semi-Furnished Flat • HSR Layout",
            category = "rent",
            vendorName = "Verified Property Partner • Bengaluru",
            updatedAgo = "2h ago",
            purchasePriceInr = 28000,
            rentPriceInr = 28000,
            rentUnit = "/month",
            valueScore = 9.1,
            specs = mapOf("Area" to "1150 sq.ft", "Deposit" to "₹1,20,000", "Parking" to "Covered"),
        ),
        SearchListingItem(
            id = "rest_udupi_darshini",
            title = "South Indian Executive Meals & Tiffin",
            category = "restaurant",
            vendorName = "Verified Kitchen • Yelahanka",
            updatedAgo = "20m ago",
            purchasePriceInr = 180,
            rentPriceInr = null,
            valueScore = 9.3,
            specs = mapOf("Cuisine" to "South Indian", "Rating" to "4.6 ★", "Delivery" to "30 mins"),
        ),
        SearchListingItem(
            id = "service_ac_deep_clean",
            title = "Split AC Foam-Jet Deep Service",
            category = "service",
            vendorName = "Verified Home Tech • Bengaluru",
            updatedAgo = "1h ago",
            purchasePriceInr = 599,
            rentPriceInr = null,
            valueScore = 9.4,
            specs = mapOf("Warranty" to "30 Days", "Duration" to "45 mins", "Technician" to "Background Verified"),
        ),
        SearchListingItem(
            id = "furn_ergonomic_chair",
            title = "Mesh Ergonomic Office Chair",
            category = "furniture",
            vendorName = "Workspace Store • Whitefield",
            updatedAgo = "3h ago",
            purchasePriceInr = 7499,
            rentPriceInr = 499,
            rentUnit = "/month",
            valueScore = 9.0,
            specs = mapOf("Lumbar Support" to "Adjustable", "Warranty" to "3 Years", "Max Load" to "120 kg"),
        ),
        SearchListingItem(
            id = "travel_coorg_weekend",
            title = "Coorg 2N/3D Homestay & Cab Package",
            category = "travel",
            vendorName = "Verified Tour Operator • Bengaluru",
            updatedAgo = "4h ago",
            purchasePriceInr = 8999,
            rentPriceInr = null,
            valueScore = 9.1,
            specs = mapOf("Stay" to "2 Nights", "Meals" to "Breakfast Included", "Pickup" to "Bengaluru"),
        ),
        SearchListingItem(
            id = "const_opc53_cement",
            title = "OPC 53 Grade Cement (50 kg Bag)",
            category = "construction",
            vendorName = "Verified Building Supply • Peenya",
            updatedAgo = "2h ago",
            purchasePriceInr = 395,
            rentPriceInr = null,
            valueScore = 9.2,
            specs = mapOf("Grade" to "OPC 53", "Min Order" to "20 Bags", "Delivery" to "Same Day"),
        ),
        SearchListingItem(
            id = "edu_fullstack_bootcamp",
            title = "Full-Stack Android & Cloud Workshop",
            category = "education",
            vendorName = "Verified Training Institute • Bengaluru",
            updatedAgo = "5h ago",
            purchasePriceInr = 4999,
            rentPriceInr = null,
            valueScore = 9.3,
            specs = mapOf("Duration" to "6 Weeks", "Mode" to "Weekend Live", "Certificate" to "Included"),
        ),
        SearchListingItem(
            id = "health_full_body_checkup",
            title = "Comprehensive Health Checkup (75+ Tests)",
            category = "healthcare",
            vendorName = "NABL Accredited Lab • Bengaluru",
            updatedAgo = "1h ago",
            purchasePriceInr = 1499,
            rentPriceInr = null,
            valueScore = 9.5,
            specs = mapOf("Sample" to "Home Collection", "Report Time" to "12 Hours", "Accreditation" to "NABL"),
        ),
        SearchListingItem(
            id = "prof_gst_itr_filing",
            title = "GST Registration & Annual Filing Support",
            category = "professional",
            vendorName = "Verified CA Firm • MG Road",
            updatedAgo = "3h ago",
            purchasePriceInr = 1999,
            rentPriceInr = null,
            valueScore = 9.2,
            specs = mapOf("Turnaround" to "2–3 Working Days", "Support" to "Dedicated Advisor", "Mode" to "Online"),
        ),
    )

    fun allItems(): List<SearchListingItem> = catalog

    fun search(
        query: String,
        intent: ListingIntent,
        sortTab: SortTab,
        maxBudgetInr: Int? = null,
    ): List<SearchListingItem> {
        val q = query.trim().lowercase()
        val filtered = catalog.filter { item ->
            val matchesQuery = q.isBlank() ||
                q.contains("trending") ||
                item.category.equals(q, ignoreCase = true) ||
                item.title.lowercase().contains(q) ||
                q.split(" ").any { word ->
                    word.length > 3 && (
                        item.category.equals(word, ignoreCase = true) ||
                            Regex("\\b${Regex.escape(word)}\\b").containsMatchIn(item.title.lowercase())
                    )
                }

            val matchesIntent = when (intent) {
                ListingIntent.ALL -> true
                ListingIntent.PURCHASE -> true
                ListingIntent.RENT -> item.rentPriceInr != null
            }

            val effectivePrice = if (intent == ListingIntent.RENT) (item.rentPriceInr ?: Int.MAX_VALUE) else item.purchasePriceInr
            val matchesBudget = maxBudgetInr == null || effectivePrice <= maxBudgetInr

            matchesQuery && matchesIntent && matchesBudget
        }

        return when (sortTab) {
            SortTab.BEST_OVERALL -> filtered
            SortTab.LOWEST_PRICE -> filtered.sortedBy {
                if (intent == ListingIntent.RENT) (it.rentPriceInr ?: Int.MAX_VALUE) else it.purchasePriceInr
            }
            SortTab.BEST_VALUE -> filtered.sortedByDescending { it.valueScore }
        }
    }
}
