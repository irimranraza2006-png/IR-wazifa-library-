package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.ui.components.VisualGuideTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualGuide2DMatcherTest {

    @Test
    fun detectsWuduAndGhuslAccurately() {
        assertEquals(
            VisualGuideTopic.WUDU,
            VisualGuideTopic.detectForText("ওযুর ফরয কয়টি এবং কীভাবে ওযু করবো?", UserGenderMode.MALE)
        )
        assertEquals(
            VisualGuideTopic.GHUSL,
            VisualGuideTopic.detectForText("মহিলাদের ফরয গোসল করার নিয়ম কী?", UserGenderMode.FEMALE)
        )
    }

    @Test
    fun detectsTayammumMasahAndSajdahSahwWitr() {
        assertEquals(
            VisualGuideTopic.TAYAMMUM,
            VisualGuideTopic.detectForText("তায়াম্মুম করার সঠিক নিয়ম ও ফরয কয়টি?", UserGenderMode.MALE)
        )
        assertEquals(
            VisualGuideTopic.TAYAMMUM,
            VisualGuideTopic.detectForText("How to perform Tayammum when water is unavailable?", UserGenderMode.FEMALE)
        )
        assertEquals(
            VisualGuideTopic.MASAH,
            VisualGuideTopic.detectForText("চামড়ার মোজা বা ব্যান্ডেজে মাসাহ করার নিয়ম কী?", UserGenderMode.MALE)
        )
        assertEquals(
            VisualGuideTopic.SAJDAH_SAHW_WITR,
            VisualGuideTopic.detectForText("বিতর নামাজে কুনুত ও সিজদায়ে সাহু করার নিয়ম কী?", UserGenderMode.FEMALE)
        )
        assertEquals(
            VisualGuideTopic.SAJDAH_SAHW_WITR,
            VisualGuideTopic.detectForText("وتر میں قنوت اور سجدہ سہو کا طریقہ", UserGenderMode.MALE)
        )
    }

    @Test
    fun detectsNamazRespectingGenderAndExplicitKeywords() {
        assertEquals(
            VisualGuideTopic.NAMAZ_MALE,
            VisualGuideTopic.detectForText("রুকু ও সিজদা করার সঠিক নিয়ম কী?", UserGenderMode.MALE)
        )
        assertEquals(
            VisualGuideTopic.NAMAZ_FEMALE,
            VisualGuideTopic.detectForText("রুকু ও সিজদা করার সঠিক নিয়ম কী?", UserGenderMode.FEMALE)
        )
        assertEquals(
            VisualGuideTopic.NAMAZ_FEMALE,
            VisualGuideTopic.detectForText("মহিলাদের নামাজের তাকবীর কীভাবে বাঁধতে হয়?", UserGenderMode.MALE)
        )
    }

    @Test
    fun allSevenGuidesHaveBanglaUrduAndEnglishCopy() {
        assertEquals(7, VisualGuideTopic.entries.size)
        VisualGuideTopic.entries.forEach { topic ->
            AppLanguage.entries.forEach { lang ->
                assertTrue(topic.title(lang).isNotBlank())
                assertTrue(topic.tabLabel(lang).isNotBlank())
                assertTrue(topic.subtitle(lang).isNotBlank())
                assertTrue(topic.steps(lang).isNotEmpty())
            }
        }
    }

    @Test
    fun returnsNullForUnrelatedTopics() {
        assertNull(VisualGuideTopic.detectForText("আজকের যাকাতের নিসাব কত?", UserGenderMode.MALE))
        assertNull(VisualGuideTopic.detectForText("দরূদ শরীফ পড়ার ফযীলত কী?", UserGenderMode.FEMALE))
    }
}

