package com.example.evently.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape


data class OnboardingItem(
    val imageResLight: Int,
    val imageResDark: Int,
    val title: String,
    val description: String
)

/** The 3 content pages, texts copied from the Figma file. */
val onboardingItems = listOf(
    OnboardingItem(
        imageResLight = R.drawable.img_onb_2_light,
        imageResDark = R.drawable.img_onb_2_dark,
        title = "Find Events That Inspire You",
        description = "Dive into a world of events crafted to fit your unique interests. " +
            "Whether you're into live music, art workshops, professional networking, or simply " +
            "discovering new experiences, we have something for everyone. Our curated " +
            "recommendations will help you explore, connect, and make the most of every " +
            "opportunity around you."
    ),
    OnboardingItem(
        imageResLight = R.drawable.img_onb_3_light,
        imageResDark = R.drawable.img_onb_3_dark,
        title = "Effortless Event Planning",
        description = "Take the hassle out of organizing events with our all-in-one planning " +
            "tools. From setting up invites and managing RSVPs to scheduling reminders and " +
            "coordinating details, we've got you covered. Plan with ease and focus on what " +
            "matters - creating an unforgettable experience for you and your guests."
    ),
    OnboardingItem(
        imageResLight = R.drawable.img_onb_4_light,
        imageResDark = R.drawable.img_onb_4_dark,
        title = "Connect with Friends & Share Moments",
        description = "Make every event memorable by sharing the experience with others. " +
            "Our platform lets you invite friends, keep everyone in the loop, and celebrate " +
            "moments together. Capture and share the excitement with your network, so you can " +
            "relive the highlights and cherish the memories."
    )
)

/**
 * ONE HorizontalPager for the whole onboarding:
 * page 0 = Personalize (language + theme), pages 1..3 = OnboardingPage(item).
 */
@Composable
fun OnboardingScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onFinish: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 1 + onboardingItems.size })
    val scope = rememberCoroutineScope()
    val lastPage = onboardingItems.size
    val current = pagerState.currentPage

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 0) {
                PersonalizePage(
                    darkTheme = darkTheme,
                    onThemeChange = onThemeChange,
                    onLetsStart = { scope.launch { pagerState.animateScrollToPage(1) } }
                )
            } else {
                OnboardingPage(
                    item = onboardingItems[page - 1],
                    darkTheme = darkTheme
                )
            }
        }

        if (current in 1 until lastPage) {
            Text(
                text = "Skip",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 24.dp)
                    .clickable { onFinish() }
            )
        }

        if (current >= 1) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..lastPage) {
                        Box(
                            modifier = Modifier
                                .size(if (i == current) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == current) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                AppButton(
                    text = if (current == lastPage) "Get Started" else "Next",
                    onClick = {
                        if (current == lastPage) onFinish()
                        else scope.launch { pagerState.animateScrollToPage(current + 1) }
                    }
                )
            }
        }
    }
}

/** One data-driven content page. Task #3 reuses this for the last two pages. */
@Composable
fun OnboardingPage(
    item: OnboardingItem,
    darkTheme: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(72.dp))
        Image(
            painter = painterResource(if (darkTheme) item.imageResDark else item.imageResLight),
            contentDescription = item.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = item.title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = item.description,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        // Space kept for task #3's dots + Next/Get Started button.
        Spacer(modifier = Modifier.height(120.dp))
    }
}

/** Page 0 of the pager: language + theme pickers, "Let's start" advances the pager. */
@Composable
private fun PersonalizePage(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onLetsStart: () -> Unit
) {
    var language by remember { mutableStateOf("English") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        Image(
            painter = painterResource(if (darkTheme) R.drawable.img_onb_1_dark else R.drawable.img_onb_1_light),
            contentDescription = "Personalize your experience",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Personalize Your Experience",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Choose your preferred theme and language to get started with a " +
                "comfortable, tailored experience that suits your style.",
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        PickerRow(label = "Language") {
            OptionPill(text = "English", selected = language == "English") { language = "English" }
            Spacer(modifier = Modifier.width(8.dp))
            OptionPill(text = "Arabic", selected = language == "Arabic") { language = "Arabic" }
        }
        Spacer(modifier = Modifier.height(16.dp))
        PickerRow(label = "Theme") {
            OptionPill(text = "\u2600\uFE0F", selected = !darkTheme) { onThemeChange(false) }
            Spacer(modifier = Modifier.width(8.dp))
            OptionPill(text = "\uD83C\uDF19", selected = darkTheme) { onThemeChange(true) }
        }
        Spacer(modifier = Modifier.height(24.dp))

        AppButton(text = "Let's start", onClick = onLetsStart)
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun PickerRow(
    label: String,
    content: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Row { content() }
    }
}

@Composable
private fun OptionPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val background = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val textColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
    Text(
        text = text,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        color = textColor,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(shape)
            .background(background)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}
