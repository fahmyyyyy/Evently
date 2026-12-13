package com.example.evently.ui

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import com.example.evently.data.settings.LanguagePreferences
import com.example.evently.ui.components.PrimaryButton
import com.example.evently.ui.components.backIcon
import com.example.evently.ui.theme.eventlyColors
import kotlinx.coroutines.launch

data class OnboardingItem(
    val imageResLight: Int,
    val imageResDark: Int,
    val titleRes: Int,
    val descriptionRes: Int
)

val onboardingItems = listOf(
    OnboardingItem(
        imageResLight = R.drawable.img_onb_2_light,
        imageResDark = R.drawable.img_onb_2_dark,
        titleRes = R.string.onb_title_1,
        descriptionRes = R.string.onb_desc_1
    ),
    OnboardingItem(
        imageResLight = R.drawable.img_onb_3_light,
        imageResDark = R.drawable.img_onb_3_dark,
        titleRes = R.string.onb_title_2,
        descriptionRes = R.string.onb_desc_2
    ),
    OnboardingItem(
        imageResLight = R.drawable.img_onb_4_light,
        imageResDark = R.drawable.img_onb_4_dark,
        titleRes = R.string.onb_title_3,
        descriptionRes = R.string.onb_desc_3
    )
)

@Composable
fun OnboardingScreen(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit,
    onFinish: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 1 + onboardingItems.size })
    val scope = rememberCoroutineScope()
    val lastPage = onboardingItems.size

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        if (page == 0) {
            PersonalizePage(
                darkTheme = darkTheme,
                onThemeChange = onThemeChange,
                language = language,
                onLanguageChange = onLanguageChange,
                onLetsStart = { scope.launch { pagerState.animateScrollToPage(1) } }
            )
        } else {
            OnboardingPage(
                item = onboardingItems[page - 1],
                index = page,
                lastPage = lastPage,
                darkTheme = darkTheme,
                onBack = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
                onSkip = onFinish,
                onNext = {
                    if (page == lastPage) {
                        onFinish()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(page + 1) }
                    }
                }
            )
        }
    }
}

@Composable
private fun OnboardingPage(
    item: OnboardingItem,
    index: Int,
    lastPage: Int,
    darkTheme: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onNext: () -> Unit
) {
    val c = eventlyColors()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Header(
            showBack = index > 1,
            showSkip = index == 1,
            onBack = onBack,
            onSkip = onSkip
        )
        Spacer(Modifier.height(8.dp))
        OnboardingIllustration(
            imageRes = if (darkTheme) item.imageResDark else item.imageResLight,
            contentDescription = stringResource(item.titleRes),
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(item.titleRes),
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = c.text
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(item.descriptionRes),
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = c.body
        )
        Spacer(Modifier.weight(1f))
        Dots(count = lastPage, current = index)
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (index == lastPage) {
                stringResource(R.string.get_started)
            } else {
                stringResource(R.string.next)
            },
            onClick = onNext,
            cornerRadius = 16.dp
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PersonalizePage(
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit,
    onLetsStart: () -> Unit
) {
    val c = eventlyColors()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Header(showBack = false, showSkip = false, onBack = { }, onSkip = { })
        Spacer(Modifier.height(8.dp))
        OnboardingIllustration(
            imageRes = if (darkTheme) R.drawable.img_onb_1_dark else R.drawable.img_onb_1_light,
            contentDescription = stringResource(R.string.cd_personalize),
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.personalize_title),
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = c.text
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.personalize_desc),
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = c.body
        )
        Spacer(Modifier.weight(1f))
        SegmentedRow(label = stringResource(R.string.label_language)) {
            Pill(
                selected = language == LanguagePreferences.ENGLISH,
                text = stringResource(R.string.language_english),
                onClick = { onLanguageChange(LanguagePreferences.ENGLISH) }
            )
            Spacer(Modifier.width(8.dp))
            Pill(
                selected = language == LanguagePreferences.ARABIC,
                text = stringResource(R.string.language_arabic),
                onClick = { onLanguageChange(LanguagePreferences.ARABIC) }
            )
        }
        Spacer(Modifier.height(12.dp))
        SegmentedRow(label = stringResource(R.string.label_theme)) {
            Pill(selected = !darkTheme, icon = Icons.Filled.LightMode, onClick = { onThemeChange(false) })
            Spacer(Modifier.width(8.dp))
            Pill(selected = darkTheme, icon = Icons.Filled.DarkMode, onClick = { onThemeChange(true) })
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(
            text = stringResource(R.string.lets_start),
            onClick = onLetsStart,
            cornerRadius = 16.dp
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Header(
    showBack: Boolean,
    showSkip: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    val c = eventlyColors()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
    ) {
        if (showBack) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(c.surface, RoundedCornerShape(8.dp))
                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = backIcon(),
                    contentDescription = stringResource(R.string.back),
                    tint = c.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Image(
            painter = painterResource(
                if (c.isDark) R.drawable.img_wordmark_dark else R.drawable.img_wordmark_light
            ),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .width(140.dp)
                .height(26.dp)
        )
        if (showSkip) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(32.dp)
                    .background(c.surface, RoundedCornerShape(8.dp))
                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onSkip)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.skip),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = c.primary
                )
            }
        }
    }
}

@Composable
private fun SegmentedRow(
    label: String,
    content: @Composable () -> Unit
) {
    val c = eventlyColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = c.text,
            modifier = Modifier.weight(1f)
        )
        Row {
            content()
        }
    }
}

@Composable
private fun Pill(
    selected: Boolean,
    text: String = "",
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val c = eventlyColors()
    Row(
        modifier = Modifier
            .height(28.dp)
            .background(if (selected) c.primary else c.surface, RoundedCornerShape(10.dp))
            .border(1.dp, if (selected) c.primary else c.hairline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else c.primary,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) Color.White else c.primary
            )
        }
    }
}

@Composable
private fun Dots(count: Int, current: Int) {
    val c = eventlyColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..count) {
            if (i == current) {
                Box(
                    modifier = Modifier
                        .size(width = 21.dp, height = 8.dp)
                        .background(c.primary, RoundedCornerShape(4.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFFB9B9B9), CircleShape)
                )
            }
            if (i < count) {
                Spacer(Modifier.width(6.dp))
            }
        }
    }
}

@Composable
private fun OnboardingIllustration(
    imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(imageRes),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
