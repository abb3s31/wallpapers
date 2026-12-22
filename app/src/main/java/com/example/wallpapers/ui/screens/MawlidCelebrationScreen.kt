package com.example.wallpapers.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wallpapers.data.WallpaperRepository
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.model.WallpaperCategory
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val GoldLight = Color(0xFFFFE082)
private val GoldPrimary = Color(0xFFD4AF37)
private val GoldDeep = Color(0xFF9E7B1C)
private val EmeraldDeep = Color(0xFF06201B)
private val NightBg = Color(0xFF06080E)

private val MawlidQuotes = listOf(
    "نبارك لكم ذكرى ولادة أمير المؤمنين وسيد الوصيين الإمام علي بن أبي طالب عليه السلام، جعل الله أيامكم عامرة بالخير والنور والبركة.",
    "كل عام وأنتم بألف خير بمناسبة ولادة وليد الكعبة المشرفة وأبي الأئمة الأطهار، أسأل الله أن يرزقكم شفاعته وزيارته في الدنيا والآخرة.",
    "أسمى آيات التهاني والتبريكات نرفعها إلى مقام مولانا صاحب العصر والزمان وإلى جميع المحبين بهذه الولادة العطرة المباركة."
)

private data class GoldenSpark(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float
)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MawlidCelebrationScreen(
    onBack: () -> Unit,
    onOpenWallpaper: (Wallpaper) -> Unit
) {
    val context = LocalContext.current
    val imamAliWallpapers = remember {
        WallpaperRepository.byCategory(WallpaperCategory.IMAM_ALI)
    }

    val pagerState = rememberPagerState(pageCount = { imamAliWallpapers.size.coerceAtLeast(1) })
    var quoteIndex by remember { mutableIntStateOf(0) }
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        entered = true
    }

    // Auto-scroll photo gallery
    LaunchedEffect(imamAliWallpapers.size) {
        if (imamAliWallpapers.size > 1) {
            while (true) {
                delay(3800)
                val next = (pagerState.currentPage + 1) % imamAliWallpapers.size
                pagerState.animateScrollToPage(next, animationSpec = tween(750))
            }
        }
    }

    // Auto-rotate blessing text
    LaunchedEffect(Unit) {
        while (true) {
            delay(6000)
            quoteIndex = (quoteIndex + 1) % MawlidQuotes.size
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mawlid_anim")
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val sparks = remember {
        val rng = Random(13)
        List(36) {
            GoldenSpark(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                radius = 1.5f + rng.nextFloat() * 4.2f,
                speed = 0.6f + rng.nextFloat() * 1.4f,
                alpha = 0.25f + rng.nextFloat() * 0.65f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldDeep, NightBg, Color(0xFF100E08))
                )
            )
    ) {
        // Animated golden bokeh & floating sparks background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft golden ambient halo at top center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.22f),
                    radius = w * 0.72f * pulseScale
                ),
                center = Offset(w * 0.5f, h * 0.22f),
                radius = w * 0.72f * pulseScale
            )

            // Floating sparks drifting upward
            sparks.forEach { s ->
                val progress = (s.yOffset - particlePhase * s.speed) % 1f
                val yNorm = if (progress < 0f) progress + 1f else progress
                val sway = sin((particlePhase * 2 * PI + s.xFraction * 10f).toDouble()).toFloat() * 14f
                val x = s.xFraction * w + sway
                val y = yNorm * h
                val twinkle = 0.55f + 0.45f * cos((particlePhase * 4 * PI + s.yOffset * 12f).toDouble()).toFloat()
                drawCircle(
                    color = GoldLight.copy(alpha = s.alpha * twinkle),
                    radius = s.radius,
                    center = Offset(x, y)
                )
            }
        }

        // Main scrollable content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.35f), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "رجوع",
                        tint = GoldLight
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GoldPrimary.copy(alpha = 0.16f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "13 رجب الأصب",
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated rotating geometric emblem
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(haloRotation)
                ) {
                    val r = size.minDimension / 2f
                    val center = Offset(r, r)
                    drawCircle(
                        color = GoldPrimary.copy(alpha = 0.45f),
                        radius = r * 0.92f,
                        center = center,
                        style = Stroke(width = 2.5f)
                    )
                    // 8-point star vertices
                    for (i in 0 until 8) {
                        val a1 = (i * 45.0) * PI / 180.0
                        val a2 = ((i + 3) * 45.0) * PI / 180.0
                        drawLine(
                            color = GoldLight.copy(alpha = 0.55f),
                            start = Offset(
                                center.x + (r * 0.85f * cos(a1)).toFloat(),
                                center.y + (r * 0.85f * sin(a1)).toFloat()
                            ),
                            end = Offset(
                                center.x + (r * 0.85f * cos(a2)).toFloat(),
                                center.y + (r * 0.85f * sin(a2)).toFloat()
                            ),
                            strokeWidth = 2f
                        )
                    }
                }
                Text(
                    text = "علي",
                    color = GoldLight,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.scale(pulseScale)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title entrance animation
            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 2 }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "متباركين بمولد",
                        color = GoldLight.copy(alpha = 0.9f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "الإمام علي بن أبي طالب",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "عليه السلام",
                        color = GoldPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Animated photo carousel of Imam Ali (AS) wallpapers
            if (imamAliWallpapers.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 28.dp),
                    pageSpacing = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) { page ->
                    val wp = imamAliWallpapers[page]
                    val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    val scale = 1f - (kotlin.math.abs(pageOffset).coerceIn(0f, 1f) * 0.08f)
                    val alpha = 1f - (kotlin.math.abs(pageOffset).coerceIn(0f, 1f) * 0.35f)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                            .clip(RoundedCornerShape(26.dp))
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(GoldLight.copy(alpha = 0.7f), GoldDeep.copy(alpha = 0.3f))
                                ),
                                shape = RoundedCornerShape(26.dp)
                            )
                            .clickable { onOpenWallpaper(wp) }
                    ) {
                        WallpaperImage(
                            wallpaper = wp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = wp.title,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "اضغط لفتحها أو تعيينها خلفية",
                                        color = GoldLight.copy(alpha = 0.85f),
                                        fontSize = 11.sp
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Wallpaper,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(imamAliWallpapers.size) { index ->
                        val active = index == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) GoldPrimary else GoldLight.copy(alpha = 0.3f)
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Animated blessing card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(GoldPrimary.copy(alpha = 0.55f), Color.White.copy(alpha = 0.1f))
                        ),
                        RoundedCornerShape(22.dp)
                    )
                    .clickable { quoteIndex = (quoteIndex + 1) % MawlidQuotes.size }
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = MawlidQuotes[quoteIndex],
                    transitionSpec = {
                        (fadeIn(tween(500)) + slideInVertically { it / 3 }) togetherWith fadeOut(tween(350))
                    },
                    label = "quote_anim"
                ) { quote ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "« $quote »",
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "اضغط لتغيير نص التهنئة",
                            color = GoldLight.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Share greeting button
            Button(
                onClick = {
                    val shareText = buildString {
                        appendLine("✨ متباركين بمولد الإمام علي بن أبي طالب عليه السلام ✨")
                        appendLine()
                        appendLine(MawlidQuotes[quoteIndex])
                        appendLine()
                        append("كل عام وأنتم بألف خير 🌹")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "مشاركة التهنئة"))
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = Color(0xFF1A1405)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "مشاركة التهنئة مع الأحبة",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
