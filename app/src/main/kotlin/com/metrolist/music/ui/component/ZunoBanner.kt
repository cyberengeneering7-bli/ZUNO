package com.metrolist.music.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.metrolist.music.ui.component.shimmer.ShimmerHost
import kotlinx.coroutines.delay
import com.metrolist.music.R

/**
 * ZUNO home banner (data panel se aata hai).
 *
 * actionType : playlist | song | link | none
 * actionValue: playlist ID / song ID / URL
 */
data class ZunoBanner(
    val id: String,
    val title: String,
    val subtitle: String,
    val actionType: String,
    val actionValue: String,
    val imageUrl: String? = null,
    val colorStart: Color = Color(0xFFFF7A45),
    val colorEnd: Color = Color(0xFFEB4060),
)

private data class ZunoMoodTheme(
    val pill: String,
    val glow: Color,
    val secondaryGlow: Color,
    val aura: Color,
)

private fun zunoMoodTheme(title: String?): ZunoMoodTheme = when (title?.lowercase()) {
    "relax" -> ZunoMoodTheme("RELAX • CHILL WAVE", Color(0x9956BDF8), Color(0x5542A5A5), Color(0x3838BDF8))
    "feel good" -> ZunoMoodTheme("FEEL GOOD • SUNLIT", Color(0x99FBBF24), Color(0x55F43F5E), Color(0x38FBBF24))
    "energize" -> ZunoMoodTheme("ENERGIZE • HIGH BPM", Color(0xB8F43F5E), Color(0x55F97316), Color(0x3DF43F5E))
    "commute" -> ZunoMoodTheme("COMMUTE • SMOOTH DRIVE", Color(0x996366F1), Color(0x554338CA), Color(0x386366F1))
    "party" -> ZunoMoodTheme("PARTY • CLUB ANTHEMS", Color(0xB8EC4899), Color(0x665D20E8), Color(0x3DEC4899))
    "workout" -> ZunoMoodTheme("WORKOUT • BEAST MODE", Color(0xB8EF4444), Color(0x553F3F46), Color(0x3DEF4444))
    "sad" -> ZunoMoodTheme("SAD • LATE NIGHT ACOUSTIC", Color(0x9994A3B8), Color(0x5543346E), Color(0x3894A3B8))
    else -> ZunoMoodTheme("ROMANCE • FEATURED", Color(0xB8F000A8), Color(0x665D20E8), Color(0x3DC084FC))
}

/** Ek baar mein sabse zyada itne banner (pinned pehle). */
private const val MAX_BANNERS = 20

/**
 * Bada card beech mein, aur dono taraf patli patti. Slide karne par patti khidki ke palle ki tarah
 * khulti aur band hoti hai (Material 3 carousel). Card pe patla glass jaisa border.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZunoBannerCarousel(
    banners: List<ZunoBanner>,
    onBannerClick: (ZunoBanner) -> Unit,
    moodTitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val items = remember(banners) { banners.take(MAX_BANNERS) }
    if (items.isEmpty()) return

    // list badalne par (cache -> internet) card ginti sahi rahe
    val count by rememberUpdatedState(items.size)
    val state = rememberCarouselState { count }
    val shape = RoundedCornerShape(32.dp)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(304.dp)
                .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        HorizontalMultiBrowseCarousel(
            state = state,
            preferredItemWidth = 320.dp,
            itemSpacing = 8.dp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(304.dp),
        ) { i ->
            val banner = items[i]
            ZunoBannerCard(
                banner = banner,
                moodTheme = zunoMoodTheme(moodTitle),
                onClick = { onBannerClick(banner) },
                modifier = Modifier.maskClip(shape),
            )
        }
    }
}

@Composable
private fun ZunoBannerCard(
    banner: ZunoBanner,
    moodTheme: ZunoMoodTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(32.dp)
    val imageUrl = banner.imageUrl?.takeIf { it.isNotBlank() }
    val imageRequest =
        remember(imageUrl) {
            ImageRequest
                .Builder(context)
                .data(imageUrl)
        .crossfade(false)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    val imagePainter =
        rememberAsyncImagePainter(
            model = imageRequest,
            contentScale = ContentScale.Crop,
        )
    val imageState by imagePainter.state.collectAsState()
    val hasLoadedImage = imageUrl != null && imageState is AsyncImagePainter.State.Success

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .clip(shape)
                .background(Brush.linearGradient(listOf(banner.colorStart, banner.colorEnd)))
                .clickable(onClick = onClick),
    ) {
        if (hasLoadedImage) {
            Image(
                painter = imagePainter,
                contentDescription = banner.title,
                contentScale = ContentScale.Crop,
                // Some YouTube hqdefault thumbnails contain their own black
                // letterbox bars. A small inner zoom removes those bars while
                // the parent clip keeps the image inside the rounded card.
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.45f
                            scaleY = 1.45f
                },
            )
        }

        // jj.html-inspired vibrant liquid glow: the real banner image remains underneath.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    moodTheme.glow,
                                    moodTheme.secondaryGlow,
                                    moodTheme.aura.copy(alpha = 0.18f),
                                    Color.Transparent,
                                ),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(moodTheme.aura, Color.Transparent),
                            radius = 560f,
                        ),
                    ),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.55f to Color.Transparent,
                                    1f to Color(0xD9000000),
                                ),
                        ),
                    ),
        )

        Row(
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = moodTheme.pill,
                color = Color(0xFF111116),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(1.dp, Color.White.copy(alpha = 0.95f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
            )

            Row(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.20f))
                        .border(1.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(50)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(3) { index ->
                    Box(
                        modifier =
                            Modifier
                                .padding(horizontal = 1.5.dp)
                                .width(2.dp)
                                .height((7 + index * 4).dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White),
                    )
                }
            }
        }

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
            Text(
                text = banner.title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (banner.subtitle.isNotBlank()) {
                Text(
                    text = banner.subtitle,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.92f))
                    .border(1.dp, Color.White, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.play),
                contentDescription = "Play ${banner.title}",
                tint = Color(0xFF111116),
                modifier = Modifier.size(22.dp),
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        brush =
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.40f),
                                    Color.White.copy(alpha = 0.12f),
                                    Color.White.copy(alpha = 0.28f),
                                ),
                            ),
                        shape = shape,
                    ),
        )
    }
}
