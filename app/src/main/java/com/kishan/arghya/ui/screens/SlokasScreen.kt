package com.kishan.arghya.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kishan.arghya.R
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.LocalAppLanguage
import com.kishan.arghya.domain.LocalAppStrings
import com.kishan.arghya.ui.components.DiyaEmptyIllustration
import com.kishan.arghya.ui.components.ManuscriptEmptyIllustration
import com.kishan.arghya.ui.components.RitualHubSection
import com.kishan.arghya.ui.viewmodel.SlokaFilter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SlokasScreen(
    slokas: List<SlokaEntity>,
    searchQuery: String,
    filter: SlokaFilter,
    scriptMode: ScriptMode,
    showBilingualSideBySide: Boolean = false,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (SlokaFilter) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenSloka: (String) -> Unit,
    onOpenPratahSandhya: () -> Unit,
    onOpenSayamSandhya: () -> Unit,
    onOpenMudraGuide: () -> Unit,
    onOpenYagnopavita: () -> Unit,
    onAddCustomSloka: (
        titleDev: String,
        titleIast: String,
        category: String,
        deity: String,
        contentDev: String,
        contentIast: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    var showAddSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Sticky Search Bar + Filter Chips Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.slokasTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = lang.fontFamily),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.textsCount(slokas.size),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = lang.fontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = { showAddSheet = true },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("slokas_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = strings.addSloka,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.addSloka,
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = lang.fontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slokas_search_input"),
                    placeholder = {
                        Text(
                            text = strings.searchSlokasHint,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = lang.fontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("slokas_search_clear")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                    )
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filter == SlokaFilter.MY_SLOKAS,
                        onClick = { onSelectFilter(SlokaFilter.MY_SLOKAS) },
                        label = { Text(strings.mySlokas) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filter == SlokaFilter.MY_SLOKAS,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("slokas_filter_my")
                    )
                    FilterChip(
                        selected = filter == SlokaFilter.ALL,
                        onClick = { onSelectFilter(SlokaFilter.ALL) },
                        label = { Text(strings.allSlokas) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = filter == SlokaFilter.ALL,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("slokas_filter_all")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            if (searchQuery.isBlank() && slokas.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RitualHubSection(
                        scriptMode = scriptMode,
                        onOpenPratahSandhya = onOpenPratahSandhya,
                        onOpenSayamSandhya = onOpenSayamSandhya,
                        onOpenYagnopavita = onOpenYagnopavita,
                        onOpenMudraGuide = onOpenMudraGuide,
                        testTagPrefix = "slokas"
                    )
                    SlokasEmptyState(
                        isFavoritesFilter = filter == SlokaFilter.MY_SLOKAS,
                        onBrowseAll = { onSelectFilter(SlokaFilter.ALL) },
                        onAddCustomSloka = { showAddSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                    )
                }
            } else if (slokas.isEmpty()) {
                SlokasEmptyState(
                    isFavoritesFilter = filter == SlokaFilter.MY_SLOKAS && searchQuery.isBlank(),
                    onBrowseAll = { onSelectFilter(SlokaFilter.ALL) },
                    onAddCustomSloka = { showAddSheet = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (searchQuery.isBlank()) {
                        item(key = "ritual_hub_section") {
                            RitualHubSection(
                                scriptMode = scriptMode,
                                onOpenPratahSandhya = onOpenPratahSandhya,
                                onOpenSayamSandhya = onOpenSayamSandhya,
                                onOpenYagnopavita = onOpenYagnopavita,
                                onOpenMudraGuide = onOpenMudraGuide,
                                testTagPrefix = "slokas"
                            )
                        }
                    }
                    items(slokas, key = { it.slug }) { sloka ->
                        SlokaLibraryCard(
                            sloka = sloka,
                            language = lang,
                            showBilingual = showBilingualSideBySide,
                            onClick = { onOpenSloka(sloka.slug) },
                            onToggleFavorite = { onToggleFavorite(sloka.slug) }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddCustomSlokaSheet(
            onDismiss = { showAddSheet = false },
            onSave = { titleDev, titleIast, category, deity, contentDev, contentIast ->
                onAddCustomSloka(titleDev, titleIast, category, deity, contentDev, contentIast)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun SlokaLibraryCard(
    sloka: SlokaEntity,
    language: IndicLanguage,
    showBilingual: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val strings = LocalAppStrings.current
    val primaryTitle = remember(sloka, language) {
        IndicScriptTransliterator.render(sloka.titleDevanagari, sloka.titleIast, language)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("sloka_card_${sloka.slug}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = primaryTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = language.fontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (showBilingual && language.scriptFamily != IndicScriptFamily.LATIN_IAST && sloka.titleIast.isNotBlank()) {
                    Text(
                        text = sloka.titleIast,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = if (sloka.isCustom) "${sloka.category} · ${strings.customBadge}" else sloka.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${sloka.deity} · ${strings.versesCount(sloka.verseCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sloka_bookmark_${sloka.slug}")
            ) {
                Icon(
                    imageVector = if (sloka.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.reader_bookmark),
                    tint = if (sloka.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCustomSlokaSheet(
    onDismiss: () -> Unit,
    onSave: (
        titleDev: String,
        titleIast: String,
        category: String,
        deity: String,
        contentDev: String,
        contentIast: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var titleDev by remember { mutableStateOf("") }
    var titleIast by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Stotram") }
    var deity by remember { mutableStateOf("") }
    var contentDev by remember { mutableStateOf("") }
    var contentIast by remember { mutableStateOf("") }

    val canSave = titleDev.trim().isNotEmpty() && contentDev.trim().isNotEmpty()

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val sheetStrings = LocalAppStrings.current
            Text(
                text = sheetStrings.addCustomSloka,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Saved offline to Room and pinned under My Slokas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            OutlinedTextField(
                value = titleDev,
                onValueChange = { titleDev = it },
                label = { Text("Title (देवनागरी or Name) *") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = customFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_sloka_title_dev_input")
            )

            OutlinedTextField(
                value = titleIast,
                onValueChange = { titleIast = it },
                label = { Text("English / IAST Title (optional)") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = customFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_sloka_title_iast_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = customFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_sloka_category_input")
                )
                OutlinedTextField(
                    value = deity,
                    onValueChange = { deity = it },
                    label = { Text("Deity") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = customFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_sloka_deity_input")
                )
            }

            OutlinedTextField(
                value = contentDev,
                onValueChange = { contentDev = it },
                label = { Text("Devanagari Text (देवनागरी पाठः) *") },
                minLines = 4,
                maxLines = 8,
                shape = MaterialTheme.shapes.medium,
                colors = customFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_sloka_content_dev_input")
            )

            OutlinedTextField(
                value = contentIast,
                onValueChange = { contentIast = it },
                label = { Text("IAST / Meaning (optional)") },
                minLines = 3,
                maxLines = 6,
                shape = MaterialTheme.shapes.medium,
                colors = customFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_sloka_content_iast_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSave(
                        titleDev.trim(),
                        titleIast.trim(),
                        category.trim(),
                        deity.trim(),
                        contentDev.trim(),
                        contentIast.trim()
                    )
                },
                enabled = canSave,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("add_sloka_save_button")
            ) {
                Text(
                    text = sheetStrings.saveToMySlokas,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun customFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline
)

@Composable
private fun SlokasEmptyState(
    isFavoritesFilter: Boolean,
    onBrowseAll: () -> Unit,
    onAddCustomSloka: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isFavoritesFilter) {
            DiyaEmptyIllustration()
        } else {
            ManuscriptEmptyIllustration()
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (isFavoritesFilter) strings.emptyFavoritesTitle else strings.noMatchingSlokas,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isFavoritesFilter) strings.emptyFavoritesSubtitle else strings.emptySlokasSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = if (isFavoritesFilter) onBrowseAll else onAddCustomSloka,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag(if (isFavoritesFilter) "slokas_empty_browse_cta" else "slokas_empty_add_cta")
        ) {
            Text(
                text = if (isFavoritesFilter) strings.browseAllSlokas else strings.addCustomSloka,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
