package com.example.evently.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evently.R
import com.example.evently.data.auth.findActivity
import com.example.evently.ui.components.EventlyTextField
import com.example.evently.ui.components.PrimaryButton
import com.example.evently.ui.theme.eventlyColors

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val c = eventlyColors()
    val state = viewModel.uiState
    val activity = LocalView.current.context.findActivity()
    val registerFailure = stringResource(R.string.error_create_account)

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            viewModel.resetState()
            onRegisterSuccess()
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
            text = stringResource(R.string.register_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = c.primary
        )
        Spacer(Modifier.height(20.dp))
        EventlyTextField(
            value = { viewModel.name },
            onValueChange = { viewModel.name = it },
            placeholder = stringResource(R.string.ph_name),
            leadingIcon = Icons.Filled.Person,
            cornerRadius = 16.dp
        )
        viewModel.nameError?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
        }
        Spacer(Modifier.height(12.dp))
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
        Spacer(Modifier.height(12.dp))
        EventlyTextField(
            value = { viewModel.confirmPassword },
            onValueChange = { viewModel.confirmPassword = it },
            placeholder = stringResource(R.string.ph_confirm_password),
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            cornerRadius = 16.dp
        )
        viewModel.confirmError?.let {
            Spacer(Modifier.height(6.dp))
            Text(text = stringResource(it), fontSize = 12.sp, color = c.destructive)
        }
        if (state is UiState.Error) {
            Spacer(Modifier.height(12.dp))
            Text(text = state.message.ifBlank { registerFailure }, fontSize = 14.sp, color = c.destructive)
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = if (state is UiState.Loading) {
                stringResource(R.string.creating)
            } else {
                stringResource(R.string.sign_up)
            },
            onClick = { viewModel.register() },
            enabled = state !is UiState.Loading,
            cornerRadius = 16.dp
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.have_account),
                fontSize = 14.sp,
                color = c.body
            )
            Text(
                text = stringResource(R.string.login),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = c.primary,
                modifier = Modifier.clickable { onBackToLogin() }
            )
        }
        Spacer(Modifier.height(16.dp))
        OrDivider()
        Spacer(Modifier.height(16.dp))
        GoogleButton(
            text = stringResource(R.string.signup_google),
            onClick = { viewModel.signInWithGoogle(activity) }
        )
        Spacer(Modifier.height(32.dp))
    }
}
