package com.example.iwant

import com.example.iwant.ui.components.IWantAppLanguage
import com.example.iwant.ui.explore.ExploreActionType
import com.example.iwant.ui.explore.ExploreCatalogRepository
import com.example.iwant.ui.explore.ExploreGroupCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreCatalogTest {
    @Test
    fun allFiveExploreCategoriesReturnListingsInEnglishAndKannada() {
        ExploreGroupCategory.entries.forEach { category ->
            val enItems = ExploreCatalogRepository.getListings(category, null, IWantAppLanguage.ENGLISH)
            val knItems = ExploreCatalogRepository.getListings(category, null, IWantAppLanguage.KANNADA)
            assertTrue("Expected EN listings for ${category.name}", enItems.isNotEmpty())
            assertEquals("EN and KN counts should match for ${category.name}", enItems.size, knItems.size)
        }
    }

    @Test
    fun vehiclesAndHomeServicesRouteToSpecializedSheets() {
        val vehicleItems = ExploreCatalogRepository.getListings(
            ExploreGroupCategory.VEHICLES_ALL,
            null,
            IWantAppLanguage.ENGLISH,
        )
        assertTrue(vehicleItems.all { it.actionType == ExploreActionType.DEALER_QUOTE_MATRIX })

        val homeServiceItems = ExploreCatalogRepository.getListings(
            ExploreGroupCategory.HOME_SERVICES,
            null,
            IWantAppLanguage.ENGLISH,
        )
        assertTrue(homeServiceItems.all { it.actionType == ExploreActionType.SERVICE_ANALYSIS_BOOKING })
    }

    @Test
    fun subCategoryFilterIsolatesMatchingItems() {
        val filtered = ExploreCatalogRepository.getListings(
            ExploreGroupCategory.TRAVELS_AND_STAYS,
            "Beach-Near Stays",
            IWantAppLanguage.ENGLISH,
        )
        assertEquals(1, filtered.size)
        assertEquals("ts_2", filtered.first().id)
    }
}
