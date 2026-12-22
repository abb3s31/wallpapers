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
import androidx.compose.foundation.ExperimentalFoundationApi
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
import com.example.wallpapers.data.MawlidAudioStore
import com.example.wallpapers.data.WallpaperRepository
import com.example.wallpapers.model.Wallpaper
import com.example.wallpapers.model.WallpaperCategory
import com.example.wallpapers.service.MawlidAudioService
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val GoldLight = Color(0xFFFFE599)
private val GoldPrimary = Color(0xFFD4AF37)
private val GoldDeep = Color(0xFF9E7B1C)
private val EmeraldDeep = Color(0xFF06241E)
private val NightBg = Color(0xFF05070D)

private val MawlidQuotes = listOf(
    "نورٌ أضاءَ بهِ الوجودُ بأسرهِ\nيومُ الولادةِ في رحابِ الكعبةِ\n\nمتباركين بذكرى مولد أمير المؤمنين الإمام علي بن أبي طالب عليه السلام، جعل الله أيامكم عامرة بالخير والسكينة والبركة.",
    "يا وليدَ الكعبةِ يا أبا الحسنِ\nأسمى التهاني والتبريكات نرفعها بهذه المناسبة العطرة الطاهرة، نسأل الله أن يرزقنا وإياكم الثبات على نهجه ونيل شفاعته وزيارته.",
    "عليٌّ إمامُ المتقينَ وسيدُ الأوصياء\nوُلدَ في أطهرِ بيتٍ فكان للعلمِ باباً وللعدلِ ميزاناً وللقلوبِ نوراً.\nكل عام وأنتم بألف خير 🌹",
    "في الثالث عشر من رجب الأصب\nتتجدّد الفرحة في قلوب المحبين بذكرى ولادة أسد الله الغالب علي بن أبي طالب عليه السلام. أعادها الله عليكم باليمن والمسرّات."
)

private data class GoldenSpark(
    val xFraction: Float,
    val yOffset: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float
)

@OptIn(ExperimentalFoundationApi::class)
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

    // Auto-start the saved/cached Qasida via Foreground Service (notification bar)
    LaunchedEffect(Unit) {
        entered = true
        if (MawlidAudioStore(context).load() != null && !MawlidAudioService.isPlaying.value) {
            runCatching { MawlidAudioService.start(context) }
        }
    }

    // Synchronized photo carousel & blessing text every 3.5 seconds
    LaunchedEffect(imamAliWallpapers.size) {
        while (true) {
            delay(3500)
            quoteIndex = (quoteIndex + 1) % MawlidQuotes.size
            if (imamAliWallpapers.size > 1) {
                val next = (pagerState.currentPage + 1) % imamAliWallpapers.size
                pagerState.animateScrollToPage(next, animationSpec = tween(650))
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mawlid_anim")
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 13000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val waveExpand by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_expand"
    )

    val sparks = remember {
        val rng = Random(13)
        List(44) {
            GoldenSpark(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                radius = 1.5f + rng.nextFloat() * 4.5f,
                speed = 0.55f + rng.nextFloat() * 1.35f,
                alpha = 0.25f + rng.nextFloat() * 0.65f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EmeraldDeep, NightBg, Color(0xFF140F06))
                )
            )
    ) {
        // Sacred ambient light rays, expanding golden halo rings, and twinkling sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.21f)

            // Volumetric soft golden light aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = 0.26f),
                        GoldDeep.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = w * 0.85f * pulseScale
                ),
                center = center,
                radius = w * 0.85f * pulseScale
            )

            // Subtle upward diagonal divine light beams
            for (i in -2..2) {
                val angle = (i * 18.0 + sin(particlePhase * 2 * PI) * 3.0) * PI / 180.0
                val endX = center.x + (h * 0.65f * sin(angle)).toFloat()
                val endY = center.y + (h * 0.65f * cos(angle)).toFloat()
                drawLine(
                    color = GoldLight.copy(alpha = 0.055f),
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 34f
                )
            }

            // Concentric expanding golden halo ripples
            val wave1Alpha = (1f - waveExpand) * 0.35f
            drawCircle(
                color = GoldLight.copy(alpha = wave1Alpha),
                radius = 70f + waveExpand * (w * 0.52f),
                center = center,
                style = Stroke(width = 2.5f)
            )
            val wave2 = (waveExpand + 0.5f) % 1f
            drawCircle(
                color = GoldPrimary.copy(alpha = (1f - wave2) * 0.28f),
                radius = 70f + wave2 * (w * 0.52f),
                center = center,
                style = Stroke(width = 2f)
            )

            // Floating golden bokeh & twinkling stars
            sparks.forEach { s ->
                val progress = (s.yOffset - particlePhase * s.speed) % 1f
                val yNorm = if (progress < 0f) progress + 1f else progress
                val sway = sin((particlePhase * 2 * PI + s.xFraction * 10f).toDouble()).toFloat() * 14f
                val x = s.xFraction * w + sway
                val y = yNorm * h
                val twinkle = 0.5f + 0.5f * cos((particlePhase * 4 * PI + s.yOffset * 12f).toDouble()).toFloat()
                drawCircle(
                    color = GoldLight.copy(alpha = s.alpha * twinkle),
                    radius = s.radius,
                    center = Offset(x, y)
                )
            }
        }

        // Pure serene celebration content (NO audio buttons here — they live in Settings!)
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
                        .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(50))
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
                            text = "13 رجب الأصب • وليد الكعبة",
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rotating Islamic geometric 8-point star emblem
            Box(
                modifier = Modifier.size(104.dp),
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
                        color = GoldPrimary.copy(alpha = 0.55f),
                        radius = r * 0.94f,
                        center = center,
                        style = Stroke(width = 2.5f)
                    )
                    for (i in 0 until 8) {
                        val a1 = (i * 45.0) * PI / 180.0
                        val a2 = ((i + 3) * 45.0) * PI / 180.0
                        drawLine(
                            color = GoldLight.copy(alpha = 0.65f),
                            start = Offset(
                                center.x + (r * 0.86f * cos(a1)).toFloat(),
                                center.y + (r * 0.86f * sin(a1)).toFloat()
                            ),
                            end = Offset(
                                center.x + (r * 0.86f * cos(a2)).toFloat(),
                                center.y + (r * 0.86f * sin(a2)).toFloat()
                            ),
                            strokeWidth = 2.2f
                        )
                    }
                }
                Text(
                    text = "علي",
                    color = GoldLight,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.scale(pulseScale)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Staggered Title entrance
            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(750)) + slideInVertically(tween(750)) { it / 2 }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "✦ أَسْـمَـى آيَـاتِ الـتَّـهَـانِـي وَالـتَّـبْـرِيـكَـاتِ ✦",
                        color = GoldLight.copy(alpha = 0.92f),
                        fontSize = 13.5.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    Text(
                        text = "﴿ مَـولِـدُ الإمَـامِ عَـلِـيِّ بْـنِ أَبِـي طَـالِـبٍ ﴾",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "۞ عَـلَـيْـهِ الـسَّـلَامُ ۞",
                        color = GoldPrimary,
                        fontSize = 16.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Animated Imam Ali (AS) photo carousel
            if (imamAliWallpapers.isNotEmpty()) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 26.dp),
                    pageSpacing = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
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
                                width = 1.6.dp,
                                brush = Brush.linearGradient(
                                    listOf(GoldLight.copy(alpha = 0.78f), GoldDeep.copy(alpha = 0.35f))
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(imamAliWallpapers.size) { index ->
                        val active = index == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) GoldPrimary else GoldLight.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Animated poetic blessing card with golden shimmer border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.065f))
                    .border(
                        1.4.dp,
                        Brush.sweepGradient(
                            colors = listOf(
                                GoldLight.copy(alpha = 0.8f),
                                GoldPrimary.copy(alpha = 0.2f),
                                GoldLight.copy(alpha = 0.65f),
                                GoldPrimary.copy(alpha = 0.25f)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .clickable { quoteIndex = (quoteIndex + 1) % MawlidQuotes.size }
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = MawlidQuotes[quoteIndex],
                    transitionSpec = {
                        (fadeIn(tween(550)) + slideInVertically { it / 3 }) togetherWith fadeOut(tween(350))
                    },
                    label = "quote_anim"
                ) { quote ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "﴿ $quote ﴾",
                            color = Color.White.copy(alpha = 0.96f),
                            fontSize = 16.sp,
                            lineHeight = 28.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "اضغط لتبديل التهنئة المباركة",
                            color = GoldLight.copy(alpha = 0.68f),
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

            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}
