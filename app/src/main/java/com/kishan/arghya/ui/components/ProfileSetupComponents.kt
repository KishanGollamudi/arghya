package com.kishan.arghya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.GotraPravaraPreset
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.data.model.VedaCategoryNode
import com.kishan.arghya.domain.BirthChartCalculator
import com.kishan.arghya.domain.BirthChartResult
import com.kishan.arghya.domain.BirthPlaceCity
import com.kishan.arghya.domain.PanchangEngine
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class JanmaBirthInputs(
    val birthDateIso: String = "",
    val birthTime24: String = "",
    val birthPlaceName: String = "",
    val birthLat: Double = 0.0,
    val birthLng: Double = 0.0,
    val birthTimezoneId: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CascadingVedaSelector(
    vedaTree: List<VedaCategoryNode>,
    selectedVedaCategory: String,
    selectedShakhaDevanagari: String,
    selectedShakhaIast: String,
    onSelect: (category: String, shakhaDev: String, shakhaIast: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (vedaTree.isEmpty()) return

    var showVedaCategorySheet by remember { mutableStateOf(false) }
    var showShakhaSheet by remember { mutableStateOf(false) }

    val activeNode = remember(vedaTree, selectedVedaCategory) {
        vedaTree.firstOrNull { it.title.equals(selectedVedaCategory, ignoreCase = true) }
            ?: vedaTree.firstOrNull { it.titleDevanagari.isNotBlank() && selectedShakhaDevanagari.startsWith(it.titleDevanagari.take(4)) }
            ?: vedaTree.first()
    }

    val activeShakha = remember(activeNode, selectedShakhaDevanagari, selectedShakhaIast) {
        activeNode.shakhas.firstOrNull {
            it.devanagari == selectedShakhaDevanagari || it.iast == selectedShakhaIast
        } ?: activeNode.shakhas.firstOrNull()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PickerSummaryTile(
            label = stringResource(R.string.veda_category_label),
            primaryValue = activeNode.titleDevanagari,
            secondaryValue = activeNode.title,
            onClick = { showVedaCategorySheet = true },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("veda_category_picker")
        )
        PickerSummaryTile(
            label = stringResource(R.string.veda_shakha_sutra_label),
            primaryValue = activeShakha?.label ?: selectedShakhaIast.ifBlank { "Select Shakha & Sutra" },
            secondaryValue = activeShakha?.devanagari ?: selectedShakhaDevanagari,
            onClick = { showShakhaSheet = true },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("veda_shakha_picker")
        )
    }

    if (showVedaCategorySheet) {
        BilingualTermSheet(
            title = stringResource(R.string.veda_category_label),
            items = vedaTree.map { BilingualTerm(it.titleDevanagari, it.title) },
            selectedDevanagari = activeNode.titleDevanagari,
            onSelect = { term ->
                val chosenNode = vedaTree.firstOrNull { it.title == term.iast } ?: activeNode
                val firstShakha = chosenNode.shakhas.firstOrNull()
                if (firstShakha != null) {
                    onSelect(chosenNode.title, firstShakha.devanagari, firstShakha.iast)
                }
                showVedaCategorySheet = false
            },
            onDismiss = { showVedaCategorySheet = false }
        )
    }

    if (showShakhaSheet) {
        BilingualTermSheet(
            title = "${activeNode.title} · Shakha & Sutra",
            items = activeNode.shakhas.map { BilingualTerm(it.devanagari, it.label) },
            selectedDevanagari = activeShakha?.devanagari.orEmpty(),
            onSelect = { term ->
                val chosen = activeNode.shakhas.firstOrNull { it.devanagari == term.devanagari }
                if (chosen != null) {
                    onSelect(activeNode.title, chosen.devanagari, chosen.iast)
                }
                showShakhaSheet = false
            },
            onDismiss = { showShakhaSheet = false }
        )
    }
}

enum class JanmaInputMode { CALCULATE, MANUAL }

@Composable
fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    placeholder: String? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = placeholder?.let {
            { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
fun PickerSummaryTile(
    label: String,
    primaryValue: String,
    secondaryValue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = primaryValue.ifBlank { "Select" },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondaryValue.isNotBlank()) {
                    Text(
                        text = secondaryValue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Select $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TwoWayJanmaEditor(
    rashiDev: String,
    rashiIast: String,
    nakshatraDev: String,
    nakshatraIast: String,
    nakshatraPada: Int,
    lagnaDev: String,
    lagnaIast: String,
    savedBirthDateIso: String = "",
    savedBirthTime24: String = "",
    savedBirthPlaceName: String = "",
    savedBirthLat: Double = 0.0,
    savedBirthLng: Double = 0.0,
    savedBirthTimezoneId: String = "",
    stateKey: Any = 0L,
    initialMode: JanmaInputMode = JanmaInputMode.CALCULATE,
    onModeChanged: (JanmaInputMode) -> Unit = {},
    onBirthInputsChanged: (JanmaBirthInputs) -> Unit = {},
    onUpdateJanma: (
        rashiDev: String,
        rashiIast: String,
        nakshatraDev: String,
        nakshatraIast: String,
        nakshatraPada: Int,
        lagnaDev: String,
        lagnaIast: String,
        birthInputs: JanmaBirthInputs
    ) -> Unit,
    onGeocodeBirthPlace: suspend (String) -> BirthPlaceCity?,
    modifier: Modifier = Modifier
) {
    var mode by remember(stateKey) { mutableStateOf(initialMode) }

    // Restore persisted birth date/time/place whenever stateKey (active profile) changes
    val initialDateParts = remember(stateKey, savedBirthDateIso) {
        val parts = savedBirthDateIso.split("-")
        if (parts.size == 3) {
            Triple(
                parts[0].toIntOrNull()?.coerceIn(1900, 2100) ?: 1995,
                parts[1].toIntOrNull()?.coerceIn(1, 12) ?: 1,
                parts[2].toIntOrNull()?.coerceIn(1, 31) ?: 15
            )
        } else {
            Triple(1995, 1, 15)
        }
    }
    val initialTimeParts = remember(stateKey, savedBirthTime24) {
        val parts = savedBirthTime24.split(":")
        if (parts.size >= 2) {
            (parts[0].toIntOrNull()?.coerceIn(0, 23) ?: 6) to
                (parts[1].toIntOrNull()?.coerceIn(0, 59) ?: 30)
        } else {
            6 to 30
        }
    }
    val initialBirthCity = remember(stateKey, savedBirthPlaceName, savedBirthLat, savedBirthLng, savedBirthTimezoneId) {
        if (savedBirthPlaceName.isNotBlank() && savedBirthTimezoneId.isNotBlank()) {
            BirthChartCalculator.offlineBirthCities.firstOrNull {
                it.name.equals(savedBirthPlaceName, ignoreCase = true)
            } ?: BirthPlaceCity(
                id = "saved_${savedBirthPlaceName.lowercase(Locale.US).replace(" ", "_")}",
                name = savedBirthPlaceName,
                region = "Saved Place",
                latitude = savedBirthLat,
                longitude = savedBirthLng,
                timeZoneId = savedBirthTimezoneId
            )
        } else if (savedBirthPlaceName.isNotBlank()) {
            BirthChartCalculator.offlineBirthCities.firstOrNull {
                it.name.equals(savedBirthPlaceName, ignoreCase = true)
            } ?: BirthChartCalculator.offlineBirthCities.first()
        } else {
            BirthChartCalculator.offlineBirthCities.first()
        }
    }

    var birthYear by remember(stateKey) { mutableIntStateOf(initialDateParts.first) }
    var birthMonth by remember(stateKey) { mutableIntStateOf(initialDateParts.second) }
    var birthDay by remember(stateKey) { mutableIntStateOf(initialDateParts.third) }
    var birthHour by remember(stateKey) { mutableIntStateOf(initialTimeParts.first) }
    var birthMinute by remember(stateKey) { mutableIntStateOf(initialTimeParts.second) }
    var selectedBirthCity by remember(stateKey) { mutableStateOf(initialBirthCity) }
    var computedResult by remember(stateKey) { mutableStateOf<BirthChartResult?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showBirthPlaceSheet by remember { mutableStateOf(false) }

    var showNakshatraSheet by remember { mutableStateOf(false) }
    var showRashiSheet by remember { mutableStateOf(false) }
    var showLagnaSheet by remember { mutableStateOf(false) }

    val formattedDateIso = String.format(Locale.US, "%04d-%02d-%02d", birthYear, birthMonth, birthDay)
    val formattedTime24 = String.format(Locale.US, "%02d:%02d", birthHour, birthMinute)
    val currentBirthInputs = JanmaBirthInputs(
        birthDateIso = formattedDateIso,
        birthTime24 = formattedTime24,
        birthPlaceName = selectedBirthCity.name,
        birthLat = selectedBirthCity.latitude,
        birthLng = selectedBirthCity.longitude,
        birthTimezoneId = selectedBirthCity.timeZoneId
    )
    val computedAgePreview = remember(formattedDateIso) {
        UserProfile.computeAgeFromDob(formattedDateIso)
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Two-way Mode Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == JanmaInputMode.CALCULATE,
                onClick = {
                    mode = JanmaInputMode.CALCULATE
                    onModeChanged(JanmaInputMode.CALCULATE)
                },
                label = {
                    Text(
                        text = stringResource(R.string.janma_mode_calculate),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = mode == JanmaInputMode.CALCULATE,
                    borderColor = MaterialTheme.colorScheme.outline,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("janma_mode_calculate")
            )
            FilterChip(
                selected = mode == JanmaInputMode.MANUAL,
                onClick = {
                    mode = JanmaInputMode.MANUAL
                    onModeChanged(JanmaInputMode.MANUAL)
                },
                label = {
                    Text(
                        text = stringResource(R.string.janma_mode_manual),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = mode == JanmaInputMode.MANUAL,
                    borderColor = MaterialTheme.colorScheme.outline,
                    selectedBorderColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("janma_mode_manual")
            )
        }

        if (mode == JanmaInputMode.CALCULATE) {
            Text(
                text = stringResource(R.string.janma_calculate_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PickerSummaryTile(
                    label = stringResource(R.string.birth_date_label),
                    primaryValue = formattedDateIso,
                    secondaryValue = computedAgePreview?.let { "Age $it yrs" } ?: "YYYY-MM-DD",
                    onClick = { showDatePicker = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("birth_date_picker_button")
                )
                PickerSummaryTile(
                    label = stringResource(R.string.birth_time_label),
                    primaryValue = formattedTime24,
                    secondaryValue = "24-hour local",
                    onClick = { showTimePicker = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("birth_time_picker_button")
                )
            }

            PickerSummaryTile(
                label = stringResource(R.string.birth_place_label),
                primaryValue = selectedBirthCity.name,
                secondaryValue = "${selectedBirthCity.region} · ${selectedBirthCity.timeZoneId}",
                onClick = { showBirthPlaceSheet = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("birth_place_picker_button")
            )

            Button(
                onClick = {
                    val chart = BirthChartCalculator.calculate(
                        year = birthYear,
                        month1Based = birthMonth,
                        dayOfMonth = birthDay,
                        hour24 = birthHour,
                        minute = birthMinute,
                        latitude = selectedBirthCity.latitude,
                        longitude = selectedBirthCity.longitude,
                        timeZoneId = selectedBirthCity.timeZoneId
                    )
                    computedResult = chart
                    onUpdateJanma(
                        chart.rashi.devanagari,
                        chart.rashi.iast,
                        chart.nakshatra.devanagari,
                        chart.nakshatra.iast,
                        chart.nakshatraPada,
                        chart.lagna.devanagari,
                        chart.lagna.iast,
                        currentBirthInputs
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("birth_chart_calculate_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.birth_chart_calculate_action),
                    style = MaterialTheme.typography.titleSmall
                )
            }

            if (rashiDev.isNotBlank() || nakshatraDev.isNotBlank() || lagnaDev.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("birth_chart_result_summary")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (computedResult != null) {
                                "Calculated Sidereal Janma Chart (Lahiri)"
                            } else {
                                "Current Janma Details"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val padaSuffix = if (nakshatraPada in 1..4) " · पाद $nakshatraPada (Pada $nakshatraPada)" else ""
                        Text(
                            text = "राशिः $rashiDev ($rashiIast) · लग्नम् $lagnaDev ($lagnaIast)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "नक्षत्रम् $nakshatraDev ($nakshatraIast)$padaSuffix",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else {
            // Mode 2: Manual Dropdowns
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PickerSummaryTile(
                    label = stringResource(R.string.profile_janma_nakshatra),
                    primaryValue = nakshatraDev,
                    secondaryValue = if (nakshatraPada in 1..4 && nakshatraIast.isNotBlank()) {
                        "$nakshatraIast · Pada $nakshatraPada"
                    } else {
                        nakshatraIast
                    },
                    onClick = { showNakshatraSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_nakshatra_picker")
                )
                PickerSummaryTile(
                    label = stringResource(R.string.profile_janma_rashi),
                    primaryValue = rashiDev,
                    secondaryValue = rashiIast,
                    onClick = { showRashiSheet = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_rashi_picker")
                )
            }

            PickerSummaryTile(
                label = stringResource(R.string.profile_janma_lagna),
                primaryValue = lagnaDev,
                secondaryValue = lagnaIast,
                onClick = { showLagnaSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_lagna_picker")
            )

            // Optional Pada selector (1..4)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.janma_pada_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "None", 1 to "Pada 1", 2 to "Pada 2", 3 to "Pada 3", 4 to "Pada 4").forEach { (padaVal, label) ->
                        FilterChip(
                            selected = nakshatraPada == padaVal,
                            onClick = {
                                onUpdateJanma(
                                    rashiDev, rashiIast, nakshatraDev, nakshatraIast,
                                    padaVal, lagnaDev, lagnaIast, currentBirthInputs
                                )
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = nakshatraPada == padaVal,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("janma_pada_chip_$padaVal")
                        )
                    }
                }
            }
        }
    }

    // Material 3 DatePickerDialog
    if (showDatePicker) {
        val initialUtcMillis = remember(birthYear, birthMonth, birthDay) {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(birthYear, birthMonth - 1, birthDay, 12, 0, 0)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            birthYear = cal.get(Calendar.YEAR)
                            birthMonth = cal.get(Calendar.MONTH) + 1
                            birthDay = cal.get(Calendar.DAY_OF_MONTH)
                            val updatedDateIso = String.format(Locale.US, "%04d-%02d-%02d", birthYear, birthMonth, birthDay)
                            onBirthInputsChanged(currentBirthInputs.copy(birthDateIso = updatedDateIso))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("birth_date_confirm_button")
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            },
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Material 3 TimePicker inside AlertDialog
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = birthHour,
            initialMinute = birthMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding(),
            title = { Text(stringResource(R.string.birth_time_label), style = MaterialTheme.typography.titleMedium) },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        birthHour = timePickerState.hour
                        birthMinute = timePickerState.minute
                        val updatedTime24 = String.format(Locale.US, "%02d:%02d", birthHour, birthMinute)
                        onBirthInputsChanged(currentBirthInputs.copy(birthTime24 = updatedTime24))
                        showTimePicker = false
                    },
                    modifier = Modifier.testTag("birth_time_confirm_button")
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showBirthPlaceSheet) {
        BirthPlacePickerSheet(
            selectedCity = selectedBirthCity,
            onSelectCity = { city ->
                selectedBirthCity = city
                onBirthInputsChanged(
                    currentBirthInputs.copy(
                        birthPlaceName = city.name,
                        birthLat = city.latitude,
                        birthLng = city.longitude,
                        birthTimezoneId = city.timeZoneId
                    )
                )
                showBirthPlaceSheet = false
            },
            onGeocodeBirthPlace = onGeocodeBirthPlace,
            onDismiss = { showBirthPlaceSheet = false }
        )
    }

    if (showNakshatraSheet) {
        BilingualTermSheet(
            title = "Select Janma Nakshatra (जन्म नक्षत्रम्)",
            items = PanchangEngine.NAKSHATRAS,
            selectedDevanagari = nakshatraDev,
            searchable = true,
            onSelect = { term ->
                onUpdateJanma(
                    rashiDev, rashiIast, term.devanagari, term.iast,
                    nakshatraPada, lagnaDev, lagnaIast, currentBirthInputs
                )
                showNakshatraSheet = false
            },
            onDismiss = { showNakshatraSheet = false }
        )
    }

    if (showRashiSheet) {
        BilingualTermSheet(
            title = "Select Janma Rashi (जन्म राशिः)",
            items = PanchangEngine.RASHIS,
            selectedDevanagari = rashiDev,
            onSelect = { term ->
                onUpdateJanma(
                    term.devanagari, term.iast, nakshatraDev, nakshatraIast,
                    nakshatraPada, lagnaDev, lagnaIast, currentBirthInputs
                )
                showRashiSheet = false
            },
            onDismiss = { showRashiSheet = false }
        )
    }

    if (showLagnaSheet) {
        BilingualTermSheet(
            title = "Select Janma Lagna (जन्म लग्नम्)",
            items = PanchangEngine.RASHIS,
            selectedDevanagari = lagnaDev,
            onSelect = { term ->
                onUpdateJanma(
                    rashiDev, rashiIast, nakshatraDev, nakshatraIast,
                    nakshatraPada, term.devanagari, term.iast, currentBirthInputs
                )
                showLagnaSheet = false
            },
            onDismiss = { showLagnaSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableGotraSheet(
    presets: List<GotraPravaraPreset>,
    currentGotraDev: String,
    onSelect: (GotraPravaraPreset) -> Unit,
    onChooseCustom: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(presets, query) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) presets
        else presets.filter { preset ->
            preset.gotraDevanagari.lowercase(Locale.ROOT).contains(q) ||
                preset.gotraIast.lowercase(Locale.ROOT).contains(q) ||
                preset.pravaraDevanagari.lowercase(Locale.ROOT).contains(q) ||
                preset.pravaraIast.lowercase(Locale.ROOT).contains(q) ||
                preset.rishis.lowercase(Locale.ROOT).contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_choose_gotra_preset),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Gotra, Pravara, or Rishi…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gotra_search_input")
            )

            OutlinedButton(
                onClick = onChooseCustom,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("gotra_custom_option")
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.gotra_custom_option_label),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { preset ->
                    val selected = preset.gotraDevanagari == currentGotraDev
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { onSelect(preset) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${preset.gotraDevanagari} · ${preset.gotraIast}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.pravaraDevanagari,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = preset.rishis,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthPlacePickerSheet(
    selectedCity: BirthPlaceCity,
    onSelectCity: (BirthPlaceCity) -> Unit,
    onGeocodeBirthPlace: suspend (String) -> BirthPlaceCity?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var isGeocoding by remember { mutableStateOf(false) }
    var geocodeError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val filtered = remember(query) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) BirthChartCalculator.offlineBirthCities
        else BirthChartCalculator.offlineBirthCities.filter { city ->
            city.name.lowercase(Locale.ROOT).contains(q) ||
                city.region.lowercase(Locale.ROOT).contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.birth_place_picker_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    geocodeError = null
                },
                placeholder = { Text("Search Indian, UK, EU, or global city…") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("birth_place_search_input")
            )

            if (query.trim().length >= 3) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isGeocoding = true
                            geocodeError = null
                            val resolved = onGeocodeBirthPlace(query.trim())
                            isGeocoding = false
                            if (resolved != null) {
                                onSelectCity(resolved)
                            } else {
                                geocodeError = "Could not locate \"$query\" offline or online. Try a nearby major city."
                            }
                        }
                    },
                    enabled = !isGeocoding,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("birth_place_geocode_button")
                ) {
                    if (isGeocoding) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Looking up coordinates…")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lookup \"${query.trim()}\" via Geocoder",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            geocodeError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { city ->
                    val selected = city.id == selectedCity.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { onSelectCity(city) }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${city.region} · ${city.timeZoneId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilingualTermSheet(
    title: String,
    items: List<BilingualTerm>,
    selectedDevanagari: String,
    onSelect: (BilingualTerm) -> Unit,
    onDismiss: () -> Unit,
    searchable: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(items, query) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (!searchable || q.isEmpty()) items
        else items.filter { term ->
            term.devanagari.lowercase(Locale.ROOT).contains(q) ||
                term.iast.lowercase(Locale.ROOT).contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (searchable) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter list…") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered) { term ->
                    val selected = term.devanagari == selectedDevanagari
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.background
                            )
                            .clickable { onSelect(term) }
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = term.devanagari,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = term.iast,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
