package com.example.ui.components

import com.example.ui.theme.contrastOnAccent

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.GpsLocationDetector
import com.example.util.LocationArea
import com.example.util.LocationCountry
import com.example.util.LocationDistrict
import com.example.util.LocationDivision
import com.example.util.LocationHierarchy
import com.example.util.LocationThana
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Reusable 5-Level Cascading Dropdown Location Picker:
 * 1. Country (দেশ) -> 2. Division (বিভাগ) -> 3. District (জেলা) -> 4. Thana/Upazila (থানা/উপজেলা) -> 5. Area (এলাকা)
 * Includes 1-tap GPS auto-fill and live Hanafi prayer time + Qibla preview.
 */
@Composable
fun CascadingLocationPicker(
    language: AppLanguage,
    currentCityId: String,
    customLat: Double?,
    customLng: Double?,
    customLocationName: String,
    startEmptyForWizard: Boolean = false,
    onLocationSelected: (lat: Double, lng: Double, formattedLabel: String, nearestDistrictId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current

    val initialResolved = remember(currentCityId, customLat, customLng, customLocationName) {
        LocationHierarchy.resolveInitial(currentCityId, customLat, customLng, customLocationName)
    }

    var selectedCountry by remember {
        mutableStateOf<LocationCountry?>(if (startEmptyForWizard) null else initialResolved.country)
    }
    var selectedDivision by remember {
        mutableStateOf<LocationDivision?>(if (startEmptyForWizard) null else initialResolved.division)
    }
    var selectedDistrict by remember {
        mutableStateOf<LocationDistrict?>(if (startEmptyForWizard) null else initialResolved.district)
    }
    var selectedThana by remember {
        mutableStateOf<LocationThana?>(if (startEmptyForWizard) null else initialResolved.thana)
    }
    var selectedArea by remember {
        mutableStateOf<LocationArea?>(if (startEmptyForWizard) null else initialResolved.area)
    }
    var customAreaInput by remember { mutableStateOf("") }
    var useCustomArea by remember { mutableStateOf(false) }

    var activeExactLat by remember { mutableStateOf(customLat) }
    var activeExactLng by remember { mutableStateOf(customLng) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
    var gpsStatusError by remember { mutableStateOf(false) }

    LaunchedEffect(initialResolved, customLat, customLng) {
        if (!startEmptyForWizard || (customLat != null && customLng != null && customLocationName.isNotBlank())) {
            selectedCountry = initialResolved.country
            selectedDivision = initialResolved.division
            selectedDistrict = initialResolved.district
            selectedThana = initialResolved.thana
            selectedArea = initialResolved.area
            activeExactLat = customLat
            activeExactLng = customLng
        }
    }

    val coroutineScope = rememberCoroutineScope()
    var gpsDetecting by remember { mutableStateOf(false) }

    fun emitSelection(
        country: LocationCountry?,
        division: LocationDivision?,
        district: LocationDistrict?,
        thana: LocationThana?,
        area: LocationArea?,
        customArea: String,
        exactLat: Double? = null,
        exactLng: Double? = null
    ) {
        if (district == null) return
        val lat = exactLat ?: thana?.latitude ?: district.latitude
        val lng = exactLng ?: thana?.longitude ?: district.longitude
        val areaLabel = when {
            useCustomArea && customArea.isNotBlank() -> customArea.trim()
            area != null -> area.label(language)
            else -> null
        }
        val parts = listOfNotNull(
            areaLabel,
            thana?.label(language),
            district.label(language)
        ).distinct()
        val label = parts.joinToString(", ").ifBlank { district.label(language) }
        onLocationSelected(lat, lng, label, district.id)
    }

    fun applyDetectedGps() {
        if (gpsDetecting) return
        gpsDetecting = true
        gpsStatusError = false
        gpsStatusMessage = when (language) {
            AppLanguage.BANGLA -> "জিপিএস ও থানা নির্ণয় করা হচ্ছে…"
            AppLanguage.URDU -> "جی پی ایس اور علاقہ تلاش کیا جا رہا ہے…"
            AppLanguage.ENGLISH -> "Detecting GPS district & thana…"
        }
        coroutineScope.launch {
            val detected = GpsLocationDetector.detect(context)
            gpsDetecting = false
            if (detected != null) {
                val nearest = detected.hierarchy
                selectedCountry = nearest.country
                selectedDivision = nearest.division
                selectedDistrict = nearest.district
                selectedThana = nearest.thana
                selectedArea = nearest.area
                useCustomArea = false
                customAreaInput = ""
                activeExactLat = detected.latitude
                activeExactLng = detected.longitude

                val label = "${nearest.formattedAddress(language)} (GPS)"
                onLocationSelected(detected.latitude, detected.longitude, label, nearest.district.id)
                gpsStatusError = false
                gpsStatusMessage = when (language) {
                    AppLanguage.BANGLA -> "জিপিএস লোকেশন সেট হয়েছে: $label"
                    AppLanguage.URDU -> "جی پی ایس لوکیشن سیٹ ہو گئی: $label"
                    AppLanguage.ENGLISH -> "GPS Location set: $label"
                }
            } else {
                gpsStatusError = true
                gpsStatusMessage = when (language) {
                    AppLanguage.BANGLA -> "জিপিএস পাওয়া যায়নি। নিচের ড্রপডাউন থেকে দেশ, বিভাগ, জেলা ও থানা বেছে নিন।"
                    AppLanguage.URDU -> "جی پی ایس دستیاب نہیں۔ نیچے ڈراپ ڈاؤن سے ملک، صوبہ، ضلع اور علاقہ منتخب کریں۔"
                    AppLanguage.ENGLISH -> "GPS unavailable. Please select Country, Division, District & Thana below."
                }
            }
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            applyDetectedGps()
        } else {
            gpsStatusError = true
            gpsStatusMessage = when (language) {
                AppLanguage.BANGLA -> "লোকেশন অনুমতি দেওয়া হয়নি। নিচের ড্রপডাউন থেকে নির্বাচন করুন।"
                AppLanguage.URDU -> "اجازت نہیں ملی۔ نیچے ڈراپ ڈاؤن سے اپنا علاقہ منتخب کریں۔"
                AppLanguage.ENGLISH -> "Permission denied. Select your area using the dropdowns below."
            }
        }
    }

    fun triggerGpsDetect() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            applyDetectedGps()
        } else {
            gpsPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    // Active preview coordinates & label
    val previewDistrict = selectedDistrict ?: initialResolved.district
    val previewLat = activeExactLat ?: previewDistrict.latitude
    val previewLng = activeExactLng ?: previewDistrict.longitude
    val previewTimes = remember(previewLat, previewLng) {
        PrayerTimeCalculator.calculate(previewLat, previewLng, Calendar.getInstance())
    }
    val previewTitle = remember(
        selectedCountry,
        selectedDivision,
        selectedDistrict,
        selectedThana,
        selectedArea,
        useCustomArea,
        customAreaInput,
        language
    ) {
        val chosenArea = if (useCustomArea && customAreaInput.isNotBlank()) customAreaInput.trim() else selectedArea?.label(language)
        val parts = listOfNotNull(
            chosenArea,
            selectedThana?.label(language),
            selectedDistrict?.label(language),
            selectedDivision?.label(language),
            selectedCountry?.label(language)
        ).distinct()
        if (parts.isEmpty()) {
            when (language) {
                AppLanguage.BANGLA -> "নিচ থেকে আপনার দেশ নির্বাচন করুন"
                AppLanguage.URDU -> "نیچے سے اپنا ملک منتخب کریں"
                AppLanguage.ENGLISH -> "Select your country below"
            }
        } else {
            parts.take(3).joinToString(", ")
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1-Tap GPS Auto-Detect Button
        FilledTonalButton(
            onClick = { triggerGpsDetect() },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.doneAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                contentColor = colors.doneAccent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("cascading_gps_detect_btn")
        ) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "জিপিএস দিয়ে অটো লোকেশন খুঁজুন"
                    AppLanguage.URDU -> "جی پی ایس سے خودکار لوکیشن تلاش کریں"
                    AppLanguage.ENGLISH -> "Auto-Detect Location (GPS)"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (gpsStatusMessage != null) {
            Text(
                text = gpsStatusMessage!!,
                style = MaterialTheme.typography.labelSmall,
                color = if (gpsStatusError) Color(0xFFD97706) else colors.doneAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // STEP 1 DROPDOWN: COUNTRY (দেশ)
        CascadingDropdownField(
            stepNumber = 1,
            label = when (language) {
                AppLanguage.BANGLA -> "দেশ নির্বাচন করুন"
                AppLanguage.URDU -> "ملک منتخب کریں"
                AppLanguage.ENGLISH -> "Select Country"
            },
            placeholder = when (language) {
                AppLanguage.BANGLA -> "প্রথমে দেশ বেছে নিন..."
                AppLanguage.URDU -> "پہلے ملک منتخب کریں..."
                AppLanguage.ENGLISH -> "Choose country first..."
            },
            selectedLabel = selectedCountry?.label(language) ?: "",
            leadingIcon = Icons.Filled.Public,
            options = LocationHierarchy.COUNTRIES,
            optionLabel = { it.label(language) },
            optionKey = { it.id },
            onSelect = { country ->
                selectedCountry = country
                selectedDivision = null
                selectedDistrict = null
                selectedThana = null
                selectedArea = null
                useCustomArea = false
                customAreaInput = ""
                activeExactLat = null
                activeExactLng = null
                gpsStatusMessage = null
            },
            testTagName = "dropdown_country"
        )

        // STEP 2 DROPDOWN: DIVISION / STATE (বিভাগ) — appears after Country is selected
        AnimatedVisibility(
            visible = selectedCountry != null,
            enter = fadeIn() + expandVertically()
        ) {
            selectedCountry?.let { country ->
                CascadingDropdownField(
                    stepNumber = 2,
                    label = when (language) {
                        AppLanguage.BANGLA -> "বিভাগ / রাজ্য নির্বাচন করুন"
                        AppLanguage.URDU -> "ڈویژن / صوبہ منتخب کریں"
                        AppLanguage.ENGLISH -> "Select Division / State"
                    },
                    placeholder = when (language) {
                        AppLanguage.BANGLA -> "${country.label(language)}-এর বিভাগ বেছে নিন..."
                        AppLanguage.URDU -> "${country.label(language)} کا صوبہ منتخب کریں..."
                        AppLanguage.ENGLISH -> "Choose division in ${country.label(language)}..."
                    },
                    selectedLabel = selectedDivision?.label(language) ?: "",
                    leadingIcon = Icons.Filled.Map,
                    options = country.divisions,
                    optionLabel = { it.label(language) },
                    optionKey = { it.id },
                    onSelect = { division ->
                        selectedDivision = division
                        selectedDistrict = null
                        selectedThana = null
                        selectedArea = null
                        useCustomArea = false
                        customAreaInput = ""
                        activeExactLat = null
                        activeExactLng = null
                    },
                    testTagName = "dropdown_division"
                )
            }
        }

        // STEP 3 DROPDOWN: DISTRICT (জেলা) — appears after Division is selected
        AnimatedVisibility(
            visible = selectedDivision != null,
            enter = fadeIn() + expandVertically()
        ) {
            selectedDivision?.let { division ->
                CascadingDropdownField(
                    stepNumber = 3,
                    label = when (language) {
                        AppLanguage.BANGLA -> "জেলা নির্বাচন করুন"
                        AppLanguage.URDU -> "ضلع منتخب کریں"
                        AppLanguage.ENGLISH -> "Select District"
                    },
                    placeholder = when (language) {
                        AppLanguage.BANGLA -> "${division.label(language)}-এর জেলা বেছে নিন..."
                        AppLanguage.URDU -> "${division.label(language)} کا ضلع منتخب کریں..."
                        AppLanguage.ENGLISH -> "Choose district in ${division.label(language)}..."
                    },
                    selectedLabel = selectedDistrict?.label(language) ?: "",
                    leadingIcon = Icons.Filled.LocationCity,
                    options = division.districts,
                    optionLabel = { it.label(language) },
                    optionKey = { it.id },
                    onSelect = { district ->
                        selectedDistrict = district
                        selectedThana = null
                        selectedArea = null
                        useCustomArea = false
                        customAreaInput = ""
                        activeExactLat = null
                        activeExactLng = null
                        emitSelection(selectedCountry, division, district, null, null, "")
                    },
                    testTagName = "dropdown_district"
                )
            }
        }

        // STEP 4 DROPDOWN: THANA / UPAZILA (থানা / উপজেলা) — appears after District is selected
        AnimatedVisibility(
            visible = selectedDistrict != null,
            enter = fadeIn() + expandVertically()
        ) {
            selectedDistrict?.let { district ->
                CascadingDropdownField(
                    stepNumber = 4,
                    label = when (language) {
                        AppLanguage.BANGLA -> "থানা / উপজেলা নির্বাচন করুন"
                        AppLanguage.URDU -> "تھانہ / تحصیل منتخب کریں"
                        AppLanguage.ENGLISH -> "Select Thana / Upazila"
                    },
                    placeholder = when (language) {
                        AppLanguage.BANGLA -> "${district.label(language)}-এর থানা/উপজেলা বেছে নিন..."
                        AppLanguage.URDU -> "${district.label(language)} کی تحصیل منتخب کریں..."
                        AppLanguage.ENGLISH -> "Choose thana/upazila in ${district.label(language)}..."
                    },
                    selectedLabel = selectedThana?.label(language) ?: "",
                    leadingIcon = Icons.Filled.Apartment,
                    options = district.thanas,
                    optionLabel = { it.label(language) },
                    optionKey = { it.id },
                    onSelect = { thana ->
                        selectedThana = thana
                        // Auto-select the primary area inside the chosen Thana immediately!
                        val autoArea = thana.areas.firstOrNull()
                        selectedArea = autoArea
                        useCustomArea = false
                        customAreaInput = ""
                        emitSelection(selectedCountry, selectedDivision, district, thana, autoArea, "")
                    },
                    testTagName = "dropdown_thana"
                )
            }
        }

        // STEP 5 DROPDOWN: AREA / LOCALITY (এলাকা) — auto-appears & auto-selects after Thana is chosen!
        AnimatedVisibility(
            visible = selectedThana != null,
            enter = fadeIn() + expandVertically()
        ) {
            selectedThana?.let { thana ->
                val otherAreaOption = remember(language) {
                    LocationArea(
                        id = "__custom_area__",
                        nameBn = "অন্যান্য (নিজের এলাকার নাম লিখুন)",
                        nameEn = "Other (Type custom area)",
                        nameUr = "دیگر (اپنے علاقے کا نام لکھیں)"
                    )
                }
                val areaOptions = remember(thana.id, otherAreaOption) {
                    thana.areas + otherAreaOption
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CascadingDropdownField(
                        stepNumber = 5,
                        label = when (language) {
                            AppLanguage.BANGLA -> "এলাকা / মহল্লা (অটো সিলেক্টেড)"
                            AppLanguage.URDU -> "علاقہ / محلہ (خودکار منتخب)"
                            AppLanguage.ENGLISH -> "Area / Locality (Auto-Selected)"
                        },
                        placeholder = when (language) {
                            AppLanguage.BANGLA -> "${thana.label(language)}-এর এলাকা বেছে নিন..."
                            AppLanguage.URDU -> "${thana.label(language)} کا علاقہ منتخب کریں..."
                            AppLanguage.ENGLISH -> "Choose area in ${thana.label(language)}..."
                        },
                        selectedLabel = if (useCustomArea) {
                            otherAreaOption.label(language)
                        } else {
                            selectedArea?.label(language) ?: ""
                        },
                        leadingIcon = Icons.Filled.HomeWork,
                        options = areaOptions,
                        optionLabel = { it.label(language) },
                        optionKey = { it.id },
                        onSelect = { area ->
                            if (area.id == "__custom_area__") {
                                useCustomArea = true
                                selectedArea = null
                            } else {
                                useCustomArea = false
                                selectedArea = area
                                emitSelection(selectedCountry, selectedDivision, selectedDistrict, thana, area, "")
                            }
                        },
                        testTagName = "dropdown_area"
                    )

                    if (useCustomArea) {
                        OutlinedTextField(
                            value = customAreaInput,
                            onValueChange = { text ->
                                customAreaInput = text
                                emitSelection(selectedCountry, selectedDivision, selectedDistrict, thana, null, text)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            label = {
                                Text(
                                    when (language) {
                                        AppLanguage.BANGLA -> "আপনার গ্রাম বা মহল্লার নাম লিখুন"
                                        AppLanguage.URDU -> "اپنے محلے یا گاؤں کا نام لکھیں"
                                        AppLanguage.ENGLISH -> "Enter your locality / village name"
                                    }
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.primaryAccent,
                                unfocusedBorderColor = colors.glassBorder,
                                focusedContainerColor = colors.glassSurface,
                                unfocusedContainerColor = colors.glassSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_custom_area")
                        )
                    }
                }
            }
        }

        // Live Selected Location & Prayer Preview Card
        AnimatedVisibility(
            visible = selectedDistrict != null,
            enter = fadeIn() + expandVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                border = BorderStroke(1.2.dp, colors.primaryAccent.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cascading_location_preview_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.doneAccent,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.doneAccent.contrastOnAccent(),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedDivision?.label(language) ?: ""}, ${selectedCountry?.label(language) ?: ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MiniLocationStat(
                            icon = Icons.Filled.WbTwilight,
                            label = when (language) {
                                AppLanguage.BANGLA -> "ফজর"
                                AppLanguage.URDU -> "فجر"
                                AppLanguage.ENGLISH -> "Fajr"
                            },
                            value = PrayerTimeCalculator.formatMinutes12Hour(previewTimes.fajrMinutes, language),
                            modifier = Modifier.weight(1f)
                        )
                        MiniLocationStat(
                            icon = Icons.Filled.WbSunny,
                            label = when (language) {
                                AppLanguage.BANGLA -> "মাগরিব"
                                AppLanguage.URDU -> "مغرب"
                                AppLanguage.ENGLISH -> "Maghrib"
                            },
                            value = PrayerTimeCalculator.formatMinutes12Hour(previewTimes.maghribMinutes, language),
                            modifier = Modifier.weight(1f)
                        )
                        MiniLocationStat(
                            icon = Icons.Filled.Explore,
                            label = when (language) {
                                AppLanguage.BANGLA -> "কিবলা"
                                AppLanguage.URDU -> "قبلہ"
                                AppLanguage.ENGLISH -> "Qibla"
                            },
                            value = "${formatDigits(previewTimes.qiblaDegrees.roundToInt(), language)}°",
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> CascadingDropdownField(
    stepNumber: Int,
    label: String,
    placeholder: String,
    selectedLabel: String,
    leadingIcon: ImageVector,
    options: List<T>,
    optionLabel: (T) -> String,
    optionKey: (T) -> String,
    onSelect: (T) -> Unit,
    testTagName: String
) {
    val colors = LocalLiquidGlassColors.current
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = {
                Text(
                    text = "$stepNumber. $label",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = label,
                    tint = if (selectedLabel.isNotEmpty()) colors.primaryAccent else colors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primaryAccent,
                unfocusedBorderColor = if (selectedLabel.isNotEmpty()) {
                    colors.primaryAccent.copy(alpha = 0.55f)
                } else {
                    colors.glassBorder
                },
                focusedContainerColor = colors.glassSurface,
                unfocusedContainerColor = colors.glassSurface,
                focusedTextColor = colors.titleText,
                unfocusedTextColor = colors.titleText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .testTag(testTagName)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            options.forEach { item ->
                val itemLabel = optionLabel(item)
                val isSelected = itemLabel == selectedLabel
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = itemLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) colors.primaryAccent else colors.titleText,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${testTagName}_opt_${optionKey(item)}")
                )
            }
        }
    }
}

@Composable
private fun MiniLocationStat(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.glassSurface.copy(alpha = if (colors.isDark) 0.55f else 0.85f),
        border = BorderStroke(1.dp, colors.glassBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = colors.titleText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

