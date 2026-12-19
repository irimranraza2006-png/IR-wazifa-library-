package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.components.CascadingLocationPicker
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.DailyPrayerTimes
import com.example.util.HijriDateHelper
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaAndPrayerScreen(
    cityId: String,
    customLat: Double?,
    customLng: Double?,
    customLocationName: String,
    safarModeEnabled: Boolean = false,
    onToggleSafarMode: (Boolean) -> Unit = {},
    onSyncAutoReminders: (DailyPrayerTimes) -> Unit = {},
    onSelectCity: (PrayerCity) -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val context = LocalContext.current

    BackHandler(onBack = onClose)

    val selectedCity = remember(cityId) { PrayerTimeCalculator.cityById(cityId) }
    val activeLat = customLat ?: selectedCity.latitude
    val activeLng = customLng ?: selectedCity.longitude
    val locationLabel = if (customLat != null && customLng != null && customLocationName.isNotBlank()) {
        customLocationName
    } else {
        selectedCity.displayName(lang)
    }

    val now = remember { Calendar.getInstance() }
    val hijri = remember(now, settings) { HijriDateHelper.fromSettings(settings, now) }
    val prayerTimes = remember(activeLat, activeLng, now) {
        PrayerTimeCalculator.calculate(activeLat, activeLng, now)
    }
    val nextWaqt = remember(prayerTimes, now) { prayerTimes.nextWaqtInfo(now) }
    val activeWaqtId = remember(prayerTimes, now) { prayerTimes.activeWaqtId(now) }

    var showCityPicker by remember { mutableStateOf(false) }

    // Hardware compass sensor state
    var azimuthDegrees by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var showCalibrationHelp by remember { mutableStateOf(false) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magnetSensor == null))) {
            sensorAvailable = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMagnet = false
            val rotMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    var computedAzimuth: Float? = null
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                            SensorManager.getOrientation(rotMatrix, orientation)
                            computedAzimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMagnet = true
                        }
                    }
                    if (computedAzimuth == null && hasGravity && hasMagnet) {
                        if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotMatrix, orientation)
                            computedAzimuth = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        }
                    }
                    computedAzimuth?.let { raw ->
                        // Low-pass smooth angular interpolation to avoid needle jitter
                        val diff = ((raw - azimuthDegrees + 540f) % 360f) - 180f
                        azimuthDegrees = (azimuthDegrees + diff * 0.18f + 360f) % 360f
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                        sensorAccuracy = accuracy
                    }
                }
            }

            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val qiblaBearing = prayerTimes.qiblaDegrees.toFloat()
    val distanceToKaabaKm = remember(activeLat, activeLng) {
        PrayerTimeCalculator.calculateDistanceToKaabaKm(activeLat, activeLng).roundToInt()
    }
    val qiblaCardinal = remember(qiblaBearing, lang) {
        PrayerTimeCalculator.bearingCardinalLabel(qiblaBearing.toDouble(), lang)
    }
    val signedDelta = remember(azimuthDegrees, qiblaBearing) {
        ((qiblaBearing - azimuthDegrees + 540f) % 360f) - 180f
    }
    val angleDelta = abs(signedDelta)
    val isAligned = sensorAvailable && angleDelta <= 4f

    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned && settings.hapticEnabled) {
            triggerGentleHaptic(context)
        }
        wasAligned = isAligned
    }

    fun readCoarseLocation() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
        val loc = fetchLastKnownLocation(context)
        if (loc != null) {
            val label = when (lang) {
                AppLanguage.BANGLA -> "বর্তমান লোকেশন (${String.format("%.2f", loc.first)}°, ${String.format("%.2f", loc.second)}°)"
                AppLanguage.URDU -> "موجودہ لوکیشن (${String.format("%.2f", loc.first)}°, ${String.format("%.2f", loc.second)}°)"
                AppLanguage.ENGLISH -> "Current Location (${String.format("%.2f", loc.first)}°, ${String.format("%.2f", loc.second)}°)"
            }
            onUpdateGpsLocation(loc.first, loc.second, label)
            onShowMessage(
                when (lang) {
                    AppLanguage.BANGLA -> "লোকেশন অনুযায়ী নামাযের সময় ও কিবলা আপডেট হয়েছে"
                    AppLanguage.URDU -> "آپ کی لوکیشن کے مطابق اوقاتِ نماز اور قبلہ اپ ڈیٹ ہو گئے"
                    AppLanguage.ENGLISH -> "Prayer times & Qibla updated to your location"
                }
            )
        } else {
            onShowMessage(
                when (lang) {
                    AppLanguage.BANGLA -> "জিপিএস পাওয়া যায়নি। অনুগ্রহ করে তালিকা থেকে আপনার শহর বেছে নিন"
                    AppLanguage.URDU -> "لوکیشن دستیاب نہیں۔ براہِ کرم فہرست سے اپنا شہر منتخب کریں"
                    AppLanguage.ENGLISH -> "Location unavailable right now, please pick your city from the list"
                }
            )
            showCityPicker = true
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            readCoarseLocation()
        } else {
            onShowMessage(
                when (lang) {
                    AppLanguage.BANGLA -> "লোকেশন অনুমতি দেওয়া হয়নি। আপনি ম্যানুয়ালি শহর বেছে নিতে পারবেন"
                    AppLanguage.URDU -> "لوکیشن کی اجازت نہیں ملی۔ آپ دستی طور پر شہر منتخب کر سکتے ہیں"
                    AppLanguage.ENGLISH -> "Location permission denied, you can pick your city manually"
                }
            )
            showCityPicker = true
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSyncAutoReminders(prayerTimes)
        if (!granted) {
            onShowMessage(
                when (lang) {
                    AppLanguage.BANGLA -> "রিমাইন্ডার সময় সিঙ্ক হয়েছে। নোটিফিকেশন পেতে অনুমতি চালু রাখুন।"
                    AppLanguage.URDU -> "اوقاتِ یاددہانی سنک ہو گئے۔ نوٹیفکیشن کی اجازت آن رکھیں۔"
                    AppLanguage.ENGLISH -> "Reminder times synced. Enable notification permission for alerts."
                }
            )
        }
    }

    val isForbiddenNow = remember(prayerTimes, now) { prayerTimes.isInForbiddenTime(now) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("qibla_prayer_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            item(key = "qibla_top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("qibla_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.titleText
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "নামাযের সময় ও কিবলা"
                                AppLanguage.URDU -> "اوقاتِ نماز اور قبلہ"
                                AppLanguage.ENGLISH -> "Prayer Times & Qibla"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = hijri.formatted(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        onClick = { showCityPicker = true },
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.30f)),
                        modifier = Modifier.testTag("qibla_city_picker_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationCity,
                                contentDescription = "Select City",
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "শহর"
                                    AppLanguage.URDU -> "شہر"
                                    AppLanguage.ENGLISH -> "City"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Live Makruh / Forbidden Prayer Time Warning Banner
            if (isForbiddenNow) {
                item(key = "forbidden_time_alert") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFD9383A).copy(alpha = if (colors.isDark) 0.24f else 0.12f),
                        border = BorderStroke(1.2.dp, Color(0xFFD9383A).copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFD9383A),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "সতর্কতা: এখন নামাযের নিষিদ্ধ (মাকরূহ তাহরীমী) ওয়াক্ত চলছে। সূর্যোদয়/যাওয়াল/সূর্যাস্ত শেষে নামায আদায় করুন।"
                                    AppLanguage.URDU -> "انتباہ: اس وقت نماز کا مکروہِ تحریمی (ممنوع) وقت ہے۔"
                                    AppLanguage.ENGLISH -> "Warning: Currently in a Forbidden (Makruh Tahrimi) prayer window. Wait until it ends."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 1-Tap Auto-Sync Hanafi Reminders + Safar (Qasr) Mode Action Row
            item(key = "prayer_quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSyncAutoReminders(prayerTimes)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.40f)),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .testTag("qibla_auto_sync_reminders_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "৫ ওয়াক্ত অটো রিমাইন্ডার"
                                    AppLanguage.URDU -> "آٹو اوقاتِ یاددہانی"
                                    AppLanguage.ENGLISH -> "Auto-Sync Reminders"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = { onToggleSafarMode(!safarModeEnabled) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (safarModeEnabled) colors.doneAccent.copy(alpha = 0.18f) else colors.glassSurface,
                        border = BorderStroke(
                            1.dp,
                            if (safarModeEnabled) colors.doneAccent else colors.glassBorder
                        ),
                        modifier = Modifier
                            .weight(0.85f)
                            .heightIn(min = 48.dp)
                            .testTag("qibla_safar_mode_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FlightTakeoff,
                                contentDescription = null,
                                tint = if (safarModeEnabled) colors.doneAccent else colors.mutedText,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (safarModeEnabled) "সফর চালু" else "সফর মোড"
                                    AppLanguage.URDU -> if (safarModeEnabled) "سفر آن" else "سفر موڈ"
                                    AppLanguage.ENGLISH -> if (safarModeEnabled) "Safar ON" else "Safar Mode"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (safarModeEnabled) colors.doneAccent else colors.titleText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (safarModeEnabled) {
                item(key = "safar_qasr_banner") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        borderColor = colors.doneAccent.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "মুসাফির / কসর নামায চালু (৭৮+ কিমি সফর)"
                                    AppLanguage.URDU -> "مسافر / قصر نماز موڈ فعال (78+ کلومیٹر)"
                                    AppLanguage.ENGLISH -> "Musafir / Qasr Prayer Guide Active (78+ km)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "যোহর, আসর ও এশার ৪ রাকাত ফরয ২ রাকাত কসর পড়তে হবে। ফজর ২, মাগরিব ৩ ও বিতর ৩ রাকাত পূর্ণ পড়তে হবে।"
                                    AppLanguage.URDU -> "ظہر، عصر اور عشاء کے 4 فرض 2 رکعت قصر پڑھیں۔ فجر 2، مغرب 3 اور وتر 3 مکمل پڑھیں۔"
                                    AppLanguage.ENGLISH -> "Shorten 4-rakat Fard (Zuhr, Asr, Isha) to 2 rakats. Fajr (2), Maghrib (3), and Witr (3) stay full."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }

            // Location + Hijri Banner
            item(key = "location_hijri_banner") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    strongSurface = true,
                    borderColor = colors.primaryAccent.copy(alpha = 0.28f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = colors.secondaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = hijri.formatted(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = locationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) readCoarseLocation()
                                    else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("qibla_gps_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MyLocation,
                                    contentDescription = "GPS",
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Next prayer highlight bar + Sehri / Iftar chips
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "পরবর্তী ওয়াক্ত: ${waqtDisplayName(nextWaqt.waqtId, lang)}"
                                            AppLanguage.URDU -> "اگلی نماز: ${waqtDisplayName(nextWaqt.waqtId, lang)}"
                                            AppLanguage.ENGLISH -> "Next Prayer: ${waqtDisplayName(nextWaqt.waqtId, lang)}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = PrayerTimeCalculator.formatMinutes12Hour(nextWaqt.targetMinutes, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "বাকি ${PrayerTimeCalculator.formatCountdown(nextWaqt.remainingMinutes, lang)}"
                                            AppLanguage.URDU -> "باقی ${PrayerTimeCalculator.formatCountdown(nextWaqt.remainingMinutes, lang)}"
                                            AppLanguage.ENGLISH -> "in ${PrayerTimeCalculator.formatCountdown(nextWaqt.remainingMinutes, lang)}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // Sehri & Iftar mini row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniTimeBadge(
                                label = when (lang) {
                                    AppLanguage.BANGLA -> "সেহরির শেষ সময়"
                                    AppLanguage.URDU -> "اختتامِ سحر"
                                    AppLanguage.ENGLISH -> "Sehri Ends"
                                },
                                time = PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sehriEndMinutes, lang),
                                accent = colors.secondaryAccent,
                                modifier = Modifier.weight(1f)
                            )
                            MiniTimeBadge(
                                label = when (lang) {
                                    AppLanguage.BANGLA -> "ইফতারের সময়"
                                    AppLanguage.URDU -> "وقتِ افطار"
                                    AppLanguage.ENGLISH -> "Iftar Time"
                                },
                                time = PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.iftarMinutes, lang),
                                accent = colors.doneAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Upgraded Precision Kaaba & Qibla Compass Card
            item(key = "qibla_compass_card") {
                val dialRotation by animateFloatAsState(
                    targetValue = -azimuthDegrees,
                    animationSpec = spring(stiffness = 180f, dampingRatio = 0.85f),
                    label = "compass_dial_rot"
                )
                val qiblaPointerRotation by animateFloatAsState(
                    targetValue = qiblaBearing - azimuthDegrees,
                    animationSpec = spring(stiffness = 180f, dampingRatio = 0.85f),
                    label = "qibla_needle_rot"
                )
                val textMeasurer = rememberTextMeasurer()
                val kaabaGold = Color(0xFFF5C451)
                val emeraldAlign = Color(0xFF10B981)
                val cyanSky = Color(0xFF38BDF8)
                val cardShape = RoundedCornerShape(26.dp)
                val needsCalibration = sensorAvailable && (
                    sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                        sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
                    )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (colors.isDark) 10.dp else 6.dp,
                            shape = cardShape,
                            ambientColor = (if (isAligned) emeraldAlign else cyanSky).copy(alpha = 0.28f),
                            spotColor = (if (isAligned) emeraldAlign else cyanSky).copy(alpha = 0.34f)
                        )
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF071930),
                                    Color(0xFF0C2A4D),
                                    Color(0xFF09223E)
                                )
                            )
                        )
                        .border(
                            width = if (isAligned) 2.dp else 1.2.dp,
                            brush = Brush.linearGradient(
                                colors = if (isAligned) {
                                    listOf(emeraldAlign, kaabaGold, emeraldAlign)
                                } else {
                                    listOf(cyanSky.copy(alpha = 0.55f), kaabaGold.copy(alpha = 0.45f), cyanSky.copy(alpha = 0.30f))
                                }
                            ),
                            shape = cardShape
                        )
                        .testTag("qibla_compass_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Compass Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background((if (isAligned) emeraldAlign else kaabaGold).copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Explore,
                                        contentDescription = null,
                                        tint = if (isAligned) emeraldAlign else kaabaGold,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "কাবা শরীফ কিবলা কম্পাস"
                                            AppLanguage.URDU -> "کعبہ شریف قبلہ کمپاس"
                                            AppLanguage.ENGLISH -> "Kaaba Qibla Compass"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "পবিত্র মক্কা থেকে দূরত্ব ~${formatDigits(distanceToKaabaKm, lang)} কিমি"
                                            AppLanguage.URDU -> "مکہ مکرمہ سے فاصلہ ~${formatDigits(distanceToKaabaKm, lang)} کلومیٹر"
                                            AppLanguage.ENGLISH -> "~$distanceToKaabaKm km to Makkah"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFBAE6FD)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = (if (isAligned) emeraldAlign else kaabaGold).copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, (if (isAligned) emeraldAlign else kaabaGold).copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "${formatDigits(qiblaBearing.roundToInt(), lang)}°",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isAligned) Color(0xFFA7F3D0) else kaabaGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Multi-Layer Architectural Kaaba Compass Canvas
                        Box(
                            modifier = Modifier.size(268.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val ringAccent = if (isAligned) emeraldAlign else cyanSky
                            val northLabel = when (lang) {
                                AppLanguage.BANGLA -> "উ"
                                AppLanguage.URDU -> "ش"
                                AppLanguage.ENGLISH -> "N"
                            }
                            val eastLabel = when (lang) {
                                AppLanguage.BANGLA -> "পূ"
                                AppLanguage.URDU -> "م"
                                AppLanguage.ENGLISH -> "E"
                            }
                            val southLabel = when (lang) {
                                AppLanguage.BANGLA -> "দ"
                                AppLanguage.URDU -> "ج"
                                AppLanguage.ENGLISH -> "S"
                            }
                            val westLabel = when (lang) {
                                AppLanguage.BANGLA -> "প"
                                AppLanguage.URDU -> "غ"
                                AppLanguage.ENGLISH -> "W"
                            }

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f
                                val c = Offset(size.width / 2f, size.height / 2f)

                                // Outer cosmic radial glow
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            ringAccent.copy(alpha = if (isAligned) 0.30f else 0.14f),
                                            kaabaGold.copy(alpha = if (isAligned) 0.10f else 0.04f),
                                            Color.Transparent
                                        ),
                                        center = c,
                                        radius = r
                                    ),
                                    radius = r,
                                    center = c
                                )

                                // Outer bezel ring & subtle inner star geometry
                                drawCircle(
                                    color = ringAccent.copy(alpha = if (isAligned) 0.90f else 0.40f),
                                    radius = r - 6.dp.toPx(),
                                    center = c,
                                    style = Stroke(width = if (isAligned) 3.dp.toPx() else 2.dp.toPx())
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.12f),
                                    radius = r - 38.dp.toPx(),
                                    center = c,
                                    style = Stroke(width = 1.dp.toPx())
                                )

                                // Fixed 12-o'clock top alignment lubber marker
                                val lubberPath = Path().apply {
                                    moveTo(c.x, c.y - r + 2.dp.toPx())
                                    lineTo(c.x - 7.dp.toPx(), c.y - r + 14.dp.toPx())
                                    lineTo(c.x + 7.dp.toPx(), c.y - r + 14.dp.toPx())
                                    close()
                                }
                                drawPath(
                                    path = lubberPath,
                                    color = if (isAligned) emeraldAlign else kaabaGold
                                )

                                // Rotating Compass Rose (ticks + N/E/S/W)
                                val activeDialRot = if (sensorAvailable) dialRotation else 0f
                                rotate(degrees = activeDialRot, pivot = c) {
                                    for (deg in 0 until 360 step 5) {
                                        val isCardinal = deg % 90 == 0
                                        val isMajor = deg % 30 == 0
                                        val rad = deg * PI / 180.0
                                        val outerR = r - 14.dp.toPx()
                                        val tickLen = when {
                                            isCardinal -> 13.dp.toPx()
                                            isMajor -> 9.dp.toPx()
                                            else -> 4.5.dp.toPx()
                                        }
                                        val innerR = outerR - tickLen
                                        val start = Offset(
                                            c.x + (innerR * sin(rad)).toFloat(),
                                            c.y - (innerR * cos(rad)).toFloat()
                                        )
                                        val end = Offset(
                                            c.x + (outerR * sin(rad)).toFloat(),
                                            c.y - (outerR * cos(rad)).toFloat()
                                        )
                                        drawLine(
                                            color = when {
                                                deg == 0 -> Color(0xFFEF4444)
                                                isCardinal -> Color.White.copy(alpha = 0.85f)
                                                isMajor -> Color.White.copy(alpha = 0.45f)
                                                else -> Color.White.copy(alpha = 0.20f)
                                            },
                                            start = start,
                                            end = end,
                                            strokeWidth = if (isCardinal) 2.6.dp.toPx() else if (isMajor) 1.6.dp.toPx() else 0.9.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }

                                    // Cardinal Letters (N, E, S, W)
                                    val labelRadius = r - 36.dp.toPx()
                                    val cardinals = listOf(
                                        Triple(0.0, northLabel, Color(0xFFF87171)),
                                        Triple(90.0, eastLabel, Color(0xFFE0F2FE)),
                                        Triple(180.0, southLabel, Color(0xFFE0F2FE)),
                                        Triple(270.0, westLabel, Color(0xFFE0F2FE))
                                    )
                                    cardinals.forEach { (deg, lbl, col) ->
                                        val rad = deg * PI / 180.0
                                        val tx = c.x + (labelRadius * sin(rad)).toFloat()
                                        val ty = c.y - (labelRadius * cos(rad)).toFloat()
                                        val measured = textMeasurer.measure(
                                            text = lbl,
                                            style = TextStyle(
                                                color = col,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                        drawText(
                                            textLayoutResult = measured,
                                            topLeft = Offset(
                                                tx - measured.size.width / 2f,
                                                ty - measured.size.height / 2f
                                            )
                                        )
                                    }
                                }

                                // Rotating Qibla Beam + 3D Architectural Kaaba Icon
                                val activeQiblaRot = if (sensorAvailable) qiblaPointerRotation else qiblaBearing
                                rotate(degrees = activeQiblaRot, pivot = c) {
                                    // Alignment beam cone from center toward Kaaba
                                    val beamColor = if (isAligned) emeraldAlign else kaabaGold
                                    val beamRadius = r - 48.dp.toPx()
                                    val beamPath = Path().apply {
                                        moveTo(c.x, c.y)
                                        lineTo(c.x - 16.dp.toPx(), c.y - beamRadius)
                                        lineTo(c.x + 16.dp.toPx(), c.y - beamRadius)
                                        close()
                                    }
                                    drawPath(
                                        path = beamPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                beamColor.copy(alpha = if (isAligned) 0.36f else 0.22f),
                                                beamColor.copy(alpha = 0.02f)
                                            ),
                                            startY = c.y - beamRadius,
                                            endY = c.y
                                        )
                                    )

                                    // Pointer shaft
                                    val kaabaCenterY = c.y - (r - 56.dp.toPx())
                                    drawLine(
                                        color = beamColor,
                                        start = Offset(c.x, c.y - 12.dp.toPx()),
                                        end = Offset(c.x, kaabaCenterY + 14.dp.toPx()),
                                        strokeWidth = 3.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )

                                    // Halo behind Kaaba Sharif cube
                                    drawCircle(
                                        color = beamColor.copy(alpha = if (isAligned) 0.34f else 0.18f),
                                        radius = 22.dp.toPx(),
                                        center = Offset(c.x, kaabaCenterY)
                                    )

                                    // Stylized Kaaba Sharif Cube (Kiswah Black + Golden Hizam & Door)
                                    val kSize = 26.dp.toPx()
                                    val kLeft = c.x - kSize / 2f
                                    val kTop = kaabaCenterY - kSize / 2f
                                    // Subtle top roof facet for 3D depth
                                    val roofPath = Path().apply {
                                        moveTo(kLeft, kTop)
                                        lineTo(kLeft + kSize * 0.18f, kTop - 4.5.dp.toPx())
                                        lineTo(kLeft + kSize * 0.82f, kTop - 4.5.dp.toPx())
                                        lineTo(kLeft + kSize, kTop)
                                        close()
                                    }
                                    drawPath(path = roofPath, color = Color(0xFF2B2B2B))
                                    // Main Kiswah body
                                    drawRoundRect(
                                        color = Color(0xFF111111),
                                        topLeft = Offset(kLeft, kTop),
                                        size = Size(kSize, kSize),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = beamColor,
                                        topLeft = Offset(kLeft, kTop),
                                        size = Size(kSize, kSize),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                        style = Stroke(width = 1.4.dp.toPx())
                                    )
                                    // Golden Hizam (Kiswah calligraphy belt)
                                    drawRect(
                                        color = kaabaGold,
                                        topLeft = Offset(kLeft + 1.dp.toPx(), kTop + kSize * 0.25f),
                                        size = Size(kSize - 2.dp.toPx(), 3.8.dp.toPx())
                                    )
                                    // Golden Kaaba Door (Bab-ul-Kaaba)
                                    drawRoundRect(
                                        color = kaabaGold,
                                        topLeft = Offset(c.x - 2.6.dp.toPx(), kTop + kSize * 0.48f),
                                        size = Size(5.2.dp.toPx(), kSize * 0.36f),
                                        cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())
                                    )
                                }

                                // Center Compass Pivot
                                drawCircle(color = Color(0xFF0A1E38), radius = 13.dp.toPx(), center = c)
                                drawCircle(
                                    color = if (isAligned) emeraldAlign else kaabaGold,
                                    radius = 13.dp.toPx(),
                                    center = c,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                drawCircle(
                                    color = if (isAligned) emeraldAlign else kaabaGold,
                                    radius = 4.5.dp.toPx(),
                                    center = c
                                )
                            }
                        }

                        // Live Turn Direction / Alignment Banner
                        val deltaInt = angleDelta.roundToInt()
                        val instructionText = when {
                            !sensorAvailable -> {
                                val clockPos = (((qiblaBearing / 30f).roundToInt()) % 12).let { if (it == 0) 12 else it }
                                when (lang) {
                                    AppLanguage.BANGLA -> "কম্পাস সেন্সর নেই। উত্তর দিক থেকে ${formatDigits(qiblaBearing.roundToInt(), lang)}° (ঘড়ির ${formatDigits(clockPos, lang)}-টার দিকে) কিবলা"
                                    AppLanguage.URDU -> "کمپاس سینسر دستیاب نہیں۔ شمال سے ${formatDigits(qiblaBearing.roundToInt(), lang)}° (گھڑی کے ${formatDigits(clockPos, lang)} بجے کی سمت) قبلہ ہے"
                                    AppLanguage.ENGLISH -> "No magnetic sensor. Qibla is ${qiblaBearing.roundToInt()}° from North (~$clockPos o'clock)"
                                }
                            }
                            isAligned -> when (lang) {
                                AppLanguage.BANGLA -> "সঠিক কাবা শরীফ মুখী হয়েছেন — الْحَمْدُ لِلّٰهِ ✓"
                                AppLanguage.URDU -> "بالکل کعبہ شریف کی سمت میں ہیں، الحمد للہ ✓"
                                AppLanguage.ENGLISH -> "Aligned directly with Holy Kaaba ✓"
                            }
                            signedDelta > 0f -> when (lang) {
                                AppLanguage.BANGLA -> "ডান দিকে ${formatDigits(deltaInt, lang)}° ঘোরান →"
                                AppLanguage.URDU -> "دائیں جانب ${formatDigits(deltaInt, lang)}° گھمائیں →"
                                AppLanguage.ENGLISH -> "Rotate Right ${deltaInt}° →"
                            }
                            else -> when (lang) {
                                AppLanguage.BANGLA -> "← বাম দিকে ${formatDigits(deltaInt, lang)}° ঘোরান"
                                AppLanguage.URDU -> "← بائیں جانب ${formatDigits(deltaInt, lang)}° گھمائیں"
                                AppLanguage.ENGLISH -> "← Rotate Left ${deltaInt}°"
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = (if (isAligned) emeraldAlign else cyanSky).copy(alpha = if (isAligned) 0.24f else 0.14f),
                            border = BorderStroke(1.dp, (if (isAligned) emeraldAlign else cyanSky).copy(alpha = 0.50f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = instructionText,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isAligned) Color(0xFFA7F3D0) else Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }

                        // 3-Column Qibla Telemetry Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QiblaStatTile(
                                label = when (lang) {
                                    AppLanguage.BANGLA -> "কিবলা দিক"
                                    AppLanguage.URDU -> "سمتِ قبلہ"
                                    AppLanguage.ENGLISH -> "Qibla Dir"
                                },
                                value = "${formatDigits(qiblaBearing.roundToInt(), lang)}° $qiblaCardinal",
                                accent = kaabaGold,
                                modifier = Modifier.weight(1f)
                            )
                            QiblaStatTile(
                                label = when (lang) {
                                    AppLanguage.BANGLA -> "কাবা দূরত্ব"
                                    AppLanguage.URDU -> "کعبہ فاصلہ"
                                    AppLanguage.ENGLISH -> "Distance"
                                },
                                value = when (lang) {
                                    AppLanguage.BANGLA -> "~${formatDigits(distanceToKaabaKm, lang)} কিমি"
                                    AppLanguage.URDU -> "~${formatDigits(distanceToKaabaKm, lang)} کلومیٹر"
                                    AppLanguage.ENGLISH -> "~$distanceToKaabaKm km"
                                },
                                accent = cyanSky,
                                modifier = Modifier.weight(1f)
                            )
                            QiblaStatTile(
                                label = when (lang) {
                                    AppLanguage.BANGLA -> "সেন্সর মান"
                                    AppLanguage.URDU -> "سینسر"
                                    AppLanguage.ENGLISH -> "Accuracy"
                                },
                                value = when {
                                    !sensorAvailable -> if (lang == AppLanguage.ENGLISH) "Manual" else "ম্যানুয়াল"
                                    needsCalibration -> if (lang == AppLanguage.ENGLISH) "Calibrate ∞" else "∞ ঘোরান"
                                    else -> if (lang == AppLanguage.ENGLISH) "High" else "উচ্চ"
                                },
                                accent = if (needsCalibration || !sensorAvailable) Color(0xFFF59E0B) else emeraldAlign,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Sensor Calibration Helper Toggle
                        Surface(
                            onClick = { showCalibrationHelp = !showCalibrationHelp },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f))
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> if (showCalibrationHelp) "ক্যালিব্রেশন টিপস লুকান ▲" else "কম্পাস ক্যালিব্রেশন ও সঠিক দিক নির্দেশনা ▼"
                                    AppLanguage.URDU -> if (showCalibrationHelp) "رہنمائی چھپائیں ▲" else "کمپاس کیلیبریشن رہنمائی ▼"
                                    AppLanguage.ENGLISH -> if (showCalibrationHelp) "Hide calibration guide ▲" else "Compass calibration & accuracy guide ▼"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFBAE6FD),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        if (showCalibrationHelp) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.09f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "১. ফোনটি সমতল রাখুন এবং কভারের চুম্বক বা লোহা থেকে দূরে রাখুন।\n২. দিক ঠিক না মনে হলে ফোনটি বাতাসে বড় ‘∞’ (আট) আকারে ২–৩ বার ঘোরান।\n৩. সূর্য বা ঘড়ির কাঁটা মিলিয়েও উত্তর-পশ্চিম কোণ যাচাই করতে পারেন।"
                                        AppLanguage.URDU -> "۱. فون کو ہموار رکھیں اور مقناطیسی کور یا لوہے سے دور رکھیں۔\n۲. درستگی کے لیے فون کو ہوا میں '∞' شکل میں 2-3 بار گھمائیں۔"
                                        AppLanguage.ENGLISH -> "1. Hold phone flat away from magnetic cases or metal objects.\n2. Wave the phone in a figure-8 (∞) motion 2–3 times to calibrate the magnetometer."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0F2FE),
                                    lineHeight = 19.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Full 6-row Prayer Timetable Card
            item(key = "prayer_timetable_card") {
                val rows = listOf(
                    Triple("fajr", prayerTimes.fajrMinutes, Icons.Filled.WbTwilight),
                    Triple("sunrise", prayerTimes.sunriseMinutes, Icons.Filled.WbSunny),
                    Triple("zuhr", prayerTimes.zuhrMinutes, Icons.Filled.WbSunny),
                    Triple("asr", prayerTimes.asrMinutes, Icons.Filled.AccessTime),
                    Triple("maghrib", prayerTimes.maghribMinutes, Icons.Filled.WbTwilight),
                    Triple("isha", prayerTimes.ishaMinutes, Icons.Filled.NightsStay)
                )
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "আজকের নামাযের সময়সূচি (হানাফী)"
                                AppLanguage.URDU -> "آج کے اوقاتِ نماز (حنفی)"
                                AppLanguage.ENGLISH -> "Today's Prayer Timetable (Hanafi)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        rows.forEach { (id, mins, icon) ->
                            val isNow = id == activeWaqtId
                            val isNext = id == nextWaqt.waqtId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isNow -> colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
                                    isNext -> colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                                    else -> colors.glassSurface.copy(alpha = 0.55f)
                                },
                                border = if (isNow || isNext) {
                                    BorderStroke(1.dp, (if (isNow) colors.doneAccent else colors.primaryAccent).copy(alpha = 0.35f))
                                } else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isNow) colors.doneAccent else colors.primaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = waqtDisplayName(id, lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.titleText,
                                            fontWeight = if (isNow || isNext) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = PrayerTimeCalculator.formatMinutes12Hour(mins, lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isNow) colors.doneAccent else colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Forbidden (Makruh Tahrimi) Times + Tahajjud Last-Third Card
            item(key = "forbidden_and_tahajjud_card") {
                val warnColor = Color(0xFFD9383A)
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    borderColor = warnColor.copy(alpha = 0.30f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = warnColor,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "নিষিদ্ধ (মাকরূহ) ও তাহাজ্জুদের সময়"
                                    AppLanguage.URDU -> "ممنوع (مکروہ) اور تہجد کے اوقات"
                                    AppLanguage.ENGLISH -> "Forbidden Prayer Times & Tahajjud"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val forbiddenRows = listOf(
                            Triple(
                                when (lang) {
                                    AppLanguage.BANGLA -> "সূর্যোদয়ের সময় (নিষিদ্ধ)"
                                    AppLanguage.URDU -> "طلوعِ آفتاب (ممنوع)"
                                    AppLanguage.ENGLISH -> "Sunrise (Forbidden)"
                                },
                                "${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sunriseForbiddenStart, lang)} – ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sunriseForbiddenEnd, lang)}",
                                warnColor
                            ),
                            Triple(
                                when (lang) {
                                    AppLanguage.BANGLA -> "দ্বিপ্রহর / যাওয়াল (নিষিদ্ধ)"
                                    AppLanguage.URDU -> "زوالِ آفتاب (ممنوع)"
                                    AppLanguage.ENGLISH -> "Solar Noon / Zawal (Forbidden)"
                                },
                                "${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.zawalForbiddenStart, lang)} – ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.zawalForbiddenEnd, lang)}",
                                warnColor
                            ),
                            Triple(
                                when (lang) {
                                    AppLanguage.BANGLA -> "সূর্যাস্তের পূর্ব মুহূর্ত (নিষিদ্ধ)"
                                    AppLanguage.URDU -> "غروبِ آفتاب سے قبل (ممنوع)"
                                    AppLanguage.ENGLISH -> "Pre-Sunset (Forbidden)"
                                },
                                "${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sunsetForbiddenStart, lang)} – ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.sunsetForbiddenEnd, lang)}",
                                warnColor
                            ),
                            Triple(
                                when (lang) {
                                    AppLanguage.BANGLA -> "তাহাজ্জুদ (রাতের শেষ তৃতীয়াংশ)"
                                    AppLanguage.URDU -> "تہجد (رات کا آخری تہائی)"
                                    AppLanguage.ENGLISH -> "Tahajjud (Last Third of Night)"
                                },
                                "${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.tahajjudStartMinutes, lang)} – ${PrayerTimeCalculator.formatMinutes12Hour(prayerTimes.fajrMinutes, lang)}",
                                colors.doneAccent
                            )
                        )
                        forbiddenRows.forEach { (label, range, accent) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = accent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                                border = BorderStroke(0.75.dp, accent.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = range,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Islamic Special Dates Strip
            item(key = "islamic_special_dates_card") {
                val specialDates = remember(lang) {
                    listOf(
                        Triple(
                            if (lang == AppLanguage.ENGLISH) "15 Sha'ban" else "১৫ শাবান",
                            if (lang == AppLanguage.ENGLISH) "Shab-e-Barat" else "শবে বরাত",
                            if (lang == AppLanguage.ENGLISH) "Night of Mercy & Forgiveness" else "মাগফিরাত ও বরকতের রাত"
                        ),
                        Triple(
                            if (lang == AppLanguage.ENGLISH) "1 Ramadan" else "১ রমযান",
                            if (lang == AppLanguage.ENGLISH) "Ramadan Begins" else "মাহে রমযান শুরু",
                            if (lang == AppLanguage.ENGLISH) "Month of Quran & Fasting" else "কুরআন নাযিল ও সিয়ামের মাস"
                        ),
                        Triple(
                            if (lang == AppLanguage.ENGLISH) "27 Ramadan" else "২৭ রমযান",
                            if (lang == AppLanguage.ENGLISH) "Shab-e-Qadr" else "লাইলাতুল কদর",
                            if (lang == AppLanguage.ENGLISH) "Better than 1000 months" else "হাজার মাসের চেয়েও উত্তম রাত"
                        ),
                        Triple(
                            if (lang == AppLanguage.ENGLISH) "9 Dhul Hijjah" else "৯ যিলহজ্ব",
                            if (lang == AppLanguage.ENGLISH) "Day of Arafah" else "আরাফার দিন",
                            if (lang == AppLanguage.ENGLISH) "Fast expiates 2 years of sins" else "রোযায় ২ বছরের গুনাহ মাফ হয়"
                        ),
                        Triple(
                            if (lang == AppLanguage.ENGLISH) "10 Muharram" else "১০ মহররম",
                            if (lang == AppLanguage.ENGLISH) "Day of Ashura" else "পবিত্র আশুরা",
                            if (lang == AppLanguage.ENGLISH) "Sunnah fasting (9-10 or 10-11)" else "৯-১০ বা ১০-১১ তারিখে নফল রোযা"
                        )
                    )
                }
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "গুরুত্বপূর্ণ হিজরী দিবসসমূহ"
                                AppLanguage.URDU -> "اہم اسلامی تاریخیں"
                                AppLanguage.ENGLISH -> "Important Islamic Dates"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        specialDates.forEach { (dateTag, title, desc) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
                                ) {
                                    Text(
                                        text = dateTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "আপনার লোকেশন নির্বাচন করুন"
                        AppLanguage.URDU -> "اپنی لوکیشن منتخب کریں"
                        AppLanguage.ENGLISH -> "Select Your Location"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CascadingLocationPicker(
                        language = lang,
                        currentCityId = cityId,
                        customLat = customLat,
                        customLng = customLng,
                        customLocationName = customLocationName,
                        startEmptyForWizard = false,
                        onLocationSelected = { lat, lng, label, districtId ->
                            PrayerTimeCalculator.PRESET_CITIES
                                .firstOrNull { it.id == districtId }
                                ?.let { onSelectCity(it) }
                            onUpdateGpsLocation(lat, lng, label)
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCityPicker = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    modifier = Modifier.testTag("qibla_location_save_btn")
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "সংরক্ষণ করুন"
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun MiniTimeBadge(
    label: String,
    time: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.14f else 0.09f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = time,
                style = MaterialTheme.typography.titleSmall,
                color = colors.titleText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QiblaStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color(0xFFBAE6FD),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun waqtDisplayName(id: String, lang: AppLanguage): String = when (lang) {
    AppLanguage.BANGLA -> when (id) {
        "fajr" -> "ফজর"
        "sunrise" -> "সূর্যোদয়"
        "zuhr" -> "যোহর"
        "asr" -> "আসর"
        "maghrib" -> "মাগরিব"
        "isha" -> "এশা"
        else -> id
    }
    AppLanguage.URDU -> when (id) {
        "fajr" -> "فجر"
        "sunrise" -> "طلوعِ آفتاب"
        "zuhr" -> "ظہر"
        "asr" -> "عصر"
        "maghrib" -> "مغرب"
        "isha" -> "عشاء"
        else -> id
    }
    AppLanguage.ENGLISH -> when (id) {
        "fajr" -> "Fajr"
        "sunrise" -> "Sunrise"
        "zuhr" -> "Zuhr"
        "asr" -> "Asr"
        "maghrib" -> "Maghrib"
        "isha" -> "Isha"
        else -> id
    }
}

@SuppressLint("MissingPermission")
private fun fetchLastKnownLocation(context: Context): Pair<Double, Double>? {
    return runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        val best = providers
            .mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
            .maxByOrNull { it.time }
        best?.let { it.latitude to it.longitude }
    }.getOrNull()
}

private fun triggerGentleHaptic(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib?.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib?.vibrate(45L)
            }
        }
    }
}
