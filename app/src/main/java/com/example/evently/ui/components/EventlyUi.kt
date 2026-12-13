package com.example.evently.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import com.example.evently.data.model.Categories
import com.example.evently.data.model.Event
import com.example.evently.ui.locale.currentLocale
import com.example.evently.ui.theme.eventlyColors
import com.example.evently.ui.theme.eventlyFontFamily
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun EventlyTextField(
    value: () -> String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minHeight: Dp = 48.dp,
    singleLine: Boolean = true,
    isPassword: Boolean = false,
    leadingIcon: ImageVector? = null,
    cornerRadius: Dp = 8.dp
) {
    val c = eventlyColors()
    var visible by remember { mutableStateOf(false) }
    val family = eventlyFontFamily()
    val text = value()
    val textStyle = remember(c.text, family) {
        TextStyle(fontSize = 16.sp, color = c.text, fontFamily = family)
    }
    val cursorBrush = remember(c.primary) { SolidColor(c.primary) }
    val masked = remember { PasswordVisualTransformation() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(c.surface, RoundedCornerShape(cornerRadius))
            .border(1.dp, c.hairline, RoundedCornerShape(cornerRadius))
            .padding(horizontal = 16.dp, vertical = if (singleLine) 0.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = c.muted,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = text,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = textStyle,
                cursorBrush = cursorBrush,
                visualTransformation = if (isPassword && !visible) {
                    masked
                } else {
                    VisualTransformation.None
                },
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text(text = placeholder, fontSize = 16.sp, color = c.body)
                        }
                        inner()
                    }
                }
            )
        }
        if (isPassword) {
            Icon(
                imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                contentDescription = if (visible) {
                    stringResource(R.string.cd_hide_password)
                } else {
                    stringResource(R.string.cd_show_password)
                },
                tint = c.muted,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { visible = !visible }
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 8.dp
) {
    val c = eventlyColors()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(if (enabled) c.primary else c.muted, RoundedCornerShape(cornerRadius))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SearchField(
    value: () -> String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = eventlyColors()
    val family = eventlyFontFamily()
    val text = value()
    val textStyle = remember(c.text, family) {
        TextStyle(fontSize = 16.sp, color = c.text, fontFamily = family)
    }
    val cursorBrush = remember(c.primary) { SolidColor(c.primary) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(c.surface, RoundedCornerShape(8.dp))
            .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = text,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = textStyle,
                cursorBrush = cursorBrush,
                decorationBox = { inner ->
                    Box {
                        if (text.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                fontSize = 16.sp,
                                color = c.muted
                            )
                        }
                        inner()
                    }
                }
            )
        }
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = c.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun CategoryChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = eventlyColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .background(
                        if (isSelected) c.primary else c.surface,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        if (isSelected) c.primary else c.hairline,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelect(option) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = categoryIcon(option),
                    contentDescription = null,
                    tint = if (isSelected) Color.White else c.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = categoryLabel(option),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) Color.White else c.primary
                )
            }
        }
    }
}

@Composable
fun CoverArt(
    category: String,
    modifier: Modifier = Modifier
) {
    val base = coverColor(category)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(base, base.copy(alpha = 0.65f))),
            RoundedCornerShape(8.dp)
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = categoryLabel(category),
            color = Color.White,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun DateBadge(
    date: Date?,
    modifier: Modifier = Modifier
) {
    val c = eventlyColors()
    val locale = currentLocale()
    val format = remember(locale) { SimpleDateFormat("d MMM", locale) }
    Box(
        modifier = modifier
            .widthIn(min = 48.dp)
            .height(26.dp)
            .background(c.surface, RoundedCornerShape(8.dp))
            .border(1.dp, c.primary, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date?.let { format.format(it) } ?: "--",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = c.primary
        )
    }
}

@Composable
fun EventCard(
    event: Event,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onFavouriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = eventlyColors()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(193.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = c.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                CoverArt(
                    category = event.category,
                    modifier = Modifier.fillMaxSize()
                )
                DateBadge(
                    date = event.startAt,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(40.dp)
                    .background(c.inset, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    fontSize = 12.sp,
                    color = c.text,
                    maxLines = 2,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(onClick = onFavouriteClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavourite) {
                            stringResource(R.string.cd_remove_favourite)
                        } else {
                            stringResource(R.string.cd_add_favourite)
                        },
                        tint = c.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun InitialsChip(name: String, modifier: Modifier = Modifier) {
    val c = eventlyColors()
    Box(
        modifier = modifier
            .size(28.dp)
            .background(c.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initialsOf(name),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
fun backIcon(): ImageVector = if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
    Icons.Filled.ChevronRight
} else {
    Icons.Filled.ChevronLeft
}

@Composable
fun forwardIcon(): ImageVector = if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
    Icons.Filled.ChevronLeft
} else {
    Icons.Filled.ChevronRight
}

@Composable
fun categoryLabel(value: String): String = when (value) {
    Categories.MUSIC -> stringResource(R.string.category_music)
    Categories.SPORTS -> stringResource(R.string.category_sports)
    Categories.TECHNOLOGY -> stringResource(R.string.category_technology)
    Categories.BUSINESS -> stringResource(R.string.category_business)
    Categories.ART -> stringResource(R.string.category_art)
    Categories.FOOD -> stringResource(R.string.category_food)
    Categories.EDUCATION -> stringResource(R.string.category_education)
    Categories.OTHER -> stringResource(R.string.category_other)
    else -> stringResource(R.string.category_all)
}

fun initialsOf(name: String): String {
    val words = name.trim().split(" ").filter { it.isNotBlank() }
    if (words.isEmpty()) return "EN"
    if (words.size == 1) return words[0].take(2).uppercase()
    return (words[0].take(1) + words[1].take(1)).uppercase()
}

private fun categoryIcon(option: String): ImageVector = when (option) {
    Categories.ALL -> Icons.Filled.Apps
    Categories.MUSIC -> Icons.Filled.MusicNote
    Categories.SPORTS -> Icons.Filled.DirectionsBike
    Categories.TECHNOLOGY -> Icons.Filled.Computer
    Categories.BUSINESS -> Icons.Filled.Work
    Categories.ART -> Icons.Filled.Palette
    Categories.FOOD -> Icons.Filled.Restaurant
    Categories.EDUCATION -> Icons.Filled.School
    else -> Icons.Filled.Star
}

private fun coverColor(category: String): Color = when (category) {
    Categories.MUSIC -> Color(0xFF5B3FA8)
    Categories.SPORTS -> Color(0xFF0E7C66)
    Categories.TECHNOLOGY -> Color(0xFF14509E)
    Categories.BUSINESS -> Color(0xFF8A5A00)
    Categories.ART -> Color(0xFFB03A6A)
    Categories.FOOD -> Color(0xFFB5521F)
    Categories.EDUCATION -> Color(0xFF2E6C3F)
    else -> Color(0xFF3C4B7A)
}
