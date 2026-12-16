package com.kishan.arghya.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.MuhurtaKaala
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SandhyaWindow
import com.kishan.arghya.data.model.SankalpaResult
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.TimeWindow
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.data.model.WindowStatus
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.ui.components.PaperCard
import com.kishan.arghya.ui.components.ScriptTogglePill
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun TodayScreen(
    panchang: PanchangInfo,
    sankalpa: SankalpaResult,
    userProfile: UserProfile,
    scriptMode: ScriptMode,
    selectedDateMillis: Long?,
    familyProfiles: List<FamilyProfileEntity>,
    activeFamilyProfileId: Long,
    onSwitchFamilyProfile: (FamilyProfileEntity) -> Unit,
    onSelectScript: (ScriptMode) -> Unit,
    onSelectSandhyaPeriod: (SandhyaPeriod) -> Unit,
    onSelectDate: (Long) -> Unit,
    onResetDate: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenFullSankalpa: () -> Unit,
    onOpenGayatriDhyana: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sankalpaExpanded by rememberSaveable { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val copiedMsg = stringResource(R.string.today_sankalpa_copied)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DateExplorerStrip(
                panchang = panchang,
                selectedDateMillis = selectedDateMillis,
                onSelectDate = onSelectDate,
                onResetDate = onResetDate
            )

            // Compact Header: "Arghya · अर्घ्य" + Location Pill + Tithi strip
            TodayHeader(
                panchang = panchang,
                scriptMode = scriptMode,
                onOpenCityPicker = onOpenCityPicker
            )

            PanchangEngine.personalAlignment(userProfile, panchang)?.let { alignment ->
                PersonalAlignmentPill(
                    tarabalam = alignment.tarabalam,
                    chandrabalam = alignment.chandrabalam
                )
            }

            // Prominent Trikala Sandhya Hero Card
            TrikalaSandhyaHeroCard(
                panchang = panchang,
                selectedPeriod = sankalpa.period,
                scriptMode = scriptMode,
                isViewingToday = selectedDateMillis == null,
                onSelectPeriod = onSelectSandhyaPeriod,
                onOpenGayatriDhyana = onOpenGayatriDhyana
            )

            // Compact Muhurta & Kaala Card (Rahu Kaal, Yamagandam, Gulika Kaal, Abhijit Muhurta)
            MuhurtaKaalaCard(
                muhurtaKaala = panchang.muhurtaKaala,
                scriptMode = scriptMode
            )

            // Expandable Sankalpa Card with Script Toggle, Family Switcher & Full-Screen Reading Mode
            SankalpaCard(
                sankalpa = sankalpa,
                scriptMode = scriptMode,
                familyProfiles = familyProfiles,
                activeFamilyProfileId = activeFamilyProfileId,
                onSwitchFamilyProfile = onSwitchFamilyProfile,
                expanded = sankalpaExpanded,
                onToggleExpand = { sankalpaExpanded = !sankalpaExpanded },
                onSelectScript = onSelectScript,
                onCopy = {
                    clipboard.setText(AnnotatedString(sankalpa.fullText(scriptMode)))
                    onShowMessage(copiedMsg)
                },
                onOpenFullScreen = onOpenFullSankalpa
            )

            // Panchangam Details Grid
            PanchangGridCard(
                panchang = panchang,
                scriptMode = scriptMode
            )

            OutlinedButton(
                onClick = {
                    try {
                        sharePanchangCard(context, panchang)
                    } catch (error: Exception) {
                        onShowMessage("Unable to share Panchang: ${error.localizedMessage ?: "image could not be created"}")
                    }
                },
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth().testTag("share_panchang_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share Panchang")
            }
        }
    }
}

private fun sharePanchangCard(context: Context, panchang: PanchangInfo) {
    val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val paper = android.graphics.Color.rgb(251, 248, 241)
    val saffron = android.graphics.Color.rgb(200, 109, 31)
    val ink = android.graphics.Color.rgb(56, 45, 35)
    val muted = android.graphics.Color.rgb(115, 103, 90)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = paper }
    canvas.drawColor(paper)
    canvas.drawRoundRect(RectF(38f, 38f, 1042f, 1312f), 38f, 38f, paint.apply {
        color = android.graphics.Color.WHITE
        alpha = 90
    })
    paint.alpha = 255
    paint.color = saffron
    canvas.drawRoundRect(RectF(92f, 100f, 988f, 112f), 6f, 6f, paint)

    fun drawText(text: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean = false) {
        paint.color = color
        paint.textSize = size
        paint.typeface = if (bold) android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD)
        else android.graphics.Typeface.create("serif", android.graphics.Typeface.NORMAL)
        canvas.drawText(text, x, y, paint)
    }

    drawText("Arghya  ·  अर्घ्य", 92f, 190f, 56f, ink, true)
    drawText("DAILY PANCHANGAM", 94f, 246f, 25f, saffron, true)
    drawText(panchang.formattedDate, 92f, 338f, 38f, ink, true)
    drawText(panchang.city.displayName, 92f, 390f, 29f, muted)
    canvas.drawLine(92f, 442f, 988f, 442f, paint.apply { color = saffron; strokeWidth = 2f })

    val detailRows = listOf(
        "Tithi" to "${panchang.paksha.iast} · ${panchang.tithi.iast}",
        "Nakshatra" to panchang.nakshatra.iast,
        "Rahu Kaal" to "${panchang.muhurtaKaala.rahuKaal.formattedStart} – ${panchang.muhurtaKaala.rahuKaal.formattedEnd}",
        "Abhijit Muhurta" to "${panchang.muhurtaKaala.abhijitMuhurta.formattedStart} – ${panchang.muhurtaKaala.abhijitMuhurta.formattedEnd}"
    )
    var y = 530f
    detailRows.forEach { (label, value) ->
        drawText(label.uppercase(Locale.getDefault()), 96f, y, 23f, saffron, true)
        drawText(value, 96f, y + 48f, 33f, ink)
        y += 180f
        if (y < 1200f) {
            canvas.drawLine(96f, y - 70f, 984f, y - 70f, paint.apply { color = android.graphics.Color.rgb(224, 215, 201); strokeWidth = 1.5f })
        }
    }
    drawText("Warmly offered with Arghya", 96f, 1230f, 23f, muted)

    val directory = File(context.cacheDir, "shared").apply {
        if (!exists() && !mkdirs()) error("Could not create share cache")
    }
    val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US)
        .format(Date(panchang.computedAtEpochMillis))
    val imageFile = File(directory, "panchang-$dateStamp.png")
    imageFile.outputStream().use { output ->
        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) {
            "Could not encode Panchang image"
        }
    }
    bitmap.recycle()

    val uri: Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = android.content.ClipData.newUri(context.contentResolver, "Panchang", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Panchang"))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateExplorerStrip(
    panchang: PanchangInfo,
    selectedDateMillis: Long?,
    onSelectDate: (Long) -> Unit,
    onResetDate: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val today: Long = utcDateForLocalToday(panchang.city.timeZoneId)
    val centerDate: Long = selectedDateMillis ?: today
    val dates: List<Long> = remember(centerDate) {
        (-3..3).map { offset ->
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = centerDate
                add(Calendar.DAY_OF_MONTH, offset)
            }.timeInMillis
        }
    }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(dates, key = { dateMillis: Long -> dateMillis }) { dateMillis: Long ->
                val isToday = dateMillis == today
                val selected = dateMillis == centerDate
                val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    timeInMillis = dateMillis
                }
                val day: String = SimpleDateFormat("EEE", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.format(Date(dateMillis))
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (isToday) onResetDate() else onSelectDate(dateMillis)
                        }
                        .testTag("date_strip_$dateMillis"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isToday) "Today" else day,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = cal.get(Calendar.DAY_OF_MONTH).toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        IconButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.testTag("date_picker_button")
        ) {
            Icon(
                Icons.Filled.CalendarMonth,
                contentDescription = "Choose date",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }

    if (selectedDateMillis != null) {
        FilterChip(
            selected = true,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onResetDate()
            },
            label = { Text("Today", style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier.height(32.dp).testTag("today_date_reset_chip")
        )
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis ?: today
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { selectedMillis: Long ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (selectedMillis == today) onResetDate() else onSelectDate(selectedMillis)
                    }
                    showDatePicker = false
                }) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun utcDateForLocalToday(timeZoneId: String): Long {
    val local = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
    }.timeInMillis
}

@Composable
private fun PersonalAlignmentPill(tarabalam: Int?, chandrabalam: Int?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                "Personal Alignment",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
            tarabalam?.let {
                Text("Tara $it/9", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            chandrabalam?.let {
                Text("Chandra $it/12", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun TodayHeader(
    panchang: PanchangInfo,
    scriptMode: ScriptMode,
    onOpenCityPicker: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.main_header_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag("main_header_title")
            )

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenCityPicker)
                    .testTag("today_location_chip"),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (panchang.isUsingGps) Icons.Filled.MyLocation else Icons.Outlined.LocationOn,
                        contentDescription = "Change city",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = panchang.city.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Compact Tithi / Date / Source strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${panchang.paksha.forScript(scriptMode)} · ${panchang.tithi.forScript(scriptMode)} · ${panchang.nakshatra.forScript(scriptMode)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = panchang.formattedDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Subtle Saffron Vrata / Parva Alert Badge whenever Ekadashi, Pradosham, Purnima, Amavasya, Sankashti, or Shivaratri occurs
        panchang.vrataAlert?.let { vrata ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_vrata_badge"),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = vrata.nameForScript(scriptMode),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DevanagariSerifFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "· ${vrata.detailForScript(scriptMode)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrikalaSandhyaHeroCard(
    panchang: PanchangInfo,
    selectedPeriod: SandhyaPeriod,
    scriptMode: ScriptMode,
    isViewingToday: Boolean,
    onSelectPeriod: (SandhyaPeriod) -> Unit,
    onOpenGayatriDhyana: () -> Unit
) {
    val heroWindow = panchang.highlightedWindow
    val haptics = LocalHapticFeedback.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(panchang.sunriseEpochMillis) {
        while (true) {
            clockNow = System.currentTimeMillis()
            delay(1_000L)
        }
    }
    val cityTimeZone = remember(panchang.city.timeZoneId) {
        TimeZone.getTimeZone(panchang.city.timeZoneId)
    }
    val localClock = Calendar.getInstance(cityTimeZone).apply { timeInMillis = clockNow }
    val displayClockNow = Calendar.getInstance(cityTimeZone).apply {
        timeInMillis = panchang.sunriseEpochMillis
        set(Calendar.HOUR_OF_DAY, localClock.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, localClock.get(Calendar.MINUTE))
        set(Calendar.SECOND, localClock.get(Calendar.SECOND))
    }.timeInMillis
    val activeWindow = if (isViewingToday) {
        panchang.sandhyaWindows.firstOrNull {
            displayClockNow in it.startEpochMillis..it.endEpochMillis
        }
    } else null
    val upcomingWindow = if (isViewingToday) {
        panchang.sandhyaWindows.firstOrNull { it.startEpochMillis > displayClockNow }
    } else null
    val countdownTarget = activeWindow?.endEpochMillis
        ?: upcomingWindow?.startEpochMillis
        ?: (panchang.sunriseEpochMillis + 86_400_000L - 48 * 60_000L)
    val countdownMinutes = ((countdownTarget - displayClockNow) / 60_000L)
        .coerceAtLeast(0)
    val countdownText = when {
        !isViewingToday -> "Selected date · Sandhya windows"
        activeWindow != null -> "Active · ends in ${formatCountdown(countdownMinutes)}"
        upcomingWindow != null -> "Next ${upcomingWindow.period.titleIast} in ${formatCountdown(countdownMinutes)}"
        else -> "Next Prātaḥ Sandhyā in ${formatCountdown(countdownMinutes)}"
    }
    val glowColor by animateColorAsState(
        targetValue = if (activeWindow != null) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(600),
        label = "sandhya_active_glow"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trikala_sandhya_hero_card"),
        shape = MaterialTheme.shapes.large,
        color = surfaceColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(if (activeWindow != null) 2.dp else 1.dp, glowColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Hero Banner Area with subtle dawn watercolor illustration on right
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 156.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sandhya_dawn_1797341155909),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.34f,
                    modifier = Modifier.matchParentSize()
                )
                // Soft gradient scrim ensuring crisp ink legibility in both Warm Paper & Sandalwood modes
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to surfaceColor.copy(alpha = 0.96f),
                                0.52f to surfaceColor.copy(alpha = 0.84f),
                                1.0f to surfaceColor.copy(alpha = 0.42f)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isActive = activeWindow?.period == heroWindow.period
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ) {
                            Text(
                                text = if (isActive) {
                                    stringResource(R.string.today_active_now)
                                } else {
                                    stringResource(R.string.today_upcoming)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = if (scriptMode == ScriptMode.DEVANAGARI) {
                            heroWindow.period.titleDevanagari
                        } else {
                            heroWindow.period.titleIast
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "${heroWindow.formattedStart} — ${heroWindow.formattedEnd}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${panchang.samvatsara.forScript(scriptMode)} · ${panchang.masa.forScript(scriptMode)} · ${panchang.dataSource.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Solar Anchor Strip: Sunrise · Solar Noon · Sunset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SolarTimeCell(
                    icon = Icons.Outlined.WbTwilight,
                    label = stringResource(R.string.today_sunrise),
                    time = panchang.formattedSunrise,
                    modifier = Modifier.weight(1f)
                )
                SolarTimeCell(
                    icon = Icons.Outlined.WbSunny,
                    label = stringResource(R.string.today_solar_noon),
                    time = panchang.formattedSolarNoon,
                    modifier = Modifier.weight(1f)
                )
                SolarTimeCell(
                    icon = Icons.Outlined.NightsStay,
                    label = stringResource(R.string.today_sunset),
                    time = panchang.formattedSunset,
                    modifier = Modifier.weight(1f)
                )
            }

            SolarArc(
                sunriseMillis = panchang.sunriseEpochMillis,
                sunsetMillis = panchang.sunsetEpochMillis,
                currentMillis = displayClockNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .padding(horizontal = 18.dp, vertical = 4.dp)
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // All 3 Trikala Sandhya Windows (tap any row to switch Sankalpa period)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                panchang.sandhyaWindows.forEach { window ->
                    SandhyaWindowRow(
                        window = window,
                        isSelectedForSankalpa = window.period == selectedPeriod,
                        scriptMode = scriptMode,
                        onClick = { onSelectPeriod(window.period) }
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenGayatriDhyana()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("gayatri_dhyana_open_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Gayatri Dhyana (Smarana)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "Before Gayatri Japa",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatCountdown(totalMinutes: Long): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

@Composable
private fun SolarArc(
    sunriseMillis: Long,
    sunsetMillis: Long,
    currentMillis: Long,
    modifier: Modifier = Modifier
) {
    val rawProgress: Float = ((currentMillis - sunriseMillis).toFloat() /
        (sunsetMillis - sunriseMillis).coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val sunProgress: Float by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 160f),
        label = "solar_arc_position"
    )
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier = modifier) {
        val left = 10.dp.toPx()
        val right = size.width - left
        val baseline = size.height - 11.dp.toPx()
        val peak = 9.dp.toPx()
        val center = (left + right) / 2f
        val controlY = 2f * peak - baseline
        val path = Path().apply {
            moveTo(left, baseline)
            quadraticTo(center, controlY, right, baseline)
        }
        drawPath(path, muted, style = Stroke(width = 2.dp.toPx()))
        drawLine(muted.copy(alpha = 0.5f), androidx.compose.ui.geometry.Offset(left, baseline), androidx.compose.ui.geometry.Offset(right, baseline), 1.dp.toPx())
        val noonX = (left + right) / 2f
        drawCircle(muted, radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(left, baseline))
        drawCircle(muted, radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(noonX, peak))
        drawCircle(muted, radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(right, baseline))

        val x = left + (right - left) * sunProgress
        val y = (1f - sunProgress) * (1f - sunProgress) * baseline +
            2f * (1f - sunProgress) * sunProgress * controlY +
            sunProgress * sunProgress * baseline
        val centerPoint = androidx.compose.ui.geometry.Offset(x, y)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.32f), Color.Transparent),
                center = centerPoint,
                radius = 17.dp.toPx()
            ),
            radius = 17.dp.toPx(),
            center = centerPoint
        )
        drawCircle(accent, radius = 6.dp.toPx(), center = centerPoint)
    }
}

@Composable
private fun SolarTimeCell(
    icon: ImageVector,
    label: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SandhyaWindowRow(
    window: SandhyaWindow,
    isSelectedForSankalpa: Boolean,
    scriptMode: ScriptMode,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val dotColor = when (window.status) {
        WindowStatus.ACTIVE -> MaterialTheme.colorScheme.primary
        WindowStatus.UPCOMING -> MaterialTheme.colorScheme.secondary
        WindowStatus.COMPLETED -> MaterialTheme.colorScheme.outlineVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(
                if (isSelectedForSankalpa) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                else Color.Transparent
            )
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("sandhya_window_${window.period.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (scriptMode == ScriptMode.DEVANAGARI) {
                    window.period.titleDevanagari
                } else {
                    window.period.titleIast
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (scriptMode == ScriptMode.DEVANAGARI) {
                Text(
                    text = window.period.titleIast,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = "${window.formattedStart} – ${window.formattedEnd}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (window.status == WindowStatus.ACTIVE) FontWeight.SemiBold else FontWeight.Medium,
            color = if (window.status == WindowStatus.ACTIVE) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun MuhurtaKaalaCard(
    muhurtaKaala: MuhurtaKaala,
    scriptMode: ScriptMode
) {
    PaperCard(
        modifier = Modifier.testTag("today_muhurta_kaala_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.today_muhurta_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MuhurtaCell(
                label = if (scriptMode == ScriptMode.DEVANAGARI) "राहु काल" else "Rāhu Kāla",
                subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Rahu Kaal" else "Avoid new starts",
                window = muhurtaKaala.rahuKaal,
                isAuspicious = false,
                modifier = Modifier
                    .weight(1f)
                    .testTag("muhurta_rahu_kaal")
            )
            MuhurtaCell(
                label = if (scriptMode == ScriptMode.DEVANAGARI) "यमगण्डम्" else "Yamagaṇḍam",
                subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Yamagandam" else "Inauspicious",
                window = muhurtaKaala.yamagandam,
                isAuspicious = false,
                modifier = Modifier
                    .weight(1f)
                    .testTag("muhurta_yamagandam")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MuhurtaCell(
                label = if (scriptMode == ScriptMode.DEVANAGARI) "गुलिक काल" else "Gulika Kāla",
                subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Gulika Kaal" else "Saturn segment",
                window = muhurtaKaala.gulikaKaal,
                isAuspicious = false,
                modifier = Modifier
                    .weight(1f)
                    .testTag("muhurta_gulika_kaal")
            )
            MuhurtaCell(
                label = if (scriptMode == ScriptMode.DEVANAGARI) "अभिजित् मुहूर्त" else "Abhijit Muhūrta",
                subLabel = if (scriptMode == ScriptMode.DEVANAGARI) "Abhijit · Auspicious" else "Auspicious Noon",
                window = muhurtaKaala.abhijitMuhurta,
                isAuspicious = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("muhurta_abhijit")
            )
        }
    }
}

@Composable
private fun MuhurtaCell(
    label: String,
    subLabel: String,
    window: TimeWindow,
    isAuspicious: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        window.isActive && isAuspicious -> MaterialTheme.colorScheme.primary
        window.isActive -> MaterialTheme.colorScheme.secondary
        isAuspicious -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outline
    }
    val containerColor = when {
        window.isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
        isAuspicious -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        else -> MaterialTheme.colorScheme.background
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariSerifFont),
                    color = if (isAuspicious) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (window.isActive) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${window.formattedStart} – ${window.formattedEnd}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SankalpaCard(
    sankalpa: SankalpaResult,
    scriptMode: ScriptMode,
    familyProfiles: List<FamilyProfileEntity>,
    activeFamilyProfileId: Long,
    onSwitchFamilyProfile: (FamilyProfileEntity) -> Unit,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectScript: (ScriptMode) -> Unit,
    onCopy: () -> Unit,
    onOpenFullScreen: () -> Unit
) {
    PaperCard(
        modifier = Modifier.testTag("today_sankalpa_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.today_sankalpa_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (scriptMode == ScriptMode.DEVANAGARI) {
                        sankalpa.period.titleDevanagari
                    } else {
                        sankalpa.period.titleIast
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            ScriptTogglePill(
                scriptMode = scriptMode,
                onSelect = onSelectScript
            )
        }

        if (familyProfiles.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(familyProfiles, key = { it.id }) { member ->
                    val selected = member.id == activeFamilyProfileId
                    FilterChip(
                        selected = selected,
                        onClick = { onSwitchFamilyProfile(member) },
                        label = {
                            Text(
                                text = "${member.relationLabel}: ${member.displayTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("today_family_switch_${member.id}")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!expanded) {
            Text(
                text = sankalpa.previewText(scriptMode),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DevanagariSerifFont,
                    lineHeight = 27.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = spring()),
            exit = shrinkVertically(animationSpec = tween(180))
        ) {
            Text(
                text = sankalpa.fullText(scriptMode),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DevanagariSerifFont,
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onToggleExpand,
                modifier = Modifier.testTag("sankalpa_expand_button")
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(
                        if (expanded) R.string.today_sankalpa_collapse else R.string.today_sankalpa_expand
                    )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCopy,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("sankalpa_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = stringResource(R.string.today_sankalpa_copy),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.today_sankalpa_copy),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onOpenFullScreen,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("sankalpa_fullscreen_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInFull,
                        contentDescription = stringResource(R.string.today_sankalpa_fullscreen),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.today_sankalpa_fullscreen),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PanchangGridCard(
    panchang: PanchangInfo,
    scriptMode: ScriptMode
) {
    val tithiDisplay = buildString {
        append(panchang.tithi.forScript(scriptMode))
        panchang.formattedTithiEnd?.let { endStr ->
            append(" ($endStr)")
        }
    }
    val rows = listOf(
        Pair("संवत्सरः · Samvatsara", panchang.samvatsara.forScript(scriptMode)) to
            Pair("अयनम् · Ayana", panchang.ayana.forScript(scriptMode)),
        Pair("ऋतुः · Ritu", panchang.ritu.forScript(scriptMode)) to
            Pair("मासः · Masa", panchang.masa.forScript(scriptMode)),
        Pair("पक्षः · Paksha", panchang.paksha.forScript(scriptMode)) to
            Pair("तिथिः · Tithi", tithiDisplay),
        Pair("वासरः · Vasara", panchang.vasara.forScript(scriptMode)) to
            Pair("नक्षत्रम् · Nakshatra", panchang.nakshatra.forScript(scriptMode)),
        Pair("योगः · Yoga", panchang.yoga.forScript(scriptMode)) to
            Pair("करणम् · Karana", panchang.karana.forScript(scriptMode))
    )

    PaperCard(
        modifier = Modifier.testTag("today_panchang_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = stringResource(R.string.today_panchang_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))

        rows.forEachIndexed { idx, (left, right) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangCell(label = left.first, value = left.second, modifier = Modifier.weight(1f))
                PanchangCell(label = right.first, value = right.second, modifier = Modifier.weight(1f))
            }
            if (idx < rows.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun PanchangCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = DevanagariSerifFont,
                fontSize = 15.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
