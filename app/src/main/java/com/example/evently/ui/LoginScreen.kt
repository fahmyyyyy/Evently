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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evently.R
import com.example.evently.data.auth.findActivity
import com.example.evently.ui.components.EventlyTextField
import com.example.evently.ui.components.PrimaryButton
import com.example.evently.ui.theme.eventlyColors

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val c = eventlyColors()
    val state = viewModel.uiState
    val activity = LocalView.current.context.findActivity()
    val signInFailure = stringResource(R.string.error_sign_in)

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            viewModel.resetState()
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.page)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(48.dp))
        Image(
            painter = painterResource(
                if (c.isDark) R.drawable.img_wordmark_dark else R.drawable.img_wordmark_light
            ),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(140.dp)
                .height(26.dp)
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.login_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = c.primary
        )
        Spacer(Modifier.height(20.dp))
        EventlyTextField(
            value = { viewModel.email },
            onValueChange = { viewModel.email = it },
            placeholder = stringResource(R.string.ph_email),
            leadingIcon = Icons.Filled.Email,
            cornerRadius = 16.dp
        )
        viewModel.emailError?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
        }
        Spacer(Modifier.height(12.dp))
        EventlyTextField(
            value = { viewModel.password },
            onValueChange = { viewModel.password = it },
            placeholder = stringResource(R.string.ph_password),
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            cornerRadius = 16.dp
        )
        viewModel.passwordError?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.forget_password_q),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = c.primary,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onForgotPassword() }
        )
        if (state is UiState.Error) {
            Spacer(Modifier.height(12.dp))
            Text(text = state.message.ifBlank { signInFailure }, fontSize = 14.sp, color = c.destructive)
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = stringResource(R.string.login),
            onClick = { viewModel.login() },
            enabled = state !is UiState.Loading,
            cornerRadius = 16.dp
        )
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.no_account),
                fontSize = 14.sp,
                color = c.body
            )
            Text(
                text = stringResource(R.string.signup),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.primary,
                modifier = Modifier.clickable { onGoToRegister() }
            )
        }
        Spacer(Modifier.height(16.dp))
        OrDivider()
        Spacer(Modifier.height(16.dp))
        GoogleButton(
            text = stringResource(R.string.login_google),
            onClick = { viewModel.signInWithGoogle(activity) }
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
internal fun OrDivider() {
    val c = eventlyColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(c.hairline)
        )
        Text(
            text = stringResource(R.string.or),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = c.primary,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(c.hairline)
        )
    }
}

private const val GOOGLE_MARK = "ic_google"

@Composable
internal fun GoogleButton(text: String, onClick: () -> Unit) {
    val c = eventlyColors()
    val context = LocalContext.current
    val mark = remember(context) {
        context.resources.getIdentifier(GOOGLE_MARK, "drawable", context.packageName)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(c.surface, RoundedCornerShape(16.dp))
            .border(1.dp, c.hairline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mark != 0) {
            Image(
                painter = painterResource(mark),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Box(
                modifier = Modifier.size(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.primary
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = c.primary
        )
    }
}
