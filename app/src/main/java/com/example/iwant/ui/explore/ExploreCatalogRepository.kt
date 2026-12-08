package com.example.iwant.ui.explore

import com.example.iwant.ui.components.IWantAppLanguage

enum class ExploreActionType {
    DEALER_QUOTE_MATRIX, // Bikes, Cars & Vehicles
    BULK_MATERIAL_QUOTE, // Construction Materials
    FARE_AND_STAY_COMPARE, // Travels & Stays
    SERVICE_ANALYSIS_BOOKING, // Home Services
    GADGET_PRICE_COMPARE, // Smartphones, Laptops & Electronics
}

data class ExploreListingItem(
    val id: String,
    val category: ExploreGroupCategory,
    val subCategoryEn: String,
    val subCategoryKn: String,
    val titleEn: String,
    val titleKn: String,
    val subtitleEn: String,
    val subtitleKn: String,
    val priceDisplay: String,
    val badgeEn: String,
    val badgeKn: String,
    val actionType: ExploreActionType,
) {
    fun title(lang: IWantAppLanguage) = if (lang == IWantAppLanguage.KANNADA) titleKn else titleEn
    fun subtitle(lang: IWantAppLanguage) = if (lang == IWantAppLanguage.KANNADA) subtitleKn else subtitleEn
    fun badge(lang: IWantAppLanguage) = if (lang == IWantAppLanguage.KANNADA) badgeKn else badgeEn
    fun subCategory(lang: IWantAppLanguage) = if (lang == IWantAppLanguage.KANNADA) subCategoryKn else subCategoryEn
}

object ExploreCatalogRepository {

    private val catalog = listOf(
        // 1. Construction Materials
        ExploreListingItem(
            id = "cm_1",
            category = ExploreGroupCategory.CONSTRUCTION_MATERIALS,
            subCategoryEn = "Cement & Steel (TMT)",
            subCategoryKn = "ಸಿಮೆಂಟ್ ಮತ್ತು ಸ್ಟೀಲ್",
            titleEn = "UltraTech & ACC OPC 53 Grade + Fe-550D TMT",
            titleKn = "ಅಲ್ಟ್ರಾಟೆಕ್ OPC 53 ಸಿಮೆಂಟ್ & Fe-550D TMT ಸ್ಟೀಲ್",
            subtitleEn = "Compare 4 Bengaluru wholesale yards • Direct site unloading",
            subtitleKn = "ಬೆಂಗಳೂರಿನ 4 ಹೋಲ್‌ಸೇಲ್ ದರ ಹೋಲಿಸಿ • ಸೈಟ್ ಡೆಲಿವರಿ",
            priceDisplay = "₹365 / bag",
            badgeEn = "Bulk Yard Quote",
            badgeKn = "ಹೋಲ್‌ಸೇಲ್ ದರ",
            actionType = ExploreActionType.BULK_MATERIAL_QUOTE,
        ),
        ExploreListingItem(
            id = "cm_2",
            category = ExploreGroupCategory.CONSTRUCTION_MATERIALS,
            subCategoryEn = "M-Sand & P-Sand",
            subCategoryKn = "ಎಂ-ಸ್ಯಾಂಡ್ & ಪಿ-ಸ್ಯಾಂಡ್",
            titleEn = "Double-Washed M-Sand & Plastering P-Sand (10-Wheel)",
            titleKn = "ಡಬಲ್-ವಾಶ್ಡ್ ಎಂ-ಸ್ಯಾಂಡ್ & ಪಿ-ಸ್ಯಾಂಡ್ (10-ವೀಲ್ ಲೋಡ್)",
            subtitleEn = "Verified quarry weighbridge slip • Same-day tipper delivery",
            subtitleKn = "ವೇಬ್ರಿಡ್ಜ್ ಸ್ಲಿಪ್ ಸಹಿತ • ಅದೇ ದಿನ ಟಿಪ್ಪರ್ ಡೆಲಿವರಿ",
            priceDisplay = "₹980 / ton",
            badgeEn = "Quarry Direct",
            badgeKn = "ನೇರ ಕ್ವಾರಿ ದರ",
            actionType = ExploreActionType.BULK_MATERIAL_QUOTE,
        ),

        // 2. Travels & Stays
        ExploreListingItem(
            id = "ts_1",
            category = ExploreGroupCategory.TRAVELS_AND_STAYS,
            subCategoryEn = "Budget & AC Train / Flights",
            subCategoryKn = "ರೈಲು ಮತ್ತು ವಿಮಾನ ಟಿಕೆಟ್",
            titleEn = "Bengaluru → Gokarna / Udupi / Mangaluru Multi-Mode",
            titleKn = "ಬೆಂಗಳೂರು → ಗೋಕರ್ಣ / ಉಡುಪಿ / ಮಂಗಳೂರು ಪ್ರಯಾಣ ದರ",
            subtitleEn = "Compare KSRTC Sleeper, Budget/AC Train, Self-Drive Car & Flight",
            subtitleKn = "KSRTC ಬಸ್, ಬಜೆಟ್/AC ರೈಲು, ಕಾರ್ ಮತ್ತು ವಿಮಾನ ದರ ಹೋಲಿಸಿ",
            priceDisplay = "From ₹540",
            badgeEn = "No Extra Fees",
            badgeKn = "ಕಡಿಮೆ ದರ",
            actionType = ExploreActionType.FARE_AND_STAY_COMPARE,
        ),
        ExploreListingItem(
            id = "ts_2",
            category = ExploreGroupCategory.TRAVELS_AND_STAYS,
            subCategoryEn = "Beach-Near Stays",
            subCategoryKn = "ಬೀಚ್ ಹತ್ತಿರದ ಸ್ಟೇಗಳು",
            titleEn = "Gokarna Kudle & Om Beach Sea-View Cottages",
            titleKn = "ಗೋಕರ್ಣ ಕುಡ್ಲೆ & ಓಂ ಬೀಚ್ ಹತ್ತಿರದ ಕಾಟೇಜ್‌ಗಳು",
            subtitleEn = "Under 200m to beach • Free bike parking & breakfast",
            subtitleKn = "ಬೀಚ್‌ಗೆ 200m ಹತ್ತಿರ • ಬೈಕ್ ಪಾರ್ಕಿಂಗ್ & ಬ್ರೇಕ್‌ಫಾಸ್ಟ್",
            priceDisplay = "₹1,850 / night",
            badgeEn = "Beach-Near",
            badgeKn = "ಬೀಚ್ ಹತ್ತಿರ",
            actionType = ExploreActionType.FARE_AND_STAY_COMPARE,
        ),

        // Water
        ExploreListingItem(
            id = "wt_1",
            category = ExploreGroupCategory.WATER,
            subCategoryEn = "20L Mineral Cans",
            subCategoryKn = "20L ಕ್ಯಾನಿಸ್ಟರ್",
            titleEn = "20L RO Purified Drinking Water Can Delivery",
            titleKn = "20L RO ಶುದ್ಧ ಕುಡಿಯುವ ನೀರು ಪೂರೈಕೆ",
            subtitleEn = "ISI Certified Plant • Free doorstep delivery",
            subtitleKn = "ISI ಪ್ರಮಾಣೀಕೃತ • ಉಚಿತ ಡೋರ್‌ಸ್ಟೆಪ್ ಡೆಲಿವರಿ",
            priceDisplay = "₹35 / can",
            badgeEn = "Pure & Safe",
            badgeKn = "ಶುದ್ಧ ನೀರು",
            actionType = ExploreActionType.SERVICE_ANALYSIS_BOOKING,
        ),

        // 3. Home Services
        ExploreListingItem(
            id = "hs_1",
            category = ExploreGroupCategory.HOME_SERVICES,
            subCategoryEn = "AC, RO & Appliance Repair",
            subCategoryKn = "AC, RO & ಉಪಕರಣ ರಿಪೇರಿ",
            titleEn = "Split/Window AC Foam-Jet Service & Gas Check",
            titleKn = "AC ಫೋಮ್-ಜೆಟ್ ಸರ್ವಿಸ್ ಮತ್ತು ಗ್ಯಾಸ್ ಚೆಕ್",
            subtitleEn = "Fixed spare rate card • 30-day service warranty",
            subtitleKn = "ನಿಗದಿತ ಬಿಡಿಭಾಗ ದರ • 30 ದಿನಗಳ ಸರ್ವಿಸ್ ವಾರಂಟಿ",
            priceDisplay = "₹499",
            badgeEn = "Service Analysis",
            badgeKn = "ಸರ್ವಿಸ್ ಅನಾಲಿಸಿಸ್",
            actionType = ExploreActionType.SERVICE_ANALYSIS_BOOKING,
        ),
        ExploreListingItem(
            id = "hs_2",
            category = ExploreGroupCategory.HOME_SERVICES,
            subCategoryEn = "Electrician & Plumber",
            subCategoryKn = "ಎಲೆಕ್ಟ್ರಿಷಿಯನ್ & ಪ್ಲಂಬರ್",
            titleEn = "On-Demand Bengaluru Electrician, Plumber & UPS Setup",
            titleKn = "ಬೆಂಗಳೂರು ಎಲೆಕ್ಟ್ರಿಷಿಯನ್, ಪ್ಲಂಬರ್ ಮತ್ತು UPS ಸೇವೆ",
            subtitleEn = "60-min doorstep arrival • Transparent labor & part breakdown",
            subtitleKn = "60 ನಿಮಿಷದಲ್ಲಿ ಮನೆ ಬಾಗಿಲಿಗೆ ಸೇವೆ • ಪಾರದರ್ಶಕ ದರ",
            priceDisplay = "₹199 visit",
            badgeEn = "Verified Pro",
            badgeKn = "ಪರಿಶೀಲಿತ ತಜ್ಞರು",
            actionType = ExploreActionType.SERVICE_ANALYSIS_BOOKING,
        ),

        // 4. Bikes, Cars & Vehicles
        ExploreListingItem(
            id = "vh_1",
            category = ExploreGroupCategory.VEHICLES_ALL,
            subCategoryEn = "Bikes & Scooters (On-Road)",
            subCategoryKn = "ಬೈಕ್ ಮತ್ತು ಸ್ಕೂಟರ್",
            titleEn = "125cc–160cc Commuter & Sport Bikes (Bengaluru On-Road)",
            titleKn = "125cc–160cc ಬೈಕ್‌ಗಳು (ಬೆಂಗಳೂರು ಆನ್-ರೋಡ್ ದರ)",
            subtitleEn = "Compare KA-01 to KA-61 RTO, Zero-Dep Insurance, Accessories & EMI",
            subtitleKn = "RTO, ಇನ್ಶೂರೆನ್ಸ್, ಆಕ್ಸೆಸರಿ & EMI ಹೋಲಿಸಿ • ಶೋರೂಮ್ ಡೆಲಿವರಿ ಪಾಸ್",
            priceDisplay = "₹93,600+",
            badgeEn = "Multi-Dealer Matrix",
            badgeKn = "ಶೋರೂಮ್ ದರ ಹೋಲಿಕೆ",
            actionType = ExploreActionType.DEALER_QUOTE_MATRIX,
        ),
        ExploreListingItem(
            id = "vh_2",
            category = ExploreGroupCategory.VEHICLES_ALL,
            subCategoryEn = "Cars & SUVs (Dealer Quotes)",
            subCategoryKn = "ಕಾರ್ ಮತ್ತು SUV ದರಗಳು",
            titleEn = "Compact SUVs & Hatchbacks — Same Variant & Color Quotes",
            titleKn = "ಕಾಂಪ್ಯಾಕ್ಟ್ SUV & ಕಾರ್ — ಒಂದೇ ಮಾಡೆಲ್ ಮತ್ತು ಬಣ್ಣದ ದರ",
            subtitleEn = "Lock lowest dealer quote & book test drive / cake-cutting delivery",
            subtitleKn = "ಕಡಿಮೆ ದರ ಲಾಕ್ ಮಾಡಿ & ಟೆಸ್ಟ್ ಡ್ರೈವ್ / ಡೆಲಿವರಿ ಪಾಸ್ ಬುಕ್ ಮಾಡಿ",
            priceDisplay = "₹8.45 L+",
            badgeEn = "Lock Best Quote",
            badgeKn = "ದರ ಲಾಕ್ ಮಾಡಿ",
            actionType = ExploreActionType.DEALER_QUOTE_MATRIX,
        ),

        // 5. Smartphones, Laptops, Headphones & Electronics
        ExploreListingItem(
            id = "el_1",
            category = ExploreGroupCategory.ELECTRONICS_ALL,
            subCategoryEn = "Smartphones & Tablets",
            subCategoryKn = "ಸ್ಮಾರ್ಟ್‌ಫೋನ್ & ಟ್ಯಾಬ್ಲೆಟ್",
            titleEn = "5G Flagship & Mid-Range Smartphones (Offline vs Online)",
            titleKn = "5G ಸ್ಮಾರ್ಟ್‌ಫೋನ್‌ಗಳು (ಅಂಗಡಿ vs ಆನ್‌ಲೈನ್ ದರ ಹೋಲಿಕೆ)",
            subtitleEn = "Compare Bengaluru store card offers, exchange bonus & warranty",
            subtitleKn = "ಬೆಂಗಳೂರು ಸ್ಟೋರ್ ಆಫರ್, ಎಕ್ಸ್‌ಚೇಂಜ್ ಬೋನಸ್ & ವಾರಂಟಿ ಹೋಲಿಸಿ",
            priceDisplay = "₹18,999+",
            badgeEn = "Store vs Online",
            badgeKn = "ಸ್ಟೋರ್ vs ಆನ್‌ಲೈನ್",
            actionType = ExploreActionType.GADGET_PRICE_COMPARE,
        ),
        ExploreListingItem(
            id = "el_2",
            category = ExploreGroupCategory.ELECTRONICS_ALL,
            subCategoryEn = "Laptops & Accessories",
            subCategoryKn = "ಲ್ಯಾಪ್‌ಟಾಪ್ & ಆಕ್ಸೆಸರಿಗಳು",
            titleEn = "Developer & Student Laptops + ANC Headphones",
            titleKn = "ಲ್ಯಾಪ್‌ಟಾಪ್ ಮತ್ತು ANC ಹೆಡ್‌ಫೋನ್‌ಗಳು",
            subtitleEn = "Compare SP Road / brand store quotes + annual service & battery cost",
            subtitleKn = "SP ರೋಡ್ / ಬ್ರಾಂಡ್ ಸ್ಟೋರ್ ದರ + ಸರ್ವಿಸ್ ಮತ್ತು ಬ್ಯಾಟರಿ ವೆಚ್ಚ",
            priceDisplay = "₹46,500+",
            badgeEn = "Warranty + Service",
            badgeKn = "ವಾರಂಟಿ + ಸರ್ವಿಸ್",
            actionType = ExploreActionType.GADGET_PRICE_COMPARE,
        ),
    )

    fun getListings(
        category: ExploreGroupCategory,
        subFilter: String?,
        language: IWantAppLanguage,
    ): List<ExploreListingItem> {
        return catalog.filter { item ->
            item.category == category &&
                (subFilter == null || item.subCategory(language).equals(subFilter, ignoreCase = true))
        }
    }
}
