package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.IndigoPillActive
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ShieldBlueBottom
import com.example.ui.theme.ShieldBlueTop

enum class AppTab(val labelRes: Int, val tag: String) {
    SUBJECTS(R.string.nav_subjects, "nav_tab_subjects"),
    CALCULATOR(R.string.nav_calculator, "nav_tab_calculator"),
    CONVERTERS(R.string.nav_converters, "nav_tab_converters")
}

@Composable
fun OmniTopBar(
    isLightMode: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalOmniColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.chromeBar,
        shadowElevation = if (isLightMode) 2.dp else 0.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand crest + wordmark
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OmniShieldLogo(modifier = Modifier.size(34.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = (-0.4).sp,
                        color = colors.chromeInk
                    )
                }

                // Functional Dark/Light Mode toggle matching screenshot (OFF = dark default, ON = light mode)
                ThemeTogglePill(
                    isLightMode = isLightMode,
                    onToggle = onToggleTheme
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.chromeBorder)
        }
    }
}

@Composable
fun OmniShieldLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Outer metallic shield silhouette
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            lineTo(w * 0.90f, h * 0.19f)
            lineTo(w * 0.87f, h * 0.58f)
            cubicTo(w * 0.84f, h * 0.77f, w * 0.68f, h * 0.89f, w * 0.50f, h * 0.96f)
            cubicTo(w * 0.32f, h * 0.89f, w * 0.16f, h * 0.77f, w * 0.13f, h * 0.58f)
            lineTo(w * 0.10f, h * 0.19f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(
                colors = listOf(ShieldBlueTop, ShieldBlueBottom),
                startY = 0f,
                endY = h
            )
        )

        // Subtle left-half sheen
        val innerHighlight = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.83f, h * 0.22f)
            lineTo(w * 0.80f, h * 0.57f)
            cubicTo(w * 0.78f, h * 0.72f, w * 0.65f, h * 0.83f, w * 0.50f, h * 0.89f)
            cubicTo(w * 0.35f, h * 0.83f, w * 0.22f, h * 0.72f, w * 0.20f, h * 0.57f)
            lineTo(w * 0.17f, h * 0.22f)
            close()
        }
        drawPath(
            path = innerHighlight,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0E2A6E), Color(0xFF1F63C9)),
                start = Offset(w * 0.2f, h * 0.2f),
                end = Offset(w * 0.8f, h * 0.8f)
            )
        )

        // Stylized white crest U-book mark inside shield
        val crest = Path().apply {
            moveTo(w * 0.33f, h * 0.32f)
            lineTo(w * 0.33f, h * 0.56f)
            cubicTo(w * 0.33f, h * 0.71f, w * 0.67f, h * 0.71f, w * 0.67f, h * 0.56f)
            lineTo(w * 0.67f, h * 0.32f)
        }
        drawPath(
            path = crest,
            color = Color.White,
            style = Stroke(
                width = w * 0.105f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        // Center spark dot representing OmniSolve insight
        drawCircle(
            color = Color(0xFF7DD3FC),
            radius = w * 0.075f,
            center = Offset(w * 0.50f, h * 0.39f)
        )
    }
}

@Composable
private fun ThemeTogglePill(
    isLightMode: Boolean,
    onToggle: () -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (isLightMode) Color(0xFF334155) else Color(0xFF282E50),
        label = "toggle_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (isLightMode) 44.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "toggle_thumb"
    )
    val cdText = stringResource(
        if (isLightMode) R.string.toggle_cd_to_dark else R.string.toggle_cd_to_light
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("theme_toggle_switch")
            .semantics { contentDescription = cdText }
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .border(1.dp, Color(0xFF1A1F38).copy(alpha = 0.2f), RoundedCornerShape(50))
            .clickable(role = Role.Switch, onClick = onToggle)
            .width(74.dp)
            .height(34.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // Text label positioned on the opposite side of the thumb
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isLightMode) 11.dp else 33.dp,
                    end = if (isLightMode) 31.dp else 9.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(if (isLightMode) R.string.toggle_on else R.string.toggle_off),
                color = PureWhite,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp
            )
        }

        // Sliding white circular thumb with Moon/Sun icon
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(PureWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isLightMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = null,
                tint = if (isLightMode) Color(0xFFD97706) else Color(0xFF282E50),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun OmniBottomNavBar(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalOmniColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.chromeBar,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 1.dp, color = colors.chromeBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AppTab.entries.forEach { tab ->
                    val isSelected = tab == currentTab
                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .testTag(tab.tag)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) IndigoPillActive else Color.Transparent,
                            label = "nav_pill_bg"
                        )
                        Box(
                            modifier = Modifier
                                .width(66.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(50))
                                .background(pillBg),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconTint = if (isSelected) colors.navIconActive else colors.navIconInactive
                            when (tab) {
                                AppTab.SUBJECTS -> Icon(
                                    imageVector = if (isSelected) Icons.Rounded.Layers else Icons.Outlined.Layers,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp)
                                )
                                AppTab.CALCULATOR -> PlusMinusIcon(
                                    color = iconTint,
                                    modifier = Modifier.size(24.dp)
                                )
                                AppTab.CONVERTERS -> Icon(
                                    imageVector = Icons.Rounded.Sync,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            fontFamily = PlusJakartaSans,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = if (isSelected) colors.navLabelActive else colors.navLabelInactive
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlusMinusIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.105f
        // Plus sign on the left
        drawLine(
            color = color,
            start = Offset(w * 0.10f, h * 0.50f),
            end = Offset(w * 0.44f, h * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.27f, h * 0.33f),
            end = Offset(w * 0.27f, h * 0.67f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Minus sign on the right
        drawLine(
            color = color,
            start = Offset(w * 0.58f, h * 0.50f),
            end = Offset(w * 0.90f, h * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
