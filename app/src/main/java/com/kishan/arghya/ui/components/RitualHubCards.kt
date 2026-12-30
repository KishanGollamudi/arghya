package com.kishan.arghya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FrontHand
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.domain.LocalAppLanguage
import com.kishan.arghya.domain.LocalAppStrings

/**
 * Unified 2x2 hub surfacing Pratah Sandhya (Morning), Sayam Sandhya (Evening),
 * Yagnopavita Dharana (12-step), and Gayatri Mudras (24 Purva + 8 Uttara)
 * together with zero hidden states on both Today and Slokas screens.
 */
@Composable
fun RitualHubSection(
    scriptMode: ScriptMode,
    isEveningHighlighted: Boolean = false,
    isUpakarmaDay: Boolean = false,
    onOpenPratahSandhya: () -> Unit,
    onOpenSayamSandhya: () -> Unit,
    onOpenYagnopavita: () -> Unit,
    onOpenMudraGuide: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "hub"
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_rituals_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = strings.dailyRituals,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = lang.fontFamily),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = strings.offlineBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = lang.fontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        // Row 1: Pratah Sandhya (Morning) & Sayam Sandhya (Evening)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RitualHubTile(
                icon = Icons.Outlined.WbTwilight,
                badge = if (!isEveningHighlighted) strings.morningActive else strings.morning,
                title = strings.pratahSandhya,
                subtitle = strings.pratahSubtitle,
                emphasized = !isEveningHighlighted,
                onClick = onOpenPratahSandhya,
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_pratah_card")
            )
            RitualHubTile(
                icon = Icons.Outlined.NightsStay,
                badge = if (isEveningHighlighted) strings.eveningActive else strings.evening,
                title = strings.sayamSandhya,
                subtitle = strings.sayamSubtitle,
                emphasized = isEveningHighlighted,
                onClick = onOpenSayamSandhya,
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_sayam_card")
            )
        }

        // Row 2: Yagnopavita Dharana & Gayatri Mudras
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RitualHubTile(
                icon = Icons.Outlined.AutoAwesome,
                badge = if (isUpakarmaDay) strings.upakarmaDayBadge else strings.twelveStepVidhiBadge,
                title = strings.yagnopavitaDharana,
                subtitle = strings.yagnoSubtitle,
                emphasized = isUpakarmaDay,
                onClick = onOpenYagnopavita,
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_yagnopavita_card")
            )
            RitualHubTile(
                icon = Icons.Outlined.FrontHand,
                badge = strings.plates36Badge,
                title = strings.gayatriMudras,
                subtitle = strings.mudraSubtitle,
                emphasized = false,
                onClick = onOpenMudraGuide,
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_mudra_card")
            )
        }
    }
}

@Composable
private fun RitualHubTile(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    emphasized: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (emphasized) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = if (emphasized) 1.25.dp else 1.dp,
            color = if (emphasized) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 112.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (emphasized) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (emphasized) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = lang.fontFamily),
                        fontWeight = FontWeight.Medium,
                        color = if (emphasized) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.size(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = lang.fontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (emphasized) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = lang.fontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
