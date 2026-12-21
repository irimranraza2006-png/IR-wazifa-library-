package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class LocationHierarchyTest {

    @Test
    fun `gps in Saidpur resolves to Nilphamari district and Saidpur thana`() {
        val result = LocationHierarchy.findNearestHierarchy(25.7785, 88.8975)
        assertEquals("nilphamari", result.district.id)
        assertEquals("Saidpur", result.thana.nameEn)
    }

    @Test
    fun `gps in Nilphamari Sadar resolves to Nilphamari Sadar thana`() {
        val result = LocationHierarchy.findNearestHierarchy(25.9420, 88.8547)
        assertEquals("nilphamari", result.district.id)
        assertEquals("Nilphamari Sadar", result.thana.nameEn)
    }

    @Test
    fun `gps in Dhaka sub-areas resolves accurate metro thanas`() {
        val mirpur = LocationHierarchy.findNearestHierarchy(23.8069, 90.3687)
        assertEquals("dhaka", mirpur.district.id)
        assertEquals("Mirpur", mirpur.thana.nameEn)

        val uttara = LocationHierarchy.findNearestHierarchy(23.8759, 90.3795)
        assertEquals("dhaka", uttara.district.id)
        assertEquals("Uttara", uttara.thana.nameEn)

        val dhanmondi = LocationHierarchy.findNearestHierarchy(23.7461, 90.3742)
        assertEquals("dhaka", dhanmondi.district.id)
        assertEquals("Dhanmondi", dhanmondi.thana.nameEn)
    }

    @Test
    fun `gps with geocoder hint breaks border ties accurately`() {
        val result = LocationHierarchy.findNearestHierarchy(
            latitude = 25.8700,
            longitude = 88.8900,
            areaHint = "Saidpur Upazila, Nilphamari, Rangpur"
        )
        assertEquals("nilphamari", result.district.id)
        assertEquals("Saidpur", result.thana.nameEn)
    }

    @Test
    fun `gps in Chattogram and Sylhet upazilas resolves sub-upazila`() {
        val sitakunda = LocationHierarchy.findNearestHierarchy(22.5430, 91.6569)
        assertEquals("chattogram", sitakunda.district.id)
        assertEquals("Sitakunda", sitakunda.thana.nameEn)

        val beanibazar = LocationHierarchy.findNearestHierarchy(24.8493, 92.1595)
        assertEquals("sylhet", beanibazar.district.id)
        assertEquals("Beanibazar", beanibazar.thana.nameEn)
    }

    @Test
    fun `gps outside Bangladesh falls back to international cities`() {
        val makkah = LocationHierarchy.findNearestHierarchy(21.4225, 39.8262)
        assertNotNull(makkah.district)
        assertEquals("makkah", makkah.district.id)
    }
}
