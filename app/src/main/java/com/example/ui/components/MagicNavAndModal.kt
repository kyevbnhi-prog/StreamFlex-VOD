package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.localization.LocalAppStrings
import com.example.ui.Routes
import com.example.ui.theme.LuminaElectricBlue
import com.example.ui.theme.LuminaGold
import com.example.ui.theme.LuminaNeonCyan
import com.example.ui.theme.LuminaNeonDarkBg
import com.example.ui.theme.LuminaNeonPink
import com.example.ui.theme.LuminaNeonPurple
import com.example.ui.theme.LuminaTextPrimary
import com.example.ui.theme.LuminaTextSecondary
import com.example.ui.util.luminaFocusable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MagicCategory(
    val route: String,
    val primaryGlow: Color,
    val secondaryGlow: Color
) {
    MUSIC("magic_music", LuminaNeonCyan, LuminaElectricBlue),
    TRIVIA("magic_trivia", LuminaNeonPurple, LuminaNeonPink),
    XO("magic_xo", LuminaNeonPink, LuminaNeonCyan),
    CINEMA("magic_cinema", LuminaElectricBlue, LuminaNeonPurple),
    PUZZLE("magic_puzzle", Color(0xFF22D39B), LuminaNeonCyan),
    PAINT("magic_paint", LuminaGold, LuminaNeonPink);

    fun title(strings: AppStrings): String = when (this) {
        MUSIC -> strings.catMusicTitle
        TRIVIA -> strings.catTriviaTitle
        XO -> strings.catXoTitle
        CINEMA -> strings.catCinemaTitle
        PUZZLE -> strings.catPuzzleTitle
        PAINT -> strings.catPaintTitle
    }

    fun subtitle(strings: AppStrings): String = when (this) {
        MUSIC -> strings.catMusicDesc
        TRIVIA -> strings.catTriviaDesc
        XO -> strings.catXoDesc
        CINEMA -> strings.catCinemaDesc
        PUZZLE -> strings.catPuzzleDesc
        PAINT -> strings.catPaintDesc
    }
}

private data class FloatingNavTab(
    val route: String,
    val label: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val leftTabs = listOf(
    FloatingNavTab(Routes.HOME, { it.navHome }, Icons.Filled.Home, Icons.Outlined.Home),
    FloatingNavTab(Routes.SEARCH, { it.navSearch }, Icons.Filled.Search, Icons.Outlined.Search)
)

private val rightTabs = listOf(
    FloatingNavTab(Routes.LIVE_TV, { it.navLiveTv }, Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    FloatingNavTab(Routes.PROFILE, { it.navProfile }, Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun FloatingNeonBottomBar(
    currentRoute: String?,
    isMagicModalOpen: Boolean,
    onSelectRoute: (String) -> Unit,
    onMagicOrbClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Glassmorphic Floating Pill Bar
        Surface(
            color = LuminaNeonDarkBg.copy(alpha = 0.88f),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        LuminaNeonPurple.copy(alpha = 0.45f),
                        LuminaNeonCyan.copy(alpha = 0.55f),
                        LuminaNeonPink.copy(alpha = 0.45f)
                    )
                )
            ),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = LuminaNeonPurple,
                    spotColor = LuminaNeonCyan
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                leftTabs.forEach { tab ->
                    FloatingBarItem(
                        tab = tab,
                        selected = currentRoute == tab.route && !isMagicModalOpen,
                        label = tab.label(strings),
                        onClick = { onSelectRoute(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Spacer reserved for the large central floating Magic Orb
                Spacer(modifier = Modifier.width(82.dp))

                rightTabs.forEach { tab ->
                    FloatingBarItem(
                        tab = tab,
                        selected = currentRoute == tab.route && !isMagicModalOpen,
                        label = tab.label(strings),
                        onClick = { onSelectRoute(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Central Protruding Animated Neon Magic Orb
        MagicNeonOrb(
            isActive = isMagicModalOpen,
            label = strings.navMagic,
            onClick = onMagicOrbClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-14).dp)
                .testTag("nav_magic_orb")
        )
    }
}

@Composable
private fun FloatingBarItem(
    tab: FloatingNavTab,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 500f),
        label = "nav_item_scale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 6.dp)
            .testTag("nav_${tab.route}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (selected) {
                        Brush.horizontalGradient(
                            listOf(
                                LuminaNeonPurple.copy(alpha = 0.30f),
                                LuminaNeonCyan.copy(alpha = 0.22f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                )
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = label,
                tint = if (selected) LuminaNeonCyan else LuminaTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) LuminaTextPrimary else LuminaTextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MagicNeonOrb(
    isActive: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    orbSize: Dp = 68.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "magic_orb_anim")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    val floatOffsetY by infiniteTransition.animateFloat(
        initialValue = 2f,
        targetValue = -4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_float"
    )

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_orbit"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else if (isActive) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "orb_press"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                translationY = floatOffsetY
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(orbSize + 18.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClickLabel = label,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val sphereRadius = (orbSize.toPx() / 2f) * pulseScale

                // Ambient neon glow bloom underneath the orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LuminaNeonPurple.copy(alpha = 0.52f),
                            LuminaNeonCyan.copy(alpha = 0.30f),
                            LuminaNeonPink.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(center.x, center.y + 8f),
                        radius = sphereRadius * 1.55f
                    ),
                    radius = sphereRadius * 1.55f,
                    center = Offset(center.x, center.y + 8f)
                )

                // Outer energy aura ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            LuminaNeonPurple,
                            LuminaElectricBlue,
                            LuminaNeonCyan,
                            LuminaNeonPink,
                            LuminaNeonPurple
                        ),
                        center = center
                    ),
                    radius = sphereRadius + 3.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                    alpha = if (isActive) 0.95f else 0.72f
                )

                // 3D Glowing Neon Sphere Core (offset light source for 3D depth)
                val lightFocus = Offset(
                    x = center.x - sphereRadius * 0.28f,
                    y = center.y - sphereRadius * 0.28f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f),
                            LuminaNeonCyan,
                            LuminaElectricBlue,
                            LuminaNeonPurple,
                            LuminaNeonPink.copy(alpha = 0.95f)
                        ),
                        center = lightFocus,
                        radius = sphereRadius * 1.35f
                    ),
                    radius = sphereRadius,
                    center = center
                )

                // Internal plasma swirl arcs
                val rad1 = orbitAngle * (PI.toFloat() / 180f)
                val arcCenter = Offset(
                    center.x + cos(rad1) * sphereRadius * 0.12f,
                    center.y + sin(rad1) * sphereRadius * 0.12f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LuminaNeonPink.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        center = arcCenter,
                        radius = sphereRadius * 0.72f
                    ),
                    radius = sphereRadius * 0.72f,
                    center = arcCenter
                )

                // Specular glass crescent highlight (top-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.75f),
                            Color.Transparent
                        ),
                        center = Offset(
                            center.x - sphereRadius * 0.34f,
                            center.y - sphereRadius * 0.36f
                        ),
                        radius = sphereRadius * 0.42f
                    ),
                    radius = sphereRadius * 0.34f,
                    center = Offset(
                        center.x - sphereRadius * 0.34f,
                        center.y - sphereRadius * 0.36f
                    )
                )

                // Animated orbiting neon particles around the sphere
                val particleColors = listOf(
                    LuminaNeonCyan,
                    LuminaNeonPink,
                    Color.White,
                    LuminaNeonPurple,
                    LuminaElectricBlue
                )
                particleColors.forEachIndexed { index, pColor ->
                    val angleRad = ((orbitAngle + index * 72f) % 360f) * (PI.toFloat() / 180f)
                    val orbitDist = sphereRadius * (1.16f + (index % 2) * 0.12f)
                    val px = center.x + cos(angleRad) * orbitDist
                    val py = center.y + sin(angleRad) * orbitDist * 0.85f
                    val pRadius = if (index % 2 == 0) 3.2.dp.toPx() else 2.2.dp.toPx()

                    drawCircle(
                        color = pColor.copy(alpha = 0.4f),
                        radius = pRadius * 2f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = pColor,
                        radius = pRadius,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

@Composable
fun MagicHubModal(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSelectCategory: (MagicCategory) -> Unit
) {
    val strings = LocalAppStrings.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LuminaNeonDarkBg.copy(alpha = 0.82f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .testTag("magic_hub_modal"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f)
                ) + fadeIn(tween(220)),
                exit = scaleOut(targetScale = 0.92f, animationSpec = tween(160)) + fadeOut(tween(150))
            ) {
                Surface(
                    color = Color(0xFF101223).copy(alpha = 0.95f),
                    shape = RoundedCornerShape(30.dp),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                LuminaNeonPurple.copy(alpha = 0.75f),
                                LuminaNeonCyan.copy(alpha = 0.65f),
                                LuminaNeonPink.copy(alpha = 0.70f)
                            )
                        )
                    ),
                    shadowElevation = 28.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Box {
                        // Subtle ambient background glow inside the glass modal
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        LuminaNeonPurple.copy(alpha = 0.16f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.15f, size.height * 0.1f),
                                    radius = size.width * 0.6f
                                ),
                                radius = size.width * 0.6f,
                                center = Offset(size.width * 0.15f, size.height * 0.1f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        LuminaNeonCyan.copy(alpha = 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.88f, size.height * 0.88f),
                                    radius = size.width * 0.55f
                                ),
                                radius = size.width * 0.55f,
                                center = Offset(size.width * 0.88f, size.height * 0.88f)
                            )
                        }

                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Top header with Close button at top-end
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    MagicMiniOrbIcon(size = 36.dp)
                                    Column {
                                        Text(
                                            text = strings.magicHubTitle,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = LuminaTextPrimary
                                        )
                                        Text(
                                            text = strings.magicHubSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LuminaNeonCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    color = Color.White.copy(alpha = 0.08f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .luminaFocusable(shape = CircleShape)
                                ) {
                                    IconButton(
                                        onClick = onDismiss,
                                        modifier = Modifier.testTag("magic_modal_close_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = strings.closeModal,
                                            tint = LuminaTextPrimary
                                        )
                                    }
                                }
                            }

                            // 2-Column Grid of 6 Interactive Entertainment Categories
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(MagicCategory.entries, key = { it.name }) { category ->
                                    MagicCategoryCard(
                                        category = category,
                                        title = category.title(strings),
                                        subtitle = category.subtitle(strings),
                                        onClick = { onSelectCategory(category) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MagicMiniOrbIcon(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension / 2f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, LuminaNeonCyan, LuminaNeonPurple, LuminaNeonPink),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.3f
            ),
            radius = r,
            center = c
        )
    }
}

@Composable
private fun MagicCategoryCard(
    category: MagicCategory,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            hovered -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "magic_card_scale"
    )

    Surface(
        color = Color(0xFF171A30).copy(alpha = 0.78f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    category.primaryGlow.copy(alpha = if (hovered || pressed) 0.95f else 0.55f),
                    category.secondaryGlow.copy(alpha = if (hovered || pressed) 0.95f else 0.45f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .luminaFocusable(shape = RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = category.primaryGlow),
                onClick = onClick
            )
            .testTag("magic_category_${category.name.lowercase()}")
    ) {
        Box {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            category.primaryGlow.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.18f),
                        radius = size.maxDimension * 0.65f
                    ),
                    radius = size.maxDimension * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.18f)
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MagicCategory3DIcon(
                    category = category,
                    modifier = Modifier.size(48.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuminaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminaTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Custom Canvas-drawn 3D glossy neon icons for each of the 6 Magic Hub categories.
 */
@Composable
fun MagicCategory3DIcon(
    category: MagicCategory,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.06f

        // 3D Rounded Glass Cube Base with bottom shadow & top specular rim
        drawRoundRect(
            color = category.primaryGlow.copy(alpha = 0.35f),
            topLeft = Offset(pad, pad + 3.dp.toPx()),
            size = Size(w - pad * 2, h - pad * 2),
            cornerRadius = CornerRadius(w * 0.3f, w * 0.3f)
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(category.primaryGlow, category.secondaryGlow),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2, h - pad * 2),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
        )
        // Top-left 3D glossy sheen
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
                center = Offset(w * 0.28f, h * 0.26f),
                radius = w * 0.45f
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.28f, h * 0.26f)
        )

        // Category-specific crisp foreground symbol
        when (category) {
            MagicCategory.MUSIC -> {
                val noteStroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawLine(Color.White, Offset(w * 0.42f, h * 0.64f), Offset(w * 0.42f, h * 0.30f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.66f, h * 0.58f), Offset(w * 0.66f, h * 0.26f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.42f, h * 0.30f), Offset(w * 0.66f, h * 0.26f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.36f, h * 0.67f))
                drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.60f, h * 0.61f))
                val _unused = noteStroke
            }
            MagicCategory.TRIVIA -> {
                // Glowing Question / Sparkle emblem
                val qPath = Path().apply {
                    moveTo(w * 0.39f, h * 0.38f)
                    cubicTo(w * 0.39f, h * 0.25f, w * 0.62f, h * 0.25f, w * 0.62f, h * 0.39f)
                    cubicTo(w * 0.62f, h * 0.49f, w * 0.50f, h * 0.50f, w * 0.50f, h * 0.59f)
                }
                drawPath(
                    path = qPath,
                    color = Color.White,
                    style = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
                )
                drawCircle(Color.White, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.72f))
            }
            MagicCategory.XO -> {
                // X on left, O on right
                val sw = w * 0.085f
                drawLine(Color.White, Offset(w * 0.26f, h * 0.34f), Offset(w * 0.44f, h * 0.54f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.44f, h * 0.34f), Offset(w * 0.26f, h * 0.54f), strokeWidth = sw, cap = StrokeCap.Round)
                drawCircle(
                    color = Color.White,
                    radius = w * 0.11f,
                    center = Offset(w * 0.64f, h * 0.56f),
                    style = Stroke(width = sw)
                )
            }
            MagicCategory.CINEMA -> {
                // 3D Play Prism inside cinema frame
                val playPath = Path().apply {
                    moveTo(w * 0.38f, h * 0.30f)
                    lineTo(w * 0.72f, h * 0.50f)
                    lineTo(w * 0.38f, h * 0.70f)
                    close()
                }
                drawPath(playPath, color = Color.White)
            }
            MagicCategory.PUZZLE -> {
                // 2x2 interlocking puzzle tiles
                val tileSize = w * 0.20f
                drawRoundRect(Color.White, Offset(w * 0.27f, h * 0.27f), Size(tileSize, tileSize), CornerRadius(w * 0.06f))
                drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(w * 0.53f, h * 0.27f), Size(tileSize, tileSize), CornerRadius(w * 0.06f))
                drawRoundRect(Color.White.copy(alpha = 0.7f), Offset(w * 0.27f, h * 0.53f), Size(tileSize, tileSize), CornerRadius(w * 0.06f))
                drawRoundRect(Color.White, Offset(w * 0.53f, h * 0.53f), Size(tileSize, tileSize), CornerRadius(w * 0.06f))
            }
            MagicCategory.PAINT -> {
                // Diagonal glowing brush stroke + palette dot
                val strokePath = Path().apply {
                    moveTo(w * 0.28f, h * 0.68f)
                    cubicTo(w * 0.38f, h * 0.38f, w * 0.58f, h * 0.62f, w * 0.72f, h * 0.30f)
                }
                drawPath(
                    path = strokePath,
                    color = Color.White,
                    style = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
                )
                drawCircle(Color.White, radius = w * 0.06f, center = Offset(w * 0.34f, h * 0.34f))
            }
        }
    }
}
