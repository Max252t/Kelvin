package com.topit.kelvin.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topit.kelvin.R

private val GradientTop = Color(0xFF0F172A)
private val GradientBottom = Color(0xFF1E293B)
private val DividerColor = Color.White.copy(alpha = 0.10f)
private val SectionHeaderColor = Color.White.copy(alpha = 0.50f)

/** Language codes used as preference values. */
const val LANG_EN = "en"
const val LANG_RU = "ru"

/** Notification interval options in hours. */
val INTERVAL_OPTIONS = listOf(1, 3, 6, 12)

@Composable
fun SettingsScreen(
    currentLanguage: String,
    notificationsEnabled: Boolean,
    notificationIntervalHours: Int,
    onLanguageSelected: (String) -> Unit,
    onNotificationsToggled: (Boolean) -> Unit,
    onNotificationIntervalSelected: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientTop, GradientBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()),
        ) {
            // ── Top bar ──────────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
                Text(
                    text = stringResource(R.string.settings),
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(8.dp))

            // ── Language section ─────────────────────────────────────────────────
            SectionHeader(stringResource(R.string.language_section))

            HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 24.dp))

            LanguageRow(
                label = stringResource(R.string.language_english),
                langCode = LANG_EN,
                currentLanguage = currentLanguage,
                onSelected = onLanguageSelected,
            )

            HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 24.dp))

            LanguageRow(
                label = stringResource(R.string.language_russian),
                langCode = LANG_RU,
                currentLanguage = currentLanguage,
                onSelected = onLanguageSelected,
            )

            HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 24.dp))

            Spacer(Modifier.height(24.dp))

            // ── Notifications section ────────────────────────────────────────────
            SectionHeader(stringResource(R.string.notifications_section))

            HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 24.dp))

            // Toggle row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.weather_notifications),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                )
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onNotificationsToggled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF4A90D9),
                        uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                        uncheckedTrackColor = Color.White.copy(alpha = 0.15f),
                        uncheckedBorderColor = Color.White.copy(alpha = 0.25f),
                    ),
                )
            }

            // Interval picker — visible only when notifications are on
            AnimatedVisibility(
                visible = notificationsEnabled,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column {
                    HorizontalDivider(
                        color = DividerColor,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )

                    SectionHeader(
                        stringResource(R.string.notification_interval_section),
                        modifier = Modifier.padding(top = 16.dp),
                    )

                    HorizontalDivider(
                        color = DividerColor,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )

                    val intervalLabels = mapOf(
                        1 to stringResource(R.string.interval_1h),
                        3 to stringResource(R.string.interval_3h),
                        6 to stringResource(R.string.interval_6h),
                        12 to stringResource(R.string.interval_12h),
                    )

                    INTERVAL_OPTIONS.forEachIndexed { index, hours ->
                        IntervalRow(
                            label = intervalLabels[hours] ?: "$hours h",
                            hours = hours,
                            currentHours = notificationIntervalHours,
                            onSelected = onNotificationIntervalSelected,
                        )
                        if (index < INTERVAL_OPTIONS.lastIndex) {
                            HorizontalDivider(
                                color = DividerColor,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                    }

                    HorizontalDivider(
                        color = DividerColor,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }

            if (!notificationsEnabled) {
                HorizontalDivider(
                    color = DividerColor,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }
    }
}

// ── Internal composables ──────────────────────────────────────────────────────

@Composable
private fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        color = SectionHeaderColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp,
        modifier = modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
}

@Composable
private fun LanguageRow(
    label: String,
    langCode: String,
    currentLanguage: String,
    onSelected: (String) -> Unit,
) {
    val isSelected = currentLanguage == langCode

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelected(langCode) }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f),
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        )

        if (isSelected) {
            CheckBadge()
        }
    }
}

@Composable
private fun IntervalRow(
    label: String,
    hours: Int,
    currentHours: Int,
    onSelected: (Int) -> Unit,
) {
    val isSelected = currentHours == hours

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelected(hours) }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.65f),
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        )

        if (isSelected) {
            CheckBadge()
        }
    }
}

@Composable
private fun CheckBadge() {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.15f))
            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp),
        )
    }
}
