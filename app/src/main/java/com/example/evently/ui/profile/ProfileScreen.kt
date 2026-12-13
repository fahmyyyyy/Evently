package com.example.evently.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.UserProfile
import com.example.evently.data.settings.LanguagePreferences
import com.example.evently.ui.components.EventlyTextField
import com.example.evently.ui.components.forwardIcon
import com.example.evently.ui.components.initialsOf
import com.example.evently.ui.theme.eventlyColors
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onToggleTheme: () -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    val c = eventlyColors()
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var editing by remember { mutableStateOf(false) }
    var choosingLanguage by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }
    var failure by remember { mutableStateOf<String?>(null) }
    val saveFailure = stringResource(R.string.error_save_name)
    val appName = stringResource(R.string.app_name)

    LaunchedEffect(Unit) {
        ServiceLocator.authRepository.loadProfile()
            .onSuccess { profile = it }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .size(104.dp)
                .background(c.deepPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initialsOf(profile?.displayName ?: appName),
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = profile?.displayName ?: appName,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.text
            )
            Spacer(Modifier.size(8.dp))
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = stringResource(R.string.cd_edit_name),
                tint = c.muted,
                modifier = Modifier
                    .size(16.dp)
                    .clickable {
                        nameDraft = profile?.name.orEmpty()
                        error = null
                        failure = null
                        editing = true
                    }
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = profile?.email.orEmpty(),
            fontSize = 14.sp,
            color = c.muted
        )
        Spacer(Modifier.height(32.dp))

        SettingsRow(label = stringResource(R.string.dark_mode)) {
            Switch(
                checked = c.isDark,
                onCheckedChange = { onToggleTheme() },
                colors = SwitchDefaults.colors(checkedTrackColor = c.primary)
            )
        }
        Spacer(Modifier.height(16.dp))
        SettingsRow(
            label = stringResource(R.string.label_language),
            onClick = { choosingLanguage = true }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (language == LanguagePreferences.ARABIC) {
                        stringResource(R.string.language_arabic)
                    } else {
                        stringResource(R.string.language_english)
                    },
                    fontSize = 14.sp,
                    color = c.muted
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = forwardIcon(),
                    contentDescription = null,
                    tint = c.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        SettingsRow(label = stringResource(R.string.logout), onClick = onLogout) {
            Icon(
                imageVector = Icons.Filled.Logout,
                contentDescription = null,
                tint = c.destructive,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(96.dp))
    }

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.your_name)) },
            text = {
                Column {
                    EventlyTextField(
                        value = { nameDraft },
                        onValueChange = { nameDraft = it },
                        placeholder = stringResource(R.string.ph_name),
                        cornerRadius = 16.dp
                    )
                    error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
                    }
                    failure?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = it, fontSize = 12.sp, color = c.destructive)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameDraft.isBlank()) {
                            error = R.string.error_name_required
                        } else if (!saving) {
                            saving = true
                            scope.launch {
                                ServiceLocator.authRepository.updateName(nameDraft)
                                    .onSuccess {
                                        profile = profile?.copy(name = nameDraft.trim())
                                        error = null
                                        failure = null
                                        editing = false
                                    }
                                    .onFailure { failure = it.message ?: saveFailure }
                                saving = false
                            }
                        }
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (choosingLanguage) {
        AlertDialog(
            onDismissRequest = { choosingLanguage = false },
            title = { Text(stringResource(R.string.label_language)) },
            text = {
                Column {
                    LanguageOption(
                        label = stringResource(R.string.language_english),
                        selected = language == LanguagePreferences.ENGLISH,
                        onClick = {
                            onLanguageChange(LanguagePreferences.ENGLISH)
                            choosingLanguage = false
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    LanguageOption(
                        label = stringResource(R.string.language_arabic),
                        selected = language == LanguagePreferences.ARABIC,
                        onClick = {
                            onLanguageChange(LanguagePreferences.ARABIC)
                            choosingLanguage = false
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { choosingLanguage = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun LanguageOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = eventlyColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(if (selected) c.inset else c.surface, RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) c.primary else c.hairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) c.primary else c.text,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = c.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsRow(
    label: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    val c = eventlyColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(c.surface, RoundedCornerShape(8.dp))
            .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = c.text,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}
