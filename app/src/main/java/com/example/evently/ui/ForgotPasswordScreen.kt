package com.example.evently.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evently.R
import com.example.evently.data.ServiceLocator
import com.example.evently.ui.components.EventlyTextField
import com.example.evently.ui.components.PrimaryButton
import com.example.evently.ui.components.backIcon
import com.example.evently.ui.theme.eventlyColors
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    val c = eventlyColors()
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<Int?>(null) }
    var failure by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sendFailure = stringResource(R.string.error_send_email)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
        ) {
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
            Text(
                text = stringResource(R.string.forgot_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(16.dp))
        ForgotIllustration(
            modifier = Modifier
                .fillMaxWidth()
                .height(319.dp)
        )
        Spacer(Modifier.height(24.dp))
        EventlyTextField(
            value = { email },
            onValueChange = { email = it },
            placeholder = stringResource(R.string.ph_email),
            leadingIcon = Icons.Filled.Email,
            cornerRadius = 16.dp
        )
        emailError?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
        }
        failure?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = it, fontSize = 12.sp, color = c.destructive)
        }
        if (sent) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.forgot_sent),
                fontSize = 14.sp,
                color = c.primary
            )
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.reset_password),
            enabled = !sending,
            onClick = {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                    emailError = R.string.error_valid_email
                    failure = null
                    sent = false
                } else {
                    emailError = null
                    sending = true
                    scope.launch {
                        ServiceLocator.authRepository.resetPassword(email)
                            .onSuccess {
                                sent = true
                                failure = null
                            }
                            .onFailure { failure = it.message ?: sendFailure }
                        sending = false
                    }
                }
            },
            cornerRadius = 16.dp
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun ForgotIllustration(modifier: Modifier = Modifier) {
    val c = eventlyColors()
    Image(
        painter = painterResource(
            if (c.isDark) R.drawable.img_forgot_dark else R.drawable.img_forgot_light
        ),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}
