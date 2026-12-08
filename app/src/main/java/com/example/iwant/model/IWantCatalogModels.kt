package com.example.iwant.model

enum class IWantPrimaryCategory(
    val title: String,
    val supportsBuyRentToggle: Boolean,
    val isVehicleCategory: Boolean = false,
    val isTravelOrStayCategory: Boolean = false,
    val isPropertyCategory: Boolean = false,
) {
    CONSTRUCTION_MATERIALS("Construction Materials", supportsBuyRentToggle = false),
    TRAVELS_AND_STAYS("Travels & Stays", supportsBuyRentToggle = false, isTravelOrStayCategory = true),
    WATER("Water", supportsBuyRentToggle = false),
    HOME_SERVICES("Home Services", supportsBuyRentToggle = false),
    BIKES_CARS_VEHICLES("Bikes, Cars & All Vehicles", supportsBuyRentToggle = true, isVehicleCategory = true),
    ELECTRONICS_GADGETS("Smartphones, Laptops, Headphones & Electronics", supportsBuyRentToggle = false),
    RENT_HOUSE_PROPERTY_LAND("Rent, House, Properties & Land", supportsBuyRentToggle = true, isPropertyCategory = true),
}

enum class SortOption(val label: String) {
    BEST("Best"),
    CATEGORIES("Categories"),
    LOWEST("Lowest"),
    AI_PICK("AI Pick"),
}

enum class LayoutMode(val label: String) {
    SMART("Smart"),
    LIST("List"),
    GRID("Grid"),
}

data class VehicleFilterState(
    val includeInsurance: Boolean = false,
    val includeAccessories: Boolean = false,
    val showroomLocation: String = "All Bengaluru Showrooms",
    val emiOnly: Boolean = false,
    val buyOnly: Boolean = false,
    val selectedColor: String = "All Colors",
)

data class PropertyFilterState(
    val zoneType: String = "City", // "City" or "Outskirts / Village"
    val show2BhkRate: Boolean = true,
    val aiPickOnly: Boolean = false,
    val nearMainRoad: Boolean = false,
    val nearMetro: Boolean = false,
    val nearBusStop: Boolean = false,
)

data class TravelStayFilterState(
    val mode: String = "All", // Car, Bike, Bus, Train (Normal), Train (AC), Flight
    val appLowerPriceHighlight: Boolean = true, // "e app use maddidre kadime brutte"
    val beachNearOnly: Boolean = false,
)

data class CatalogListingItem(
    val id: String,
    val title: String,
    val category: IWantPrimaryCategory,
    val priceText: String,
    val priceValue: Int,
    val sourceOrLocation: String, // e.g., "Surakshaa Motors • Bengaluru" or "Flipkart / Nearby Store"
    val serviceAnalysisSummary: String, // "service analyse maadi"
    val badgeText: String? = null,
    val isAiPick: Boolean = false,
)
